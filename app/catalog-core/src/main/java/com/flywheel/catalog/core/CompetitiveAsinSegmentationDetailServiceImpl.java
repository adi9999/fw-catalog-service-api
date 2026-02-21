package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.competitiveasin.CompetitiveAsinModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationDetailFragmentModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationValueFragmentModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.model.segmentation.competitiveasin.CompetitiveAsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.competitiveasin.CompetitiveAsinSegmentationModel;
import com.flywheel.catalog.api.repository.AsinSegmentationTypeRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationValueRepository;
import com.flywheel.catalog.api.repository.CompetitiveAsinRepository;
import com.flywheel.catalog.api.repository.CompetitiveAsinSegmentationDetailRepository;
import com.flywheel.catalog.api.service.CompetitiveAsinSegmentationDetailService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.io.IOUtility;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.AbstractServiceImpl;
import com.flywheel.commons.util.FlywheelAWSUtils;
import com.flywheel.commons.util.FlywheelUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.QuoteMode;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static com.flywheel.commons.util.FlywheelAWSUtils.*;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

@Service
public class CompetitiveAsinSegmentationDetailServiceImpl
		extends AbstractServiceImpl<CompetitiveAsinSegmentationDetailModel>
		implements CompetitiveAsinSegmentationDetailService {

	private final String CSV_FILE = "competitive_asin_segmentation";

	@Value("${aws.accessKey}")
	private String accessKey;

	@Value("${aws.secretKey}")
	private String secretKey;

	@Value("${aws.s3.endpointUrl}")
	private String endpointUrl;

	@Value("${aws.s3.bucket.csvFiles}")
	private String bucketName;

	@Value("${lambda.segmentation.asin}")
	private String asinSegmentationLambda;

	@Autowired
	CompetitiveAsinSegmentationDetailRepository competitiveAsinSegmentationDetailRepository;

	@Autowired
	private AsinSegmentationValueRepository asinSegmentationValueRepository;

	@Autowired
	private CompetitiveAsinRepository competitiveAsinRepository;

	@Autowired
	private AsinSegmentationTypeRepository asinSegmentationTypeRepository;

	@PostConstruct
	private void initialize() {
		initializeAWSClients(accessKey, secretKey);
	}

	@Override
	public AbstractRepository<CompetitiveAsinSegmentationDetailModel> getRepository() {
		return competitiveAsinSegmentationDetailRepository;
	}

	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public CompetitiveAsinSegmentationDetailModel upsert(Long asinId, Long asinSegmentationValueId, Long userId) {

		CompetitiveAsinSegmentationDetailModel detailModel =
				competitiveAsinSegmentationDetailRepository.findByAsinAndValue(asinId, asinSegmentationValueId);

		if (detailModel == null) {

			CompetitiveAsinSegmentationDetailModel toCreate = new CompetitiveAsinSegmentationDetailModel();
			toCreate.setCompetitiveAsin(competitiveAsinRepository.findById(asinId));
			toCreate.setAsinSegmentationValue(asinSegmentationValueRepository.findById(asinSegmentationValueId));
			toCreate.setCreatedBy(userId);
			toCreate.setCreatedOn(new Timestamp(System.currentTimeMillis()));

			return competitiveAsinSegmentationDetailRepository.create(toCreate);

		} else {

			detailModel.setActive(Boolean.TRUE);
			detailModel.setModifiedBy(userId);
			detailModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));

			return competitiveAsinSegmentationDetailRepository.update(detailModel);
		}
	}

	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public CompetitiveAsinSegmentationDetailModel create(
			CompetitiveAsinSegmentationDetailModel competitiveAsinSegmentationDetail, Long asinId,
			Long asinSegmentationValueId, Long userId) {

		competitiveAsinSegmentationDetail
				.setAsinSegmentationValue(asinSegmentationValueRepository.findById(asinSegmentationValueId));
		competitiveAsinSegmentationDetail.setCompetitiveAsin(competitiveAsinRepository.findById(asinId));
		competitiveAsinSegmentationDetail.setCreatedOn(new Timestamp(System.currentTimeMillis()));
		competitiveAsinSegmentationDetail.setCreatedBy(userId);
		//will automatically handle the Transaction context
		return super.create(competitiveAsinSegmentationDetail);
	}

	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public CompetitiveAsinSegmentationDetailModel update(CompetitiveAsinSegmentationDetailModel model, Long asinId,
			Long asinSegmentationValueId, Long userId) {

		CompetitiveAsinSegmentationDetailModel currentModel = competitiveAsinSegmentationDetailRepository.findById(model.getId());

		if(!model.getActive()){
			currentModel.setActive(model.getActive());
			currentModel.setModifiedBy(userId);
			currentModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));
		}
		else if(!asinSegmentationValueId.equals(currentModel.getAsinSegmentationValue().getId())){
			currentModel.setAsinSegmentationValue(asinSegmentationValueRepository.findById(asinSegmentationValueId));
			currentModel.setModifiedBy(userId);
			currentModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));
		}
		//will automatically handle the Transaction context
		return super.update(currentModel);
	}

	@Override
	@Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED)
	public PaginationList<CompetitiveAsinSegmentationModel> findAll(AsinSegmentationFilter filter) {

		boolean isFilteredUnsegmented = filter.getSegmentStatus() != null
				&& filter.getSegmentStatus().equals("UNSEGMENTED");

		Pair<Long, List<CompetitiveAsinSegmentationModel>> countAndRecords = competitiveAsinSegmentationDetailRepository
				.findAll(filter, Boolean.TRUE);

		if (!isFilteredUnsegmented && !countAndRecords.getRight().isEmpty()) {

			List<Long> asinIds = countAndRecords.getRight().stream().map(CompetitiveAsinSegmentationModel::getAsinId)
					.collect(Collectors.toList());

			Map<Long, List<CompetitiveAsinSegmentationDetailModel>> mapping = competitiveAsinSegmentationDetailRepository
					.getAsinSegmentationDetail(asinIds, filter.getBusinessUnitId(), Boolean.FALSE);

			attachAsinSegmentationDetail(countAndRecords.getRight(), mapping);
		}

		return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(),
				filter.getPagingAttributes().getPageSize(), countAndRecords.getLeft(),
				filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending(),
				countAndRecords.getRight());
	}

	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public void updateAllByFilter(AsinSegmentationFilter filter, List<Pair<Long, Long>> segmentationTypeValueIds, Boolean active, Long userId) {

		Pair<Long, List<CompetitiveAsinSegmentationModel>> countAndRecords =
				competitiveAsinSegmentationDetailRepository.findAll(filter, Boolean.FALSE);

		if (!countAndRecords.getRight().isEmpty()) {

			List<Long> targetAsinIds = countAndRecords.getRight().stream().map(CompetitiveAsinSegmentationModel::getAsinId).
					collect(Collectors.toList());

			Map<Long, List<CompetitiveAsinSegmentationDetailModel>> mapping =
					competitiveAsinSegmentationDetailRepository.getAsinSegmentationDetail(targetAsinIds,
							filter.getBusinessUnitId(),
							Boolean.TRUE);

			List<CompetitiveAsinSegmentationDetailModel> modelsToUpdate = new ArrayList<>();
			List<CompetitiveAsinSegmentationDetailModel> modelsToCreate = new ArrayList<>();
			Map<Long, AsinSegmentationValueModel> segmentationValuesMap = new HashMap<>();

			if(active != null){

				mapping.forEach((key, values) -> modelsToUpdate.addAll(values.stream().
						map(x -> {
							x.setActive(active);
							return x;
						}).collect(Collectors.toList())));
			}
			else if(segmentationTypeValueIds != null && !segmentationTypeValueIds.isEmpty()){

				asinSegmentationValueRepository.findAllByIds(segmentationTypeValueIds.stream().
						map(Pair::getRight).distinct().collect(Collectors.toList())).
						forEach(x -> segmentationValuesMap.putIfAbsent(x.getId(), x));

				/*
				 *
				 * Accounting for all records that have never been segmented
				 *
				 * */

				countAndRecords.getRight().stream().filter(x -> !mapping.containsKey(x.getAsinId())).forEach(x ->
						segmentationTypeValueIds.forEach(typeValuePair ->
								modelsToCreate.add(new CompetitiveAsinSegmentationDetailModel(x.getAsinId(),
										typeValuePair.getRight()))));

				/*
				 *
				 * For records previously segmented, if an inactive record for the provided value already exists,
				 * mark it as an update candidate with active set to TRUE. If it doesn't exist, mark it as a
				 * creation candidate.
				 *
				 * */
				segmentationTypeValueIds.forEach(typeValuePair ->
						mapping.forEach((key, values) ->
								values.stream().filter(x ->
										x.getAsinSegmentationValue().getAsinSegmentation().getId().
												equals(typeValuePair.getLeft())).findFirst().
										map(x -> {
											if(x.getAsinSegmentationValue().getId().equals(typeValuePair.getRight())){
												if(!x.getActive()){
													x.setActive(Boolean.TRUE);
													modelsToUpdate.add(x);
												}
											} else{
												if(x.getActive()){
													x.setAsinSegmentationValue(segmentationValuesMap.
															get(typeValuePair.getRight()));
													modelsToUpdate.add(x);
												}
												else{
													x.setAsinSegmentationValue(segmentationValuesMap.get(typeValuePair.getRight()));
													x.setActive(Boolean.TRUE);
													modelsToUpdate.add(x);
												}
											}
											return x;
										}).orElseGet(() -> {
									CompetitiveAsinSegmentationDetailModel asinSegmentationDetailModel =
											new CompetitiveAsinSegmentationDetailModel(key, typeValuePair.getRight());
									modelsToCreate.add(asinSegmentationDetailModel);
									return asinSegmentationDetailModel;
								})));
			}

			if(!modelsToCreate.isEmpty()){

				Map<Long, CompetitiveAsinModel> asinsMap = new HashMap<>();

				competitiveAsinRepository.findAllByIds(modelsToCreate.stream().
						map(x -> x.getCompetitiveAsin().getId()).distinct().collect(Collectors.toList())).
						forEach(x -> asinsMap.putIfAbsent(x.getId(), x));

				modelsToCreate.forEach(modelToCreate -> {
					modelToCreate.setCompetitiveAsin(asinsMap.get(modelToCreate.getCompetitiveAsin().getId()));
					modelToCreate.setAsinSegmentationValue(segmentationValuesMap.
							get(modelToCreate.getAsinSegmentationValue().getId()));
					modelToCreate.setCreatedOn(new Timestamp(System.currentTimeMillis()));
					modelToCreate.setCreatedBy(userId);
				});
			}

			modelsToUpdate.forEach(x -> {
				x.setModifiedBy(userId);
				x.setModifiedOn(new Timestamp(System.currentTimeMillis()));
			});

			if(!modelsToCreate.isEmpty())
				competitiveAsinSegmentationDetailRepository.bulkCreate(modelsToCreate, 20);

			if(!modelsToUpdate.isEmpty())
				competitiveAsinSegmentationDetailRepository.bulkUpdate(modelsToUpdate, 20);
		}
	}

	@Override
	@Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED)
	public String exportAsinSegmentation(AsinSegmentationFilter filter) {

		boolean isFilteredUnsegmented = filter.getSegmentStatus() != null
				&& filter.getSegmentStatus().equals("UNSEGMENTED");

		List<CompetitiveAsinSegmentationModel> competitiveAsinSegmentationList =
				competitiveAsinSegmentationDetailRepository.findAll(filter, Boolean.FALSE).getRight();

		if (!isFilteredUnsegmented && !competitiveAsinSegmentationList.isEmpty()) {

			List<Long> asinIds = competitiveAsinSegmentationList.stream()
					.map(CompetitiveAsinSegmentationModel::getAsinId).collect(Collectors.toList());

			Map<Long, List<CompetitiveAsinSegmentationDetailModel>> mapping = competitiveAsinSegmentationDetailRepository
					.getAsinSegmentationDetail(asinIds, filter.getBusinessUnitId(), Boolean.FALSE);

			attachAsinSegmentationDetail(competitiveAsinSegmentationList, mapping);
		}

		List<AsinSegmentationTypeModel> segmentationTypes = asinSegmentationTypeRepository
				.findAllByBusinessUnitId(filter.getBusinessUnitId()).stream().filter(x -> x.getActive() == Boolean.TRUE)
				.collect(Collectors.toList());
		
		List<String> columnHeaders = new ArrayList<>();
		columnHeaders.add("Asin ID");
		columnHeaders.add("ASIN");
		columnHeaders.add("Latest Title");
		
		List<String> defaultSegmentationTypeLabels = segmentationTypes.stream()
				.filter(x -> x.getSegmentationName().equals("fwcustomasinmetadata1"))
				.map(AsinSegmentationTypeModel::getSegmentationLabel).collect(Collectors.toList());		
		defaultSegmentationTypeLabels.addAll(segmentationTypes.stream()
				.filter(x -> x.getSegmentationName().equals("fwcustomasinmetadata2"))
				.map(AsinSegmentationTypeModel::getSegmentationLabel).collect(Collectors.toList()));
		defaultSegmentationTypeLabels.addAll(segmentationTypes.stream()
				.filter(x -> x.getSegmentationName().equals("fwcustomasinmetadata3"))
				.map(AsinSegmentationTypeModel::getSegmentationLabel).collect(Collectors.toList()));		
		
		columnHeaders.addAll(defaultSegmentationTypeLabels);
		columnHeaders.add("Amazon Brand");
		columnHeaders.add("Amazon Manufacturer");
		columnHeaders.add("Amazon UPC");
		columnHeaders.add("Platform");
		columnHeaders.add("VCL Product Group");
		columnHeaders.add("Amazon VCL Category");
		columnHeaders.add("VCL Sub Category");
		columnHeaders.add("Release Date");
		columnHeaders.add("Product Catalog As Of Date");
		columnHeaders.add("Cost");

		

		List<String> segmentationTypeLabels = segmentationTypes.stream()
				.map(AsinSegmentationTypeModel::getSegmentationLabel).collect(Collectors.toList());
		
		segmentationTypeLabels.removeAll(defaultSegmentationTypeLabels);
		columnHeaders.addAll(segmentationTypeLabels);

		List<String> rows = new ArrayList<>();
		Map<Integer, String> mapLabelValue = new HashMap<>();

		competitiveAsinSegmentationList.forEach(as -> {

			for (int index = 0; index < columnHeaders.size(); index++) {
				mapLabelValue.put(index, "___");
			}

			mapLabelValue.put(0, String.valueOf(as.getAsinId()));
			mapLabelValue.put(1, StringUtils.isNotBlank(as.getAsin()) ? as.getAsin() : "___");
			mapLabelValue.put(2, StringUtils.isNotBlank(as.getLatestTitle()) ? as.getLatestTitle() : "___");
			mapLabelValue.put(6, StringUtils.isNotBlank(as.getAmazonBrand()) ?
			as.getAmazonBrand() : "___");
			mapLabelValue.put(7,
			StringUtils.isNotBlank(as.getAmazonManufacturer()) ?
			as.getAmazonManufacturer() : "___");
			mapLabelValue.put(8, StringUtils.isNotBlank(as.getAmazonUpc()) ?
			as.getAmazonUpc() : "___");
			mapLabelValue.put(9, StringUtils.isNotBlank(as.getPlatform()) ? as.getPlatform() : "___");
			mapLabelValue.put(10, StringUtils.isNotBlank(as.getVclProductGroup()) ?
			as.getVclProductGroup() : "___");
			mapLabelValue.put(11, StringUtils.isNotBlank(as.getAmazonVclCategory()) ?
			as.getAmazonVclCategory() : "___");
			mapLabelValue.put(12, StringUtils.isNotBlank(as.getVclSubCategory()) ?
			as.getVclSubCategory() : "___");
			mapLabelValue.put(13, StringUtils.isNotBlank(as.getReleaseDate()) ?
			as.getReleaseDate() : "___");
			mapLabelValue.put(14,
			StringUtils.isNotBlank(as.getProductCatalogAsOfDate()) ?
			as.getProductCatalogAsOfDate() : "___");
			mapLabelValue.put(15, StringUtils.isNotBlank(String.valueOf(as.getCost())) ? String.valueOf(as.getCost()) : "___");

			if (as.getSegmentationDetailFragments() != null) {

				as.getSegmentationDetailFragments().forEach(sdf -> {

					String segmentationLabel = sdf.getSegmentationLabel();
					String segmentationValue = sdf.getSegmentationValue().getSegmentationValue();

					mapLabelValue.put(columnHeaders.indexOf(segmentationLabel),
							StringUtils.isNotBlank(segmentationValue) ? segmentationValue : "___");
				});
			}
			rows.add(StringUtils.join(mapLabelValue.values(), "!@#$%"));
		});

		File csvFile = null;
		String fileUrl = StringUtils.EMPTY;
		String csvFileName = CSV_FILE + "_" + new Date().getTime() + ".csv";

		try {
			BufferedWriter writer = Files.newBufferedWriter(Paths.get(csvFileName));

			CSVPrinter csvPrinter = new CSVPrinter(writer,
					CSVFormat.DEFAULT.withHeader(columnHeaders.stream().toArray(String[]::new)).withEscape('"')
							.withQuoteMode(QuoteMode.ALL));

			rows.forEach(row -> {
				try {
					row = StringUtils.replace(row, "___", " ");
					csvPrinter.printRecord(Arrays.asList(StringUtils.splitByWholeSeparator(row, "!@#$%")));
				} catch (IOException e) {
					print(e);
				}
			});

			csvPrinter.flush();
			csvPrinter.close();

			csvFile = new File(csvFileName);
			fileUrl = FlywheelAWSUtils.uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName,
					"/asin-segmentation/export");
		} catch (IOException e) {
			print(e);
		} finally {
			if (csvFile != null && csvFile.exists()) {
				csvFile.delete();
			}
		}
		return fileUrl;
	}

	@Override
	public String importAsinSegmentation(InputStream inputStream, Long businessUnitId, Long userId) {

		File csvFile = null;
		String csvFileUrl = StringUtils.EMPTY;
		String resultFileUrl = StringUtils.EMPTY;
		String csvFileName = CSV_FILE + "_" + new Date().getTime() + ".csv";
		try {
			csvFile = new File(csvFileName);
			IOUtility.copyStreamToFile(inputStream, csvFile);

			uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName,
					"/asin-segmentation/import");

			String requestPayload = String.format(
					"{ \"userId\": %d, \"businessUnitId\": %d, \"type\": \"COMPETITIVE_ASIN\", \"fileName\": \"%s\" }",
					userId, businessUnitId, csvFileName);

			ByteBuffer result = invokeLambda(asinSegmentationLambda, requestPayload);

			CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
			try {
				resultFileUrl = byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
			} catch (InterruptedException | ExecutionException e) {
				print(e);
				throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
						FlywheelErrorMessages.TECHNICAL_EXCEPTION);
			}
		} catch (IOException e) {
			print(e);
		} finally {
			if (csvFile != null && csvFile.exists()) {
				csvFile.delete();
			}
		}
		return resultFileUrl;
	}

	/**
	 * No DB interaction
	 * @param asinSegmentationList
	 * @param recordsFetched
	 */
	private void attachAsinSegmentationDetail(List<CompetitiveAsinSegmentationModel> asinSegmentationList,
			Map<Long, List<CompetitiveAsinSegmentationDetailModel>> recordsFetched) {

		asinSegmentationList.forEach(paginatedItem -> {

			List<SegmentationDetailFragmentModel> asinSegmentDetailList = new ArrayList<>();

			if (recordsFetched.containsKey(paginatedItem.getAsinId())) {

				recordsFetched.get(paginatedItem.getAsinId()).forEach(filteredDetailItem -> {

					AsinSegmentationValueModel segmentationValue = filteredDetailItem.getAsinSegmentationValue();
					AsinSegmentationTypeModel segmentationType = segmentationValue.getAsinSegmentation();

					SegmentationValueFragmentModel segmentationValueFragment = new SegmentationValueFragmentModel();
					segmentationValueFragment.setSegmentationValueId(segmentationValue.getId());
					segmentationValueFragment.setSegmentationValue(segmentationValue.getSegmentationValue());

					SegmentationDetailFragmentModel segmentationDetailFragmentModel = new SegmentationDetailFragmentModel();
					segmentationDetailFragmentModel.setId(filteredDetailItem.getId());
					segmentationDetailFragmentModel.setSegmentationTypeId(segmentationType.getId());
					segmentationDetailFragmentModel.setSegmentationLabel(segmentationType.getSegmentationLabel());
					segmentationDetailFragmentModel.setSegmentationValue(segmentationValueFragment);
					segmentationDetailFragmentModel.setActive(filteredDetailItem.getActive());

					asinSegmentDetailList.add(segmentationDetailFragmentModel);

				});
			}

			paginatedItem.setSegmentationDetailFragments(asinSegmentDetailList);

		});
	}

}
