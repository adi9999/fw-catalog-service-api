/**
 * 
 */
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
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import com.flywheel.commons.io.IOUtility;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.QuoteMode;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.model.retaildashboard.AsinExportModel;
import com.flywheel.catalog.api.model.retaildashboard.AvailabilityStatusTrendModel;
import com.flywheel.catalog.api.model.retaildashboard.ChangesLevelASINSummaryModel;
import com.flywheel.catalog.api.repository.RetailDashboardRepository;
import com.flywheel.catalog.api.service.RetailDashboardService;
import com.flywheel.commons.dbquery.RetailDashboardDBQuery;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.util.FlywheelAWSUtils;

/**
 * @author fmushtaq
 *
 */
@Service
public class RetailDashboardServiceImpl implements RetailDashboardService {

	private final static Logger LOGGER = LoggerFactory.getLogger(RetailDashboardServiceImpl.class);

	@Value("${aws.accessKey}")
	private String accessKey;

	@Value("${aws.secretKey}")
	private String secretKey;

	// @Value("${lambda.import.asin.comment.rbs.ticket.number}")
	private String importAsinCommentRbsTicketNumberLambda;

	@Autowired
	private RetailDashboardRepository retailRepository;

	@Value("${aws.s3.endpointUrl}")
	private String endpointUrl;

	@Value("${aws.s3.bucket.csvFiles}")
	private String bucketName;

	@Override
	public List<AvailabilityStatusTrendModel> getAvailabilityStatusTrendData(ChangeReportFilter filter) {
		return retailRepository.getAvailabilityStatusTrend(filter);
	}

	@Override
	public List<ChangesLevelASINSummaryModel> getChangesLevelASINSummaryData(ChangeReportFilter filter) {
		return retailRepository.getChangesLevelASINSummary(filter);
	}

	@Override
	public String exportChangesLevelASINSummary(ChangeReportFilter filter) {

		filter.getPagingAttributes().setPage(1);
		filter.getPagingAttributes().setPageSize(Integer.MAX_VALUE);

		String query = retailRepository.exportChangesLevelASINSummary(filter).replaceAll("\n", "").replaceAll("\r", "")
				.replaceAll("\t", "");

		query = StringUtils.replace(query, "\"", "\\\"");

		ByteBuffer result = invokeLambda("ExportChangesLevelASINSummaryHandlerFunction",
				String.format("{\"query\":\"%s\"}", query));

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
	public String exportAsins(ChangeReportFilter filter) {

		List<AsinExportModel> modelList = new ArrayList<>();
		String sql = RetailDashboardDBQuery.getAllAsinByFilterQuery(filter);

		List<Map<String, Object>> rows = retailRepository.getASINSOnFilter(sql);

		for (Map<String, Object> row : rows) {
			modelList.add(AsinExportModel.build((Long) row.get("asinid"), (String) row.get("asin")));
		}

		List<String> columnHeaders = new ArrayList<>();
		columnHeaders.add("Asin Id");
		columnHeaders.add("Asin");
		columnHeaders.add("RBS Ticket#");
		columnHeaders.add("Comment");

		List<String> fileRows = new ArrayList<>();
		Map<Integer, String> mapLabelValue = new HashMap<>();

		modelList.forEach(as -> {

			for (int index = 0; index < columnHeaders.size(); index++) {
				mapLabelValue.put(index, "___");
			}

			mapLabelValue.put(0, String.valueOf(as.getAsinId()));

			mapLabelValue.put(1, StringUtils.isNotBlank(as.getAsin()) ? as.getAsin() : "___");
			mapLabelValue.put(2, StringUtils.isNotBlank(as.getRBSTicketNumber()) ? as.getRBSTicketNumber() : "___");
			mapLabelValue.put(3, StringUtils.isNotBlank(as.getComment()) ? as.getComment() : "___");

			fileRows.add(StringUtils.join(mapLabelValue.values(), "!@#$%"));
		});

		File csvFile = null;
		String fileUrl = StringUtils.EMPTY;
		String csvFileName = "";
		if (!filter.getCompetitors()) {
			csvFileName = "asin_comment_rbs_ticket_number" + "_" + new Date().getTime() + ".csv";
		} else {
			csvFileName = "competitive_asin_comment_rbs_ticket_number" + "_" + new Date().getTime() + ".csv";
		}

		try {
			BufferedWriter writer = Files.newBufferedWriter(Paths.get(csvFileName));

			CSVPrinter csvPrinter = new CSVPrinter(writer,
					CSVFormat.DEFAULT.withHeader(columnHeaders.stream().toArray(String[]::new)).withEscape('"')
							.withQuoteMode(QuoteMode.ALL));

			fileRows.forEach(row -> {
				try {
					row = StringUtils.replace(row, "___", " ");
					csvPrinter.printRecord(Arrays.asList(StringUtils.splitByWholeSeparator(row, "!@#$%")));
				} catch (IOException e) {
					LOGGER.error(e.getMessage(), e);
				}
			});

			csvPrinter.flush();
			csvPrinter.close();

			csvFile = new File(csvFileName);
			fileUrl = FlywheelAWSUtils.uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName,
					"/AsinOrCompetitiveAsin/export");

		} catch (IOException e) {
			LOGGER.error(e.getMessage(), e);
		} finally {
			if (csvFile != null && csvFile.exists()) {
				csvFile.delete();
			}
		}
		return fileUrl;
	}

	@Override
	public String importAsinsWithCommentAndRBSNumber(InputStream inputStream, Long userId, Boolean competitors) {
		File csvFile = null;
		String csvFileUrl = StringUtils.EMPTY;
		String resultFileUrl = StringUtils.EMPTY;
		String csvFileName = "asin_comment_rbsticket_number" + new Date().getTime() + ".csv";
		String folderName = "";
		String tempTableName = "temp_asin_comment_rbsticket_no" + new Date().getTime();
		String isCompetitor = "";

		try {
			csvFile = new File(csvFileName);
			IOUtility.copyStreamToFile(inputStream, csvFile);

			if (!competitors) {
				folderName = "/asin-comment-rbsticketnumber/import";
				isCompetitor = "NO";
			} else {
				folderName = "/competitive-asin-comment-rbsticketnumber/import";
				isCompetitor = "YES";
			}
			csvFileUrl = uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderName);

			String createTableQuery = RetailDashboardDBQuery.createAsinCommentRbsTickeNoTableQuery(tempTableName);
			String loadTableQuery = RetailDashboardDBQuery
					.loadTableFromS3Query(csvFileUrl, tempTableName)
					.replace("https://s3.amazonaws.com/", "s3://");
			String addUserIdColumnQuery = RetailDashboardDBQuery.addUserIdToAsinCommentRbsTicketNoTableQuery(userId,
					tempTableName);
			String bulkAsinCommentInsertQuery = RetailDashboardDBQuery.bulkAsinCommentInsertQuery(tempTableName);
			String bulkCompetitiveAsinCommentInsertQuery = RetailDashboardDBQuery
					.bulkCompetitiveAsinCommentInsertQuery(tempTableName);
			//String bulkRbsTicketNoInsertQuery = RetailDashboardDBQuery.bulkRbsTicketNumberInsertQuery(tempTableName);
			String dropTableQuery = RetailDashboardDBQuery.dropTableQuery(tempTableName);

			String separator = "!@#$%";

			String requestPayload = String.format("%s%s%s%s%s%s%s%s%s%s%s%s%s", isCompetitor, separator,
					createTableQuery, separator, loadTableQuery, separator, addUserIdColumnQuery, separator,
					bulkAsinCommentInsertQuery, separator, bulkCompetitiveAsinCommentInsertQuery, separator,
					dropTableQuery);

			ByteBuffer result = invokeLambda(importAsinCommentRbsTicketNumberLambda,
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
}
