package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.segmentation.SegmentationTypeValuesModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationValueFragmentModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.model.segmentation.competitiveasin.CompetitiveAsinSegmentationDetailModel;
import com.flywheel.catalog.api.repository.AsinSegmentationDetailRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationTypeRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationValueRepository;
import com.flywheel.catalog.api.repository.CompetitiveAsinSegmentationDetailRepository;
import com.flywheel.catalog.api.service.AsinSegmentationValueService;
import com.flywheel.commons.exception.business.UniquenessViolationException;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.AbstractServiceImpl;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author nauzeb.akhtar
 */

@Service
public class AsinSegmentationValueServiceImpl extends AbstractServiceImpl<AsinSegmentationValueModel>
		implements AsinSegmentationValueService {

	@Autowired
	private AsinSegmentationTypeRepository asinSegmentationTypeRepository;

	@Autowired
	private AsinSegmentationValueRepository asinSegmentationValueRepository;

	@Autowired
	private AsinSegmentationDetailRepository asinSegmentationDetailRepository;

	@Autowired
	private CompetitiveAsinSegmentationDetailRepository competitiveAsinSegmentationDetailRepository;

	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public AsinSegmentationValueModel create(AsinSegmentationValueModel asinSegmentationValue,
			Long asinSegmentationId) {

		if (asinSegmentationValueRepository.findAllBySegmentationTypeIdAndSegmentationValue(asinSegmentationId,
				asinSegmentationValue.getSegmentationValue()).size() > 0) {
			throw new UniquenessViolationException(
					FlywheelErrorMessages.SEGMENTATION_EXISTING_VALUE_FOR_SAME_SEGMENTATION_TYPE);
		}

		asinSegmentationValue.setAsinSegmentation(asinSegmentationTypeRepository.findById(asinSegmentationId));
		asinSegmentationValue.setDeleted(Boolean.FALSE);
		//this manages the Transaction context automatically
		return callSuperForCreate(asinSegmentationValue);
	}

	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public AsinSegmentationValueModel updateBySegmentationTypeId(AsinSegmentationValueModel asinSegmentationValue,
			Long segmentationTypeId, Long userId) {

		List<AsinSegmentationValueModel> asinSegmentationValues = asinSegmentationValueRepository
				.findAllBySegmentationTypeIdAndSegmentationValue(segmentationTypeId,
						asinSegmentationValue.getSegmentationValue());

		if (asinSegmentationValues.size() > 0
				&& asinSegmentationValues.stream().noneMatch(x -> x.getId().equals(asinSegmentationValue.getId()))) {
			throw new UniquenessViolationException(
					FlywheelErrorMessages.SEGMENTATION_EXISTING_VALUE_FOR_SAME_SEGMENTATION_TYPE);
		}

		asinSegmentationValue.setAsinSegmentation(asinSegmentationTypeRepository.findById(segmentationTypeId));

		asinSegmentationValue.setModifiedBy(userId);
		asinSegmentationValue.setModifiedOn(new Timestamp(System.currentTimeMillis()));

		List<AsinSegmentationDetailModel> asinSegmentationDetailModels = new ArrayList<>();
		List<CompetitiveAsinSegmentationDetailModel> competitiveAsinSegmentationDetailModels = new ArrayList<>();

		if(!asinSegmentationValue.getActive() || asinSegmentationValue.getDeleted()) {

			asinSegmentationDetailModels.addAll(asinSegmentationDetailRepository.
					getAsinSegmentationDetailByValueIds(Arrays.asList(asinSegmentationValue.getId())).stream().map(x -> {
						x.setActive(Boolean.FALSE);
						x.setDeleted(Boolean.TRUE);
						x.setModifiedBy(userId);
						x.setModifiedOn(new Timestamp(System.currentTimeMillis()));
						return x;
					}).collect(Collectors.toList()));

			competitiveAsinSegmentationDetailModels.addAll(competitiveAsinSegmentationDetailRepository.
					getCompetitiveAsinSegmentationDetailByValueIds(Arrays.asList(asinSegmentationValue.getId())).stream().map(x -> {
						x.setActive(Boolean.FALSE);
						x.setDeleted(Boolean.TRUE);
						x.setModifiedBy(userId);
						x.setModifiedOn(new Timestamp(System.currentTimeMillis()));
						return x;
					}).collect(Collectors.toList()));

		}

		if(!asinSegmentationDetailModels.isEmpty())
			asinSegmentationDetailRepository.bulkUpdate(asinSegmentationDetailModels, 20);

		if(!competitiveAsinSegmentationDetailModels.isEmpty())
			competitiveAsinSegmentationDetailRepository.bulkUpdate(competitiveAsinSegmentationDetailModels, 20);

		return callSuperForUpdate(asinSegmentationValue);
	}

	@Override
	/*
	 * Forced to use Transactional annotation here due to underlying dependency on Hibernate.
	 * Hibernate requires a single session to be preserved to be able to lazy load the relevant entities later.
	 * Using Transactional annotation only to ensure that the session is preserved for any lazy loading later.
	 * Consider refactoring by either using native queries in favor of Hibernate/JPA or use explicit DTO Projection
	 * in JPA query to avoid having to use a Transactional annotation redundantly here.
	 * As an Example DTO Projection, please check BudgetRepositoryImpl#getMaxFlightEndByBudgetarySegment method.
	 * */
	@Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED, readOnly = true)
	public List<AsinSegmentationValueModel> findAllByBusinessUnitId(Long businessUnitId) {
		return asinSegmentationValueRepository.findAllByBusinessUnitId(businessUnitId);
	}

	@Override
	public List<SegmentationTypeValuesModel> findAllByBusinessUnitIdGrouped(Long businessUnitId, List<String> requiredSegmentationTypes) {

		Map<String, Integer> sortOrder = new HashMap<>();

		sortOrder.put("default obsolete asin segment", 1);
		sortOrder.put("default priority asin segment", 2);
		sortOrder.put("fwcustomasinmetadata1", 3);
		sortOrder.put("fwcustomasinmetadata2", 4);
		sortOrder.put("fwcustomasinmetadata3", 5);
		sortOrder.put("default manufacturer segment", 7);
		sortOrder.put("default brand segment", 8);

		List<SegmentationTypeValuesModel> results = new ArrayList<>();

		Map<Pair<Long, Pair<String, String>>, List<AsinSegmentationValueModel>> map = asinSegmentationValueRepository
				.findAllByBusinessUnitIdGrouped(businessUnitId, requiredSegmentationTypes).stream()
				.collect(Collectors.groupingBy(p ->
						Pair.of(p.getAsinSegmentation().getId(),
						Pair.of(p.getAsinSegmentation().getSegmentationLabel(),
						p.getAsinSegmentation().getSegmentationName()))));

		//Initial values for custom segmentation sort order set to be 8 for the filters to be after the default segmentation.
		final int[] customIndexCounter = { 8 };

		map.forEach((key, values) -> {

			SegmentationTypeValuesModel segmentationTypeValuesModel = new SegmentationTypeValuesModel(
					key.getLeft(),
					key.getRight().getLeft(), // Segmentation Label
					key.getRight().getRight(),
					sortOrder.getOrDefault(key.getRight().getRight().toLowerCase(), customIndexCounter[0]++), // Segmentation Name
					values.get(0).getId() == null ? new ArrayList<>() :
							values.stream().map(asinSegmentationValue -> new SegmentationValueFragmentModel(
									asinSegmentationValue.getId(),
									asinSegmentationValue.getSegmentationValue())).
									collect(Collectors.toList()));

			if (key.getRight().getRight().equalsIgnoreCase("default priority asin segment") ||
					key.getRight().getRight().equalsIgnoreCase("default obsolete asin segment")) {
				segmentationTypeValuesModel.setNeedToggleSegment(Boolean.TRUE);
			}
			
			results.add(segmentationTypeValuesModel);
		});

		return results;
	}


	@Override
	public List<SegmentationTypeValuesModel> retrieveSegmentationTypesAndValues(String aggBUIds) {

		Map<String, Integer> sortOrder = new HashMap<>();

		sortOrder.put("default obsolete asin segment", 1);
		sortOrder.put("default priority asin segment", 2);
		sortOrder.put("fwcustomasinmetadata1", 3);
		sortOrder.put("fwcustomasinmetadata2", 4);
		sortOrder.put("fwcustomasinmetadata3", 5);
		sortOrder.put("default manufacturer segment", 7);
		sortOrder.put("default brand segment", 8);

		List<AsinSegmentationValueModel> segTypesAndValues = asinSegmentationValueRepository
				.retrieveSegmentationTypesAndValues(aggBUIds);

		Map<String, List<AsinSegmentationValueModel>> mapBySegTypes = segTypesAndValues.stream()
				.collect(Collectors.groupingBy(p -> p.getAsinSegmentation().getSegmentationName()));

		List<SegmentationTypeValuesModel> models = new ArrayList<>();

		mapBySegTypes.forEach((segType, segValues) -> {

			SegmentationTypeValuesModel segmentationTypeValuesModel = new SegmentationTypeValuesModel(
					segValues.stream().findFirst()
							.map(segValue -> segValue.getAsinSegmentation().getSegmentationLabel()).orElse(null),
					segType, sortOrder.getOrDefault(segType.toLowerCase(), sortOrder.size() + 1),
					segValues.stream().filter(segValue -> segValue.getSegmentationValue() != null)
							.map(segValue -> new SegmentationValueFragmentModel(segValue.getSegmentationValue()))
							.collect(Collectors.toList()));

			if (segType.equalsIgnoreCase("default priority asin segment")
					|| segType.equalsIgnoreCase("default obsolete asin segment")) {
				segmentationTypeValuesModel.setNeedToggleSegment(Boolean.TRUE);
			}

			models.add(segmentationTypeValuesModel);
		});

		return models;
	}
	
	@Override
	public AbstractRepository<AsinSegmentationValueModel> getRepository() {
		return asinSegmentationValueRepository;
	}

	public AsinSegmentationValueModel callSuperForCreate(AsinSegmentationValueModel asinSegmentationValue) {
		return super.create(asinSegmentationValue);
	}

	public AsinSegmentationValueModel callSuperForUpdate(AsinSegmentationValueModel asinSegmentationValue) {
		return super.update(asinSegmentationValue);
	}
}
