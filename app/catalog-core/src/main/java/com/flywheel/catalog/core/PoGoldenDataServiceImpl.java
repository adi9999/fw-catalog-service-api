package com.flywheel.catalog.core;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelAWSUtils.uploadFileToS3Bucket;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.exception.business.JsonSerializationException;
import com.flywheel.commons.filter.MasterDataFilter;
import com.flywheel.commons.io.IOUtility;
import com.flywheel.commons.service.TransactionHandler;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.QuoteMode;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.model.segmentation.SegmentationDetailFragmentModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationValueFragmentModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataModel;
import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.repository.AsinRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationDetailRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationTypeRepository;
import com.flywheel.catalog.api.repository.PoGoldenDataRepository;
import com.flywheel.catalog.api.service.PoGoldenDataService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.PoGoldenDataFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.util.FlywheelAWSUtils;
import com.flywheel.commons.util.FlywheelUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author z.shahid
 *
 */
@Service
public class PoGoldenDataServiceImpl implements PoGoldenDataService {

	private final static Logger LOGGER = LoggerFactory.getLogger(PoGoldenDataServiceImpl.class);

	private final String CSV_FILE = "po_golden_data";
	
	@Value("${aws.s3.endpointUrl}")
	private String endpointUrl;

	@Value("${aws.s3.bucket.csvFiles}")
	private String bucketName;
	
	@Value("${lambda.import.po.golden.data}")
	private String poGoldenDataLambda;

	@Value("${lambda.export.po.golden.data}")
	private String poGoldenDataExportLambda;
	
	@Autowired
	private AsinSegmentationDetailRepository asinSegmentationDetailRepository;

	@Autowired
	private PoGoldenDataRepository poGoldenDataRepository;

	@Autowired
	private AsinRepository asinRepository;
	
	@Autowired
	private AsinSegmentationTypeRepository asinSegmentationTypeRepository;

	/**
	 * DO NOT mark as READ-ONLY
	 * @param filter
	 * @return
	 */
	@Override
	//Forced to use a Transaction due to Stored Procedure and Hibernate usage
	@Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED)
	public PaginationList<PoGoldenDataSegmentationModel> findAll(PoGoldenDataFilter filter) {

		boolean isFilteredUnsegmented = false;

		Pair<Long, List<PoGoldenDataSegmentationModel>> countAndRecords = asinSegmentationDetailRepository
				.findAllPOData(filter, Boolean.TRUE);

		List<Long> asinIds = countAndRecords.getRight().stream().map(PoGoldenDataSegmentationModel::getAsinId)
				.collect(Collectors.toList());

		if (!isFilteredUnsegmented && !countAndRecords.getRight().isEmpty()) {

			Map<Long, List<AsinSegmentationDetailModel>> mapping = asinSegmentationDetailRepository
					.getAsinSegmentationDetailMap(asinIds, filter.getBusinessUnitId(), Boolean.FALSE);

			attachAsinSegmentationDetail(countAndRecords.getRight(), mapping);
		}

		return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(),
				filter.getPagingAttributes().getPageSize(), countAndRecords.getLeft(),
				filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending(),
				countAndRecords.getRight());

	}

	/**
	 *
	 * @param asinSegmentationList
	 * @param recordsFetched
	 */
	private void attachAsinSegmentationDetail(List<PoGoldenDataSegmentationModel> asinSegmentationList,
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

	/**
	 *
	 * @param filter
	 * @param userId
	 */
	@Override
	//forced to use Transactional due to Hibernate dependency - need to separate read and write and possibly
	//get rid of hibernate ot use DTO projections if hibernate must be used
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public void updateByFilter(PoGoldenDataFilter filter, Long userId) {

		List<Long> asinIds = null;

		if ((filter.getAsinIds() != null && filter.getAsinIds().size() > 0)) {
			asinIds = filter.getAsinIds();
		} else {
			Pair<Long, List<PoGoldenDataSegmentationModel>> countAndRecords = asinSegmentationDetailRepository
					.findAllPOData(filter, Boolean.FALSE);

			asinIds = countAndRecords.getRight().stream().map(PoGoldenDataSegmentationModel::getAsinId)
					.collect(Collectors.toList());
		}

		List<PoGoldenDataModel> modelList = new ArrayList<PoGoldenDataModel>();
		Map<Long, PoGoldenDataModel> poExistingModels = poGoldenDataRepository.getPoGoldenDataMap(asinIds);

		asinIds.stream().forEach(x -> {
			if (poExistingModels.containsKey(x)) // update existing record
			{
				PoGoldenDataModel model = poExistingModels.get(x);
				model.setGTIN(filter.getGtin());
				model.setUPC(filter.getUpc());
				model.setModelNumber(filter.getModelNumber());
				model.setClientOrderingStatus(filter.getClientOrderingStatus());
				model.setCasePackSize(filter.getCasePackSize());
				model.setCasePriceCost(filter.getCasePriceCost());
				model.setVendorProductIdentifierType(filter.getVendorProductIdentifierType());
				model.setSku(filter.getSku());
				model.setIsbn(filter.getIsbn());

				model.setModifiedBy(userId);
				model.setModifiedOn(new Timestamp(System.currentTimeMillis()));

				modelList.add(model);
			} else { // insert new record

				PoGoldenDataModel model = new PoGoldenDataModel();
				model.setAsin(asinRepository.findById(x));

				model.setGTIN(filter.getGtin());
				model.setUPC(filter.getUpc());
				model.setModelNumber(filter.getModelNumber());
				model.setClientOrderingStatus(filter.getClientOrderingStatus());
				model.setCasePackSize(filter.getCasePackSize());
				model.setCasePriceCost(filter.getCasePriceCost());
				model.setActive(Boolean.TRUE);
				model.setVendorProductIdentifierType(filter.getVendorProductIdentifierType());
				model.setSku(filter.getSku());
				model.setIsbn(filter.getIsbn());

				model.setCreatedBy(userId);

				modelList.add(model);
			}
		});
		poGoldenDataRepository.bulkUpdate(modelList, modelList.size());
	}

	/**
	 *
	 * @param filter
	 * @return
	 */
	@Override
	public String exportPoGoldenData(PoGoldenDataFilter filter) {
		final ObjectMapper objectMapper = new ObjectMapper();

		String resultUrl;
		final String json;
		try {
			json = objectMapper.writeValueAsString(filter);
		} catch (JsonProcessingException e) {
			throw new JsonSerializationException("Failed to serialize payload to JSON");
		}
		resultUrl  = invokingLambdaExport(json);
		return resultUrl;
	}

	public String invokingLambdaExport(String json)
	{
		String resultUrl;
		try {
			final ByteBuffer result = invokeLambda(poGoldenDataExportLambda, json);
			final CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
			resultUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8).replace("\"", StringUtils.EMPTY);
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}
		return resultUrl;
	}

	/**
	 *
	 * @param inputStream
	 * @param businessUnitId
	 * @param userId
	 * @return
	 */
	@Override
	public String importPoGoldenData(InputStream inputStream, Long businessUnitId, Long userId) {
		File csvFile = null;
		String csvFileUrl = StringUtils.EMPTY;
		String resultFileUrl = StringUtils.EMPTY;
		String csvFileName = CSV_FILE + "_" + new Date().getTime() + ".csv";

		csvFileName = String.format("%d_%d_%s", businessUnitId, userId, csvFileName);

		try {
			csvFile = new File(csvFileName);
			IOUtility.copyStreamToFile(inputStream, csvFile);

			String datePathKey = String.format("%d/%d/%d", LocalDate.now().getYear(),
					LocalDate.now().getMonth().getValue(), LocalDate.now().getDayOfMonth());

			String folderStructure = String.format("/po-golden-data/qa/import/%s", datePathKey);

			csvFileUrl = invokingLambda(csvFile, csvFileName, folderStructure);

			String requestPayload = String.format(
					"{ \"userId\": %d, \"businessUnitId\": %d, \"type\": \"ASIN\", \"fileName\": \"%s\", \"datePathKey\" : \"%s\" }",
					userId, businessUnitId, csvFileName, datePathKey);
			try {

				resultFileUrl = invokingLambda(requestPayload);

			} catch (InterruptedException | ExecutionException e) {
				LOGGER.error(e.getMessage(), e);
				throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
						FlywheelErrorMessages.TECHNICAL_EXCEPTION);
			}
		} catch (IOException e) {
			LOGGER.error(e.getMessage(), e);
		} finally {
			if (csvFile != null && csvFile.exists()) {
				csvFile.delete();
			}
		}
		return resultFileUrl;
	}

	@Override
	//Forced to use a Transaction due to Hibernate usage
	@Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED, readOnly = true)
	public PoGoldenDataModel getPoGoldenDataByAsinId(Long asinId) {
		return poGoldenDataRepository.getPoGoldenDataByAsinId(asinId);
	}

	public String invokingLambda(String requestPayload) throws ExecutionException, InterruptedException {
		ByteBuffer result = invokeLambda(poGoldenDataLambda, requestPayload);
		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
		return byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
	}

	public String invokingLambda(File csvFile, String csvFileName) {
		return FlywheelAWSUtils.uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName,
				"/po-golden-data/export");
	}

	public String invokingLambda(File csvFile, String csvFileName, String folderStructure) {
	return 	uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderStructure);
	}
}
