package com.flywheel.catalog.core;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelAWSUtils.uploadFileToS3Bucket;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import javax.annotation.PostConstruct;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.io.IOUtility;
import com.flywheel.commons.service.TransactionHandler;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.ChangeReportAvailabilityModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportASINDetailModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportActionModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportAvailabilityChartModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportCommentsModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportCommentsReplyModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportDashboardModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportDetailChartModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportMainDashboardModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportStatusModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportSummaryModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateDetailsModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateStatusByFilterModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateStatusModel;
import com.flywheel.catalog.api.model.changereport.ChangeTypePriorityLevelModel;
import com.flywheel.catalog.api.repository.ChangeReportRepository;
import com.flywheel.catalog.api.service.ChangeReportService;
import com.flywheel.catalog.client.AdminServiceClient;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.dbquery.RetailDashboardDBQuery;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.model.resource.asin.AsinListResourceModel;
import com.flywheel.commons.model.resource.asin.AsinResourceModel;
import com.flywheel.commons.model.resource.changetype.ChangeTypeResourceModel;
import com.flywheel.commons.util.FlywheelAWSUtils;
import org.springframework.transaction.annotation.Propagation;

/**
 * @author mhameed
 *
 */
@Service
public class ChangeReportServiceImpl implements ChangeReportService {

	private final static Logger LOGGER = LoggerFactory.getLogger(ChangeReportServiceImpl.class);

	@Value("${aws.accessKey}")
	private String accessKey;

	@Value("${aws.secretKey}")
	private String secretKey;

	@Value("${aws.s3.endpointUrl}")
	private String endpointUrl;

	@Value("${aws.s3.bucket.csvFiles}")
	private String bucketName;

	@Value("${lambda.export.change.report.summary}")
	private String exportChangeReportSummaryLambda;

	@Value("${lambda.import.change.report.summary.status}")
	private String importChangeReportSummaryStatusLambda;

	@Value("${lambda.import.asin.availability.price.comment}")
	private String importAsinAvailabilityPriceCommentLambda;

	@Value("${lambda.export.change.report.detail}")
	private String exportChangeReportDetailFunction;

	@Value("${lambda.export.change.report.main}")
	private String exportChangeReportMainFunction;

	@Value("${lambda.import.change.report.status}")
	private String importChangeReportStatusLambda;

	@Autowired
	private AdminServiceClient adminClient;

	@Autowired
	private ChangeReportRepository changeReportRepository;

	@Autowired
	@Qualifier("RedshiftTransactionHandler")
	private TransactionHandler transactionHandler;

	@PostConstruct
	private void initialize() {
		FlywheelAWSUtils.initializeAWSClients(accessKey, secretKey);
	}

	@Override
	public PaginationList<ChangeReportModel> findAll(ChangeReportFilter filter) {
		return changeReportRepository.findAll(filter);
	}

	@Override
	public AsinListResourceModel findAsinsByBusinessUnitUser(Long businessUnitUserId) {
		return adminClient.getAsins(businessUnitUserId);
	}

	@Override
	public List<ChangeReportStatusModel> getStatus(ChangeReportFilter filter) {
		return changeReportRepository.getStatus(filter);
	}

	@Override
	public List<AsinResourceModel> findAllAsins(ChangeReportFilter filter) {
		return changeReportRepository.findAllAsins(filter);
	}

	@Override
	public List<ChangeReportMainDashboardModel> getMainDashboardData(ChangeReportFilter filter) {
		return changeReportRepository.getMainDashboardData(filter);
	}

	@Override
	public List<ChangeReportDashboardModel> getDashboardData(ChangeReportFilter filter) {

		return changeReportRepository.getDashboardData(filter);
	}

	//TODO: doing a CRUD on Redshift directly - needs mitigation
	@Override
	public Integer updateStatus(ChangeReportUpdateStatusModel crusModel) {
		return transactionHandler.runInTransaction(() -> changeReportRepository.updateStatus(crusModel));
	}

	//TODO: doing a CRUD on Redshift directly - needs mitigation
	@Override
	public Boolean updateDetails(ChangeReportUpdateDetailsModel crudModel) {
		return transactionHandler.runInTransaction(() -> changeReportRepository.updateDetails(crudModel));
	}

	@Override
	public String exportChangeReport(ChangeReportFilter filter) {

		filter.getPagingAttributes().setPage(1);
		filter.getPagingAttributes().setPageSize(Integer.MAX_VALUE);

		ObjectMapper objectMapper = new ObjectMapper();
		String requestJson = "";
		try {
			requestJson = objectMapper.writeValueAsString(filter);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}

		ByteBuffer result = invokeLambda(exportChangeReportDetailFunction, requestJson);

		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
		String fileUrl = StringUtils.EMPTY;
		try {
			fileUrl = byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}
		return fileUrl;
	}

	//TODO: doing a CRUD on Redshift directly - needs mitigation
	@Override
	public Boolean updateStatusByFilter(ChangeReportUpdateStatusByFilterModel crusModel) {
		return transactionHandler.runInTransaction(() -> changeReportRepository.updateStatusByFilter(crusModel));
	}

	//TODO: forced to use Transaction here due to Temp table creation in underlying repository - needs to be shifted to CTE
	@Override
	public List<ChangeReportDetailChartModel> getASINChartData(ChangeReportFilter filter) {
		return transactionHandler.runInTransaction(() -> changeReportRepository.getASINChartData(filter));
	}

	@Override
	public List<ChangeReportASINDetailModel> getASINDetailData(ChangeReportFilter filter) {
		return changeReportRepository.getASINDetailData(filter);
	}

	// @Override
	// public List<ChangeReportConfigModel>
	// getChangeReportConfigurations(ChangeReportFilter filter) {
	// return changeReportRepository.getChangeReportConfigurations(filter);
	// }
	//
	// @Override
	// public Boolean updateChangeReportConfiguration(String id, Boolean priority,
	// Integer priority_level_id) {
	// return changeReportRepository.updateChangeReportConfiguration(id, priority,
	// priority_level_id);
	// }

	@Override
	public List<String> findAllPlatforms(ChangeReportFilter filter) {
		return changeReportRepository.findAllPlatforms(filter);
	}

	@Override
	public List<ChangeTypeResourceModel> findAllChangeTypes(ChangeReportFilter filter) {
		return changeReportRepository.findAllChangeTypes(filter);
	}

	@Override
	public List<ChangeTypeResourceModel> findAllChangeTypesForPO(ChangeReportFilter filter) {
		return changeReportRepository.findAllChangeTypesForPO(filter);
	}

	@Override
	public List<ChangeReportAvailabilityChartModel> getStandardizedAvailabilityChartData(ChangeReportFilter filter) {
		return changeReportRepository.getStandardizedAvailabilityChartData(filter);
	}

	@Override
	public List<ChangeTypePriorityLevelModel> findAllPriorityLevels() {
		return changeReportRepository.findAllPriorityLevel();
	}

	@Override
	public PaginationList<ChangeReportSummaryModel> findAllSummaryData(ChangeReportFilter filter) {
		return changeReportRepository.findAllSummaryData(filter);
	}

	@Override
	public List<ChangeReportActionModel> findAllActions() {
		return changeReportRepository.findAllActions();
	}

	@Override
	public List<ChangeReportCommentsModel> findAllComments(String asin, String country) {
		return changeReportRepository.findAllComments(asin, country);
	}

	//TODO: doing a CRUD on Redshift directly - needs mitigation
	@Override
	public Integer insertComment(ChangeReportCommentsModel model) {
		return transactionHandler.runInTransaction(() -> changeReportRepository.insertComment(model));
	}

	//TODO: doing a CRUD on Redshift directly - needs mitigation
	@Override
	public Integer updateComment(ChangeReportCommentsModel model) {
		return transactionHandler.runInTransaction(() -> changeReportRepository.updateComment(model));
	}

	@Override
	public List<ChangeReportAvailabilityModel> findAllAvailability(String asin, String country) {
		return changeReportRepository.findAllAvailability(asin, country);
	}

	//TODO: doing a CRUD on Redshift directly - needs mitigation
	@Override
	public Integer updateAsinSummaryAction(String id, String actionId, Boolean competitor) {
		return transactionHandler.runInTransaction(() -> changeReportRepository.updateAsinSummaryAction(id, actionId, competitor));
	}

	@Override
	public String exportChangeReportSummary(ChangeReportFilter filter) {

		filter.getPagingAttributes().setPage(1);
		filter.getPagingAttributes().setPageSize(Integer.MAX_VALUE);

		ObjectMapper objectMapper = new ObjectMapper();
		String requestJson = "";
		try {
			requestJson = objectMapper.writeValueAsString(filter);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}

		ByteBuffer result = invokeLambda(exportChangeReportSummaryLambda, requestJson);

		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
		String fileUrl = StringUtils.EMPTY;
		try {
			fileUrl = byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}
		return fileUrl;
	}

	//TODO: doing a CRUD on Redshift directly - needs mitigation
	@Override
	public Integer updateAsinSummaryActionByFilter(ChangeReportFilter filter) {
		return transactionHandler.runInTransaction(() -> changeReportRepository.updateAsinSummaryActionByFilter(filter));
	}

	//TODO: doing a CRUD on Redshift directly - needs mitigation
	@Override
	public Integer insertCommentReply(ChangeReportCommentsReplyModel model) {
		return transactionHandler.runInTransaction(() -> changeReportRepository.insertCommentReply(model));
	}

	@Override
	public String exportChangeReportAllColumns(ChangeReportFilter filter) {
		filter.getPagingAttributes().setPage(1);
		filter.getPagingAttributes().setPageSize(Integer.MAX_VALUE);

		ObjectMapper objectMapper = new ObjectMapper();
		String requestJson = "";
		try {
			requestJson = objectMapper.writeValueAsString(filter);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}

		ByteBuffer result = invokeLambda(exportChangeReportMainFunction, requestJson);

		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
		String fileUrl = StringUtils.EMPTY;
		try {
			fileUrl = byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}
		return fileUrl;
	}

	@Override
	public String importAsinSegmentationSummary(InputStream inputStream, Long userId, Boolean competitors) {

		File csvFile = null;
		String csvFileUrl = StringUtils.EMPTY;
		String resultFileUrl = StringUtils.EMPTY;
		String csvFileName = "change_report_summary_" + new Date().getTime() + ".csv";
		String tempTableName = "TempChangeReportSummary" + new Date().getTime();
		String folderName = "";
		String isCompetitor = "";
		String statusUpdateQuery = "";

		try {

			csvFile = new File(csvFileName);
			IOUtility.copyStreamToFile(inputStream, csvFile);

			if (!competitors) {
				folderName = "/change-report-summary/asin-comment-rbsticketnumber/import";
				isCompetitor = "NO";
				statusUpdateQuery = RetailDashboardDBQuery.updateStatusQuery(tempTableName);
			} else {
				folderName = "/change-report-summary/competitive-asin-comment-rbsticketnumber/import";
				isCompetitor = "YES";
				statusUpdateQuery = RetailDashboardDBQuery.updateStatusQueryCompetitive(tempTableName);
			}

			csvFileUrl = uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderName);

			String copyTableQuery = RetailDashboardDBQuery
					.copyS3FileToTableQuery(tempTableName, csvFileUrl, accessKey, secretKey)
					.replace("https://s3.amazonaws.com/", "s3://");
			String statusValidationQuery = RetailDashboardDBQuery.statusValidationQuery(tempTableName);

			String createTableQueryRedShift = RetailDashboardDBQuery.createStagingTableQuery(tempTableName);
			String dropTableQueryRedShift = RetailDashboardDBQuery.dropChangeReportSummaryStagingTable(tempTableName);

			String createTableQueryMySQL = RetailDashboardDBQuery.createAsinCommentRbsTickeNoTableQuery(tempTableName);
			String loadTableQuery = RetailDashboardDBQuery.loadTableFromS3Query(csvFileUrl, tempTableName)
					.replace("https://s3.amazonaws.com/", "s3://");
			String addUserIdColumnQuery = RetailDashboardDBQuery.addUserIdToAsinCommentRbsTicketNoTableQuery(userId,
					tempTableName);
			String bulkAsinCommentInsertQuery = RetailDashboardDBQuery.bulkAsinCommentInsertQuery(tempTableName);
			String bulkCompetitiveAsinCommentInsertQuery = RetailDashboardDBQuery
					.bulkCompetitiveAsinCommentInsertQuery(tempTableName);
			String dropTableQueryMySQL = RetailDashboardDBQuery.dropTableQuery(tempTableName);

			String separator = "!@#$%";

			String requestPayload = String.format("%s%s%s%s%s%s%s%s%s%s%s%s%s%s%s%s%s%s%s%s%s%s%s",
					createTableQueryRedShift, separator, copyTableQuery, separator, statusValidationQuery, separator,
					statusUpdateQuery, separator, dropTableQueryRedShift, separator, isCompetitor, separator,
					createTableQueryMySQL, separator, loadTableQuery, separator, addUserIdColumnQuery, separator,
					bulkAsinCommentInsertQuery, separator, bulkCompetitiveAsinCommentInsertQuery, separator,
					dropTableQueryMySQL);

			ByteBuffer result = invokeLambda(importChangeReportSummaryStatusLambda,
					String.format("{\"query\":\"%s\"}", requestPayload));

			CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
			try {
				resultFileUrl = byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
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
	public String importAsinAvailabilityPriceComment(InputStream inputStream, Long userId, Boolean competitors) {

		File csvFile = null;
		String csvFileUrl = StringUtils.EMPTY;
		String resultFileUrl = StringUtils.EMPTY;
		String csvFileName = "change_report_asin_availability_price" + new Date().getTime() + ".csv";
		String tempTableName = "TempChangeReportAsinAvailabilty" + new Date().getTime();
		String folderName = "";
		String bulkAsinCommentInsertQuery = "";

		try {

			csvFile = new File(csvFileName);
			IOUtility.copyStreamToFile(inputStream, csvFile);

			if (!competitors) {
				folderName = "/change-report-availability-price/asin-comment/import";
				bulkAsinCommentInsertQuery = RetailDashboardDBQuery.bulkAsinCommentInsertQuery(tempTableName);
			} else {
				folderName = "/change-report-availability-price/competitive-asin-comment/import";
				bulkAsinCommentInsertQuery = RetailDashboardDBQuery
						.bulkCompetitiveAsinCommentInsertQuery(tempTableName);
			}

			csvFileUrl = uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderName);

			String createTableQueryMySQL = RetailDashboardDBQuery.createAsinAvailabilityTableQuery(tempTableName);
			String dropTableQueryMySQL = RetailDashboardDBQuery.dropTableQuery(tempTableName);

			String loadTableQuery = RetailDashboardDBQuery.loadTableFromS3Query(csvFileUrl, tempTableName)
					.replace("https://s3.amazonaws.com/", "s3://");
			String addUserIdColumnQuery = RetailDashboardDBQuery.addUserIdToAsinCommentRbsTicketNoTableQuery(userId,
					tempTableName);

			String separator = "!@#$%";

			String requestPayload = String.format("%s%s%s%s%s%s%s%s%s", createTableQueryMySQL, separator,
					loadTableQuery, separator, addUserIdColumnQuery, separator, bulkAsinCommentInsertQuery, separator,
					dropTableQueryMySQL);

			ByteBuffer result = invokeLambda(importAsinAvailabilityPriceCommentLambda,
					String.format("{\"query\":\"%s\"}", requestPayload));

			CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
			try {
				resultFileUrl = byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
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
	public String importChangeReportStatus(InputStream inputStream) {

		File csvFile = null;
		String csvFileUrl = StringUtils.EMPTY;
		String resultFileUrl = StringUtils.EMPTY;
		String csvFileName = "change_report_status_" + new Date().getTime() + ".csv";
		String tempTableName = "TempChangeReportStatus" + new Date().getTime();
		String folderName = "";
		String statusUpdateQuery = "";

		try {

			csvFile = new File(csvFileName);
			IOUtility.copyStreamToFile(inputStream, csvFile);

			statusUpdateQuery = RetailDashboardDBQuery.updateChangeReportStatusQuery(tempTableName);

			csvFileUrl = uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderName);

			String copyTableQuery = RetailDashboardDBQuery
					.copyS3FileToTableQuery(tempTableName, csvFileUrl, accessKey, secretKey)
					.replace("https://s3.amazonaws.com/", "s3://");
			String statusValidationQuery = RetailDashboardDBQuery.changedDashboardActionValidationQuery(tempTableName);

			String createTableQueryRedShift = RetailDashboardDBQuery.createStagingChangeReportTableQuery(tempTableName);
			String dropTableQueryRedShift = RetailDashboardDBQuery.dropChangeReportSummaryStagingTable(tempTableName);

			String separator = "!@#$%";

			String requestPayload = String.format("%s%s%s%s%s%s%s%s%s", createTableQueryRedShift, separator,
					copyTableQuery, separator, statusValidationQuery, separator, statusUpdateQuery, separator,
					dropTableQueryRedShift);

			ByteBuffer result = invokeLambda(importChangeReportStatusLambda,
					String.format("{\"query\":\"%s\"}", requestPayload));

			CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
			try {
				resultFileUrl = byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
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
	public List<ChangeReportActionModel> findAllChangeDashboardActions() {
		return changeReportRepository.findAllChangeDashboardActions();
	}

	@Override
	public List<ChangeReportStatusModel> getChangeDashboardStatus(ChangeReportFilter filter) {
		return changeReportRepository.getChangeDashboardStatus(filter);

	}

}
