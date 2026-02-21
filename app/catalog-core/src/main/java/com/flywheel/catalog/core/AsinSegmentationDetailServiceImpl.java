package com.flywheel.catalog.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationDetailFragmentModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationValueFragmentModel;
import com.flywheel.catalog.api.model.segmentation.asin.*;
import com.flywheel.catalog.api.repository.AsinRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationDetailRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationTypeRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationValueRepository;
import com.flywheel.catalog.api.service.AsinSegmentationDetailService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelBusinessException;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.exception.business.UniquenessViolationException;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.io.IOUtility;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.AbstractServiceImpl;
import com.flywheel.commons.util.FlywheelUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static com.flywheel.commons.util.FlywheelAWSUtils.*;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

/**
 * @author akhawar
 */

@Service
public class AsinSegmentationDetailServiceImpl extends AbstractServiceImpl<AsinSegmentationDetailModel>
		implements AsinSegmentationDetailService {

	private final String CSV_FILE = "asin_segmentation";

	private final String CSV_META_DATA_FILE = "asin_segmentation_meta_data";

	@Value("${aws.accessKey}")
	private String accessKey;

	@Value("${aws.secretKey}")
	private String secretKey;

	@Value("${aws.s3.endpointUrl}")
	private String endpointUrl;

	@Value("${aws.s3.bucket.csvFiles}")
	private String bucketName;

	@Value("${lambda.segmentation.asin}")
	private String asinSegmentationImportLambda;

	@Value("${lambda.export.segmentation.asin}")
	private String asinSegmentationExportLambda;

	@Autowired
	private AsinSegmentationDetailRepository asinSegmentationDetailRepository;

	@Autowired
	private AsinSegmentationValueRepository asinSegmentationValueRepository;

	@Autowired
	private AsinSegmentationTypeRepository asinSegmentationTypeRepository;

	@Autowired
	private AsinRepository asinRepository;

	@PostConstruct
	private void initialize() {
		initializeAWSClients(accessKey, secretKey);
	}

	@Override
	public AbstractRepository<AsinSegmentationDetailModel> getRepository() {
		return asinSegmentationDetailRepository;
	}

	//TODO: too complicated - needs refactoring
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	@Override
	public void updateAllByFilter(AsinSegmentationFilter filter, List<Pair<Long, Long>> segmentationTypeValueIds,
			Boolean active, Float cost, Long userId) {

		// Setting the ordering attribute to be id to avoid unnecessary ordering
		// overhead. Sorting over id is always faster.
		filter.getPagingAttributes().setOrderAttribute("id");

		Pair<Long, List<AsinSegmentationModel>> countAndRecords = asinSegmentationDetailRepository.findAll(filter,
				Boolean.FALSE);

		if (!countAndRecords.getRight().isEmpty()) {

			List<Long> targetAsinIds = countAndRecords.getRight().stream().map(AsinSegmentationModel::getAsinId)
					.distinct().collect(Collectors.toList());

			List<AsinSegmentationDetailFragmentModel> detailModels = new ArrayList<>();

			final int BATCH_SIZE = 50000;

			int batchingIterations = (int) Math.ceil((double) targetAsinIds.size() / BATCH_SIZE);

			for (int i = 0; i < batchingIterations; i++) {

				List<Long> currentBatch = targetAsinIds.stream().skip(i * BATCH_SIZE).limit(BATCH_SIZE)
						.collect(Collectors.toList());

				detailModels.addAll(asinSegmentationDetailRepository
						.getAsinSegmentationDetailByAsinsAndBusinessUnit(currentBatch, filter.getBusinessUnitId()));
			}

			Map<Long, List<AsinSegmentationDetailFragmentModel>> mappingAsinId = detailModels.stream()
					.collect(Collectors.groupingBy(AsinSegmentationDetailFragmentModel::getAsinId, HashMap::new,
							Collectors.toList()));

			List<AsinSegmentationDetailFragmentModel> modelsToUpdate = new ArrayList<>();
			List<AsinSegmentationDetailFragmentModel> modelsToCreate = new ArrayList<>();
			List<AsinModel> asinCostModels = new ArrayList<>();

			boolean updateSegmentation = segmentationTypeValueIds != null && !segmentationTypeValueIds.isEmpty();
			boolean updateCost = cost != null;

			if (active != null) {

				modelsToUpdate
						.addAll(detailModels.stream().filter(x -> x.getActive() == Boolean.TRUE).distinct().map(x -> {
							x.setActive(active);
							return x;
						}).collect(Collectors.toList()));

			} else if (updateSegmentation || updateCost) {

				if (updateSegmentation) {

					/*
					 *
					 * Accounting for all records that have never been segmented
					 *
					 */
					countAndRecords.getRight().stream().filter(x -> !mappingAsinId.containsKey(x.getAsinId()))
							.forEach(x -> segmentationTypeValueIds.forEach(typeValuePair -> modelsToCreate.add(
									new AsinSegmentationDetailFragmentModel(x.getAsinId(), typeValuePair.getRight()))));

					/*
					 *
					 * For records previously segmented, if an inactive record for the provided
					 * value already exists, mark it as an update candidate with active set to TRUE.
					 * If it doesn't exist, mark it as a creation candidate.
					 *
					 */
					segmentationTypeValueIds.forEach(typeValuePair -> {

						mappingAsinId.forEach((key, values) -> {

							List<AsinSegmentationDetailFragmentModel> modelList = values.stream()
									.filter(x -> x.getTypeId().equals(typeValuePair.getKey()))
									.collect(Collectors.toList());

							if (!modelList.isEmpty()) {

								boolean isAlreadySegmentedWithValue = modelList.stream().anyMatch(
										x -> x.getActive() && x.getValueId().equals(typeValuePair.getValue()));

								if (!isAlreadySegmentedWithValue) {

									// Check if an inactive record with same configuration exists
									boolean hasInactiveRecord = modelList.stream().anyMatch(
											x -> !x.getActive() && x.getValueId().equals(typeValuePair.getValue()));

									// Check if there is any active record for the same segmentation type with a
									// different valueId.
									// If such a record is found, mark it as inactive first.
									// We can then mark this same configuration record as active.
									if (hasInactiveRecord) {

										modelList.stream().filter(
												x -> x.getActive() && !x.getValueId().equals(typeValuePair.getValue()))
												.forEach(x -> {
													x.setActive(Boolean.FALSE);
													modelsToUpdate.add(x);
												});

										modelList.stream().filter(
												x -> !x.getActive() && x.getValueId().equals(typeValuePair.getValue()))
												.findFirst().ifPresent(x -> {
													x.setActive(Boolean.TRUE);
													modelsToUpdate.add(x);
												});

									} else {

										// If we don't have any existing active/inactive segmentation with the same
										// configuration,
										// we are going to check for a different valueId being active and associated
										// with this ASIN in detail table.
										// If we find such a record, we will just be updating the valueId to new
										// configuration.
										// If we do not find such a record, we will have to create an entirely new
										// record since this ASIN hasn't
										// ever been segmented for this typeId.

										modelList.stream()
												.filter(x -> x.getActive()
														&& !x.getValueId().equals(typeValuePair.getValue()))
												.findFirst().map(x -> {
													x.setValueId(typeValuePair.getValue());
													modelsToUpdate.add(x);
													return x;
												}).orElseGet(() -> {
													AsinSegmentationDetailFragmentModel model = new AsinSegmentationDetailFragmentModel();
													model.setAsinId(key);
													model.setValueId(typeValuePair.getValue());
													modelsToCreate.add(model);
													return model;
												});
									}

								}

							} else {
								// This asinId has never been mapped to a value belonging to this typeId in the
								// detail table.
								// The only option now is to create an entirely new record.
								AsinSegmentationDetailFragmentModel model = new AsinSegmentationDetailFragmentModel();
								model.setAsinId(key);
								model.setValueId(typeValuePair.getValue());
								modelsToCreate.add(model);
							}

						});
					});
				}

				if (updateCost) {

					batchingIterations = (int) Math.ceil((double) targetAsinIds.size() / BATCH_SIZE);

					for (int i = 0; i < batchingIterations; i++) {

						List<Long> currentBatch = targetAsinIds.stream().skip(i * BATCH_SIZE).limit(BATCH_SIZE)
								.collect(Collectors.toList());

						asinCostModels.addAll(asinRepository.findAllByIds(currentBatch));
					}
					asinCostModels.forEach(x -> x.setCost(cost));
				}
			}


			asinRepository.bulkUpdate(asinCostModels, 50);

			if (!modelsToCreate.isEmpty()) {

				int iterations = (int) Math.ceil((double) modelsToCreate.size() / BATCH_SIZE);

				for (int i = 0; i < iterations; i++) {
					asinSegmentationDetailRepository.bulkCreateDetail(
							modelsToCreate.stream().skip(i * BATCH_SIZE).limit(BATCH_SIZE).collect(Collectors.toList()),
							userId);
				}
			}

			if (!modelsToUpdate.isEmpty()) {

				int iterations = (int) Math.ceil((double) modelsToUpdate.size() / BATCH_SIZE);

				for (int i = 0; i < iterations; i++) {
					asinSegmentationDetailRepository.bulkUpdateDetail(
							modelsToUpdate.stream().skip(i * BATCH_SIZE).limit(BATCH_SIZE).collect(Collectors.toList()),
							userId);
				}
			}
		}
	}

	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public AsinSegmentationDetailModel upsert(Long asinId, Long asinSegmentationValueId, Long userId) {

		AsinSegmentationDetailModel asinSegmentationDetailModel = asinSegmentationDetailRepository
				.findByAsinAndValue(asinId, asinSegmentationValueId);

		if (asinSegmentationDetailModel == null) {

			AsinSegmentationDetailModel toCreate = new AsinSegmentationDetailModel();
			toCreate.setAsin(asinRepository.findById(asinId));
			toCreate.setAsinSegmentationValue(asinSegmentationValueRepository.findById(asinSegmentationValueId));
			toCreate.setCreatedOn(new Timestamp(System.currentTimeMillis()));
			toCreate.setCreatedBy(userId);

			return asinSegmentationDetailRepository.create(toCreate);

		} else {

			asinSegmentationDetailModel.setActive(Boolean.TRUE);
			asinSegmentationDetailModel.setModifiedBy(userId);
			asinSegmentationDetailModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));

			return asinSegmentationDetailRepository.update(asinSegmentationDetailModel);
		}
	}

	/**
	 * Do NOT mark as read-only
	 * @param filter
	 * @return
	 */
	@Override
	@Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED)
	public PaginationList<AsinSegmentationModel> findAll(AsinSegmentationFilter filter) {

		boolean isFilteredUnsegmented = filter.getSegmentStatus() != null
				&& filter.getSegmentStatus().equals("UNSEGMENTED");

		Pair<Long, List<AsinSegmentationModel>> countAndRecords = asinSegmentationDetailRepository.findAll(filter,
				Boolean.TRUE);

		if (!isFilteredUnsegmented && !countAndRecords.getRight().isEmpty()) {

			List<Long> asinIds = countAndRecords.getRight().stream().map(AsinSegmentationModel::getAsinId)
					.collect(Collectors.toList());

			Map<Long, List<AsinSegmentationDetailModel>> mapping = asinSegmentationDetailRepository
					.getAsinSegmentationDetailMap(asinIds, filter.getBusinessUnitId(), Boolean.FALSE);

			attachAsinSegmentationDetail(countAndRecords.getRight(), mapping);
		}

		return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(),
				filter.getPagingAttributes().getPageSize(), countAndRecords.getLeft(),
				filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending(),
				countAndRecords.getRight());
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
	public List<AsinModel> findAllAsinsByBusinessUnit(Long businessUnitId) {
		return asinSegmentationDetailRepository.findAllAsinsByBusinessUnit(businessUnitId);
	}

	@Override
	public String exportAsinSegmentation(AsinSegmentationFilter filter) {

		final ObjectMapper objectMapper = new ObjectMapper();

		String resultUrl;

		try {
			final String json = objectMapper.writeValueAsString(filter);
			final ByteBuffer result = invokingLambda(json);
			final CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
			resultUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8).replace("\"", StringUtils.EMPTY);
		} catch (JsonProcessingException | InterruptedException | ExecutionException e) {
			print(e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}

		return resultUrl;
	}

	@Override
	public String importAsinSegmentation(InputStream inputStream, Long businessUnitId, Long userId) {

		File csvFile = null;
		String csvFileUrl = StringUtils.EMPTY;
		String resultFileUrl = StringUtils.EMPTY;
		String csvFileName = CSV_FILE + "_" + new Date().getTime() + ".csv";

		csvFileName = String.format("%d_%d_%s", businessUnitId, userId, csvFileName);

		try {
			csvFile = new File(csvFileName);
			IOUtility.copyStreamToFile(inputStream, csvFile);

			try {
				inputStream.close();
			} catch (IOException e) {
				print(e);
			}

			String datePathKey = String.format("%d/%d/%d", LocalDate.now().getYear(),
					LocalDate.now().getMonth().getValue(), LocalDate.now().getDayOfMonth());

			String folderStructure = String.format("/asin-segmentation/import/%s", datePathKey);

			csvFileUrl = uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderStructure);

			String requestPayload = String.format(
					"{ \"userId\": %d, \"businessUnitId\": %d, \"type\": \"ASIN\", \"fileName\": \"%s\", \"datePathKey\" : \"%s\" }",
					userId, businessUnitId, csvFileName, datePathKey);

			ByteBuffer result = invokeLambda(asinSegmentationImportLambda, requestPayload);

			CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
			try {
				resultFileUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8);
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

	@Override
	public String exportAsinSegmentationMetaData(Long businessUnitId){

		File csvFile = null;
		String csvFileUrl = StringUtils.EMPTY;
		String csvFileName = String.format("%d_%s", businessUnitId, CSV_META_DATA_FILE + "_" + new Date().getTime() + ".csv");
		String datePathKey = String.format("%d/%d/%d", LocalDate.now().getYear(),
				LocalDate.now().getMonth().getValue(), LocalDate.now().getDayOfMonth());
		String folderStructure = String.format("/asin-segmentation-meta-data/export/%s", datePathKey);

		List<SegmentationTypeValueModel> segmentationTypeValueModels = asinSegmentationTypeRepository.
				getAllAsinSegmentationTypeValues(businessUnitId);

		Map<String, List<SegmentationTypeValueModel>> groupByTypeMap = segmentationTypeValueModels.stream().collect(Collectors.groupingBy(SegmentationTypeValueModel::getSegmentationLabel));

		CSVPrinter csvPrinter = null;

		try {

			BufferedWriter writer = Files.newBufferedWriter(Paths.get(csvFileName));
			List<String> headers = new ArrayList<>(groupByTypeMap.keySet());
			csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT);
			csvPrinter.printRecord(headers);

			final Integer[] i = {0};
			final Boolean[] flag = {Boolean.TRUE};
			while (flag[0])
			{
				flag[0] = Boolean.FALSE;
				List<String> row = new ArrayList<>();
				groupByTypeMap.forEach( (key, value)->{

							if(i[0] < value.size())
							{
								row.add(value.get(i[0]).getSegmentationValue());
								flag[0] = Boolean.TRUE;
							}
							else
							{
								row.add(StringUtils.EMPTY);
							}
						}
				);

				if(flag[0].equals(Boolean.TRUE))
					csvPrinter.printRecord(row);

				i[0] = i[0] + 1;
			}

			csvPrinter.flush();
			csvPrinter.close();
			csvFile = new File(csvFileName);

			csvFileUrl = uploadToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderStructure);
		} catch (IOException e) {
			print(e);
		} finally {
			if (csvFile != null && csvFile.exists()) {
				csvFile.delete();
			}
		}

		return csvFileUrl;
	}

	//TODO: too complicated - needs refactoring
	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public String importAsinSegmentationMetaData(MultipartFile file, Long businessUnitId, Long userId) throws IOException {

		String returnVal = StringUtils.EMPTY;
		List<AsinSegmentationValueModel> insertCandidates = new ArrayList<>();
		List<AsinSegmentationValueModel> updateCandidates = new ArrayList<>();
		List<SegmentationTypeValueModel> segmentationTypeValueModels = asinSegmentationTypeRepository.
				getAllAsinSegmentationTypeValues(businessUnitId);

		InputStream inputStream = file.getInputStream();
		BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
		CSVParser parser;
		parser = CSVFormat.EXCEL.withFirstRecordAsHeader().withIgnoreSurroundingSpaces().
				withIgnoreHeaderCase().withIgnoreEmptyLines().withTrim().parse(bufferedReader);

		Map<String, Integer> headerMap = parser.getHeaderMap();

		String columnValidation = validateHeader(parser.getHeaderMap(), segmentationTypeValueModels);
		if(!columnValidation.equals("ok"))
		{
			throw new FlywheelBusinessException(HttpStatus.PRECONDITION_FAILED, ErrorCode.ASIN_SEGMENTATION_META_DATA_BULK_IMPORT_FAILED, columnValidation);
		}

		Map<String, List<String>> fileSegmentationValues = new HashMap<>();
		for (CSVRecord record : parser) {

			segmentationTypeValueModels.stream().collect(Collectors.groupingBy(SegmentationTypeValueModel::getSegmentationLabel)).
					forEach((key, value) -> headerMap.entrySet().stream().filter(x -> x.getKey().trim().
							equalsIgnoreCase(key.trim())).findFirst().ifPresent(x -> {
						String cellText = record.get(x.getValue()).trim();

						List<String> values = fileSegmentationValues.get(x.getKey().trim());
						if (values == null) {
							values = new ArrayList<>();
						}
						values.add(cellText);

						fileSegmentationValues.put(x.getKey().trim(), values);

					}));
		}

		//Skipping Priority ASIN and Exclude from Reporting due to business requirement
		fileSegmentationValues.remove("Priority ASIN");
		fileSegmentationValues.remove("Exclude from Reporting");

		//Checking for duplication in the file
		for (Map.Entry<String, List<String>> entry: fileSegmentationValues.entrySet()) {

			String val = checkDuplication(entry.getValue());
			if(!val.equals("ok"))
			{
				throw new UniquenessViolationException(
						"Value: " + val + " for '" + entry.getKey() + "' is already in use (duplicate value)");

			}

		}


		segmentationTypeValueModels.stream().collect(Collectors.groupingBy(SegmentationTypeValueModel::getSegmentationLabel)).
				forEach((key, value) -> {

					List<String> fileValues = fileSegmentationValues.get(key);
					if(fileValues != null) {
						int i;
						for (i = 0; i < value.size() && i < fileValues.size() && value.get(i).getSegmentationValue() != null ; i++) {

							if ((!value.get(i).getSegmentationValue().trim().equalsIgnoreCase(fileValues.get(i).trim()) && fileValues.get(i).length() > 0)) {

								if (value.size() > 0 && asinSegmentationValueRepository.findAllBySegmentationTypeIdAndSegmentationValue(value.get(0).getTypeId(),
										fileValues.get(i)).size() > 0) {
									throw new UniquenessViolationException(
											"Value: " + fileValues.get(i) + " for '" + value.get(0).getSegmentationLabel() + "' is already in use (duplicate value)");

								}

								AsinSegmentationValueModel valueModel = asinSegmentationValueRepository.findById(value.get(i).getValueId());
								valueModel.setSegmentationValue(fileValues.get(i));
								valueModel.setModifiedBy(userId);
								valueModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));
								updateCandidates.add(valueModel);
							}
						}

						for (int j = i; j < fileValues.size(); j++) {

							if (fileValues.get(j).length() > 0) {
								if (value.size() > 0 && asinSegmentationValueRepository.findAllBySegmentationTypeIdAndSegmentationValue(value.get(0).getTypeId(),
										fileValues.get(j)).size() > 0) {
									throw new UniquenessViolationException(
											"Value: " + fileValues.get(j) + " for '" + value.get(0).getSegmentationLabel() + "' is already in use (duplicate value)");

								}

								AsinSegmentationValueModel model = new AsinSegmentationValueModel();
								model.setSegmentationValue(fileValues.get(j));
								model.setAsinSegmentation(asinSegmentationTypeRepository.findById(value.get(0).getTypeId()));
								model.setCreatedBy(userId);

								insertCandidates.add(model);
							}
						}
					}
				});

		asinSegmentationValueRepository.bulkUpdate(updateCandidates, updateCandidates.size());
		asinSegmentationValueRepository.bulkCreate(insertCandidates, insertCandidates.size());



		//uploading the file to S3
		File csvFile = null;
		String csvFileName = String.format("%d_%s", businessUnitId, CSV_META_DATA_FILE + "_" + new Date().getTime() + ".csv");
		String datePathKey = String.format("%d/%d/%d", LocalDate.now().getYear(),
				LocalDate.now().getMonth().getValue(), LocalDate.now().getDayOfMonth());
		String folderStructure = String.format("/asin-segmentation-meta-data/import/%s", datePathKey);
		try {
			InputStream is = file.getInputStream();
			byte[] buffer = new byte[is.available()];
			is.read(buffer);

			csvFile = new File(csvFileName);
			FileOutputStream fos = new FileOutputStream(csvFile);
			fos.write(buffer);
			fos.close();

			try {
				is.close();
			} catch (IOException e) {
				print(e);
			}
			uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderStructure);
		} catch (IOException e) {
			print(e);
		} finally {
			if (csvFile != null && csvFile.exists()) {
				csvFile.delete();
			}
		}

		return returnVal;
	}

	//TODO: too complicated - needs refactoring
	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public AsinSegmentationDetailModel markToggle(Long detailId, Long valueId, Long asinId, Boolean active,
			Long userId) {

		if (detailId != null && active != null) {

			AsinSegmentationDetailModel detailModel = asinSegmentationDetailRepository.findById(detailId);
			detailModel.setActive(active);
			detailModel.setModifiedBy(userId);
			detailModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));
			return asinSegmentationDetailRepository.update(detailModel);

		} else if (valueId != null && asinId != null) {

			if(valueId.equals(0L)) // means there is some data discrepancy
			{
				throw new FlywheelBusinessException(HttpStatus.PRECONDITION_FAILED, ErrorCode.CONSTRAINT_VIOLATION, "Technical Exception: Segmentation type id must not be zero");
			}

			AsinSegmentationDetailModel detailModel = asinSegmentationDetailRepository.findByAsinAndValue(asinId, valueId);

			if (detailModel == null) {

				AsinSegmentationDetailModel toCreate = new AsinSegmentationDetailModel();
				toCreate.setAsin(asinRepository.findById(asinId));
				toCreate.setAsinSegmentationValue(asinSegmentationValueRepository.findById(valueId));
				toCreate.setCreatedOn(new Timestamp(System.currentTimeMillis()));
				toCreate.setCreatedBy(userId);

				return asinSegmentationDetailRepository.create(toCreate);

			} else if(detailModel.getActive().equals(Boolean.FALSE) || detailModel.getDeleted().equals(Boolean.TRUE)){

				detailModel.setActive(Boolean.TRUE);
				detailModel.setDeleted(Boolean.FALSE);
				detailModel.setModifiedBy(userId);
				detailModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));

				return asinSegmentationDetailRepository.update(detailModel);
			}
		}

		return null;
	}

	@Override
	public List<AsinSegmentationTypeFragmentModel> getTypeToUnsegmentedFlagMap(Long businessUnitId) {

		List<AsinSegmentationTypeFragmentModel> results = asinSegmentationDetailRepository
				.getTypeToUnsegmentedFlagMap(businessUnitId);

		boolean shouldMarkAllTypesSegmented = results.stream()
				.anyMatch(x -> x.getSegmentationName().equalsIgnoreCase("DEFAULT OBSOLETE ASIN SEGMENT")
						&& !x.getHasUnsegmentedAsins());

		if (shouldMarkAllTypesSegmented)
			results.forEach(x -> x.setHasUnsegmentedAsins(Boolean.FALSE));

		return results.stream().filter(x -> !x.getSegmentationName().equalsIgnoreCase("DEFAULT OBSOLETE ASIN SEGMENT"))
				.collect(Collectors.toList());
	}


	@Override
	public List<AsinSegmentationTypeFragmentModel> getUnsegmentedAsinStatusPerType(String aggBUIds) {
		return asinSegmentationDetailRepository.getUnsegmentedAsinStatusPerType(aggBUIds);
	}
	
	private void attachAsinSegmentationDetail(List<AsinSegmentationModel> asinSegmentationList,
			Map<Long, List<AsinSegmentationDetailModel>> recordsFetched) {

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

	private String validateHeader(Map<String, Integer> headerMap, List<SegmentationTypeValueModel> segmentationTypeValueModels) {

		Set<String> assignedTypes = segmentationTypeValueModels.stream().collect(Collectors.groupingBy(SegmentationTypeValueModel::getSegmentationLabel)).keySet();
		for (String segmentationType : assignedTypes) {

			if(!headerMap.keySet().stream().map(String::trim).collect(Collectors.toList()).contains(segmentationType))
			{
				return "Column '" + segmentationType + "' is missing from input file";
			}
		}
		return "ok";
	}

	private String checkDuplication(List<String> fileColumn) {

		Set<String> store = new HashSet<>();
		for (String col : fileColumn) {
			if(col.length() > 0) {
				if (store.add(col) == false) {
					return col;
				}
			}
		}

		return "ok";
	}

	public ByteBuffer invokingLambda(String json){

        return	invokeLambda(asinSegmentationExportLambda, json);
	}

	public String uploadToS3Bucket(File csvFile, String csvFileName, String endpointUrl, String bucketName, String folderStructure) {

		return uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderStructure);
	}
}
