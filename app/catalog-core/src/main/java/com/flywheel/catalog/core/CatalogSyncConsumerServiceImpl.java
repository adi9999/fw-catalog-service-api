package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.model.sync.*;
import com.flywheel.catalog.api.repository.*;
import com.flywheel.catalog.api.service.CatalogSyncConsumerService;

import com.flywheel.commons.model.AbstractModel;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.util.FlywheelUtils;
import org.apache.commons.lang3.NotImplementedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;


import javax.validation.constraints.NotNull;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.function.Predicate.not;


@Service
public class CatalogSyncConsumerServiceImpl implements CatalogSyncConsumerService {

    private final TransactionHandler transactionHandler;

    private final Map<ProductAttributes.OperationLevel, CatalogSyncProcessorFactory> processorMap;

    private final LegacyBusinessUnitMappingRepository businessUnitMappingRepository;

    private static final Logger _logger = LoggerFactory.getLogger(CatalogSyncConsumerServiceImpl.class);

    private static final Long SYNC_WRITER_ID = 52352L;

    private static final Integer BATCH_SIZE = 100;

    public CatalogSyncConsumerServiceImpl(@Autowired AsinRepository asinRepository,
                                          @Autowired AsinSegmentationDetailRepository segmentationDetailRepository,
                                          @Autowired AsinSegmentationValueRepository segmentationValueRepository,
                                          @Autowired AsinSegmentationTypeRepository segmentationTypeRepository,
                                          @Qualifier("MySqlTransactionHandler") TransactionHandler transactionHandler,
                                          @Autowired LegacyBusinessUnitMappingRepository businessUnitMappingRepository) {

        this.transactionHandler = transactionHandler;
        this.businessUnitMappingRepository = businessUnitMappingRepository;
        this.processorMap = new LinkedHashMap<>() {{
                put(ProductAttributes.OperationLevel.PRODUCT, new ProductProcessorFactoryImpl(asinRepository));
                put(ProductAttributes.OperationLevel.SEGMENT, new SegmentationProcessorFactoryImpl(segmentationDetailRepository, segmentationValueRepository, segmentationTypeRepository, asinRepository));
        }};
    }

    private interface CatalogSyncProcessorFactory {
        CatalogSyncProcessor resolveProcessor(Topic topic);
    }

    private static class SegmentationProcessorFactoryImpl implements CatalogSyncProcessorFactory {

        private final AsinSegmentationDetailRepository segmentationDetailRepository;
        private final AsinSegmentationValueRepository segmentationValueRepository;
        private final AsinSegmentationTypeRepository segmentationTypeRepository;
        private final AsinRepository asinRepository;



        public SegmentationProcessorFactoryImpl(AsinSegmentationDetailRepository segmentationDetailRepository,
                                                AsinSegmentationValueRepository segmentationValueRepository,
                                                AsinSegmentationTypeRepository segmentationTypeRepository,
                                                AsinRepository asinRepository) {

            this.segmentationTypeRepository = segmentationTypeRepository;
            this.segmentationValueRepository = segmentationValueRepository;
            this.segmentationDetailRepository = segmentationDetailRepository;
            this.asinRepository = asinRepository;
        }

        @Override
        public CatalogSyncProcessor resolveProcessor(Topic topic) {
            switch (topic) {
                case CHANGE:
                    return new SegmentationChangeSyncProcessor(segmentationDetailRepository, segmentationValueRepository, segmentationTypeRepository, asinRepository);
                case CREATE_DELETE:
                    return new SegmentationDiscoverySyncProcessor(segmentationDetailRepository, segmentationValueRepository, segmentationTypeRepository, asinRepository);
                default:
                    throw new NotImplementedException("Processor Not Implemented for topic: " + topic);
            }
        }
    }

    private static class ProductProcessorFactoryImpl implements CatalogSyncProcessorFactory {

        private final AsinRepository repository;

        public ProductProcessorFactoryImpl(AsinRepository repository) {
            this.repository = repository;
        }

        @Override
        public CatalogSyncProcessor resolveProcessor(Topic topic) {
            //return a new bean everytime, we do not hold the class level data
            switch (topic) {
                case CHANGE:
                case CREATE_DELETE:
                    return new ProductSyncProcessor(repository);
                default:
                    throw new NotImplementedException("Processor Not Implemented for topic: " + topic);
            }
        }
    }

    private <T extends MessageBaseDefinition> void processSyncRequest(List<WrappedMessage<T>> updateRequests, @NotNull Topic topic) {

        if(!updateRequests.isEmpty()) {

            var batches = FlywheelUtils.createPartitions(updateRequests, BATCH_SIZE);

            batches.forEach(batch -> {
                Map<ProductAttributes.OperationLevel, List<CatalogUpdateModel>> catalogUpdates = createCatalogUpdateModel(batch)
                        .collect(Collectors.groupingBy(r -> r.getChangedProperty().getOperationLevel(), Collectors.toCollection(ArrayList::new)));

                processorMap.forEach((operationLevel, processorFactory) -> Optional.ofNullable(catalogUpdates.get(operationLevel))
                        .filter(not(Collection::isEmpty))
                        .ifPresent(requests -> executeProcessors(processorFactory.resolveProcessor(topic), requests)
                        ));
            });
        }
    }

    @Override
    public void processCatalogChanges(List<WrappedMessage<OwnedItemChangeMessage>> messages) {
        processSyncRequest(messages, Topic.CHANGE);
    }

    @Override
    public void processCatalogCreateDelete(List<WrappedMessage<OwnedItemDiscoveryMessage>> messages) {
        processSyncRequest(messages, Topic.CREATE_DELETE);
    }

    private void executeProcessors(@NotNull CatalogSyncProcessor processor, List<CatalogUpdateModel> requests) {

        Optional.ofNullable(processor.getDependencyProcessor()).ifPresent(dependency -> executeProcessors(dependency, requests));

        transactionHandler.runWithoutTransaction(() -> processor.computeChanges(requests));

        transactionHandler.runInNewTransaction(processor.persistenceOperation());


    }

    private interface CatalogSyncProcessor {
        void computeChanges(List<CatalogUpdateModel> actionRequests);

        Runnable persistenceOperation();

        CatalogSyncProcessor getDependencyProcessor();

    }

    private enum Action{
        UPDATE,
        INSERT
    }

    private abstract static class BaseSyncProcessor<T extends AbstractModel> implements CatalogSyncProcessor {

        protected final Map<Action, List<T>> actionableMap;
        protected final AbstractRepository<T> repository;
        protected static final Integer BATCH_WRITE_SIZE = 20;

        protected CatalogSyncProcessor dependencyProcessor;


        public BaseSyncProcessor(AbstractRepository<T> repository, CatalogSyncProcessor dependencyProcessor) {

            this.dependencyProcessor = dependencyProcessor;
            this.repository = repository;
            this.actionableMap = new LinkedHashMap<>() {{
                put(Action.INSERT, new ArrayList<>());
                put(Action.UPDATE, new ArrayList<>());
            }};
        }

        @Override
        public void computeChanges(List<CatalogUpdateModel> actionRequests) {

            List<T> existingModels = fetchRepositoryModels(actionRequests);

            Optional.ofNullable(existingModels).ifPresent(databaseModels ->
                    actionRequests.forEach(request -> Optional.ofNullable(getEventConsumer(request)).ifPresent(consumer -> consumer.accept(databaseModels)))
            );
        }

        protected Predicate<AsinModel> compareAsin(CatalogUpdateModel request) {

            return ((Predicate<AsinModel>) asin -> asin.getAsin()
                    .equalsIgnoreCase(request.getProductCode())).and(asin -> asin.getClientAccount().getId().equals(request.getClientAccountId()));
        }

        private Consumer<List<T>> getEventConsumer(CatalogUpdateModel catalogUpdateModel) {

            switch (catalogUpdateModel.getEvent())
            {
                case delete:
                    return getDeletionConsumer(catalogUpdateModel);
                case create:
                case upsert:
                    return getUpsertConsumer(catalogUpdateModel);
                default:
                    return null;
            }
        }

        @Override
        public Runnable persistenceOperation() {

            return () -> {
                if(!actionableMap.get(Action.UPDATE).isEmpty())
                    repository.bulkUpdate(actionableMap.get(Action.UPDATE), BATCH_WRITE_SIZE);

                if(!actionableMap.get(Action.INSERT).isEmpty())
                    repository.bulkCreate(actionableMap.get(Action.INSERT), BATCH_WRITE_SIZE);

            };
        }

        @Override
        public CatalogSyncProcessor getDependencyProcessor() {
            return this.dependencyProcessor;
        }

        protected void queueForInsert(T insertion) {
            Optional.ofNullable(insertion).ifPresent( toInsert -> {

                        toInsert.setCreatedBy(SYNC_WRITER_ID);
                        toInsert.setCreatedOn(Timestamp.from(Instant.now()));
                        actionableMap.get(Action.INSERT).add(toInsert);
                    }
            );
        }

        protected void queueForUpdate(T update) {

            Optional.ofNullable(update).ifPresent( toUpdate -> {

                        toUpdate.setModifiedBy(SYNC_WRITER_ID);
                        toUpdate.setModifiedOn(Timestamp.from(Instant.now()));
                        actionableMap.get(Action.UPDATE).add(toUpdate);
                    }
            );
        }

        protected abstract Consumer<List<T>> getUpsertConsumer(CatalogUpdateModel catalogUpdateModel);

        protected abstract Consumer<List<T>> getDeletionConsumer(CatalogUpdateModel catalogUpdateModel);

        protected abstract List<T> fetchRepositoryModels(List<CatalogUpdateModel> actionRequests);

    }

    private static class ProductSyncProcessor extends BaseSyncProcessor<AsinModel> {

        private final AsinRepository repository;
        public ProductSyncProcessor(AsinRepository repository) {
            super(repository, null);
            this.repository = repository;
        }

        @Override
        protected Consumer<List<AsinModel>> getUpsertConsumer(CatalogUpdateModel catalogUpdateModel) {
            return catalogUpdateModel.getPropertyValue().map(val -> getAsinModelConsumer(catalogUpdateModel.getChangedProperty(), val.toString(), compareAsin(catalogUpdateModel)))
                    .orElse(null);
        }

        private Consumer<List<AsinModel>> getAsinModelConsumer(ProductAttributes changedProperty, String val, Predicate<AsinModel> compareAsins) {

            return asinModels -> {

                List<AsinModel> toOverwrite = actionableMap.get(Action.UPDATE).stream()
                        .filter(compareAsins).collect(Collectors.toList());

                actionableMap.get(Action.UPDATE).removeAll(toOverwrite);

                List<AsinModel> candidates = toOverwrite.isEmpty() ? asinModels.stream().filter(compareAsins).collect(Collectors.toList()) : toOverwrite;

                candidates.forEach(asin -> {

                    switch (changedProperty) {
                        case PRODUCT_TITLE:
                            if (!Objects.equals(val, asin.getAsinTitle())) {
                                asin.setAsinTitle(val);
                                queueForUpdate(asin);
                            }
                            break;
                        case THUMBNAIL:
                            if (!Objects.equals(val, asin.getProductImage())) {
                                asin.setProductImage(val);
                                queueForUpdate(asin);
                            }
                            break;
                        case URL:
                            if (!Objects.equals(val, asin.getUri())) {
                                asin.setUri(val);
                                queueForUpdate(asin);
                            }
                            break;
                    }
                });
            };
        }
        @Override
        protected Consumer<List<AsinModel>> getDeletionConsumer(CatalogUpdateModel catalogUpdateModel) {
            return getAsinModelConsumer(catalogUpdateModel.getChangedProperty(), null, compareAsin(catalogUpdateModel));
        }

        @Override
        protected List<AsinModel> fetchRepositoryModels(List<CatalogUpdateModel> actionRequests) {

            return repository.findByAsin(actionRequests.stream()
                    .map(CatalogUpdateModel::getProductCode).collect(Collectors.toList()));
        }

    }

    private static class SegmentationChangeSyncProcessor extends BaseSyncProcessor<AsinSegmentationDetailModel> {

        protected final AsinSegmentationValueRepository segmentationValueRepository;

        protected final AsinSegmentationDetailRepository segmentationDetailRepository;

        protected final AsinRepository asinRepository;

        protected final List<AsinSegmentationValueModel> segmentationValues;

        protected final List<AsinModel> asinModels;

        public SegmentationChangeSyncProcessor(final AsinSegmentationDetailRepository segmentationDetailRepository,
                                               final AsinSegmentationValueRepository segmentationValueRepository,
                                               final AsinSegmentationTypeRepository segmentationTypeRepository,
                                               final AsinRepository asinRepository) {

            super(segmentationDetailRepository,
                    new SegmentationValueSyncProcessor(segmentationValueRepository, segmentationTypeRepository));
            this.asinRepository = asinRepository;
            this.segmentationValueRepository = segmentationValueRepository;
            this.segmentationDetailRepository = segmentationDetailRepository;
            this.segmentationValues = new ArrayList<>();
            this.asinModels = new ArrayList<>();
        }

        @Override
        protected Consumer<List<AsinSegmentationDetailModel>> getUpsertConsumer(CatalogUpdateModel catalogUpdateModel) {

            return (segmentationDetails) -> {

                AtomicReference<Boolean> shouldInsertDetail = new AtomicReference<>(true);

                if(actionableMap.get(Action.INSERT).stream().anyMatch(detail -> detailAgainstSameType(catalogUpdateModel).test(detail))) {
                    _logger.error("Duplicate Segmentation Request");
                    return;
                }

                segmentationDetails.forEach(segmentationDetail -> {

                    if(detailAgainstSameValue(catalogUpdateModel).test(segmentationDetail)) {

                        shouldInsertDetail.set(false);
                    } else if(detailAgainstSameType(catalogUpdateModel).test(segmentationDetail)) {

                        segmentationDetail.setDeleted(true);
                        segmentationDetail.setActive(false);
                        queueForUpdate(segmentationDetail);
                    }
                });

                if(shouldInsertDetail.get())  queueForInsert(extractDetailByRequest(catalogUpdateModel));
            };
        }

        @Override
        protected Consumer<List<AsinSegmentationDetailModel>> getDeletionConsumer(CatalogUpdateModel catalogUpdateModel) {

            return (segmentationDetails) -> segmentationDetails.forEach(segmentationDetail -> {

                if (shouldDeleteSegmentation(catalogUpdateModel).test(segmentationDetail)) {

                    segmentationDetail.setDeleted(true);
                    segmentationDetail.setActive(false);

                    queueForUpdate(segmentationDetail);
                }
            });
        }

        protected Predicate<AsinSegmentationDetailModel> shouldDeleteSegmentation(CatalogUpdateModel catalogUpdateModel) {
            return detailAgainstSameValue(catalogUpdateModel);
        }

        private Predicate<AsinSegmentationDetailModel> detailAgainstSameValue(CatalogUpdateModel catalogUpdateModel) {

            return detailAgainstSameType(catalogUpdateModel)
                    //check if it also exists against the same value of the same type
                    .and(detail -> valueMatch(catalogUpdateModel).test(detail.getAsinSegmentationValue()));
        }

        public static Predicate<AsinSegmentationValueModel> valueMatch(CatalogUpdateModel catalogUpdateModel) {
            //return true if no value is present because that means it matches against all values
            return catalogUpdateModel.getPropertyValue().map( val ->
                    (Predicate<AsinSegmentationValueModel>) value -> value.getSegmentationValue()
                    .equals(catalogUpdateModel.getPropertyValue().map(Objects::toString).orElse(null))).orElse(val -> true);
        }

        public static Predicate<AsinSegmentationTypeModel> typeMatch(CatalogUpdateModel catalogUpdateModel) {
            //if no changed property is given we map the effect to all properties
            if(catalogUpdateModel.getChangedProperty().equals(ProductAttributes.ALL_SEGMENTATIONS)) return ignore -> true;
            //compare the business units of the request and the current value
            return businessUnitIdMatch(catalogUpdateModel).
                    //compare the name with the incoming name
                    and(type -> type.getSegmentationName()
                    .equalsIgnoreCase(catalogUpdateModel.getChangedProperty().getName()));
        }

        protected static Predicate<AsinSegmentationTypeModel> businessUnitIdMatch(CatalogUpdateModel catalogUpdateModel) {
            return type ->
                    //check if the business unit matches the incoming business units
                    catalogUpdateModel.getFlywheelBusinessUnitId().equals(
                            type.getBusinessUnit().getId());
        }

        private Predicate<AsinSegmentationDetailModel> detailAgainstSameType(CatalogUpdateModel catalogUpdateModel) {

            return ((Predicate<AsinSegmentationDetailModel>)
                    //test the checks on the segmentation value first
                    detail -> typeMatch(catalogUpdateModel).test(detail.getAsinSegmentationValue().getAsinSegmentation()))
                    //check if asin is the same
                    .and(detail -> compareAsin(catalogUpdateModel).test(detail.getAsin()))
                    //check if it is active
                    .and(AsinSegmentationDetailModel::getActive)
                    //check if it is deleted
                    .and(not(AsinSegmentationDetailModel::getDeleted));
        }

        @Override
        protected List<AsinSegmentationDetailModel> fetchRepositoryModels(List<CatalogUpdateModel> actionRequests) {

            segmentationValues.addAll(fetchSegmentationValues(actionRequests));

            asinModels.addAll(asinRepository.findByAsin(actionRequests.stream()
                    .map(CatalogUpdateModel::getProductCode).collect(Collectors.toList())));

            List<AsinSegmentationDetailModel> segmentationDetailModels = mapToDetails(actionRequests);

            if(segmentationDetailModels.isEmpty())
                return Collections.emptyList();

            return segmentationDetailRepository.getAllByTypeAsinIds(segmentationDetailModels);
        }

        protected List<AsinSegmentationDetailModel> mapToDetails(List<CatalogUpdateModel> actionRequests) {
            return actionRequests.stream().map(this::extractDetailByRequest).filter(Objects::nonNull).collect(Collectors.toList());
        }

        protected AsinSegmentationDetailModel extractDetailByRequest(CatalogUpdateModel updateModel) {
            //extract the value matching the exact specifications of request
            return segmentationValues.stream().filter(
                    valueMatch(updateModel).and(value -> typeMatch(updateModel).test(value.getAsinSegmentation()))
            ).findAny().flatMap(segValue -> asinModels.stream().filter(compareAsin(updateModel)).findAny().map(asin -> {

                        AsinSegmentationDetailModel detailModel = new AsinSegmentationDetailModel();
                        detailModel.setAsin(asin);
                        detailModel.setAsinSegmentationValue(segValue);

                        return detailModel;
                    }
            )).orElse(null);


        }

        protected List<AsinSegmentationValueModel> fetchSegmentationValues(List<CatalogUpdateModel> catalogUpdateModels) {

            List<String> segmentationNames = catalogUpdateModels.stream().map(request -> request.getChangedProperty().getName()).collect(Collectors.toList());

            List<Long> businessUnitIds = catalogUpdateModels.stream().map(CatalogUpdateModel::getFlywheelBusinessUnitId).collect(Collectors.toList());

            if(segmentationNames.isEmpty() || businessUnitIds.isEmpty())    return Collections.emptyList();

            return segmentationValueRepository.getAllByBusinessUnitsTypes(businessUnitIds, segmentationNames);
        }
    }

    private static class SegmentationDiscoverySyncProcessor extends SegmentationChangeSyncProcessor {
        public SegmentationDiscoverySyncProcessor(AsinSegmentationDetailRepository segmentationDetailRepository,
                                                  AsinSegmentationValueRepository segmentationValueRepository,
                                                  AsinSegmentationTypeRepository segmentationTypeRepository,
                                                  AsinRepository asinRepository) {

            super(segmentationDetailRepository, segmentationValueRepository, segmentationTypeRepository, asinRepository);
        }

        @Override
        protected Predicate<AsinSegmentationDetailModel> shouldDeleteSegmentation(CatalogUpdateModel catalogUpdateModel) {
            return ((Predicate<AsinSegmentationDetailModel>)
                    detail -> businessUnitIdMatch(catalogUpdateModel).test(detail.getAsinSegmentationValue().getAsinSegmentation()))
                    .and(detail -> compareAsin(catalogUpdateModel).test(detail.getAsin()));
        }

        @Override
        protected List<AsinSegmentationDetailModel> mapToDetails(List<CatalogUpdateModel> actionRequests) {

            return actionRequests.stream().flatMap( updateModel -> {
                //extract the value matching the exact specifications of request
                if (updateModel.getEvent().equals(Event.delete))
                    return crossMapToDetail(updateModel);
                else
                    return Stream.of(super.extractDetailByRequest(updateModel));

            }).filter(Objects::nonNull).collect(Collectors.toList());
        }

        private Stream<AsinSegmentationDetailModel> crossMapToDetail(CatalogUpdateModel actionRequests) {

            return super.asinModels.stream().filter(compareAsin(actionRequests)).findAny().map(asin -> super.segmentationValues.stream().map(v -> {
                AsinSegmentationDetailModel detailModel = new AsinSegmentationDetailModel();
                detailModel.setAsin(asin);
                detailModel.setAsinSegmentationValue(v);

                return detailModel;
            })).orElse(null);
        }

        protected List<AsinSegmentationValueModel> fetchSegmentationValues(List<CatalogUpdateModel> catalogUpdateModels) {

            List<AsinSegmentationValueModel> segmentationValues = new ArrayList<>();

            List<Long> deleteBusinessUnitIds = catalogUpdateModels.stream().filter(catalogUpdateModel -> !catalogUpdateModel.getEvent().canInsert()).map(CatalogUpdateModel::getFlywheelBusinessUnitId).collect(Collectors.toList());

            List<Long> upsertBusinessUnitIds = catalogUpdateModels.stream().filter(catalogUpdateModel -> catalogUpdateModel.getEvent().canInsert()).map(CatalogUpdateModel::getFlywheelBusinessUnitId).collect(Collectors.toList());

            List<String> upsertNames = catalogUpdateModels.stream().filter(catalogUpdateModel -> catalogUpdateModel.getEvent().canInsert()).map(u -> u.getChangedProperty().getName()).collect(Collectors.toList());

            upsertBusinessUnitIds.removeAll(deleteBusinessUnitIds);

            if(!deleteBusinessUnitIds.isEmpty())
                segmentationValues.addAll(segmentationValueRepository.getAllByBusinessUnits(deleteBusinessUnitIds));

            if(!upsertBusinessUnitIds.isEmpty())
                segmentationValues.addAll(segmentationValueRepository.getAllByBusinessUnitsTypes(upsertBusinessUnitIds, upsertNames));

            return segmentationValues;
        }
    }

    private static class SegmentationValueSyncProcessor extends BaseSyncProcessor<AsinSegmentationValueModel> {

        private final AsinSegmentationTypeRepository segmentationTypeRepository;

        private final AsinSegmentationValueRepository segmentationValueRepository;

        private final List<AsinSegmentationTypeModel> segmentationTypes;

        public SegmentationValueSyncProcessor(AsinSegmentationValueRepository segmentationValueRepository, AsinSegmentationTypeRepository segmentationTypeRepository) {
            super(segmentationValueRepository, null);
            this.segmentationValueRepository = segmentationValueRepository;
            this.segmentationTypeRepository = segmentationTypeRepository;
            segmentationTypes = new ArrayList<>();
        }

        @Override
        protected Consumer<List<AsinSegmentationValueModel>> getUpsertConsumer(CatalogUpdateModel catalogUpdateModel) {
            return segmentationValues -> {

                List<AsinSegmentationValueModel> existingSegmentationValues = new ArrayList<>(actionableMap.get(Action.INSERT));

                existingSegmentationValues.addAll(segmentationValues);

                catalogUpdateModel.getPropertyValue().ifPresent(val -> {

                if(existingSegmentationValues.stream().noneMatch(SegmentationChangeSyncProcessor.valueMatch(catalogUpdateModel)
                        .and(segVal -> SegmentationChangeSyncProcessor.typeMatch(catalogUpdateModel).test(segVal.getAsinSegmentation()))))
                    queueForInsert(createSegmentationValue(catalogUpdateModel));

                });
            };
        }

        private AsinSegmentationValueModel createSegmentationValue(CatalogUpdateModel catalogUpdateModel) {

            AsinSegmentationValueModel segmentationValue = new AsinSegmentationValueModel();

            segmentationValue.setAsinSegmentation(segmentationTypes.stream().filter(SegmentationChangeSyncProcessor.typeMatch(catalogUpdateModel)).findAny().orElse(null));

            segmentationValue.setSegmentationValue(catalogUpdateModel.getPropertyValue().map(Objects::toString).orElse(null));

            return segmentationValue;
        }

        @Override
        protected Consumer<List<AsinSegmentationValueModel>> getDeletionConsumer(CatalogUpdateModel catalogUpdateModel) {
            return null;
        }

        @Override
        protected List<AsinSegmentationValueModel> fetchRepositoryModels(List<CatalogUpdateModel> actionRequests) {


            List<String> segmentationNames = actionRequests.stream().filter(actionRequest -> actionRequest.getEvent().canInsert()).map(actionRequest -> actionRequest.getChangedProperty().getName()).collect(Collectors.toList());

            List<Long> businessUnitIds = actionRequests.stream().filter(actionRequest -> actionRequest.getEvent().canInsert()).map(CatalogUpdateModel::getFlywheelBusinessUnitId).collect(Collectors.toList());

            if(segmentationNames.isEmpty() || businessUnitIds.isEmpty())    return Collections.emptyList();

            segmentationTypes.addAll(segmentationTypeRepository.findAllByBusinessUnitTypes(businessUnitIds, segmentationNames));

            return segmentationValueRepository.getAllBySegmentationTypes(segmentationTypes.stream().map(AbstractModel::getId).collect(Collectors.toList()));
        }
    }

    private <T extends MessageBaseDefinition> Stream<CatalogUpdateModel> createCatalogUpdateModel(List<WrappedMessage<T>> requests) {

        List<LegacyBusinessUnitModel> businessUnitMapping = businessUnitMappingRepository
                .fetchBusinessUnitMapping(requests.stream().map(message -> message.getMessage().getBusinessUnitId().toString()).collect(Collectors.toList()));

        return requests.stream().flatMap(request -> {

            T message = request.getMessage();

            return businessUnitMapping.stream().filter(checkBusinessUnitDomain(message)).findAny()
                    .map(businessUnit ->
                            message.prepareForProcessor(businessUnit.getBusinessUnitId(), businessUnit.getClientAccountId()).stream()
                    ).orElse(null);

        }).filter(Objects::nonNull);
    }

    private static <T extends MessageBaseDefinition> Predicate<LegacyBusinessUnitModel> checkBusinessUnitDomain(T updateRequest) {

        return ((Predicate<LegacyBusinessUnitModel>) businessUnit -> businessUnit.getCentralBusinessUnitId().equals(updateRequest.getBusinessUnitId().toString()))
                .and(businessUnit -> businessUnit.getDomain().equalsIgnoreCase(updateRequest.getDomain()))
                .and(businessUnit -> businessUnit.getRegion().equalsIgnoreCase(updateRequest.getRegion()));
    }
}