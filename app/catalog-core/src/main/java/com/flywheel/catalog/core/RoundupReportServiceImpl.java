package com.flywheel.catalog.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.roundup.AsinInfoModel;
import com.flywheel.catalog.api.model.roundup.CurrentVsPreviousModel;
import com.flywheel.catalog.api.model.roundup.DistributorViewMaxDatesModel;
import com.flywheel.catalog.api.model.roundup.FiscalYearAndMonthToDatesModel;
import com.flywheel.catalog.api.repository.RoundupAggBUsReportRepository;
import com.flywheel.catalog.api.repository.RoundupReportRepository;
import com.flywheel.catalog.api.service.RoundupReportService;
import com.flywheel.commons.country.CountryClient;
import com.flywheel.commons.currency.CurrencyConverter;
import com.flywheel.commons.currency.CurrencyExchangeClient;
import com.flywheel.commons.datatype.*;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.exception.business.JsonSerializationException;
import com.flywheel.commons.filter.RoundupReportFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.util.FlywheelUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.chrono.IsoChronology;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;
import static java.util.Comparator.comparing;

/**
 * @author akhawar
 */

//TODO: This class is awfully complicated and unreadable - Needs complete rewrite
@Service
public class RoundupReportServiceImpl extends AbstractRetailDates implements RoundupReportService {

	private final static Logger LOGGER = LoggerFactory.getLogger(RoundupReportServiceImpl.class);

	@Autowired
	@Qualifier("RedshiftTransactionHandler")
	private TransactionHandler transactionHandler;

	@Autowired
	private RoundupReportRepository roundupRepository;

	@Autowired
	private RoundupAggBUsReportRepository roundupAggBUsRepository;

	@Autowired
	private static CountryClient countryClient;

	@Autowired
	private static CurrencyExchangeClient currencyExchangeClient;
	
	@Value("${lambda.export.roundup.aggregated}")
	private String exportLambda;

	@Value("${lambda.export.roundup}")
	private String exportLambdaSingleBU;
	
	private enum Versus {
		YOY, POP
	}
	
	@Override
	public Map<String, Object> getTilesAndGraph(RoundupReportFilter filter, String authToken) {

		Map<String, Object> data = new HashMap<>();

		RoundupReportFilter filterMetricAndAsp = new RoundupReportFilter(filter);
		RoundupReportFilter filterYoy = new RoundupReportFilter(filter);
		RoundupReportFilter filterMtdAndFiscal = new RoundupReportFilter(filter);

		//TODO: Forced to used Transaction here due to temp table usage - need to shift to CTE
		transactionHandler.runInTransaction(() -> {

			if (filter.getCalculationType() == CalculationType.SUM) {
				transformFilterDatesForSum(filter, Boolean.TRUE);
			} else {
				transformFilterDatesForAvg(filter, Boolean.FALSE);
			}

			filter.setLastYearStartDate(getNormalizedStartDate(filter.getLastYearStartDate(), filter.getInterval()).toString());

			final String tempTableName = roundupRepository.generateTempTable(filter);

			Object[] tilesAndYoyPopResult = filter.getCalculationType() == CalculationType.SUM
					? getReportMetricsForTilesSum(filterMetricAndAsp, tempTableName)
					: getReportMetricsForTilesAvg(filterMetricAndAsp, tempTableName);

			Map<String, Object> metricAndAspMap = new HashMap<>();
			metricAndAspMap.put("metric", tilesAndYoyPopResult[2]);
			metricAndAspMap.put("averageSellingPrice", tilesAndYoyPopResult[3]);
			data.put("metricAndAspWidget", metricAndAspMap);

			if (filter.getIsLastWeekOrMonth()) {
				Pair<List<CurrentVsPreviousModel>, List<CurrentVsPreviousModel>> yoyAndPop = getYoyPopDataForUnitSpan(
						filterYoy, tempTableName, Boolean.FALSE,authToken);
				data.put("yoyWidget", yoyAndPop.getLeft());
				data.put("popWidget", yoyAndPop.getRight());
			} else {
				data.put("yoyWidget", tilesAndYoyPopResult[0]);
				data.put("popWidget", tilesAndYoyPopResult[1]);
			}

			filterMtdAndFiscal.setFytdStartDate(filter.getFytdStartDate());
			filterMtdAndFiscal.setLfytdStartDate(filter.getLfytdStartDate());
			data.put("mtdAndFiscalWidget", getReportMetricsForFiscalAndMonthToDates(filterMtdAndFiscal, tempTableName));

			roundupRepository.dropTempTable(tempTableName);
		});

		return data;
	}

	@Override
	public Pair<List<CurrentVsPreviousModel>, List<CurrentVsPreviousModel>> retrieveYoyAndPopGraphData(
			RoundupReportFilter filter, String aggBUIds, String authToken) {

		RoundupReportFilter filterYoy = new RoundupReportFilter(filter);
		RoundupReportFilter filterMetricAndAsp = new RoundupReportFilter(filter);
		filterYoy.setCurrencyCode(filter.getCurrencyCode());
		filterMetricAndAsp.setCurrencyCode(filter.getCurrencyCode());

		transformFilterDatesForSum(filter, Boolean.TRUE);

		final AtomicReference<Pair<List<CurrentVsPreviousModel>,
				List<CurrentVsPreviousModel>>> yoyAndPopData = new AtomicReference<>();

		//TODO: Forced to used Transaction here due to temp table usage - need to shift to CTE
		transactionHandler.runInTransaction(() -> {

			final String tempTableName = roundupAggBUsRepository.generateTempTable(filter, aggBUIds);

			if (filter.getIsLastWeekOrMonth()) {
				yoyAndPopData.set(getYoyPopDataForUnitSpan(filterYoy, tempTableName, Boolean.TRUE, authToken));
			} else {
				yoyAndPopData.set(calculateYoyAndPopData(filterMetricAndAsp, tempTableName, authToken));
			}

			roundupRepository.dropTempTable(tempTableName);
		});

		return yoyAndPopData.get();
	}

	@Override
	public Map<String, Object> getSummaryWidgets(RoundupReportFilter filter) {

		Map<String, Object> data = new HashMap<>();

		RoundupReportFilter filterMetricAndAsp = new RoundupReportFilter(filter);
		RoundupReportFilter filterMtdAndFiscal = new RoundupReportFilter(filter);

		//TODO: Forced to used Transaction here due to temp table usage - need to shift to CTE

		transactionHandler.runInTransaction(() -> {

			final String tempTableName = roundupRepository.generateTempTable(filter);

			Object[] tilesAndYoyPopResult = filter.getCalculationType() == CalculationType.SUM
					? getReportMetricsForTilesSum(filterMetricAndAsp, tempTableName)
					: getReportMetricsForTilesAvg(filterMetricAndAsp, tempTableName);

			Map<String, Object> metricAndAspMap = new HashMap<>();
			metricAndAspMap.put("metric", tilesAndYoyPopResult[2]);
			metricAndAspMap.put("averageSellingPrice", tilesAndYoyPopResult[3]);

			data.put("metricAndAspWidget", metricAndAspMap);

			filterMtdAndFiscal.setFytdStartDate(filter.getFytdStartDate());
			filterMtdAndFiscal.setLfytdStartDate(filter.getLfytdStartDate());
			data.put("mtdAndFiscalWidget", getReportMetricsForFiscalAndMonthToDates(filterMtdAndFiscal, tempTableName));

			roundupRepository.dropTempTable(tempTableName);
		});

		return data;
	}

	@Override
	public List<DistributorViewMaxDatesModel> getDistributorViewMaxDates(RoundupReportFilter filter) {
		return roundupRepository.getDistributorViewMaxDates(filter);
	}

	@Override
	public List<DistributorViewMaxDatesModel> getDistributorViewMaxDates(RoundupReportFilter filter, String aggBUIds) {
		return roundupAggBUsRepository.getDistributorViewMaxDates(filter, aggBUIds);
	}

	@Override
	public Map<String, String> getMaxDatesWithKey(RoundupReportFilter filter) {

		//TODO: Forced to used Transaction here due to temp table usage - need to shift to CTE
		Map<String, String> resultsMap = transactionHandler.runInTransaction(() -> roundupRepository.getMaxDatesWithKey(filter));

		Map<String, String> responseMap = new HashMap<>();

		responseMap.put("monthly", resultsMap.getOrDefault("MAX_DATE_MONTHLY", null));
		responseMap.put("weekly", resultsMap.getOrDefault("MAX_DATE_WEEKLY", null));

		return responseMap;
	}

	@Override
	public String generateExportByFilter(RoundupReportFilter filter) {

		transformFilterDatesForSum(filter, Boolean.FALSE);

		ObjectMapper objectMapper = new ObjectMapper();
		String filterJson = "";
		try {
			filterJson = objectMapper.writeValueAsString(filter);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}

		ByteBuffer result = invokeLambda(exportLambdaSingleBU, filterJson);

		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
		String fileUrl;
		try {
			fileUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8);
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}
		return fileUrl.replace("\"", "");
	}

	private List<CurrentVsPreviousModel> generateYoyOrPopMonthly(
			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsForMonthly,
			LocalDate runningIntervalStart, int monthSpan, Versus versus) {

		List<CurrentVsPreviousModel> results = new ArrayList<>();

		for (int month = 0; month < monthSpan; month++) {

			LocalDate dateCurrent = runningIntervalStart.minusMonths(month);
			LocalDate datePrevious = dateCurrent.minusMonths(1L);

			CurrentVsPreviousModel current = new CurrentVsPreviousModel(currentVsPreviousModelsForMonthly.getOrDefault(
					Pair.of(dateCurrent.getMonthValue(), dateCurrent.getYear()),
					new CurrentVsPreviousModel(Interval.MONTHLY, dateCurrent.getMonthValue(), dateCurrent.getYear())));

			current.setDay(1);

			CurrentVsPreviousModel previous = versus == Versus.YOY
					? currentVsPreviousModelsForMonthly.getOrDefault(
							Pair.of(dateCurrent.getMonthValue(), dateCurrent.getYear() - 1),
							new CurrentVsPreviousModel(Interval.MONTHLY, dateCurrent.getMonthValue(),
									dateCurrent.getYear() - 1))
					: currentVsPreviousModelsForMonthly.getOrDefault(
							Pair.of(datePrevious.getMonthValue(), datePrevious.getYear()), new CurrentVsPreviousModel(
									Interval.MONTHLY, datePrevious.getMonthValue(), datePrevious.getYear()));

			current.setPercentageChange(
					current.getCurrent() != null && previous.getCurrent() != null && previous.getCurrent() != 0
							? Math.round(((current.getCurrent() / previous.getCurrent() - 1) * 100) * 1.0) / 1.0
							: null);

			current.setPrevious(previous.getCurrent());

			if (versus == Versus.YOY && current.getCurrent() != null && previous.getCurrent() != null
					&& previous.getCurrent() > 0.0)
				current.setIya(Math.round(((current.getCurrent() / previous.getCurrent()) * 100) * 1.0) / 1.0);

			results.add(current);
		}

		return results;
	}

	private List<CurrentVsPreviousModel> generateYoyOrPopWeekly(
			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsForWeekly,
			LocalDate runningIntervalStart, int weekSpan, Versus versus) {

		List<CurrentVsPreviousModel> results = new ArrayList<>();

		WeekFields weekFields = WeekFields.of(DayOfWeek.SUNDAY, 4);

		for (int week = 0; week < weekSpan; week++) {

			LocalDate dateCurrent = runningIntervalStart.minusWeeks(week);
			LocalDate datePrevious = dateCurrent.minusWeeks(1L);

			CurrentVsPreviousModel current = new CurrentVsPreviousModel(currentVsPreviousModelsForWeekly.getOrDefault(
					Pair.of(dateCurrent.get(weekFields.weekOfWeekBasedYear()), dateCurrent.get(weekFields.weekBasedYear())),
					new CurrentVsPreviousModel(Interval.WEEKLY, dateCurrent.get(weekFields.weekOfWeekBasedYear()),
							dateCurrent.get(weekFields.weekBasedYear()))));

			current.setDay(dateCurrent.getDayOfMonth());
			current.setMonth(dateCurrent.getMonthValue());
			current.setYear(dateCurrent.getYear());

			boolean isPreviousYear53Weeks = dateCurrent.minusYears(1).get(weekFields.weekOfWeekBasedYear()) == 53;

			CurrentVsPreviousModel previous;

			if (versus == Versus.YOY) {
				previous = currentVsPreviousModelsForWeekly.getOrDefault(
						Pair.of(dateCurrent.get(weekFields.weekOfWeekBasedYear()) == 53 && !isPreviousYear53Weeks
								? 52 : dateCurrent.get(weekFields.weekOfWeekBasedYear()), dateCurrent.get(weekFields.weekBasedYear()) - 1),
						new CurrentVsPreviousModel(Interval.WEEKLY, dateCurrent.get(weekFields.weekOfWeekBasedYear()),
						dateCurrent.get(weekFields.weekBasedYear()) - 1));
			} else {
				previous = currentVsPreviousModelsForWeekly.getOrDefault(
						Pair.of(datePrevious.get(weekFields.weekOfWeekBasedYear()), datePrevious.get(weekFields.weekBasedYear())),
						new CurrentVsPreviousModel(Interval.WEEKLY, datePrevious.get(weekFields.weekOfWeekBasedYear()),
									datePrevious.get(weekFields.weekBasedYear())));
			}

			current.setPercentageChange(
					current.getCurrent() != null && previous.getCurrent() != null && previous.getCurrent() != 0
							? Math.round(((current.getCurrent() / previous.getCurrent() - 1) * 100) * 1.0) / 1.0
							: null);

			current.setPrevious(previous.getCurrent());

			if (versus == Versus.YOY && current.getCurrent() != null && previous.getCurrent() != null
					&& previous.getCurrent() > 0.0)
				current.setIya(Math.round(((current.getCurrent() / previous.getCurrent()) * 100) * 1.0) / 1.0);

			results.add(current);
		}

		return results;
	}

	private List<CurrentVsPreviousModel> generateYoyOrPopDaily(
			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsForDaily,
			LocalDate runningIntervalStart, int daySpan, Versus versus) {

		List<CurrentVsPreviousModel> results = new ArrayList<>();

		for (int day = 0; day < daySpan; day++) {

			LocalDate dateCurrent = runningIntervalStart.minusDays(day);
			LocalDate datePrevious = dateCurrent.minusDays(1L);

			CurrentVsPreviousModel current = new CurrentVsPreviousModel(currentVsPreviousModelsForDaily.getOrDefault(
					Pair.of(dateCurrent.getDayOfYear(), dateCurrent.getYear()),
					new CurrentVsPreviousModel(Interval.DAILY, dateCurrent.getDayOfYear(), dateCurrent.getYear())));

            		current.setDay(dateCurrent.getDayOfMonth());
            		current.setMonth(dateCurrent.getMonthValue());

			CurrentVsPreviousModel previous = versus == Versus.YOY ?
					currentVsPreviousModelsForDaily.getOrDefault(
							Pair.of(dateCurrent.minusYears(1).getDayOfYear(),
									dateCurrent.minusYears(1).getYear()
							),
							new CurrentVsPreviousModel(
									Interval.DAILY,
									dateCurrent.minusYears(1).getDayOfYear(),
									dateCurrent.minusYears(1).getYear()
							)
					)
                    	: currentVsPreviousModelsForDaily.getOrDefault(
								Pair.of(datePrevious.getDayOfYear(),
										datePrevious.getYear()),
                    	new CurrentVsPreviousModel(
								Interval.DAILY,
								(dateCurrent.isLeapYear() && dateCurrent.getDayOfYear() <= 59) ?
										dateCurrent.getDayOfYear() : dateCurrent.getDayOfYear() - 1,
								datePrevious.getYear()));


			current.setPercentageChange(
					current.getCurrent() != null && previous.getCurrent() != null && previous.getCurrent() != 0
							? Math.round(((current.getCurrent() / previous.getCurrent() - 1) * 100) * 1.0) / 1.0
							: null);

			current.setPrevious(previous.getCurrent());

			if (versus == Versus.YOY && current.getCurrent() != null && previous.getCurrent() != null
					&& previous.getCurrent() > 0.0)
				current.setIya(Math.round(((current.getCurrent() / previous.getCurrent()) * 100) * 1.0) / 1.0);

			results.add(current);
		}

		return results;
	}

	private List<CurrentVsPreviousModel> generateYoyOrPopHourly(
			Map<Pair<Pair<Integer, Integer>, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsForHourly,
			LocalDate runningIntervalStart, int daySpan, Versus versus) {

		List<CurrentVsPreviousModel> results = new ArrayList<>();
		runningIntervalStart = runningIntervalStart.plus(1, ChronoUnit.DAYS);

		for (int day = 0; day < daySpan; day++) {

			for (int hour = 0; hour < 24; hour++) {
				LocalDateTime dateCurrent = runningIntervalStart.atStartOfDay().minus(day, ChronoUnit.DAYS).minus(hour, ChronoUnit.HOURS);
				LocalDateTime datePrevious = dateCurrent.minus(1L, ChronoUnit.HOURS);

				CurrentVsPreviousModel current = new CurrentVsPreviousModel(
						currentVsPreviousModelsForHourly.getOrDefault(
								Pair.of(Pair.of(dateCurrent.getDayOfYear(), dateCurrent.getHour()), dateCurrent.getYear()),
								new CurrentVsPreviousModel(Interval.DAILY, dateCurrent.getDayOfYear(), dateCurrent.getYear())
						)
				);
				current.setDay(dateCurrent.getDayOfMonth());
				current.setMonth(dateCurrent.getMonthValue());
				current.setHour(dateCurrent.getHour());
				current.setIsRealTimeSalesData(Boolean.TRUE);

				CurrentVsPreviousModel previous = versus == Versus.YOY
						? currentVsPreviousModelsForHourly.getOrDefault(
								Pair.of(Pair.of(dateCurrent.getHour(), dateCurrent.minusYears(1).getDayOfYear()), dateCurrent.minusYears(1).getYear()),
								new CurrentVsPreviousModel(Interval.DAILY, dateCurrent.minusYears(1).getDayOfYear(), dateCurrent.minusYears(1).getYear()))
						: currentVsPreviousModelsForHourly.getOrDefault(
								Pair.of(Pair.of(datePrevious.getDayOfYear(), datePrevious.getHour()),datePrevious.getYear()),
								new CurrentVsPreviousModel(Interval.DAILY, (isLeapYear(dateCurrent.getYear()) && dateCurrent.getDayOfYear() <= 59) ? dateCurrent.getDayOfYear() : dateCurrent.getDayOfYear() - 1, datePrevious.getYear()));


				current.setPercentageChange(
						current.getCurrent() != null && previous.getCurrent() != null && previous.getCurrent() != 0
								? Math.round(((current.getCurrent() / previous.getCurrent() - 1) * 100) * 1.0) / 1.0
								: null);

				current.setPrevious(previous.getCurrent());

				if (versus == Versus.YOY && current.getCurrent() != null && previous.getCurrent() != null
						&& previous.getCurrent() > 0.0)
					current.setIya(Math.round(((current.getCurrent() / previous.getCurrent()) * 100) * 1.0) / 1.0);

				results.add(current);
			}
		}

		return results;
	}

	private boolean isLeapYear(int year) {
		return IsoChronology.INSTANCE.isLeapYear(year);
	}

	private Pair<List<CurrentVsPreviousModel>, List<CurrentVsPreviousModel>> getYoyPopDataForUnitSpan(
			RoundupReportFilter filter, String tempTableName, Boolean isAggBUsFlow, String authToken) {

		LocalDate tempDate;
		LocalDate startDate;
		LocalDate endDate;
		LocalDate lastYearStartDate;
		LocalDate lastYearEndDate;

		List<CurrentVsPreviousModel> resultsYoy = null;
		List<CurrentVsPreviousModel> resultsPop = null;
		String targetCurrency = StringUtils.EMPTY;
		Map<Pair<Integer, Integer>, Integer> dateCount = new HashMap<>();

		switch (filter.getInterval()) {

		case MONTHLY:

			tempDate = getNormalizedStartDate(filter.getMaxMonthlyDate(), filter.getInterval());
			startDate = tempDate.minusMonths(5).withDayOfMonth(1);
			endDate = tempDate;
			lastYearStartDate = startDate.minusYears(1).withDayOfMonth(1);
			lastYearEndDate = endDate.withDayOfMonth(1).minusYears(1);
			lastYearEndDate = lastYearEndDate.withDayOfMonth(lastYearEndDate.lengthOfMonth());

			filter.setStartDate(startDate.toString());
			filter.setEndDate(endDate.toString());
			filter.setLastYearStartDate(lastYearStartDate.toString());
			filter.setLastYearEndDate(lastYearEndDate.toString());

			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsForMonthly = new HashMap<>();
			List<CurrentVsPreviousModel> yoyAndPopData;
			if (isAggBUsFlow) {
				yoyAndPopData = roundupAggBUsRepository
						.getReportMetricsForCurrentVsLast((RoundupReportFilter) filter.normalize(), tempTableName);
				// Convert currency values to requested currency
				targetCurrency = filter.getCurrencyCode();
				CurrencyConverter.convertCurrency(countryClient, currencyExchangeClient, targetCurrency, yoyAndPopData, authToken);

				if(filter.getReportingMetric() == ReportingMetric.SHIPPED_UNITS ||
						filter.getReportingMetric() == ReportingMetric.ORDERED_UNITS)
				{
					yoyAndPopData.stream()
							.forEach(vObj -> {
										vObj.setCurrent(vObj.getUnits());
									}
							);
				}

				yoyAndPopData.forEach(x ->
				{
					CurrentVsPreviousModel currentVsPreviousModel = currentVsPreviousModelsForMonthly.get(Pair.of(x.getMonth(), x.getYear()));
					if(currentVsPreviousModel!=null)
					{
						currentVsPreviousModel = currentVsPreviousModel.add(x);
						currentVsPreviousModelsForMonthly.replace(Pair.of(x.getMonth(), x.getYear()),currentVsPreviousModel);
					}
					else {
						currentVsPreviousModelsForMonthly.putIfAbsent(Pair.of(x.getMonth(), x.getYear()), x);
					}
				});

				yoyAndPopData.forEach(x ->
				{
					Integer count = dateCount.get(Pair.of(x.getMonth(), x.getYear()));
					if(count!=null && x.getAverageSellingPrice() !=null)
					{
						if(x.getAverageSellingPrice()!=null) {
							count++;
						}
						dateCount.replace(Pair.of(x.getMonth(), x.getYear()),count);
					}
					else {
						if(x.getAverageSellingPrice()!=null) {
							dateCount.putIfAbsent(Pair.of(x.getMonth(), x.getYear()), 1);
						}
					}
				});

				currentVsPreviousModelsForMonthly.forEach((k,v) ->
				{
					Integer count = dateCount.get(k);
					if(count!=null && v.getAverageSellingPrice() !=null) {
						v.setAverageSellingPrice((v.getAverageSellingPrice() / count));
						currentVsPreviousModelsForMonthly.replace(k, v);
					}
				});

			} else {
				roundupRepository
						.getReportMetricsForCurrentVsLast((RoundupReportFilter) filter.normalize(), tempTableName)
						.forEach(x -> currentVsPreviousModelsForMonthly.putIfAbsent(Pair.of(x.getMonth(), x.getYear()),
								x));
			}

			resultsYoy = generateYoyOrPopMonthly(currentVsPreviousModelsForMonthly, endDate.withDayOfMonth(1), 6,
					Versus.YOY);
			resultsPop = generateYoyOrPopMonthly(currentVsPreviousModelsForMonthly, endDate.withDayOfMonth(1), 6,
					Versus.POP);

			break;

		case WEEKLY:

			WeekFields weekFields = WeekFields.of(DayOfWeek.SUNDAY, 4);
			tempDate = getNormalizedStartDate(filter.getMaxWeeklyDate(), filter.getInterval());
			startDate = tempDate.with(weekFields.dayOfWeek(), 1L).minusWeeks(12);
			endDate = tempDate;

			int currentStartWeek = startDate.with(weekFields.dayOfWeek(), 1L).get(weekFields.weekOfWeekBasedYear());

			lastYearStartDate = LocalDate.of(startDate.getYear(), startDate.getMonth().getValue(),
					startDate.getDayOfMonth());

			do {
				lastYearStartDate = lastYearStartDate.minusWeeks(1);
			} while (lastYearStartDate.get(weekFields.weekOfWeekBasedYear()) != currentStartWeek);

			lastYearEndDate = lastYearStartDate.plusDays(ChronoUnit.DAYS.between(startDate, endDate));

			filter.setLastYearStartDate(lastYearStartDate.toString());
			filter.setLastYearEndDate(lastYearEndDate.toString());

			filter.setStartDate(startDate.toString());
			filter.setEndDate(endDate.toString());

			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsForWeekly = new HashMap<>();

			if (isAggBUsFlow) {
				yoyAndPopData = roundupAggBUsRepository
						.getReportMetricsForCurrentVsLast((RoundupReportFilter) filter.normalize(), tempTableName);

				targetCurrency = filter.getCurrencyCode();
				CurrencyConverter.convertCurrency(countryClient, currencyExchangeClient, targetCurrency, yoyAndPopData, authToken);

				if(filter.getReportingMetric() == ReportingMetric.SHIPPED_UNITS ||
						filter.getReportingMetric() == ReportingMetric.ORDERED_UNITS)
				{
					yoyAndPopData.stream()
							.forEach(vObj -> {
										vObj.setCurrent(vObj.getUnits());
									}
							);
				}

				yoyAndPopData.forEach(x ->
				{
					CurrentVsPreviousModel currentVsPreviousModel = currentVsPreviousModelsForWeekly.get(Pair.of(x.getWeek(), x.getYear()));
					if(currentVsPreviousModel!=null)
					{
						currentVsPreviousModel = currentVsPreviousModel.add(x);
						currentVsPreviousModelsForWeekly.replace(Pair.of(x.getWeek(), x.getYear()),currentVsPreviousModel);
					}
					else {
						currentVsPreviousModelsForWeekly.putIfAbsent(Pair.of(x.getWeek(), x.getYear()), x);
					}
				});

				yoyAndPopData.forEach(x ->
				{
					Integer count = dateCount.get(Pair.of(x.getWeek(), x.getYear()));
					if(count!=null && x.getAverageSellingPrice() !=null)
					{
						if(x.getAverageSellingPrice()!=null) {
							count++;
						}
						dateCount.replace(Pair.of(x.getWeek(), x.getYear()),count);
					}
					else {
						if(x.getAverageSellingPrice()!=null) {
							dateCount.putIfAbsent(Pair.of(x.getWeek(), x.getYear()), 1);
						}
					}
				});

				currentVsPreviousModelsForWeekly.forEach((k,v) ->
				{
					Integer count = dateCount.get(k);
					if(count!=null && v.getAverageSellingPrice() !=null) {
						v.setAverageSellingPrice((v.getAverageSellingPrice() / count));
						currentVsPreviousModelsForWeekly.replace(k, v);
					}
				});

			} else {
				roundupRepository
						.getReportMetricsForCurrentVsLast((RoundupReportFilter) filter.normalize(), tempTableName)
						.forEach(x -> currentVsPreviousModelsForWeekly.putIfAbsent(Pair.of(x.getWeek(), x.getYear()),
								x));
			}

			resultsYoy = generateYoyOrPopWeekly(currentVsPreviousModelsForWeekly,
					endDate.with(weekFields.dayOfWeek(), 1L), 13, Versus.YOY);
			resultsPop = generateYoyOrPopWeekly(currentVsPreviousModelsForWeekly,
					endDate.with(weekFields.dayOfWeek(), 1L), 13, Versus.POP);

			break;

		case DAILY:

			tempDate = getNormalizedStartDate(filter.getMaxDailyDate(), filter.getInterval());
			startDate = tempDate.minusDays(13L);
			endDate = tempDate;
			lastYearStartDate = startDate.minusYears(1L);
			lastYearEndDate = endDate.minusYears(1L);

			filter.setLastYearStartDate(lastYearStartDate.toString());
			filter.setLastYearEndDate(lastYearEndDate.toString());

			filter.setStartDate(startDate.toString());
			filter.setEndDate(endDate.toString());

			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsForDaily = new HashMap<>();

			if (isAggBUsFlow) {
				 yoyAndPopData = roundupAggBUsRepository
						.getReportMetricsForCurrentVsLast((RoundupReportFilter) filter.normalize(), tempTableName);

				targetCurrency = filter.getCurrencyCode();
				CurrencyConverter.convertCurrency(countryClient, currencyExchangeClient, targetCurrency, yoyAndPopData, authToken);

				if(filter.getReportingMetric() == ReportingMetric.SHIPPED_UNITS ||
						filter.getReportingMetric() == ReportingMetric.ORDERED_UNITS)
				{
					yoyAndPopData.stream()
							.forEach(vObj -> {
										vObj.setCurrent(vObj.getUnits());
									}
							);
				}

				yoyAndPopData.forEach(x ->
				{
					CurrentVsPreviousModel currentVsPreviousModel = currentVsPreviousModelsForDaily.get(Pair.of(x.getDay(), x.getYear()));
					if(currentVsPreviousModel!=null)
					{
						currentVsPreviousModel = currentVsPreviousModel.add(x);
						currentVsPreviousModelsForDaily.replace(Pair.of(x.getDay(), x.getYear()),currentVsPreviousModel);
					}
					else {
						currentVsPreviousModelsForDaily.putIfAbsent(Pair.of(x.getDay(), x.getYear()), x);
					}
				});

				yoyAndPopData.forEach(x ->
				{
					Integer count = dateCount.get(Pair.of(x.getDay(), x.getYear()));
					if(count!=null && x.getAverageSellingPrice() !=null)
					{
						if(x.getAverageSellingPrice()!=null) {
							count++;
						}
						dateCount.replace(Pair.of(x.getDay(), x.getYear()),count);
					}
					else {
						if(x.getAverageSellingPrice()!=null) {
							dateCount.putIfAbsent(Pair.of(x.getDay(), x.getYear()), 1);
						}
					}
				});

				currentVsPreviousModelsForDaily.forEach((k,v) ->
				{
					Integer count = dateCount.get(k);
					if(count!=null && v.getAverageSellingPrice() !=null) {
						v.setAverageSellingPrice((v.getAverageSellingPrice() / count));
						currentVsPreviousModelsForDaily.replace(k, v);
					}
				});

			} else {
				roundupRepository
						.getReportMetricsForCurrentVsLast((RoundupReportFilter) filter.normalize(), tempTableName)
						.forEach(x -> currentVsPreviousModelsForDaily.putIfAbsent(Pair.of(x.getDay(), x.getYear()), x));
			}

			resultsYoy = generateYoyOrPopDaily(currentVsPreviousModelsForDaily, endDate, 14, Versus.YOY);
			resultsPop = generateYoyOrPopDaily(currentVsPreviousModelsForDaily, endDate, 14, Versus.POP);

			break;
		}

		return Pair.of(resultsYoy, resultsPop);
	}

	private Pair<CurrentVsPreviousModel, CurrentVsPreviousModel> generateTilesData(
			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsMap,
			ClientAccountCategory clientAccountCategory, Interval interval, int span, LocalDate currentStart,
			LocalDate previousStart, LocalDate lastStart) {

		Double aggMetricCurrent = 0.0;
		Double aggRevenueCurrent = 0.0;
		Double aggUnitsCurrent = 0.0;
		Double aggAspCurrent = 0.0;

		Double aggMetricPrevious = 0.0;
		Double aggRevenuePrevious = 0.0;
		Double aggUnitsPrevious = 0.0;
		Double aggAspPrevious = 0.0;

		Double aggMetricLast = 0.0;
		Double aggRevenueLast = 0.0;
		Double aggUnitsLast = 0.0;
		Double aggAspLast = 0.0;

		WeekFields weekFields = WeekFields.of(DayOfWeek.SUNDAY, 4);

		for (int i = 0; i < span; i++) {

			Pair<Integer, Integer> keyCurrent = interval == Interval.MONTHLY
					? Pair.of(currentStart.getMonthValue(), currentStart.getYear())
					: interval == Interval.WEEKLY
							? Pair.of(currentStart.get(weekFields.weekOfWeekBasedYear()), currentStart.get(weekFields.weekBasedYear()))
							: Pair.of(currentStart.getDayOfYear(), currentStart.getYear());

			CurrentVsPreviousModel modelCurrent = currentVsPreviousModelsMap.getOrDefault(keyCurrent,
					new CurrentVsPreviousModel((Double) null));

			if (modelCurrent.getCurrent() != null)
				aggMetricCurrent += modelCurrent.getCurrent();
			if (modelCurrent.getRevenue() != null)
				aggRevenueCurrent += modelCurrent.getRevenue();
			if (modelCurrent.getUnits() != null)
				aggUnitsCurrent += modelCurrent.getUnits();
			if (modelCurrent.getAverageSellingPrice() != null)
				aggAspCurrent += modelCurrent.getAverageSellingPrice();

			Pair<Integer, Integer> keyPrevious = interval == Interval.MONTHLY
					? Pair.of(previousStart.getMonthValue(), previousStart.getYear())
					: interval == Interval.WEEKLY
							? Pair.of(previousStart.get(weekFields.weekOfWeekBasedYear()), previousStart.get(weekFields.weekBasedYear()))
							: Pair.of(previousStart.getDayOfYear(), previousStart.getYear());

			CurrentVsPreviousModel modelPrevious = currentVsPreviousModelsMap.getOrDefault(keyPrevious,
					new CurrentVsPreviousModel((Double) null));

			if (modelPrevious.getCurrent() != null)
				aggMetricPrevious += modelPrevious.getCurrent();
			if (modelPrevious.getRevenue() != null)
				aggRevenuePrevious += modelPrevious.getRevenue();
			if (modelPrevious.getUnits() != null)
				aggUnitsPrevious += modelPrevious.getUnits();
			if (modelPrevious.getAverageSellingPrice() != null)
				aggAspPrevious += modelPrevious.getAverageSellingPrice();

			Pair<Integer, Integer> keyLast = interval == Interval.MONTHLY
					? Pair.of(lastStart.getMonthValue(), lastStart.getYear())
					: interval == Interval.WEEKLY ? Pair.of(lastStart.get(weekFields.weekOfWeekBasedYear()), lastStart.get(weekFields.weekBasedYear()))
							: Pair.of(lastStart.getDayOfYear(), lastStart.getYear());

			CurrentVsPreviousModel modelLast = currentVsPreviousModelsMap.getOrDefault(keyLast,
					new CurrentVsPreviousModel((Double) null));

			if (modelLast.getCurrent() != null)
				aggMetricLast += modelLast.getCurrent();
			if (modelLast.getRevenue() != null)
				aggRevenueLast += modelLast.getRevenue();
			if (modelLast.getUnits() != null)
				aggUnitsLast += modelLast.getUnits();
			if (modelLast.getAverageSellingPrice() != null)
				aggAspLast += modelLast.getAverageSellingPrice();

			currentStart = interval == Interval.WEEKLY ? currentStart.plusWeeks(1)
					: interval == Interval.MONTHLY ? currentStart.plusMonths(1) : currentStart.plusDays(1);
			previousStart = interval == Interval.WEEKLY ? previousStart.plusWeeks(1)
					: interval == Interval.MONTHLY ? previousStart.plusMonths(1) : previousStart.plusDays(1);
			lastStart = interval == Interval.WEEKLY ? lastStart.plusWeeks(1)
					: interval == Interval.MONTHLY ? lastStart.plusMonths(1) : lastStart.plusDays(1);
		}

		aggAspCurrent = aggAspCurrent == 0.0 ? null : Math.round((aggAspCurrent / span) * 100.0) / 100.0;
		aggAspPrevious = aggAspPrevious == 0.0 ? null : Math.round((aggAspPrevious / span) * 100.0) / 100.0;
		aggAspLast = aggAspLast == 0.0 ? null : Math.round((aggAspLast / span) * 100.0) / 100.0;

		CurrentVsPreviousModel metricResult = new CurrentVsPreviousModel();
		metricResult.setCurrent(aggMetricCurrent == 0.0 ? null : aggMetricCurrent);
		metricResult.setPrevious(aggMetricPrevious == 0.0 ? null : aggMetricPrevious);
		metricResult.setLast(aggMetricLast == 0.0 ? null : aggMetricLast);

		if (metricResult.getCurrent() != null && metricResult.getLast() != null && metricResult.getLast() > 0.0)
			metricResult.setIya(Math.round(((metricResult.getCurrent() / metricResult.getLast()) * 100) * 1.0) / 1.0);

		CurrentVsPreviousModel aspResult = new CurrentVsPreviousModel();

		if (clientAccountCategory == ClientAccountCategory.PREMIUM) {
			aspResult.setCurrent(aggUnitsCurrent != 0 && aggRevenueCurrent != 0.0
					? Math.round((aggRevenueCurrent / aggUnitsCurrent) * 100.0) / 100.0
					: null);
			aspResult.setPrevious(aggUnitsPrevious != 0 && aggRevenuePrevious != 0.0
					? Math.round((aggRevenuePrevious / aggUnitsPrevious) * 100.0) / 100.0
					: null);
			aspResult.setLast(aggUnitsLast != 0 && aggRevenueLast != 0.0
					? Math.round((aggRevenueLast / aggUnitsLast) * 100.0) / 100.0
					: null);
		} else if (clientAccountCategory == ClientAccountCategory.BASIC) {
			aspResult.setCurrent(aggAspCurrent);
			aspResult.setPrevious(aggAspPrevious);
			aspResult.setLast(aggAspLast);
		} else if (clientAccountCategory == ClientAccountCategory.HYBRID) {
			aspResult.setCurrent(aggAspCurrent);
			aspResult.setPrevious(aggAspPrevious);
			aspResult.setLast(aggAspLast);
		}

		if (aspResult.getCurrent() != null && aspResult.getLast() != null && aspResult.getLast() > 0.0)
			aspResult.setIya(Math.round(((aspResult.getCurrent() / aspResult.getLast()) * 100) * 1.0) / 1.0);

		return Pair.of(metricResult, aspResult);
	}

	private Pair<CurrentVsPreviousModel, CurrentVsPreviousModel> generateTilesDataHourly(
			Map<Pair<Pair<Integer, Integer>, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsMap,
			ClientAccountCategory clientAccountCategory, Interval interval, int span, LocalDate currentStart,
			LocalDate previousStart, LocalDate lastStart) {

		Double aggMetricCurrent = 0.0;
		Double aggRevenueCurrent = 0.0;
		Double aggUnitsCurrent = 0.0;
		Double aggAspCurrent = 0.0;

		Double aggMetricPrevious = 0.0;
		Double aggRevenuePrevious = 0.0;
		Double aggUnitsPrevious = 0.0;
		Double aggAspPrevious = 0.0;

		Double aggMetricLast = 0.0;
		Double aggRevenueLast = 0.0;
		Double aggUnitsLast = 0.0;
		Double aggAspLast = 0.0;

		WeekFields weekFields = WeekFields.of(DayOfWeek.SUNDAY, 4);

		for (int i = 0; i < span; i++) {
			for (int hour = 0; hour < 24; hour++) {
				Pair<Pair<Integer, Integer>, Integer> keyCurrent = Pair.of(Pair.of(currentStart.getDayOfYear(), hour), currentStart.getYear());

				CurrentVsPreviousModel modelCurrent = currentVsPreviousModelsMap.getOrDefault(keyCurrent,
						new CurrentVsPreviousModel((Double) null));

				if (modelCurrent.getCurrent() != null)
					aggMetricCurrent += modelCurrent.getCurrent();
				if (modelCurrent.getRevenue() != null)
					aggRevenueCurrent += modelCurrent.getRevenue();
				if (modelCurrent.getUnits() != null)
					aggUnitsCurrent += modelCurrent.getUnits();
				if (modelCurrent.getAverageSellingPrice() != null)
					aggAspCurrent += modelCurrent.getAverageSellingPrice();

				Pair<Pair<Integer, Integer>, Integer> keyPrevious = Pair.of(Pair.of(previousStart.getDayOfYear(), hour), previousStart.getYear());

				CurrentVsPreviousModel modelPrevious = currentVsPreviousModelsMap.getOrDefault(keyPrevious,
						new CurrentVsPreviousModel((Double) null));

				if (modelPrevious.getCurrent() != null)
					aggMetricPrevious += modelPrevious.getCurrent();
				if (modelPrevious.getRevenue() != null)
					aggRevenuePrevious += modelPrevious.getRevenue();
				if (modelPrevious.getUnits() != null)
					aggUnitsPrevious += modelPrevious.getUnits();
				if (modelPrevious.getAverageSellingPrice() != null)
					aggAspPrevious += modelPrevious.getAverageSellingPrice();

				Pair<Pair<Integer, Integer>, Integer> keyLast = Pair.of(Pair.of(lastStart.getDayOfYear(), hour), lastStart.getYear());

				CurrentVsPreviousModel modelLast = currentVsPreviousModelsMap.getOrDefault(keyLast,
						new CurrentVsPreviousModel((Double) null));

				if (modelLast.getCurrent() != null)
					aggMetricLast += modelLast.getCurrent();
				if (modelLast.getRevenue() != null)
					aggRevenueLast += modelLast.getRevenue();
				if (modelLast.getUnits() != null)
					aggUnitsLast += modelLast.getUnits();
				if (modelLast.getAverageSellingPrice() != null)
					aggAspLast += modelLast.getAverageSellingPrice();
			}

			currentStart = currentStart.plusDays(1);
			previousStart = previousStart.plusDays(1);
			lastStart = lastStart.plusDays(1);
		}

		aggAspCurrent = aggAspCurrent == 0.0 ? null : Math.round((aggAspCurrent / span) * 100.0) / 100.0;
		aggAspPrevious = aggAspPrevious == 0.0 ? null : Math.round((aggAspPrevious / span) * 100.0) / 100.0;
		aggAspLast = aggAspLast == 0.0 ? null : Math.round((aggAspLast / span) * 100.0) / 100.0;

		CurrentVsPreviousModel metricResult = new CurrentVsPreviousModel();
		metricResult.setCurrent(aggMetricCurrent == 0.0 ? null : aggMetricCurrent);
		metricResult.setPrevious(aggMetricPrevious == 0.0 ? null : aggMetricPrevious);
		metricResult.setLast(aggMetricLast == 0.0 ? null : aggMetricLast);

		if (metricResult.getCurrent() != null && metricResult.getLast() != null && metricResult.getLast() > 0.0)
			metricResult.setIya(Math.round(((metricResult.getCurrent() / metricResult.getLast()) * 100) * 1.0) / 1.0);

		CurrentVsPreviousModel aspResult = new CurrentVsPreviousModel();

		if (clientAccountCategory == ClientAccountCategory.PREMIUM) {
			aspResult.setCurrent(aggUnitsCurrent != 0 && aggRevenueCurrent != 0.0
					? Math.round((aggRevenueCurrent / aggUnitsCurrent) * 100.0) / 100.0
					: null);
			aspResult.setPrevious(aggUnitsPrevious != 0 && aggRevenuePrevious != 0.0
					? Math.round((aggRevenuePrevious / aggUnitsPrevious) * 100.0) / 100.0
					: null);
			aspResult.setLast(aggUnitsLast != 0 && aggRevenueLast != 0.0
					? Math.round((aggRevenueLast / aggUnitsLast) * 100.0) / 100.0
					: null);
		} else if (clientAccountCategory == ClientAccountCategory.BASIC) {
			aspResult.setCurrent(aggAspCurrent);
			aspResult.setPrevious(aggAspPrevious);
			aspResult.setLast(aggAspLast);
		} else if (clientAccountCategory == ClientAccountCategory.HYBRID) {
			aspResult.setCurrent(aggAspCurrent);
			aspResult.setPrevious(aggAspPrevious);
			aspResult.setLast(aggAspLast);
		}

		if (aspResult.getCurrent() != null && aspResult.getLast() != null && aspResult.getLast() > 0.0)
			aspResult.setIya(Math.round(((aspResult.getCurrent() / aspResult.getLast()) * 100) * 1.0) / 1.0);

		return Pair.of(metricResult, aspResult);
	}

	/**
	 * Returns an Object array (size 4) comprising of yoyResult, popResult,
	 * metricResult, aspResult respectively
	 */
	private Object[] getReportMetricsForTilesSum(RoundupReportFilter filter, String tempTableName) {

		LocalDate startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval());
		LocalDate endDate = getNormalizedEndDate(filter.getEndDate(), filter.getInterval());
		LocalDate previousPeriodStartDate;
		LocalDate lastYearStartDate;
		CurrentVsPreviousModel metricResult = null;
		CurrentVsPreviousModel aspResult = null;
		List<CurrentVsPreviousModel> yoyResult = null;
		List<CurrentVsPreviousModel> popResult = null;

		int weekSpan = (int) (ChronoUnit.DAYS.between(startDate, endDate) + 1) / 7;
		int monthSpan = (int) ChronoUnit.MONTHS.between(startDate, endDate) + 1;
		int daySpan = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;

		transformFilterDatesForSum(filter, Boolean.TRUE);

		previousPeriodStartDate = getNormalizedStartDate(filter.getPreviousPeriodStartDate(), filter.getInterval());
		lastYearStartDate = getNormalizedStartDate(filter.getLastYearStartDate(), filter.getInterval());

		switch (filter.getInterval()) {

		case WEEKLY:

			WeekFields weekFields = WeekFields.of(DayOfWeek.SUNDAY, 4);

			//Adding one extra week because if last year have one more week than the current week
			//then the last week of the selected date range does not map to last year respective week
			LocalDate lastYearEndDate = getNormalizedEndDate(filter.getLastYearEndDate(),filter.getInterval());

			lastYearEndDate = lastYearEndDate.plusWeeks(1);

			filter.setLastYearEndDate(lastYearEndDate.toString());

			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsForWeekly = new HashMap<>();

			roundupRepository.getReportMetricsForCurrentVsLast((RoundupReportFilter) filter.normalize(), tempTableName)
					.forEach(x -> currentVsPreviousModelsForWeekly.putIfAbsent(Pair.of(x.getWeek(), x.getYear()), x));

			yoyResult = generateYoyOrPopWeekly(currentVsPreviousModelsForWeekly,
					endDate.with(weekFields.dayOfWeek(), 1L), weekSpan, Versus.YOY);

			popResult = generateYoyOrPopWeekly(currentVsPreviousModelsForWeekly,
					endDate.with(weekFields.dayOfWeek(), 1L), weekSpan, Versus.POP);

			Pair<CurrentVsPreviousModel, CurrentVsPreviousModel> weeklyTilesData = generateTilesData(
					currentVsPreviousModelsForWeekly, filter.getClientCategory(), Interval.WEEKLY, weekSpan, startDate,
					previousPeriodStartDate, lastYearStartDate);

			metricResult = weeklyTilesData.getLeft();

			aspResult = weeklyTilesData.getRight();

			break;

		case MONTHLY:

			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsForMonthly = new HashMap<>();

			roundupRepository.getReportMetricsForCurrentVsLast((RoundupReportFilter) filter.normalize(), tempTableName)
					.forEach(x -> currentVsPreviousModelsForMonthly.putIfAbsent(Pair.of(x.getMonth(), x.getYear()), x));

			yoyResult = generateYoyOrPopMonthly(currentVsPreviousModelsForMonthly, endDate.withDayOfMonth(1), monthSpan,
					Versus.YOY);

			popResult = generateYoyOrPopMonthly(currentVsPreviousModelsForMonthly, endDate.withDayOfMonth(1), monthSpan,
					Versus.POP);

			Pair<CurrentVsPreviousModel, CurrentVsPreviousModel> monthlyTilesData = generateTilesData(
					currentVsPreviousModelsForMonthly, filter.getClientCategory(), Interval.MONTHLY, monthSpan,
					startDate, previousPeriodStartDate, lastYearStartDate);

			metricResult = monthlyTilesData.getLeft();

			aspResult = monthlyTilesData.getRight();

			break;

		case DAILY:

			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsForDaily = new HashMap<>();

			roundupRepository.getReportMetricsForCurrentVsLast((RoundupReportFilter) filter.normalize(), tempTableName)
					.forEach(x -> currentVsPreviousModelsForDaily.putIfAbsent(Pair.of(x.getDay(), x.getYear()), x));

			yoyResult = generateYoyOrPopDaily(currentVsPreviousModelsForDaily, endDate, daySpan, Versus.YOY);

			popResult = generateYoyOrPopDaily(currentVsPreviousModelsForDaily, endDate, daySpan, Versus.POP);

			Pair<CurrentVsPreviousModel, CurrentVsPreviousModel> dailyTilesData = generateTilesData(
					currentVsPreviousModelsForDaily, filter.getClientCategory(), Interval.DAILY, daySpan, startDate,
					previousPeriodStartDate, lastYearStartDate);

			metricResult = dailyTilesData.getLeft();

			aspResult = dailyTilesData.getRight();

			break;

		case HOURLY:

			Map<Pair<Pair<Integer, Integer>, Integer>, CurrentVsPreviousModel> currentVsPreviousModelsForHourly = new HashMap<>();

			roundupRepository.getReportMetricsForCurrentVsLast((RoundupReportFilter) filter.normalize(), tempTableName)
					.forEach(x -> currentVsPreviousModelsForHourly.putIfAbsent(Pair.of(Pair.of(x.getDay(), x.getHour()), x.getYear()), x));

			yoyResult = generateYoyOrPopHourly(currentVsPreviousModelsForHourly, endDate, daySpan, Versus.YOY);

			popResult = generateYoyOrPopHourly(currentVsPreviousModelsForHourly, endDate, daySpan, Versus.POP);

			Pair<CurrentVsPreviousModel, CurrentVsPreviousModel> hourlyTilesData = generateTilesDataHourly(
					currentVsPreviousModelsForHourly, filter.getClientCategory(), Interval.HOURLY, daySpan, startDate,
					previousPeriodStartDate, lastYearStartDate);

			metricResult = hourlyTilesData.getLeft();

			aspResult = hourlyTilesData.getRight();

			break;


			default:
			break;

		}

		return new Object[] { yoyResult, popResult, metricResult, aspResult };
	}

	private Pair<List<CurrentVsPreviousModel>, List<CurrentVsPreviousModel>> calculateYoyAndPopData(
			RoundupReportFilter filter, String tempTableName, String authToken) {

		LocalDate startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval());
		LocalDate endDate = getNormalizedEndDate(filter.getEndDate(), filter.getInterval());

		int weekSpan = (int) (ChronoUnit.DAYS.between(startDate, endDate) + 1) / 7;
		int monthSpan = (int) ChronoUnit.MONTHS.between(startDate, endDate) + 1;
		int daySpan = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;

		transformFilterDatesForSum(filter, Boolean.TRUE);

		if(filter.getInterval() == Interval.WEEKLY)
		{
			//Adding one extra week because if last year have one more week than the current week
			//then the last week of the selected date range does not map to last year respective week
			LocalDate lastYearEndDate = getNormalizedEndDate(filter.getLastYearEndDate(),filter.getInterval());

			lastYearEndDate = lastYearEndDate.plusWeeks(1);

			filter.setLastYearEndDate(lastYearEndDate.toString());
		}

		List<CurrentVsPreviousModel> yoyResult = null;
		List<CurrentVsPreviousModel> popResult = null;
		List<Triple<Integer, Integer, String>> removeDuplication = new ArrayList<>();
		List<CurrentVsPreviousModel> yoyAndPopDataCopy = new ArrayList<>();
		List<CurrentVsPreviousModel> yoyAndPopData = roundupAggBUsRepository
				.getReportMetricsForCurrentVsLast((RoundupReportFilter) filter.normalize(), tempTableName);

		// Convert currency values to requested currency
        final String targetCurrency = filter.getCurrencyCode();
        CurrencyConverter.convertCurrency(countryClient, currencyExchangeClient, targetCurrency, yoyAndPopData, authToken);

		if(filter.getReportingMetric() == ReportingMetric.SHIPPED_UNITS ||
				filter.getReportingMetric() == ReportingMetric.ORDERED_UNITS)
		{
			yoyAndPopData.stream()
					.forEach(vObj -> {
								vObj.setCurrent(vObj.getUnits());
							}
					);
		}

		Map<Pair<Integer, Integer>, Integer> dateCount = new HashMap<>();;

		switch (filter.getInterval()) {

		case WEEKLY:

			WeekFields weekFields = WeekFields.of(DayOfWeek.SUNDAY, 4);

			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousDataWeekly = new HashMap<>();

			yoyAndPopData.forEach(x ->{
				if(!removeDuplication.contains(Triple.of(x.getWeek(), x.getYear(), x.getCountry()))) {
					removeDuplication.add(Triple.of(x.getWeek(), x.getYear(), x.getCountry()));
					yoyAndPopDataCopy.add(x);
				}
			});

			yoyAndPopData = yoyAndPopDataCopy;

			yoyAndPopData.forEach(x ->
			{
				CurrentVsPreviousModel currentVsPreviousModel = currentVsPreviousDataWeekly.get(Pair.of(x.getWeek(), x.getYear()));
				if(currentVsPreviousModel!=null)
				{
					currentVsPreviousModel = currentVsPreviousModel.add(x);
					currentVsPreviousDataWeekly.replace(Pair.of(x.getWeek(), x.getYear()),currentVsPreviousModel);
				}
				else {
					currentVsPreviousDataWeekly.putIfAbsent(Pair.of(x.getWeek(), x.getYear()), x);
				}
			});

			yoyAndPopData.forEach(x ->
			{
				Integer count = dateCount.get(Pair.of(x.getWeek(), x.getYear()));
				if(count!=null && x.getAverageSellingPrice() !=null)
				{
					if(x.getAverageSellingPrice()!=null) {
						count++;
					}
					dateCount.replace(Pair.of(x.getWeek(), x.getYear()),count);
				}
				else {
					if(x.getAverageSellingPrice()!=null) {
						dateCount.putIfAbsent(Pair.of(x.getWeek(), x.getYear()), 1);
					}
				}
			});

			currentVsPreviousDataWeekly.forEach((k,v) ->
			{
				Integer count = dateCount.get(k);
				if(count!=null && v.getAverageSellingPrice() !=null) {
					v.setAverageSellingPrice((v.getAverageSellingPrice() / count));
					currentVsPreviousDataWeekly.replace(k, v);
				}
			});


			yoyResult = generateYoyOrPopWeekly(currentVsPreviousDataWeekly, endDate.with(weekFields.dayOfWeek(), 1L),
					weekSpan, Versus.YOY);

			popResult = generateYoyOrPopWeekly(currentVsPreviousDataWeekly, endDate.with(weekFields.dayOfWeek(), 1L),
					weekSpan, Versus.POP);

			break;

		case MONTHLY:

			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousDataMonthly = new HashMap<>();

			yoyAndPopData.forEach(x ->{
				if(!removeDuplication.contains(Triple.of(x.getMonth(), x.getYear(), x.getCountry()))) {
					removeDuplication.add(Triple.of(x.getMonth(), x.getYear(), x.getCountry()));
					yoyAndPopDataCopy.add(x);
				}
			});

			yoyAndPopData = yoyAndPopDataCopy;

			yoyAndPopData.forEach(x ->
					{
						CurrentVsPreviousModel currentVsPreviousModel = currentVsPreviousDataMonthly.get(Pair.of(x.getMonth(), x.getYear()));

							if (currentVsPreviousModel != null) {

								currentVsPreviousModel = currentVsPreviousModel.add(x);
								currentVsPreviousDataMonthly.replace(Pair.of(x.getMonth(), x.getYear()), currentVsPreviousModel);
							} else {
								currentVsPreviousDataMonthly.putIfAbsent(Pair.of(x.getMonth(), x.getYear()), x);
							}
					}

			);

			yoyAndPopData.forEach(x ->
			{
				Integer count = dateCount.get(Pair.of(x.getMonth(), x.getYear()));
				if(count!=null && x.getAverageSellingPrice() !=null)
				{
					if(x.getAverageSellingPrice()!=null) {
						count++;
					}
					dateCount.replace(Pair.of(x.getMonth(), x.getYear()),count);
				}
				else {
					if(x.getAverageSellingPrice()!=null) {
						dateCount.putIfAbsent(Pair.of(x.getMonth(), x.getYear()), 1);
					}
				}
			});

			currentVsPreviousDataMonthly.forEach((k,v) ->
			{
				Integer count = dateCount.get(k);
				if(count!=null && v.getAverageSellingPrice() !=null) {
					v.setAverageSellingPrice((v.getAverageSellingPrice() / count));
					currentVsPreviousDataMonthly.replace(k, v);
				}
			});

			yoyResult = generateYoyOrPopMonthly(currentVsPreviousDataMonthly, endDate.withDayOfMonth(1), monthSpan,
					Versus.YOY);

			popResult = generateYoyOrPopMonthly(currentVsPreviousDataMonthly, endDate.withDayOfMonth(1), monthSpan,
					Versus.POP);

			break;

		case DAILY:

			Map<Pair<Integer, Integer>, CurrentVsPreviousModel> currentVsPreviousDataDaily = new HashMap<>();
			yoyAndPopData.forEach(x ->{
				if(!removeDuplication.contains(Triple.of(x.getDay(), x.getYear(), x.getCountry()))) {
					removeDuplication.add(Triple.of(x.getDay(), x.getYear(), x.getCountry()));
					yoyAndPopDataCopy.add(x);
				}
			});

			yoyAndPopData = yoyAndPopDataCopy;

			yoyAndPopData.forEach(x ->
			{
				CurrentVsPreviousModel currentVsPreviousModel = currentVsPreviousDataDaily.get(Pair.of(x.getDay(), x.getYear()));
				if(currentVsPreviousModel!=null)
				{
					currentVsPreviousModel = currentVsPreviousModel.add(x);
					currentVsPreviousDataDaily.replace(Pair.of(x.getDay(), x.getYear()),currentVsPreviousModel);
				}
				else {
					currentVsPreviousDataDaily.putIfAbsent(Pair.of(x.getDay(), x.getYear()), x);
				}
			});

			yoyAndPopData.forEach(x ->
			{
				Integer count = dateCount.get(Pair.of(x.getDay(), x.getYear()));
				if(count!=null && x.getAverageSellingPrice() !=null)
				{
					if(x.getAverageSellingPrice()!=null) {
						count++;
					}
					dateCount.replace(Pair.of(x.getDay(), x.getYear()),count);
				}
				else {
					if(x.getAverageSellingPrice()!=null) {
						dateCount.putIfAbsent(Pair.of(x.getDay(), x.getYear()), 1);
					}
				}
			});

			currentVsPreviousDataDaily.forEach((k,v) ->
			{
				Integer count = dateCount.get(k);
				if(count!=null && v.getAverageSellingPrice() !=null) {
					v.setAverageSellingPrice((v.getAverageSellingPrice() / count));
					currentVsPreviousDataDaily.replace(k, v);
				}
			});

			yoyResult = generateYoyOrPopDaily(currentVsPreviousDataDaily, endDate, daySpan, Versus.YOY);

			popResult = generateYoyOrPopDaily(currentVsPreviousDataDaily, endDate, daySpan, Versus.POP);

			break;
			case HOURLY:

				List<Triple<Pair<Integer, Integer>, Integer, String>> removeDuplicationHourly = new ArrayList<>();
				Map<Pair<Pair<Integer, Integer>, Integer>, Integer> dateCountHourly = new HashMap<>();;

				Map<Pair<Pair<Integer, Integer>, Integer>, CurrentVsPreviousModel> currentVsPreviousDataHourly = new HashMap<>();
				yoyAndPopData.forEach(x ->{
					if(!removeDuplicationHourly.contains(Triple.of(Pair.of(x.getDay(), x.getHour()), x.getYear(), x.getCountry()))) {
						removeDuplicationHourly.add(Triple.of(Pair.of(x.getDay(), x.getHour()), x.getYear(), x.getCountry()));
						yoyAndPopDataCopy.add(x);
					}
				});

				yoyAndPopData = yoyAndPopDataCopy;

				yoyAndPopData.forEach(x ->
				{
					CurrentVsPreviousModel currentVsPreviousModel = currentVsPreviousDataHourly.get(Pair.of(Pair.of(x.getDay(), x.getHour()), x.getYear()));
					if(currentVsPreviousModel!=null)
					{
						currentVsPreviousModel = currentVsPreviousModel.add(x);
						currentVsPreviousDataHourly.replace(Pair.of(Pair.of(x.getDay(), x.getHour()), x.getYear()),currentVsPreviousModel);
					}
					else {
						currentVsPreviousDataHourly.putIfAbsent(Pair.of(Pair.of(x.getDay(), x.getHour()), x.getYear()), x);
					}
				});

				yoyAndPopData.forEach(x ->
				{
					Integer count = dateCountHourly.get(Pair.of(Pair.of(x.getDay(), x.getHour()), x.getYear()));
					if(count!=null && x.getAverageSellingPrice() !=null)
					{
						if(x.getAverageSellingPrice()!=null) {
							count++;
						}
						dateCountHourly.replace(Pair.of(Pair.of(x.getDay(), x.getHour()), x.getYear()),count);
					}
					else {
						if(x.getAverageSellingPrice()!=null) {
							dateCountHourly.putIfAbsent(Pair.of(Pair.of(x.getDay(), x.getHour()), x.getYear()), 1);
						}
					}
				});

				currentVsPreviousDataHourly.forEach((k,v) ->
				{
					Integer count = dateCountHourly.get(k);
					if(count!=null && v.getAverageSellingPrice() !=null) {
						v.setAverageSellingPrice((v.getAverageSellingPrice() / count));
						currentVsPreviousDataHourly.replace(k, v);
					}
				});

				yoyResult = generateYoyOrPopHourly(currentVsPreviousDataHourly, endDate, daySpan, Versus.YOY);

				popResult = generateYoyOrPopHourly(currentVsPreviousDataHourly, endDate, daySpan, Versus.POP);

				break;

		default:
			break;

		}

		return Pair.of(yoyResult, popResult);
	}

	/**
	 * Returns an Object array (size 4) comprising of metricResult, aspResult at the
	 * last 2 indexes. The first 2 indexes have been left null intentionally.
	 */
	private Object[] getReportMetricsForTilesAvg(RoundupReportFilter filter, String tempTableName) {

		transformFilterDatesForAvg(filter, Boolean.FALSE);

		List<CurrentVsPreviousModel> models = roundupRepository
				.getReportMetricsCurrentVsPreviousAvg((RoundupReportFilter) filter.normalize(), tempTableName);

		CurrentVsPreviousModel currentModel = models.stream().filter(x -> x.getRowKey().equals("CURRENT")).findFirst()
				.orElse(new CurrentVsPreviousModel());
		CurrentVsPreviousModel previousModel = models.stream().filter(x -> x.getRowKey().equals("PREVIOUS")).findFirst()
				.orElse(new CurrentVsPreviousModel());
		CurrentVsPreviousModel lastModel = models.stream().filter(x -> x.getRowKey().equals("LAST")).findFirst()
				.orElse(new CurrentVsPreviousModel());

		CurrentVsPreviousModel metricResult = new CurrentVsPreviousModel();
		CurrentVsPreviousModel aspResult = new CurrentVsPreviousModel();

		metricResult.setCurrent(currentModel.getCurrent());
		metricResult.setPrevious(previousModel.getCurrent());
		metricResult.setLast(lastModel.getCurrent());

		aspResult.setCurrent(currentModel.getAverageSellingPrice());
		aspResult.setPrevious(previousModel.getAverageSellingPrice());
		aspResult.setLast(lastModel.getAverageSellingPrice());

		return new Object[] { null, null, metricResult, aspResult };
	}

	@Override
	public Map<String, List<CurrentVsPreviousModel>> getReportMetricsBySegment(RoundupReportFilter filter) {

		transformFilterDatesForSum(filter, Boolean.FALSE);

		List<CurrentVsPreviousModel> resultsCategory = new ArrayList<>();
		List<CurrentVsPreviousModel> resultsSubCategory = new ArrayList<>();
		List<CurrentVsPreviousModel> resultsSegment = new ArrayList<>();

		List<CurrentVsPreviousModel> models = new ArrayList<>();

		//TODO: forced to use a Transaction due to temp table generation - need to switch to a CTE
		transactionHandler.runInTransaction(() -> {
			final String tempTableName = roundupRepository.generateTempTable(filter);
			models.addAll(roundupRepository.getReportMetricsBySegment((RoundupReportFilter) filter.normalize(), tempTableName));
			roundupRepository.dropTempTable(tempTableName);
		});

		models.stream()
				.filter(x -> x.getSegmentationType() != null
						&& x.getSegmentationType().equalsIgnoreCase("fwcustomasinmetadata1"))
				.collect(Collectors.groupingBy(CurrentVsPreviousModel::getSegmentationValue)).forEach((key, value) -> {
					CurrentVsPreviousModel model = new CurrentVsPreviousModel();
					model.setSegmentationValue(key);
					model.setSegmentationTypeId(
							value.stream().findFirst().map(CurrentVsPreviousModel::getSegmentationTypeId).orElse(null));
					model.setSegmentationValueId(value.stream().findFirst()
							.map(CurrentVsPreviousModel::getSegmentationValueId).orElse(null));
					model.setCurrent(value.stream().filter(y -> y.getRowKey().equalsIgnoreCase("CURRENT")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setPrevious(value.stream().filter(y -> y.getRowKey().equalsIgnoreCase("PREVIOUS")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setLast(value.stream().filter(y -> y.getRowKey().equalsIgnoreCase("LAST")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));

					if (model.getCurrent() != null && model.getLast() != null && model.getLast() > 0.0)
						model.setIya(Math.round(((model.getCurrent() / model.getLast()) * 100) * 1.0) / 1.0);

					model.setPreviousPercent(model.getCurrent() != null && model.getPrevious() != null
							&& !model.getPrevious().equals(0.0)
									? Math.round(((model.getCurrent() / model.getPrevious() - 1) * 100) * 1.0) / 1.0
									: null);

					model.setLastPercent(
							model.getCurrent() != null && model.getLast() != null && !model.getLast().equals(0.0)
									? Math.round(((model.getCurrent() / model.getLast() - 1) * 100) * 1.0) / 1.0
									: null);

					resultsCategory.add(model);
				});

		models.stream()
				.filter(x -> x.getSegmentationType() != null
						&& x.getSegmentationType().equalsIgnoreCase("fwcustomasinmetadata2"))
				.collect(Collectors.groupingBy(CurrentVsPreviousModel::getSegmentationValue)).forEach((key, value) -> {
					CurrentVsPreviousModel model = new CurrentVsPreviousModel();
					model.setSegmentationValue(key);
					model.setSegmentationTypeId(
							value.stream().findFirst().map(CurrentVsPreviousModel::getSegmentationTypeId).orElse(null));
					model.setSegmentationValueId(value.stream().findFirst()
							.map(CurrentVsPreviousModel::getSegmentationValueId).orElse(null));
					model.setCurrent(value.stream().filter(y -> y.getRowKey().equalsIgnoreCase("CURRENT")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setPrevious(value.stream().filter(y -> y.getRowKey().equalsIgnoreCase("PREVIOUS")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setLast(value.stream().filter(y -> y.getRowKey().equalsIgnoreCase("LAST")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));

					if (model.getCurrent() != null && model.getLast() != null && model.getLast() > 0.0)
						model.setIya(Math.round(((model.getCurrent() / model.getLast()) * 100) * 1.0) / 1.0);

					model.setPreviousPercent(model.getCurrent() != null && model.getPrevious() != null
							&& !model.getPrevious().equals(0.0)
									? Math.round(((model.getCurrent() / model.getPrevious() - 1) * 100) * 1.0) / 1.0
									: null);

					model.setLastPercent(
							model.getCurrent() != null && model.getLast() != null && !model.getLast().equals(0.0)
									? Math.round(((model.getCurrent() / model.getLast() - 1) * 100) * 1.0) / 1.0
									: null);

					resultsSubCategory.add(model);
				});

		models.stream()
				.filter(x -> x.getSegmentationType() != null
						&& x.getSegmentationType().equalsIgnoreCase("fwcustomasinmetadata3"))
				.collect(Collectors.groupingBy(CurrentVsPreviousModel::getSegmentationValue)).forEach((key, value) -> {
					CurrentVsPreviousModel model = new CurrentVsPreviousModel();
					model.setSegmentationValue(key);
					model.setSegmentationTypeId(
							value.stream().findFirst().map(CurrentVsPreviousModel::getSegmentationTypeId).orElse(null));
					model.setSegmentationValueId(value.stream().findFirst()
							.map(CurrentVsPreviousModel::getSegmentationValueId).orElse(null));
					model.setCurrent(value.stream().filter(y -> y.getRowKey().equalsIgnoreCase("CURRENT")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setPrevious(value.stream().filter(y -> y.getRowKey().equalsIgnoreCase("PREVIOUS")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setLast(value.stream().filter(y -> y.getRowKey().equalsIgnoreCase("LAST")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));

					if (model.getCurrent() != null && model.getLast() != null && model.getLast() > 0.0)
						model.setIya(Math.round(((model.getCurrent() / model.getLast()) * 100) * 1.0) / 1.0);

					model.setPreviousPercent(model.getCurrent() != null && model.getPrevious() != null
							&& !model.getPrevious().equals(0.0)
									? Math.round(((model.getCurrent() / model.getPrevious() - 1) * 100) * 1.0) / 1.0
									: null);

					model.setLastPercent(
							model.getCurrent() != null && model.getLast() != null && !model.getLast().equals(0.0)
									? Math.round(((model.getCurrent() / model.getLast() - 1) * 100) * 1.0) / 1.0
									: null);

					resultsSegment.add(model);
				});

		Map<String, List<CurrentVsPreviousModel>> result = new HashMap<>();
		result.put("category", resultsCategory);
		result.put("subCategory", resultsSubCategory);
		result.put("segment", resultsSegment);

		return result;
	}

	@Override
	public Map<String, List<CurrentVsPreviousModel>> getDataByCategorySubCategorySegment(RoundupReportFilter filter,
			String aggBUIds, String authToken) {

		transformFilterDatesForSum(filter, Boolean.FALSE);

		List<CurrentVsPreviousModel> dataByCategorySubCategorySegment = new ArrayList<>();

		//TODO: forced to use a Transaction due to temp table generation - need to switch to a CTE
		transactionHandler.runInTransaction(() -> {
			final String tempTableName = roundupAggBUsRepository.generateTempTable(filter, aggBUIds);
			dataByCategorySubCategorySegment.addAll(roundupAggBUsRepository.getDataByCategorySubCategorySegment((RoundupReportFilter) filter.normalize(), tempTableName, aggBUIds));
			roundupAggBUsRepository.dropTempTable(tempTableName);
		});

		final String targetCurrency = filter.getCurrencyCode();
		CurrencyConverter.convertCurrency(countryClient, currencyExchangeClient, targetCurrency, dataByCategorySubCategorySegment, authToken);

		if(filter.getReportingMetric() == ReportingMetric.SHIPPED_UNITS ||
				filter.getReportingMetric() == ReportingMetric.ORDERED_UNITS)
		{
			dataByCategorySubCategorySegment.stream()
					.forEach(vObj -> {
								vObj.setCurrent(vObj.getUnits());
							}
					);
		}

		List<CurrentVsPreviousModel> dataByCategory = new ArrayList<>();
		List<CurrentVsPreviousModel> dataBySubCategory = new ArrayList<>();
		List<CurrentVsPreviousModel> dataBySegment = new ArrayList<>();

		dataByCategorySubCategorySegment.stream()
				.filter(segType -> segType.getSegmentationType() != null
						&& segType.getSegmentationType().equalsIgnoreCase("fwcustomasinmetadata1"))
				.collect(Collectors
						.groupingBy(category -> Pair.of(category.getSegmentationValue(), category.getBusinessUnitId())))
				.forEach((key, values) -> {
					CurrentVsPreviousModel model = new CurrentVsPreviousModel();
					model.setSegmentationValue(key.getLeft());
					model.setSegmentationType("fwcustomasinmetadata1");
					model.setSegmentationTypeId(values.stream().findFirst()
							.map(CurrentVsPreviousModel::getSegmentationTypeId).orElse(null));
					model.setSegmentationValueId(values.stream().findFirst()
							.map(CurrentVsPreviousModel::getSegmentationValueId).orElse(null));
					model.setCurrent(values.stream().filter(y -> y.getRowKey().equalsIgnoreCase("CURRENT")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setPrevious(values.stream().filter(y -> y.getRowKey().equalsIgnoreCase("PREVIOUS")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setLast(values.stream().filter(y -> y.getRowKey().equalsIgnoreCase("LAST")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));

					if (model.getCurrent() != null && model.getLast() != null && model.getLast() > 0.0)
						model.setIya(Math.round(((model.getCurrent() / model.getLast()) * 100) * 1.0) / 1.0);

					model.setPreviousPercent(model.getCurrent() != null && model.getPrevious() != null
							&& !model.getPrevious().equals(0.0)
									? Math.round(((model.getCurrent() / model.getPrevious() - 1) * 100) * 1.0) / 1.0
									: null);

					model.setLastPercent(
							model.getCurrent() != null && model.getLast() != null && !model.getLast().equals(0.0)
									? Math.round(((model.getCurrent() / model.getLast() - 1) * 100) * 1.0) / 1.0
									: null);

					model.setBusinessUnitId(key.getRight());
					model.setBusinessUnitName(
							values.stream().findFirst().map(CurrentVsPreviousModel::getBusinessUnitName).orElse(null));

					dataByCategory.add(model);
				});

		dataByCategorySubCategorySegment.stream()
				.filter(segType -> segType.getSegmentationType() != null
						&& segType.getSegmentationType().equalsIgnoreCase("fwcustomasinmetadata2"))
				.collect(Collectors.groupingBy(
						subCategory -> Pair.of(subCategory.getSegmentationValue(), subCategory.getBusinessUnitId())))
				.forEach((key, values) -> {
					CurrentVsPreviousModel model = new CurrentVsPreviousModel();
					model.setSegmentationValue(key.getLeft());
					model.setSegmentationType("fwcustomasinmetadata2");
					model.setSegmentationTypeId(values.stream().findFirst()
							.map(CurrentVsPreviousModel::getSegmentationTypeId).orElse(null));
					model.setSegmentationValueId(values.stream().findFirst()
							.map(CurrentVsPreviousModel::getSegmentationValueId).orElse(null));
					model.setCurrent(values.stream().filter(y -> y.getRowKey().equalsIgnoreCase("CURRENT")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setPrevious(values.stream().filter(y -> y.getRowKey().equalsIgnoreCase("PREVIOUS")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setLast(values.stream().filter(y -> y.getRowKey().equalsIgnoreCase("LAST")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));

					if (model.getCurrent() != null && model.getLast() != null && model.getLast() > 0.0)
						model.setIya(Math.round(((model.getCurrent() / model.getLast()) * 100) * 1.0) / 1.0);

					model.setPreviousPercent(model.getCurrent() != null && model.getPrevious() != null
							&& !model.getPrevious().equals(0.0)
									? Math.round(((model.getCurrent() / model.getPrevious() - 1) * 100) * 1.0) / 1.0
									: null);

					model.setLastPercent(
							model.getCurrent() != null && model.getLast() != null && !model.getLast().equals(0.0)
									? Math.round(((model.getCurrent() / model.getLast() - 1) * 100) * 1.0) / 1.0
									: null);

					model.setBusinessUnitId(key.getRight());
					model.setBusinessUnitName(
							values.stream().findFirst().map(CurrentVsPreviousModel::getBusinessUnitName).orElse(null));

					dataBySubCategory.add(model);
				});

		dataByCategorySubCategorySegment.stream()
				.filter(segType -> segType.getSegmentationType() != null
						&& segType.getSegmentationType().equalsIgnoreCase("fwcustomasinmetadata3"))
				.collect(Collectors
						.groupingBy(segment -> Pair.of(segment.getSegmentationValue(), segment.getBusinessUnitId())))
				.forEach((key, values) -> {
					CurrentVsPreviousModel model = new CurrentVsPreviousModel();
					model.setSegmentationValue(key.getLeft());
					model.setSegmentationType("fwcustomasinmetadata3");
					model.setSegmentationTypeId(values.stream().findFirst()
							.map(CurrentVsPreviousModel::getSegmentationTypeId).orElse(null));
					model.setSegmentationValueId(values.stream().findFirst()
							.map(CurrentVsPreviousModel::getSegmentationValueId).orElse(null));
					model.setCurrent(values.stream().filter(y -> y.getRowKey().equalsIgnoreCase("CURRENT")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setPrevious(values.stream().filter(y -> y.getRowKey().equalsIgnoreCase("PREVIOUS")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setLast(values.stream().filter(y -> y.getRowKey().equalsIgnoreCase("LAST")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));

					if (model.getCurrent() != null && model.getLast() != null && model.getLast() > 0.0)
						model.setIya(Math.round(((model.getCurrent() / model.getLast()) * 100) * 1.0) / 1.0);

					model.setPreviousPercent(model.getCurrent() != null && model.getPrevious() != null
							&& !model.getPrevious().equals(0.0)
									? Math.round(((model.getCurrent() / model.getPrevious() - 1) * 100) * 1.0) / 1.0
									: null);

					model.setLastPercent(
							model.getCurrent() != null && model.getLast() != null && !model.getLast().equals(0.0)
									? Math.round(((model.getCurrent() / model.getLast() - 1) * 100) * 1.0) / 1.0
									: null);

					model.setBusinessUnitId(key.getRight());
					model.setBusinessUnitName(
							values.stream().findFirst().map(CurrentVsPreviousModel::getBusinessUnitName).orElse(null));

					dataBySegment.add(model);
				});

		Map<String, List<CurrentVsPreviousModel>> mapCategorySubCategorySegment = new HashMap<>();
		mapCategorySubCategorySegment.put("category",
				dataByCategory.stream().sorted(comparing(CurrentVsPreviousModel::getSegmentationValue))
						.collect(Collectors.toList()));
		mapCategorySubCategorySegment.put("subCategory",
				dataBySubCategory.stream().sorted(comparing(CurrentVsPreviousModel::getSegmentationValue))
						.collect(Collectors.toList()));
		mapCategorySubCategorySegment.put("segment",
				dataBySegment.stream().sorted(comparing(CurrentVsPreviousModel::getSegmentationValue))
						.collect(Collectors.toList()));

		return mapCategorySubCategorySegment;
	}

	@Override
	public PaginationList<CurrentVsPreviousModel> getReportMetricsByAsin(RoundupReportFilter filter) {

		transformFilterDatesForSum(filter, Boolean.FALSE);

		List<CurrentVsPreviousModel> records = new ArrayList<>();

		//TODO: forced to use a Transaction due to temp table generation - need to switch to a CTE
		transactionHandler.runInTransaction(() -> {
			final String tempTableName = roundupRepository.generateTempTable(filter);
			records.addAll(roundupRepository.getReportMetricsByAsin((RoundupReportFilter) filter.normalize(), tempTableName));
			roundupRepository.dropTempTable(tempTableName);
		});

		List<CurrentVsPreviousModel> resultsAsin = new ArrayList<>();

		records.stream().filter(x -> x.getAsin() != null)
				.collect(Collectors.groupingBy(x -> new AsinInfoModel(x.getAsinId(), x.getAsin(), x.getAsinTitle(),
						x.getClientAccountName(), x.getIsPriorityAsin())))
				.forEach((key, value) -> {

					CurrentVsPreviousModel model = new CurrentVsPreviousModel();
					model.setAsin(key.getAsin());
					model.setAsinTitle(key.getAsinTitle());
					model.setAsinId(key.getAsinId());
					model.setClientAccountName(key.getClientAccountName());
					model.setIsPriorityAsin(key.getIsPriorityAsin());
					model.setCurrent(value.stream().filter(y -> y.getRowKey().equalsIgnoreCase("CURRENT")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(0.0));
					model.setPrevious(value.stream().filter(y -> y.getRowKey().equalsIgnoreCase("PREVIOUS")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(0.0));
					model.setLast(value.stream().filter(y -> y.getRowKey().equalsIgnoreCase("LAST")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(0.0));

					if (model.getCurrent() != 0.0 && model.getLast() != 0.0 && model.getLast() > 0.0)
						model.setIya(Math.round(((model.getCurrent() / model.getLast()) * 100) * 1.0) / 1.0);

					model.setPreviousPercent(model.getCurrent() != 0.0 && model.getPrevious() != 0.0
							&& !model.getPrevious().equals(0.0)
									? Math.round(((model.getCurrent() / model.getPrevious() - 1) * 100) * 1.0) / 1.0
									: null);

					model.setLastPercent(
							model.getCurrent() != 0.0 && model.getLast() != 0.0 && !model.getLast().equals(0.0)
									? Math.round(((model.getCurrent() / model.getLast() - 1) * 100) * 1.0) / 1.0
									: null);
					model.setChangeFromLastYear(Math.round(((model.getCurrent() == null ? 0 : model.getCurrent()) - (model.getLast() == null ? 0 : model.getLast())) * 100.0) / 100.0);
					model.setChangeFromPreviousPeriod(Math.round(((model.getCurrent() == null ? 0 : model.getCurrent()) - (model.getPrevious() == null ? 0 : model.getPrevious())) * 100.0) / 100.0);

					resultsAsin.add(model);
				});

		List<CurrentVsPreviousModel> paginatedResult = paginateResults(resultsAsin,
				filter.getPagingAttributes().getPage(),
				filter.getPagingAttributes().getPageSize(),
				filter.getPagingAttributes().getOrderAttribute(),
				filter.getPagingAttributes().getOrderAscending());

		return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(),
				filter.getPagingAttributes().getPageSize(), resultsAsin.stream().count(),
				filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending(),
				paginatedResult);
	}

	@Override
	public PaginationList<CurrentVsPreviousModel> getDataByAsin(RoundupReportFilter filter, String aggBUIds, String authToken) {

		transformFilterDatesForSum(filter, Boolean.FALSE);

		List<CurrentVsPreviousModel> dataByAsin = new ArrayList<>();

		//TODO: forced to use a Transaction due to temp table generation - need to switch to a CTE
		transactionHandler.runInTransaction(() -> {
			final String tempTableName = roundupAggBUsRepository.generateTempTable(filter, aggBUIds);

			dataByAsin.addAll(roundupAggBUsRepository
					.getDataByAsin((RoundupReportFilter) filter.normalize(), tempTableName, aggBUIds));

			roundupAggBUsRepository.dropTempTable(tempTableName);
		});

		List<CurrentVsPreviousModel> resultsAsin = new ArrayList<>();

		final String targetCurrency = filter.getCurrencyCode();
		CurrencyConverter.convertCurrency(countryClient, currencyExchangeClient, targetCurrency, dataByAsin, authToken);

		if(filter.getReportingMetric() == ReportingMetric.SHIPPED_UNITS ||
				filter.getReportingMetric() == ReportingMetric.ORDERED_UNITS)
		{
			dataByAsin.stream()
					.forEach(vObj -> {
								vObj.setCurrent(vObj.getUnits());
							}
					);
		}

		List<CurrentVsPreviousModel> dataByAsinInfo = new ArrayList<>();

		dataByAsin.stream().filter(asin -> asin.getAsin() != null)
				.collect(Collectors.groupingBy(asin -> asin.getAsinId())).forEach((key, values) -> {

					CurrentVsPreviousModel model = new CurrentVsPreviousModel();

					model.setAsinId(key);
					model.setAsin(values.stream().findFirst().map(CurrentVsPreviousModel::getAsin).orElse(null));
					model.setAsinTitle(
							values.stream().findFirst().map(CurrentVsPreviousModel::getAsinTitle).orElse(null));
					model.setClientAccountName(
							values.stream().findFirst().map(CurrentVsPreviousModel::getClientAccountName).orElse(null));
					model.setPlatform(
							values.stream().findFirst().map(CurrentVsPreviousModel::getPlatform).orElse(null));
					model.setIsPriorityAsin(
							values.stream().findFirst().map(CurrentVsPreviousModel::getIsPriorityAsin).orElse(null));
					model.setCurrent(values.stream().filter(y -> y.getRowKey().equalsIgnoreCase("CURRENT")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setPrevious(values.stream().filter(y -> y.getRowKey().equalsIgnoreCase("PREVIOUS")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));
					model.setLast(values.stream().filter(y -> y.getRowKey().equalsIgnoreCase("LAST")).findAny()
							.map(CurrentVsPreviousModel::getCurrent).orElse(null));

					if (model.getCurrent() != null && model.getLast() != null && model.getLast() > 0.0)
						model.setIya(Math.round(((model.getCurrent() / model.getLast()) * 100) * 1.0) / 1.0);

					model.setPreviousPercent(model.getCurrent() != null && model.getPrevious() != null
							&& !model.getPrevious().equals(0.0)
									? Math.round(((model.getCurrent() / model.getPrevious() - 1) * 100) * 1.0) / 1.0
									: null);

					model.setLastPercent(
							model.getCurrent() != null && model.getLast() != null && !model.getLast().equals(0.0)
									? Math.round(((model.getCurrent() / model.getLast() - 1) * 100) * 1.0) / 1.0
									: null);

					model.setBusinessUnitId(
							values.stream().findFirst().map(CurrentVsPreviousModel::getBusinessUnitId).orElse(null));
					model.setBusinessUnitName(
							values.stream().findFirst().map(CurrentVsPreviousModel::getBusinessUnitName).orElse(null));

					model.setChangeFromLastYear(Math.round(((model.getCurrent() == null ? 0 : model.getCurrent()) - (model.getLast() == null ? 0 : model.getLast())) * 100.0) / 100.0);
					model.setChangeFromPreviousPeriod(Math.round(((model.getCurrent() == null ? 0 : model.getCurrent()) - (model.getPrevious() == null ? 0 : model.getPrevious())) * 100.0) / 100.0);

					resultsAsin.add(model);
				});

		List<CurrentVsPreviousModel> paginatedResult = paginateResults(resultsAsin,
				filter.getPagingAttributes().getPage(),
				filter.getPagingAttributes().getPageSize(),
				filter.getPagingAttributes().getOrderAttribute(),
				filter.getPagingAttributes().getOrderAscending());

		return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(),
				filter.getPagingAttributes().getPageSize(), (long) resultsAsin.size(),
				filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending(),
				paginatedResult);
	}

	@Override
	public String exportDataByAsin(RoundupReportFilter filter, String aggBUIds) {

		transformFilterDatesForSum(filter, Boolean.FALSE);

		ObjectMapper objectMapper = new ObjectMapper();
		String filterJson = "";
		try {
			filterJson = objectMapper.writeValueAsString(filter);
		} catch (JsonProcessingException e) {
			throw new JsonSerializationException("Failed to serialize payload to JSON");
		}

		// Prepare the payload for the Lambda function
		Map<String, String> payload = new HashMap<>();
		payload.put("filterJson", filterJson);
		payload.put("ids", aggBUIds);

		String payloadJson = "";
		try {
			payloadJson = objectMapper.writeValueAsString(payload);
		} catch (JsonProcessingException e) {
			throw new JsonSerializationException("Failed to serialize payload to JSON");
		}

		ByteBuffer result = invokeLambda(exportLambda, payloadJson);

		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
		String fileUrl;
		try {
			fileUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8);
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}
		return fileUrl.replace("\"", "");
	}

	@Override
	public List<String> getPlatform(Long businessUnitID) {
		return roundupRepository.getPlatform(businessUnitID);
	}

	@Override
	public List<String> getAggPlatform(String aggBUIds) {
		return roundupAggBUsRepository.getAggPlatform(aggBUIds);

	}

	private FiscalYearAndMonthToDatesModel getReportMetricsForFiscalAndMonthToDates(RoundupReportFilter filter,String tempTableName) {

		List<CurrentVsPreviousModel> models = roundupRepository.getReportMetricsForFiscalAndMonthToDates(filter,
				tempTableName);

		FiscalYearAndMonthToDatesModel result = new FiscalYearAndMonthToDatesModel();

		models.stream().filter(x -> x.getRowKey().equalsIgnoreCase("MTD")).findAny()
				.ifPresent(x -> result.setMonthToDate(x.getCurrent()));
		models.stream().filter(x -> x.getRowKey().equalsIgnoreCase("FYTD")).findAny()
				.ifPresent(x -> result.setFiscalYearToDate(x.getCurrent()));
		models.stream().filter(x -> x.getRowKey().equalsIgnoreCase("LFYTD")).findAny()
				.ifPresent(x -> result.setLastFiscalYearToDate(x.getCurrent()));

		return result;
	}

	private List<CurrentVsPreviousModel> paginateResults(List<CurrentVsPreviousModel> resultsAsin, Integer page, Integer pageSize, String orderAttribute, Boolean orderAscending) {

		if(!orderAttribute.isEmpty()){
			switch (orderAttribute) {
				case "asin":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getAsin, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getAsin, Comparator.nullsFirst(Comparator.naturalOrder())));
					}
					break;
				case "asinTitle":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getAsinTitle, Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getAsinTitle, Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)));
					}
					break;
				case "clientAccountName":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getClientAccountName, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getClientAccountName, Comparator.nullsFirst(Comparator.naturalOrder())));
					}
					break;
				case "current":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getCurrent, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getCurrent, Comparator.nullsFirst(Comparator.naturalOrder())));
					}
					break;
				case "previous":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getPrevious, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getPrevious, Comparator.nullsFirst(Comparator.naturalOrder())));
					}
					break;
				case "last":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getLast, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getLast, Comparator.nullsFirst(Comparator.naturalOrder())));
					}
					break;
				case "isPriorityAsin":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getIsPriorityAsin, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getIsPriorityAsin, Comparator.nullsFirst(Comparator.naturalOrder())));
					}
					break;
				case "asinId":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getAsinId, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getAsinId, Comparator.nullsFirst(Comparator.naturalOrder())));
					}
					break;
				case "iya":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getIya, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getIya, Comparator.nullsFirst(Comparator.naturalOrder())));
					}
					break;
				case "previousPercent":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getPreviousPercent, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getPreviousPercent, Comparator.nullsFirst(Comparator.naturalOrder())));
					}
					break;
				case "lastPercent":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getLastPercent, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getLastPercent, Comparator.nullsFirst(Comparator.naturalOrder())));
					}
					break;
				case "changeFromLastYear":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getChangeFromLastYear, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getChangeFromLastYear, Comparator.nullsFirst(Comparator.naturalOrder())));
					}
					break;
				case "changeFromPreviousPeriod":
					if (!orderAscending) {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getChangeFromPreviousPeriod, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
					}else {
						Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getChangeFromPreviousPeriod, Comparator.nullsFirst(Comparator.naturalOrder())));
					}
					break;
                case "businessUnitName":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getBusinessUnitName, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    }else {
                        Collections.sort(resultsAsin, comparing(CurrentVsPreviousModel::getBusinessUnitName, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;
			}
		}


		int from = page == 1 ? 0 : (page - 1) * pageSize;
		int to = resultsAsin.size() < pageSize ? resultsAsin.size() : page == 1 ? pageSize : Math.min(page * pageSize, resultsAsin.size());

		return resultsAsin.subList(from , to);
	}

}
