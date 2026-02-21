package com.flywheel.catalog.core;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;


import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.util.FlywheelUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.model.searchtrends.SearchTrendsReportDataModel;
import com.flywheel.catalog.api.repository.SearchTrendsReportRepository;
import com.flywheel.catalog.api.service.SearchTrendsReportService;
import com.flywheel.commons.filter.SearchTrendsReportFilter;

import static com.flywheel.commons.util.FlywheelAWSUtils.uploadFileToS3Bucket;

/**
 * @author oharoon
 *
 */
@Service
public class SearchTrendsReportServiceImpl implements SearchTrendsReportService
{
	private final static Logger LOGGER = LoggerFactory.getLogger(SearchTrendsReportServiceImpl.class);

	@Autowired
	@Qualifier("RedshiftTransactionHandler")
	private TransactionHandler transactionHandler;

	@Value("${aws.accessKey}")
	private String accessKey;

	@Value("${aws.secretKey}")
	private String secretKey;

	@Value("${aws.s3.endpointUrl}")
	private String endpointUrl;

	@Value("${aws.s3.bucket.csvFiles}")
	private String bucketName;

	@Autowired
	private SearchTrendsReportRepository repository;

	//TODO: forced to use Transaction due to temp table usage - repo needs to shift to CTE
	@Override
	public PaginationList<SearchTrendsReportDataModel> getSearchTrendsData(SearchTrendsReportFilter filter, Boolean shouldPaginate)
	{
		LOGGER.info("getSearchTrendsData({})", filter);

		Pair<Long, List<SearchTrendsReportDataModel>> countAndRecords = transactionHandler.runInTransaction(() -> repository.getSearchTrendsData(filter, shouldPaginate));

		return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(),
				filter.getPagingAttributes().getPageSize(), countAndRecords.getLeft(),
				filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending(),
				countAndRecords.getRight());

	}

	@Override
	public List<String> getCountryDepartmentFilterData(Long businessUnitId)
	{
		return repository.getCountryDepartmentFilterData(businessUnitId);
	}

	//Generate export file, upload to S3 and return URL
	@Override
	public String getSearchTrendsDataFileUrl(SearchTrendsReportFilter filter)
	{
		String fileUrl = null;
		File csvFile = null;
		String csvFileName = "SEARCH_TRENDS" + "_" + new Date().getTime() + ".csv";
		String folderName = "/sov_report/export";

		PaginationList<SearchTrendsReportDataModel> dataModels = getSearchTrendsData(filter, Boolean.FALSE);

		try(BufferedWriter writer = Files.newBufferedWriter(Paths.get(csvFileName)))
		{
			try (CSVPrinter csvPrinter = new CSVPrinter(writer,
					CSVFormat.DEFAULT.withHeader("Country-Department", "Search Term", "Most Recent Week", "SFR-LW",
							"SFR - SFR4 Wk Ago", "SFR 4 Wk Ago", "SFR LW - SFR LY", "SFR LY", "Avg Rating",
							"Avg Reviews", "Avg Sales Price")))
			{
				dataModels.getItems().forEach(dataModel -> {
					try {
						csvPrinter.printRecord(dataModel.getCountryDepartment(), dataModel.getSearchTerm(),
								dataModel.getMostRecentWeek(),
								dataModel.getSFRLW() == null ? "0" : dataModel.getSFRLW().toString(),
								dataModel.getSFRLWminusSFR4WkAgo() == null ? "0" : dataModel.getSFRLWminusSFR4WkAgo().toString(),
								dataModel.getSFR4WkAgo() == null ? "0" : dataModel.getSFR4WkAgo().toString(),
								dataModel.getSFRLWminusSFRLY() == null ? "0" : dataModel.getSFRLWminusSFRLY().toString(),
								dataModel.getSFRLY() == null ? "0" : dataModel.getSFRLY().toString(),
								dataModel.getAvgRating() == null ? "0" : dataModel.getAvgRating().toString(),
								dataModel.getAvgReviews() == null ? "0" : dataModel.getAvgReviews().toString(),
								dataModel.getAvgSalesPrice() == null ? "$0.00" : "$" + dataModel.getAvgSalesPrice().toString());
					} catch (IOException e) {
						LOGGER.error(e.getMessage());
					}
				});

				csvPrinter.flush();
			}

			csvFile = new File(csvFileName);

			fileUrl = uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderName);
		}
		catch (IOException e) {
			LOGGER.error(e.getMessage());
		} finally {
			if (csvFile != null && csvFile.exists()) {
				csvFile.delete();
			}
		}
		return fileUrl;
	}

}
