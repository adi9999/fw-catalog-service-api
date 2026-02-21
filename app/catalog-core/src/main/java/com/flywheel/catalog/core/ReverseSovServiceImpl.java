package com.flywheel.catalog.core;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import com.flywheel.catalog.api.model.sov.*;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.repository.ReverseSovRepository;
import com.flywheel.catalog.api.service.ReverseSovService;
import com.flywheel.commons.datatype.Interval;
import com.flywheel.commons.filter.ReverseSovReportFilter;

import static com.flywheel.commons.util.FlywheelAWSUtils.uploadFileToS3Bucket;

/**
 * @author oharoon
 * 
 */

@Service
public class ReverseSovServiceImpl implements ReverseSovService
{
	private final static Logger LOGGER = LoggerFactory.getLogger(ReverseSovServiceImpl.class);

	@Value("${aws.accessKey}")
	private String accessKey;

	@Value("${aws.secretKey}")
	private String secretKey;

	@Value("${aws.s3.endpointUrl}")
	private String endpointUrl;

	@Value("${aws.s3.bucket.csvFiles}")
	private String bucketName;

	@Autowired
	private ReverseSovRepository repository;

	@Override
	public ReverseSovModel getReverseSovDataByFilter(ReverseSovReportFilter filter)
	{
		LOGGER.debug(filter.toString());

		List<ReverseSovDataModel> dataModels = repository.getReverseSovDataByFilter(filter);
		return generateReverseSovModels(filter, dataModels);	
	}

	//This series of private methods generates "recursively" generates Revers SOV models
	//This method generates the main Reverse SOV model by populating the dateTime list and Keyword Model List
	public ReverseSovModel generateReverseSovModels(ReverseSovReportFilter filter, List<ReverseSovDataModel> dataModels)
	{
		ReverseSovModel model = new ReverseSovModel();
		List<String> dateTime = generateDateTime(filter, dataModels);

		model.setDateTime(dateTime);
		model.setKeywords(generateReverseSovKeywordModels(filter, dataModels, dateTime));

		return model;
	}

	//Generates Keyword grouping Models for the Reverse SOV Model
	private List<ReverseSovKeywordGroupingModel> generateReverseSovKeywordModels
			(ReverseSovReportFilter filter, List<ReverseSovDataModel> dataModels, List<String> dateTime)
	{
		Map<String, List<ReverseSovDataModel>> byKeyword = dataModels.stream().collect(
				Collectors.groupingBy(ReverseSovDataModel::getKeyword));

		List<ReverseSovKeywordGroupingModel> models = new ArrayList<>();

		for(Map.Entry<String, List<ReverseSovDataModel>> byKeywordEntry: byKeyword.entrySet())
		{
			ReverseSovKeywordGroupingModel model = new ReverseSovKeywordGroupingModel();
			model.setKeyword(byKeywordEntry.getKey());

			List<ReverseSovDataModel> nonNullSFR = byKeywordEntry.getValue().stream().
					filter(o -> o.getSearchFrequencyRank() != null).collect(Collectors.toList());

			if(nonNullSFR != null && nonNullSFR.size() > 0)
			{
				Double avg = nonNullSFR.stream().
						mapToLong(m -> m.getSearchFrequencyRank()).average().orElse(0);
				model.setAvgSearchFrequencyRank(avg.longValue());
			}
			else
				model.setAvgSearchFrequencyRank(null);

			model.setPlacements(generateReverseSovPlacementGroupingModels(filter, byKeywordEntry.getValue(), dateTime));
			models.add(model);
		}

		//Sort models based on filter values
		if(filter.getPagingAttributes().getOrderAttribute() != null &&
				filter.getPagingAttributes().getOrderAttribute().equals("keyword"))
		{
			if(filter.getPagingAttributes().getOrderAscending() != null &&
					filter.getPagingAttributes().getOrderAscending().equals(Boolean.FALSE))
				return models.stream().sorted(Comparator.comparing(
						ReverseSovKeywordGroupingModel::getKeyword).reversed()).collect(Collectors.toList());
			else
				return models.stream().sorted(Comparator.comparing(
						ReverseSovKeywordGroupingModel::getKeyword)).collect(Collectors.toList());
		}
		else
		{
			if(filter.getPagingAttributes().getOrderAscending() != null &&
					filter.getPagingAttributes().getOrderAscending().equals(Boolean.FALSE))
				return models.stream().sorted(Comparator.comparing(
						ReverseSovKeywordGroupingModel::getAvgSearchFrequencyRank,
						Comparator.nullsLast(Comparator.reverseOrder()))).collect(Collectors.toList());
			else
				return models.stream().sorted(Comparator.comparing(
						ReverseSovKeywordGroupingModel::getAvgSearchFrequencyRank,
						Comparator.nullsLast(Comparator.naturalOrder()))).collect(Collectors.toList());
		}
	}

	//Generates placement wise grouping models for each keyword model
	private List<ReverseSovPlacementGroupingModel> generateReverseSovPlacementGroupingModels (ReverseSovReportFilter filter, 
			List<ReverseSovDataModel> byKeywordModels, List<String> dateTime)
	{
		List<ReverseSovPlacementGroupingModel> placementModels = new ArrayList<>();
		
		Map<String, List<ReverseSovDataModel>> byPlacement = byKeywordModels.stream().collect(
				Collectors.groupingBy(ReverseSovDataModel::getPlacement));
		
		for(Map.Entry<String, List<ReverseSovDataModel>> byPlacementEntry: byPlacement.entrySet())
		{
			ReverseSovPlacementGroupingModel placementModel = new ReverseSovPlacementGroupingModel();
			placementModel.setPlacement(byPlacementEntry.getKey());
			
			placementModel.setDatesAndShares(generateDatesAndShares(filter, byPlacementEntry.getValue(), dateTime));
			placementModel.setDatesAndBrandCounts(generateDatesAndBrandCounts(filter, byPlacementEntry.getValue(), dateTime));
			placementModel.setDatesAndKeywordCounts(generateDatesAndKeywordCounts(filter, byPlacementEntry.getValue(), dateTime));
			placementModels.add(placementModel);
		}
		
		return placementModels;
	}

	//Generates the date-wise shares map for each placement level model
	//Expected dateTime format IN CASE OF HOURLY: yyyy-MM-dd HH:mm
	//Expected dateTime format otherwise: yyyy-MM-dd
	private SortedMap<String, String> generateDatesAndShares
			(ReverseSovReportFilter filter, List<ReverseSovDataModel> byPlacementModels, List<String> dateTime)
	{
		Map<String, List<ReverseSovDataModel>> byDate = byPlacementModels.stream().collect(
				Collectors.groupingBy(ReverseSovDataModel::getStartDate));
		SortedMap<String, String> datesAndSharesMap = new TreeMap<>();

		for(String date : dateTime)
		{
			//use split to remove the hour portion of date string if it exists
			List<ReverseSovDataModel> dateWiseModels = byDate.get(date.split(" ")[0]);
			Double totalShare = 0d;

			if(dateWiseModels != null)
			{
				if(filter.getFrequency().equals(Interval.HOURLY))
				{
					Map<Integer, List<ReverseSovDataModel>> byHour = dateWiseModels.stream().collect(
							Collectors.groupingBy(ReverseSovDataModel::getHour));

					List<ReverseSovDataModel> hourWiseModels = byHour.get(getHourFromDateString(date));

					if(hourWiseModels != null)
					{
						for (ReverseSovDataModel model : hourWiseModels)
							totalShare += model.getShare();

						//convert to percentage string
						NumberFormat nf = DecimalFormat.getInstance();
						if (totalShare * 100 <= 0.5) {
							datesAndSharesMap.put(date, null);
						}
						else {
							if (totalShare * 100 >= 0.5 && totalShare * 100 <= 0.9)
								nf.setMaximumFractionDigits(1);
							else
								nf.setMaximumFractionDigits(0);
							datesAndSharesMap.put(date, nf.format(totalShare * 100));
						}
					}
					else
						datesAndSharesMap.put(date, "undefined");
				}
				else {
					for (ReverseSovDataModel model : dateWiseModels)
						totalShare += model.getShare();

					//convert to percentage string
					NumberFormat nf = DecimalFormat.getInstance();
					if (totalShare * 100 <= 0.5) {
						datesAndSharesMap.put(date, null);
					}
					else{
						if (totalShare * 100 >= 0.5 && totalShare * 100 <= 0.9)
							nf.setMaximumFractionDigits(1);
						else
							nf.setMaximumFractionDigits(0);
						datesAndSharesMap.put(date, nf.format(totalShare * 100));
					}
				}
			}
			else
				datesAndSharesMap.put(date, "undefined");
		}

		return datesAndSharesMap;
	}

	//Generates the date-wise brand counts map for each placement level model
	//Expected dateTime format IN CASE OF HOURLY: yyyy-MM-dd HH:mm
	//Expected dateTime format otherwise: yyyy-MM-dd
	private SortedMap<String, String> generateDatesAndBrandCounts
	(ReverseSovReportFilter filter, List<ReverseSovDataModel> byPlacementModels, List<String> dateTime)
	{
		Map<String, List<ReverseSovDataModel>> byDate = byPlacementModels.stream().collect(
				Collectors.groupingBy(ReverseSovDataModel::getStartDate));
		SortedMap<String, String> datesAndBrandCountsMap = new TreeMap<>();

		for(String date : dateTime)
		{
			//use split to remove the hour portion of date string if it exists
			List<ReverseSovDataModel> dateWiseModels = byDate.get(date.split(" ")[0]);
			Integer totalBrandCount = 0;

			if(dateWiseModels != null)
			{
				if(filter.getFrequency().equals(Interval.HOURLY))
				{
					Map<Integer, List<ReverseSovDataModel>> byHour = dateWiseModels.stream().collect(
							Collectors.groupingBy(ReverseSovDataModel::getHour));

					List<ReverseSovDataModel> hourWiseModels = byHour.get(getHourFromDateString(date));

					if(hourWiseModels != null)
					{
						for (ReverseSovDataModel model : hourWiseModels)
							if(model.getBrandCount() !=null)
							totalBrandCount += model.getBrandCount();

						datesAndBrandCountsMap.put(date,  totalBrandCount.toString());

					}
					else
						datesAndBrandCountsMap.put(date, "undefined");
				}
				else {
					for (ReverseSovDataModel model : dateWiseModels) {
						if(model.getBrandCount() !=null)
						totalBrandCount += model.getBrandCount();
					}

					datesAndBrandCountsMap.put(date,  totalBrandCount.toString());

				}
			}
			else
				datesAndBrandCountsMap.put(date, "undefined");
		}

		return datesAndBrandCountsMap;
	}

	//Generates the date-wise keyword counts map for each placement level model
	//Expected dateTime format IN CASE OF HOURLY: yyyy-MM-dd HH:mm
	//Expected dateTime format otherwise: yyyy-MM-dd
	private SortedMap<String, String> generateDatesAndKeywordCounts
	(ReverseSovReportFilter filter, List<ReverseSovDataModel> byPlacementModels, List<String> dateTime)
	{
		Map<String, List<ReverseSovDataModel>> byDate = byPlacementModels.stream().collect(
				Collectors.groupingBy(ReverseSovDataModel::getStartDate));
		SortedMap<String, String> datesAndKeywordCountsMap = new TreeMap<>();

		for(String date : dateTime)
		{
			//use split to remove the hour portion of date string if it exists
			List<ReverseSovDataModel> dateWiseModels = byDate.get(date.split(" ")[0]);
			Integer totalKeywordCount = 0;

			if(dateWiseModels != null)
			{
				if(filter.getFrequency().equals(Interval.HOURLY))
				{
					Map<Integer, List<ReverseSovDataModel>> byHour = dateWiseModels.stream().collect(
							Collectors.groupingBy(ReverseSovDataModel::getHour));

					List<ReverseSovDataModel> hourWiseModels = byHour.get(getHourFromDateString(date));

					if(hourWiseModels != null)
					{
						for (ReverseSovDataModel model : hourWiseModels)
							if(model.getKeywordCount() !=null)
							totalKeywordCount += model.getKeywordCount();

						datesAndKeywordCountsMap.put(date,  totalKeywordCount.toString());

					}
					else
						datesAndKeywordCountsMap.put(date, "undefined");
				}
				else {
					for (ReverseSovDataModel model : dateWiseModels) {
						if(model.getKeywordCount() !=null) {
							totalKeywordCount += model.getKeywordCount();
						}
					}

					datesAndKeywordCountsMap.put(date,  totalKeywordCount.toString());

				}
			}
			else
				datesAndKeywordCountsMap.put(date, "undefined");
		}

		return datesAndKeywordCountsMap;
	}

	private Integer getHourFromDateString(String date)
	{
		LocalDateTime dateObject = null;
		dateObject = LocalDateTime.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
		String hourString = DateTimeFormatter.ofPattern("HH").format(dateObject);

		return Integer.valueOf(hourString);
	}

	//Generates the dateTime List
	//dateTime format IN CASE OF HOURLY: yyyy-MM-dd HH:mm
	//dateTime format otherwise: yyyy-MM-dd
	private List<String> generateDateTime(ReverseSovReportFilter filter, List<ReverseSovDataModel> dataModels)
	{
		List<String> dateStrings = new ArrayList<>();

		Map<String, List<ReverseSovDataModel>> byDate = dataModels.stream().collect(
				Collectors.groupingBy(ReverseSovDataModel::getStartDate));

		if(filter.getFrequency().equals(Interval.HOURLY))
		{
			for(Map.Entry<String, List<ReverseSovDataModel>> byDateEntry: byDate.entrySet())
			{
				Map<Integer, List<ReverseSovDataModel>> byHour = byDateEntry.getValue().stream().collect(
						Collectors.groupingBy(ReverseSovDataModel::getHour));

				for(Map.Entry<Integer, List<ReverseSovDataModel>> byHourEntry: byHour.entrySet())
				{
					String hour = byHourEntry.getKey() < 10 ? "0" + byHourEntry.getKey().toString():
							byHourEntry.getKey().toString();
					dateStrings.add(byDateEntry.getKey() + " " + hour + ":00");
				}
			}
		}
		else
		{
			for(Map.Entry<String, List<ReverseSovDataModel>> byDateEntry: byDate.entrySet())
				dateStrings.add(byDateEntry.getKey());
		}

		java.util.Collections.sort(dateStrings);

		return dateStrings;
	}

	@Override
	public List<String> getBrandFilterData(Long businessUnitId)
	{
		return repository.getBrandFilterData(businessUnitId);
	}

	@Override
	public List<String> getSegmentedBrandFilterData(Long businessUnitId) {
		return repository.getSegmentedBrands(businessUnitId);
	}

	@Override
	public String getReverseSovDataFileUrl(ReverseSovReportFilter filter)
	{
		String fileUrl = null;
		File csvFile = null;
		String csvFileName = "REVERSE_SOV" + "_" + new Date().getTime() + ".csv";
		String folderName = "/reverse_sov_report/export";

		ReverseSovModel model = getReverseSovDataByFilter(filter);

		if (filter.getKeywords() != null && filter.getKeywords().size() > 0) {

			filter.getKeywords().forEach(keyword-> {
					model.getKeywords().removeIf(keywordInList->keywordInList.getKeyword().equals(keyword)); } );
		}

		List<String> headers = new ArrayList<>(Arrays.asList("Keyword", "AVG Frequency Rank", "Placement"));

		headers.addAll(model.getDateTime());

		try(BufferedWriter writer = Files.newBufferedWriter(Paths.get(csvFileName)))
		{
			try (CSVPrinter csvPrinter = new CSVPrinter(writer,
					CSVFormat.DEFAULT.withHeader(headers.toArray(new String[headers.size()]))))
			{
				for(ReverseSovKeywordGroupingModel kwModel: model.getKeywords())
				{
					for(ReverseSovPlacementGroupingModel pModel: kwModel.getPlacements())
					{
						List<String> row = new ArrayList<>();

						row.add(kwModel.getKeyword());
						row.add(kwModel.getAvgSearchFrequencyRank() != null ?
								kwModel.getAvgSearchFrequencyRank().toString(): "N/A");

						row.add(pModel.getPlacement().equals("Headline Ad") ? "Sponsored Brands" :
								pModel.getPlacement());

						for(Map.Entry<String, String> share: pModel.getDatesAndShares().entrySet())
							row.add(share.getValue() != null && share.getValue() != "undefined" ? share.getValue() + "%": "");

						if(row.size() > 0)
							csvPrinter.printRecord(row);
						csvPrinter.flush();
					}
				}
			}

			csvFile = new File(csvFileName);

			fileUrl = uploadToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderName);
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

	public String uploadToS3Bucket(File csvFile, String csvFileName, String endpointUrl, String bucketName, String folderName) {

		return uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderName);
	}
}
