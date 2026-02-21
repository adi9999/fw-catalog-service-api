package com.flywheel.catalog.persistence;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.UUID;

import com.flywheel.catalog.api.model.scratchpad.RetailAsinLevelScratchpadModel;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.flywheel.catalog.api.model.scratchpad.RetailScratchPadModel;
import com.flywheel.catalog.api.repository.RetailScratchPadRepository;
import com.flywheel.commons.datatype.Interval;
import com.flywheel.commons.datatype.ClientAccountCategory;
import com.flywheel.commons.datatype.ClientAccountType;
import com.flywheel.commons.dbquery.RetailScratchPadDBQuery;
import com.flywheel.commons.filter.RetailScratchPadFilter;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author fmushtaq
 *
 */
@Repository
public class RetailScratchPadRepositoryImpl implements RetailScratchPadRepository {

	@Autowired
	@Qualifier("redshiftJdbcTemplate")
	private JdbcTemplate redshiftTemplate;

	@Autowired
	@Qualifier("redshiftJdbcNamedTemplate")
	private NamedParameterJdbcTemplate redshiftNamedParameterJdbcTemplate;


	@Override
	public List<RetailScratchPadModel> getScratchPadData(RetailScratchPadFilter filter) {

		List<RetailScratchPadModel> scratchPadModels = new ArrayList<>();

		LocalDate startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval());
		LocalDate endDate = getNormalizedEndDate(filter.getEndDate(), filter.getInterval());
		boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();

		String tempTableName = String.format("#tempScratchPad_%s", UUID.randomUUID().toString().replace("-", StringUtils.EMPTY));
		String pdpTempTableName = String.format("#tempScratchPadPdp_%s", UUID.randomUUID().toString().replace("-", StringUtils.EMPTY));

		Pair<String, MapSqlParameterSource> queryParamsPair  = RetailScratchPadDBQuery.createTempTable(filter);

		String sql = queryParamsPair.getLeft();
		sql = sql.replaceAll("#tempScratchPad",tempTableName);

		var subQueries = sql.split(";");

		redshiftTemplate.execute(subQueries[0]+ " ; " + subQueries[1]+";");
		redshiftNamedParameterJdbcTemplate.update( subQueries[2], queryParamsPair.getRight());
		redshiftTemplate.execute(subQueries[3]);

		if (filter.getClientCategory() != ClientAccountCategory.PREMIUM &&
				filter.getClientAccountType() != ClientAccountType.BOTH) {
			Pair<String, MapSqlParameterSource> pdpQueryParamsPair  = RetailScratchPadDBQuery.createPdpTempTable(filter);

			sql = pdpQueryParamsPair.getLeft();
			sql = sql.replaceAll("#tempScratchPadPdp",pdpTempTableName);
			sql = sql.replaceAll("#tempScratchPad",tempTableName);
			subQueries = sql.split(";");

			redshiftTemplate.execute(subQueries[0]+ " ; " + subQueries[1]+";");
			redshiftNamedParameterJdbcTemplate.update( subQueries[2], pdpQueryParamsPair.getRight());
			redshiftTemplate.execute(subQueries[3]);
		}

		Pair<String, MapSqlParameterSource> scratchpadQueryParamsPair = RetailScratchPadDBQuery.retailScratchPadQuery(filter.getClientAccountType(), filter.getClientCategory(), filter.getInterval(), filter.getBusinessUnitId(),
				startDate, endDate, filter.getDistributorView(), filter.getRetailerPlatform(), requiresSegmentationFilters);

		sql = scratchpadQueryParamsPair.getLeft();
		sql = sql.replaceAll("#tempScratchPadPdp",pdpTempTableName);
		sql = sql.replaceAll("#tempScratchPad",tempTableName);

		scratchPadModels = redshiftNamedParameterJdbcTemplate.queryForList(sql, scratchpadQueryParamsPair.getRight()).stream().
				map(x -> RetailScratchPadModel.build(x)).collect(Collectors.toList());

		return scratchPadModels;
	}

	@Override
	@Transactional(transactionManager = "redshiftTransactionManager", propagation = Propagation.NOT_SUPPORTED)
	public List<RetailScratchPadModel> getScratchPadDataAggBU(RetailScratchPadFilter filter, String aggBUIds) {

		List<RetailScratchPadModel> scratchPadModels = new ArrayList<>();
		String sql;
		LocalDate startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval());
		LocalDate endDate = getNormalizedEndDate(filter.getEndDate(), filter.getInterval());
		boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();

		final String tempTableName = String.format("#tempScratchPad_%s",
				UUID.randomUUID().toString().replace("-", StringUtils.EMPTY));

		sql = RetailScratchPadDBQuery.createTempTableAggBU(filter,aggBUIds,tempTableName);

		redshiftTemplate.execute(sql);

		if (filter.getClientCategory() != ClientAccountCategory.PREMIUM &&
				filter.getClientAccountType() != ClientAccountType.BOTH) {
			Pair<String, MapSqlParameterSource> pdpQueryParamsPair  = RetailScratchPadDBQuery.createPdpTempTable(filter);

			sql = pdpQueryParamsPair.getLeft();
			sql = sql.replace("#tempScratchPad", tempTableName);
			var subQueries = sql.split(";");

			redshiftTemplate.execute(subQueries[0]+ " ; " + subQueries[1]+";");
			redshiftNamedParameterJdbcTemplate.update( subQueries[2], pdpQueryParamsPair.getRight());
			redshiftTemplate.execute(subQueries[3]);
		}

		sql = RetailScratchPadDBQuery.retailScratchPadQueryAggBU(filter.getClientAccountType(), filter.getClientCategory(), filter.getInterval(), aggBUIds,filter.getCurrencyCode(),
				startDate, endDate, filter.getDistributorView(), filter.getRetailerPlatform(), requiresSegmentationFilters, tempTableName);

		List<Map<String, Object>> rows = redshiftTemplate.queryForList(sql);

		for (Map<String, Object> row : rows) {
			scratchPadModels.add(RetailScratchPadModel.build(row));
		}

		return scratchPadModels;
	}

	@Override
	public List<RetailAsinLevelScratchpadModel> getAsinScratchpadData(RetailScratchPadFilter filter) {

		String query = StringUtils.EMPTY;
		String tempTableName = String.format("#tempScratchPad_%s", UUID.randomUUID().toString().replace("-", StringUtils.EMPTY));
		String sellingProgramName= "AMAZON_RETAIL";

		if(filter.getRetailerPlatform()!=null)
			sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";

		filter.setStartDate(getNormalizedStartDate(filter.getStartDate(), filter.getInterval()).format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		filter.setEndDate(getNormalizedEndDate(filter.getEndDate(), filter.getInterval()).format(DateTimeFormatter.ofPattern("yyyyMMdd")));

		Pair<String, MapSqlParameterSource> queryParamsPair  = RetailScratchPadDBQuery.createTempTable(filter);

		String sql = queryParamsPair.getLeft();
		sql = sql.replaceAll("#tempScratchPad",tempTableName);

		var subQueries = sql.split(";");

		redshiftTemplate.execute(subQueries[0]+ " ; " + subQueries[1]+";");
		redshiftNamedParameterJdbcTemplate.update( subQueries[2], queryParamsPair.getRight());
		redshiftTemplate.execute(subQueries[3]);

		switch (filter.getClientAccountType()) {
			case SELLER:
				query = filter.getInterval() == Interval.MONTHLY ?
						String.format(RetailScratchPadDBQuery.ASIN_SP_SELLER_MONTHLY_QUERY)
						: filter.getInterval() == Interval.WEEKLY ?
						String.format(RetailScratchPadDBQuery.ASIN_SP_SELLER_WEEKLY_QUERY)
						: filter.getInterval() == Interval.DAILY ?
						String.format(RetailScratchPadDBQuery.ASIN_SP_SELLER_DAILY_QUERY)
						: StringUtils.EMPTY;
				break;
			case VENDOR:
				switch (filter.getClientCategory()) {
					case PREMIUM:
						query = filter.getInterval() == Interval.MONTHLY ?
								String.format(RetailScratchPadDBQuery.ASIN_SP_PREMIUM_MONTHLY_QUERY)
								: filter.getInterval() == Interval.WEEKLY ?
								String.format(RetailScratchPadDBQuery.ASIN_SP_PREMIUM_WEEKLY_QUERY)
								: filter.getInterval() == Interval.DAILY ?
								String.format(RetailScratchPadDBQuery.ASIN_SP_PREMIUM_DAILY_QUERY)
								: StringUtils.EMPTY;
						break;
					case BASIC:
						query = filter.getInterval() == Interval.MONTHLY ?
								String.format(RetailScratchPadDBQuery.ASIN_SP_BASIC_MONTHLY_QUERY)
								: filter.getInterval() == Interval.WEEKLY ?
								String.format(RetailScratchPadDBQuery.ASIN_SP_BASIC_WEEKLY_QUERY)
								: filter.getInterval() == Interval.DAILY ?
								String.format(RetailScratchPadDBQuery.ASIN_SP_BASIC_DAILY_QUERY)
								: StringUtils.EMPTY;
						break;
					case HYBRID:
						query = filter.getInterval() == Interval.MONTHLY ?
								String.format("%s UNION ALL %s",
										String.format(RetailScratchPadDBQuery.ASIN_SP_PREMIUM_MONTHLY_QUERY),
										String.format(RetailScratchPadDBQuery.ASIN_SP_BASIC_MONTHLY_QUERY))
								: filter.getInterval() == Interval.WEEKLY ?
								String.format("%s UNION ALL %s",
										String.format(RetailScratchPadDBQuery.ASIN_SP_PREMIUM_WEEKLY_QUERY),
										String.format(RetailScratchPadDBQuery.ASIN_SP_BASIC_WEEKLY_QUERY))
								: filter.getInterval() == Interval.DAILY ?
								String.format("%s UNION ALL %s",
										String.format(RetailScratchPadDBQuery.ASIN_SP_PREMIUM_DAILY_QUERY),
										String.format(RetailScratchPadDBQuery.ASIN_SP_BASIC_DAILY_QUERY))
								: StringUtils.EMPTY;
						break;
				}
				break;
		}

		query = query.replaceAll("#tempScratchPad",tempTableName);
		List<RetailAsinLevelScratchpadModel> results = new ArrayList<>();

		results = redshiftNamedParameterJdbcTemplate.queryForList(query, queryParamsPair.getRight()).stream().
				map(x -> RetailAsinLevelScratchpadModel.build(x)).collect(Collectors.toList());
		return results;
	}

	@Override
	@Transactional(transactionManager = "redshiftTransactionManager", propagation = Propagation.NOT_SUPPORTED)
	public List<RetailAsinLevelScratchpadModel> getAsinScratchpadDataAggBU(RetailScratchPadFilter filter, String aggBUIds) {

		String query = StringUtils.EMPTY;
		String currencyExchangeQry = "INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s'";
		currencyExchangeQry = String.format(currencyExchangeQry,filter.getCurrencyCode());

		filter.setStartDate(getNormalizedStartDate(filter.getStartDate(), filter.getInterval()).format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		filter.setEndDate(getNormalizedEndDate(filter.getEndDate(), filter.getInterval()).format(DateTimeFormatter.ofPattern("yyyyMMdd")));

		final String tempTableName = String.format("#tempScratchPad_%s",
				UUID.randomUUID().toString().replace("-", StringUtils.EMPTY));
		String sellingProgramName= "AMAZON_RETAIL";
		if(filter.getRetailerPlatform()!=null)
			sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";

		redshiftTemplate.execute(RetailScratchPadDBQuery.createTempTableAggBU(filter,aggBUIds, tempTableName));
		switch (filter.getClientAccountType()) {
			case SELLER:
				query = filter.getInterval() == Interval.MONTHLY ?
						String.format(RetailScratchPadDBQuery.ASIN_SP_SELLER_MONTHLY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),
								currencyExchangeQry,filter.getDistributorView(), filter.getStartDate(), filter.getEndDate())
						: filter.getInterval() == Interval.WEEKLY ?
						String.format(RetailScratchPadDBQuery.ASIN_SP_SELLER_WEEKLY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),
								currencyExchangeQry,filter.getDistributorView(), filter.getStartDate(), filter.getEndDate())
						: filter.getInterval() == Interval.DAILY ?
						String.format(RetailScratchPadDBQuery.ASIN_SP_SELLER_DAILY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),
								currencyExchangeQry,filter.getDistributorView(), filter.getStartDate(), filter.getEndDate())
						: StringUtils.EMPTY;
				break;
			case VENDOR:
				switch (filter.getClientCategory()) {
					case PREMIUM:
						query = filter.getInterval() == Interval.MONTHLY ?
								String.format(RetailScratchPadDBQuery.ASIN_SP_PREMIUM_MONTHLY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),
										currencyExchangeQry,filter.getDistributorView(), sellingProgramName, filter.getStartDate(), filter.getEndDate())
								: filter.getInterval() == Interval.WEEKLY ?
								String.format(RetailScratchPadDBQuery.ASIN_SP_PREMIUM_WEEKLY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),
										currencyExchangeQry,filter.getDistributorView(), sellingProgramName, filter.getStartDate(), filter.getEndDate())
								: filter.getInterval() == Interval.DAILY ?
								String.format(RetailScratchPadDBQuery.ASIN_SP_PREMIUM_DAILY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),
										currencyExchangeQry,filter.getDistributorView(), sellingProgramName, filter.getStartDate(), filter.getEndDate())
								: StringUtils.EMPTY;
						break;
					case BASIC:
						query = filter.getInterval() == Interval.MONTHLY ?
								String.format(RetailScratchPadDBQuery.ASIN_SP_BASIC_MONTHLY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),currencyExchangeQry,
										filter.getStartDate(), filter.getEndDate(),currencyExchangeQry, filter.getDistributorView(), filter.getStartDate(), filter.getEndDate(),sellingProgramName)
								: filter.getInterval() == Interval.WEEKLY ?
								String.format(RetailScratchPadDBQuery.ASIN_SP_BASIC_WEEKLY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),currencyExchangeQry,
										filter.getStartDate(), filter.getEndDate(), currencyExchangeQry,filter.getDistributorView(), filter.getStartDate(), filter.getEndDate(),sellingProgramName)
								: filter.getInterval() == Interval.DAILY ?
								String.format(RetailScratchPadDBQuery.ASIN_SP_BASIC_DAILY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),currencyExchangeQry,
										filter.getStartDate(), filter.getEndDate(), currencyExchangeQry,filter.getDistributorView(), filter.getStartDate(), filter.getEndDate(),sellingProgramName)
								: StringUtils.EMPTY;
						break;
					case HYBRID:
						query = filter.getInterval() == Interval.MONTHLY ?
								String.format("%s UNION ALL %s",
										String.format(RetailScratchPadDBQuery.ASIN_SP_PREMIUM_MONTHLY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),
												currencyExchangeQry,filter.getDistributorView(), sellingProgramName, filter.getStartDate(), filter.getEndDate()),
										String.format(RetailScratchPadDBQuery.ASIN_SP_BASIC_MONTHLY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),currencyExchangeQry,
												filter.getStartDate(), filter.getEndDate(), currencyExchangeQry,filter.getDistributorView(), filter.getStartDate(), filter.getEndDate(),sellingProgramName))
								: filter.getInterval() == Interval.WEEKLY ?
								String.format("%s UNION ALL %s",
										String.format(RetailScratchPadDBQuery.ASIN_SP_PREMIUM_WEEKLY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),
												currencyExchangeQry,filter.getDistributorView(), sellingProgramName, filter.getStartDate(), filter.getEndDate()),
										String.format(RetailScratchPadDBQuery.ASIN_SP_BASIC_WEEKLY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),currencyExchangeQry,
												filter.getStartDate(), filter.getEndDate(), currencyExchangeQry,filter.getDistributorView(), filter.getStartDate(), filter.getEndDate(), sellingProgramName))
								: filter.getInterval() == Interval.DAILY ?
								String.format("%s UNION ALL %s",
										String.format(RetailScratchPadDBQuery.ASIN_SP_PREMIUM_DAILY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),
												currencyExchangeQry,filter.getDistributorView(), sellingProgramName, filter.getStartDate(), filter.getEndDate()),
										String.format(RetailScratchPadDBQuery.ASIN_SP_BASIC_DAILY_QUERY_AGG_BU,currencyExchangeQry, filter.getStartDate(), filter.getEndDate(),currencyExchangeQry,
												filter.getStartDate(), filter.getEndDate(), currencyExchangeQry,filter.getDistributorView(), filter.getStartDate(), filter.getEndDate(), sellingProgramName))
								: StringUtils.EMPTY;
						break;
				}
				break;
		}
		query = query.replace("#tempScratchPad", tempTableName);

		return redshiftTemplate.query(query, resultSet -> {
			List<RetailAsinLevelScratchpadModel> results = new ArrayList<>();
			while (resultSet.next()) {
				results.add(RetailAsinLevelScratchpadModel.build(resultSet));
			}
			return results;
		});
	}

	private LocalDate getNormalizedStartDate(String startDate, Interval interval) {
		LocalDate date = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		return interval == Interval.WEEKLY ? date.with(WeekFields.SUNDAY_START.dayOfWeek(), 1L) :
			   interval == Interval.MONTHLY ? date.withDayOfMonth(1) :
			   interval == Interval.DAILY ? date : LocalDate.now();
	}

	private LocalDate getNormalizedEndDate(String endDate, Interval interval) {
		LocalDate date = LocalDate.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		return interval == Interval.WEEKLY ? date.with(WeekFields.SUNDAY_START.dayOfWeek(), 7L) :
			   interval == Interval.MONTHLY ? date.withDayOfMonth(date.lengthOfMonth()) :
			   interval == Interval.DAILY ? date : LocalDate.now();
	}
}