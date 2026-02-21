package com.flywheel.catalog.core;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.context.TransactionContextFilter;
import org.apache.commons.lang3.StringUtils;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthGroupingModel;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthIntervalDatesModel;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthResultModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthModel;
import com.flywheel.catalog.api.repository.ReportDataHealthAggBURepository;
import com.flywheel.catalog.api.repository.ReportDataHealthRepository;
import com.flywheel.catalog.api.service.ReportDataHealthService;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.ReportDataHealthFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;

/**
 * @author oharoon
 *
 */

@Service
public class ReportDataHealthServiceImpl implements ReportDataHealthService {

	private final static Logger LOGGER = LoggerFactory.getLogger(ReportDataHealthServiceImpl.class);

	@Autowired
	private ReportDataHealthRepository reportDataHealthRepository;
	
	@Autowired
	private ReportDataHealthAggBURepository reportDataHealthAggBURepository;

	@Value("${lambda.export.asin.level.data.health}")
	private String exportAsinLevelDataHealthFunction;
	
	@Value("${lambda.export.asin.level.aggbu.data.health}")
	private String exportAsinLevelAggBUDataHealthFunction;

	@Override
	public List<ReportDataHealthResultModel> getReportDataHealth(ReportDataHealthFilter filter) {

		List<ReportDataHealthModel> models = reportDataHealthRepository.getReportDataHealth(filter);

		List<ReportDataHealthResultModel> resultModels = new ArrayList<>();

		models.stream().collect(Collectors.groupingBy(ReportDataHealthGroupingModel::new)).
				forEach((key, values) -> {
					ReportDataHealthResultModel model = new ReportDataHealthResultModel();
					model.setDataHealthItemInfo(key);
					values.forEach(value -> {
						if(setLegitIssueDatesAndReturnCount(value) > 0) {
							model.getDataHealthIntervalDates().add(new ReportDataHealthIntervalDatesModel(value.getInterval(), value.getDates()));
						}
					});
					if(!model.getDataHealthIntervalDates().isEmpty())
						resultModels.add(model);
				});

		return resultModels;
	}

	/**
	* PS-6666. This method filters the dates retrieved against retail data issues based on the Thursday ingestion SLA.
	* Returns the count of dates actually qualifying the criteria.
	* */
	private int setLegitIssueDatesAndReturnCount(ReportDataHealthModel model) {
		/*
		 * This is custom implementation for TemporalAdjuster that computes Thursday
		 * based on a SUNDAY start week.
		 */
		final TemporalAdjuster THURSDAY = TemporalAdjusters.ofDateAdjuster(date -> {

			DayOfWeek dayOfWeek = date.getDayOfWeek();

			int daysToAdd;

			if (dayOfWeek == DayOfWeek.FRIDAY)
				daysToAdd = -1;
			else if (dayOfWeek == DayOfWeek.SATURDAY)
				daysToAdd = -2;
			else if (dayOfWeek == DayOfWeek.SUNDAY)
				daysToAdd = 4;
			else if (dayOfWeek == DayOfWeek.MONDAY)
				daysToAdd = 3;
			else if (dayOfWeek == DayOfWeek.TUESDAY)
				daysToAdd = 2;
			else if (dayOfWeek == DayOfWeek.WEDNESDAY)
				daysToAdd = 1;
			else
				daysToAdd = 0;

			return date.plusDays(daysToAdd);
		});

		final LocalDate today = LocalDate.now();
		final LocalDate thursday = today.with(THURSDAY);

		final boolean isTodayPastOrEqualsThursday = today.compareTo(thursday) >= 0;

		/*
		 * When the data source is PDP, we don't care about the Thursday ingestion date since PDP is scraped
		 * and ingested daily.
		 * */
		if(model.getDataSource().equals("PDP")) {
			model.setDates(model.getLocalDates().stream().map(x -> x.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).
					collect(Collectors.toList()));
			return model.getDates().size();
		} else {

			List<String> eligibleDates = new ArrayList<>();

			switch (model.getInterval()) {

				/*
				 * For the HOURLY case, we will cater to all dates
				 * */
				case "HOURLY":
					eligibleDates = model.getLocalDates().stream().
								map(x -> x.format(DateTimeFormatter.ofPattern("yyyy-MM-dd:HH"))).collect(Collectors.toList());
					model.setDates(eligibleDates);
					break;
				/*
				 * For the DAILY case, if we haven't reached Thursday yet, we would want to omit all the days
				 * since last thursday because they have not yet been ingested. The dates we would want to
				 * consider would at least be 6 days older from this week's Thursday (until last week's Thursday).
				 * If have reached Thursday, then we will be including everything until Thursday.
				 * */
				case "DAILY":

					if(isTodayPastOrEqualsThursday) {
						eligibleDates = model.getLocalDates().stream().filter(x -> x.compareTo(thursday.atStartOfDay()) <= 0).
								map(x -> x.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).collect(Collectors.toList());
					} else {
						eligibleDates = model.getLocalDates().stream().filter(x -> x.isBefore(thursday.minusDays(6).atStartOfDay())).
								map(x -> x.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).collect(Collectors.toList());
					}
					model.setDates(eligibleDates);
					break;

				/*
				 * For the WEEKLY case, if Thursday this week hasn't arrived yet, we will ignore the last week
				 * and pick up dates before last week. If Thursday has been reached, then we can include everything
				 * until last week. The weekly level dates are always Sundays so we only need to go back as far
				 * as the Sunday (this week '-4' and for last week '-11') from a Thursday.
				 * */
				case "WEEKLY":

					if(isTodayPastOrEqualsThursday) {
						eligibleDates = model.getLocalDates().stream().filter(x -> x.isBefore(thursday.minusDays(4).atStartOfDay())).
								map(x -> x.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).collect(Collectors.toList());
					} else {
						eligibleDates = model.getLocalDates().stream().filter(x -> x.isBefore(thursday.minusDays(11).atStartOfDay())).
								map(x -> x.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).collect(Collectors.toList());
					}
					model.setDates(eligibleDates);
					break;

				/*
				 * For the MONTHLY case, if a Thursday has not gone by this month yet, then we will only be showing
				 * the dates until last month. If a Thursday has occurred this month until now then we will include
				 * the current month as well in the dates to show.
				 * */
				case "MONTHLY":

					boolean hasThursdayGoneBy = today.getDayOfMonth() >=
							today.withDayOfMonth(1).with(TemporalAdjusters.next(DayOfWeek.THURSDAY)).getDayOfMonth();

					if(hasThursdayGoneBy) {
						eligibleDates = model.getLocalDates().stream().filter(x -> x.compareTo(today.withDayOfMonth(1).atStartOfDay()) <= 0).
								map(x -> x.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).collect(Collectors.toList());
					} else {
						eligibleDates = model.getLocalDates().stream().filter(x -> x.compareTo(today.withDayOfMonth(1).minusMonths(1L).atStartOfDay()) <= 0).
								map(x -> x.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).collect(Collectors.toList());
					}
					model.setDates(eligibleDates);
					break;
			}

			return eligibleDates.size();
		}
	}

	@Override
	public String getReportDataHealthExport(ReportDataHealthFilter filter) throws JsonProcessingException {
		ObjectMapper objectMapper = new ObjectMapper();
		String filterJson = "";
		filterJson = objectMapper.writeValueAsString(filter);

		ByteBuffer result = invokeLambda(exportAsinLevelDataHealthFunction, filterJson);

		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);

		String fileUrl;

		try {
			fileUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8);
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}

		return fileUrl;
	}

	@Override
	public List<ReportDataHealthResultModel> getAggBUsReportDataHealth(ReportDataHealthFilter filter) {
		List<ReportDataHealthModel> dataHealthModels = reportDataHealthAggBURepository.getAggBUsReportDataHealth(filter);

		List<ReportDataHealthResultModel> dataHealthResultModels = new ArrayList<>();

		Map<ReportDataHealthGroupingModel, List<ReportDataHealthModel>> reportDataHealthGroupMap = 
				dataHealthModels.stream().collect(Collectors.groupingBy(ReportDataHealthGroupingModel::new));
		
		reportDataHealthGroupMap.forEach((key, values) -> {
			ReportDataHealthResultModel reportDataHealthResultModel = new ReportDataHealthResultModel();
			reportDataHealthResultModel.setDataHealthItemInfo(key);
			
			for (ReportDataHealthModel reportDataHealthModel : values) {
				if (setLegitIssueDatesAndReturnCount(reportDataHealthModel) > 0) {
					reportDataHealthResultModel.getDataHealthIntervalDates().add(new ReportDataHealthIntervalDatesModel(reportDataHealthModel.getInterval(), reportDataHealthModel.getDates()));
				}
			}
			
			if (!reportDataHealthResultModel.getDataHealthIntervalDates().isEmpty()) {
				dataHealthResultModels.add(reportDataHealthResultModel);
			}
		});

		return dataHealthResultModels;
	}

	@Override
	public String getAggBUsReportDataHealthExport(ReportDataHealthFilter filter) throws JsonProcessingException {

		Map<String, Object> inputJson = new HashMap<>();
		inputJson.put("reportDataHealthFilter",filter);
		inputJson.put("aggBUIds", TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString());

		ObjectMapper objectMapper = new ObjectMapper();
		String filterJson = "";
		filterJson = objectMapper.writeValueAsString(inputJson);

		ByteBuffer result = invokeLambda(exportAsinLevelAggBUDataHealthFunction, filterJson);

		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);

		String fileUrl = "";

		try {
			fileUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8);
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION, FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}

		return fileUrl;
	}
	
}