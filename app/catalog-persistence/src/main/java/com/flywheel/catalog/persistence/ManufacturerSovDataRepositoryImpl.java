package com.flywheel.catalog.persistence;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.sov.ManufacturerSovDataModel;
import com.flywheel.catalog.api.repository.ManufacturerSovDataRepository;
import com.flywheel.commons.filter.ManufacturerSovReportFilter;

/**
 * @author aasghar
 */

@Repository
public class ManufacturerSovDataRepositoryImpl implements ManufacturerSovDataRepository {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(ManufacturerSovDataRepositoryImpl.class);
	
	private static final String RETAILER_AMAZON_TABLE_NAME = " fw.agg_sov_daily_mfr";
	
	@Autowired
    @Qualifier("redshiftJdbcTemplate")
    private JdbcTemplate redshiftTemplate;
	
	@Override
	public List<ManufacturerSovDataModel> getManufacturerSovDataModels(ManufacturerSovReportFilter filter) {
		LOGGER.info("getManufacturerSovDataModels({})", filter);
		List<ManufacturerSovDataModel> dataModels = new ArrayList<>();
		
		filter.setPlacement(filter.getPlacement().stream().filter(x -> !x.equals("Organic Rank")).collect(Collectors.toList()));

        String query = generateManufacturerBrandSovQueryByFilter((ManufacturerSovReportFilter) filter.normalize());

        List<Map<String, Object>> rows = redshiftTemplate.queryForList(query);
        LOGGER.info("getManufacturerSovDataModels redshiftTemplate.queryForList returning {}", rows == null ? 0 : rows.size());

        rows.forEach(row -> dataModels.add(ManufacturerSovDataModel.build(row)));

        LOGGER.info("getManufacturerSovDataModels returning {} elements", dataModels.size());
        return dataModels;
	}

	private String generateManufacturerBrandSovQueryByFilter(ManufacturerSovReportFilter filter) {
		
		final String DAILY_QUERY = "SELECT TO_CHAR(dimDate.dateKey, 'YYYY-MM-DD') AS dateKey, sov_mfr.keyword, sov_mfr.placement, "
				+ "CASE WHEN sov_mfr.manufacturer IS NULL OR TRIM(sov_mfr.manufacturer) = '' THEN 'Other Manufacturer' ELSE sov_mfr.manufacturer END manufacturerName, "
				+ "sum(sov_mfr.share) sharePercentage FROM (SELECT DISTINCT year, month, dayofmonth, CAST(date AS DATE) dateKey "
				+ "FROM vc.dim_date WHERE date_sk BETWEEN %s AND %s) dimDate INNER JOIN %s sov_mfr ON sov_mfr.year = dimDate.year "
				+ "AND sov_mfr.month = dimDate.month AND sov_mfr.day_of_month = dimDate.dayofmonth AND LOWER(sov_mfr.zonename) = '%s' AND sov_mfr.placement IN (%s) "
				+ "AND sov_mfr.keyword IN (%s) AND sov_mfr.period_aggregation = 'Daily' GROUP BY 1, 2, 3, 4;";
		
		final String WEEKLY_QUERY = "SELECT TO_CHAR(dimDate.firstDayOfWeek, 'YYYY-MM-DD') AS dateKey, sov_mfr.keyword, sov_mfr.placement, "
				+ "CASE WHEN sov_mfr.manufacturer IS NULL OR TRIM(sov_mfr.manufacturer) = '' THEN 'Other Manufacturer' ELSE sov_mfr.manufacturer END manufacturerName, "
				+ "sum(sov_mfr.share) sharePercentage FROM (SELECT DISTINCT year_of_week year, weekofyear, CAST(firstdayofweek AS DATE) AS firstDayOfWeek "
				+ "FROM vc.dim_date WHERE date_sk BETWEEN %s AND %s) dimDate INNER JOIN %s sov_mfr ON sov_mfr.year = dimDate.year AND sov_mfr.week = dimDate.weekofyear "
				+ "AND LOWER(sov_mfr.zonename) = '%s' AND sov_mfr.placement IN (%s) AND sov_mfr.keyword IN (%s) "
				+ "AND sov_mfr.period_aggregation = 'Weekly' GROUP BY 1, 2, 3, 4;";
		
		final String MONTHLY_QUERY = "SELECT TO_CHAR(dimDate.firstdayofmonth, 'YYYY-MM-DD') AS dateKey, sov_mfr.keyword, sov_mfr.placement, "
				+ "CASE WHEN sov_mfr.manufacturer IS NULL OR TRIM(sov_mfr.manufacturer) = '' THEN 'Other Manufacturer' ELSE sov_mfr.manufacturer END manufacturerName, "
				+ "sum(sov_mfr.share) sharePercentage FROM (SELECT DISTINCT year, month, CAST(firstdayofmonth AS DATE) AS firstDayOfMonth "
				+ "FROM vc.dim_date WHERE date_sk BETWEEN %s AND %s) dimDate INNER JOIN %s sov_mfr ON sov_mfr.year = dimDate.year "
				+ "AND sov_mfr.month = dimDate.month AND LOWER(sov_mfr.zonename) = '%s' AND sov_mfr.placement IN (%s) AND sov_mfr.keyword IN (%s) "
				+ "AND sov_mfr.period_aggregation = 'Monthly' GROUP BY 1, 2, 3, 4;";

        String startDate = LocalDate.parse(filter.getStartDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")).
                format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String endDate = LocalDate.parse(filter.getEndDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")).
                format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String placements = filter.getPlacement().stream().map(x -> String.format("'%s'", x)).
                collect(Collectors.joining(","));
        String keywords = filter.getKeywords().stream().map(x -> String.format("'%s'", x)).
                collect(Collectors.joining(","));
        
        String query = null;

        switch (filter.getFrequency()) {
            //Case for Daily frequency
            case DAILY:
                query = String.format(DAILY_QUERY, startDate, endDate, RETAILER_AMAZON_TABLE_NAME, filter.getPlatform(), placements, keywords);
                break;

            //Case for Weekly frequency
            case WEEKLY:
                query = String.format(WEEKLY_QUERY, startDate, endDate, RETAILER_AMAZON_TABLE_NAME, filter.getPlatform(), placements, keywords);
                break;

            //Case for Monthly frequency
            case MONTHLY:
                query = String.format(MONTHLY_QUERY, startDate, endDate, RETAILER_AMAZON_TABLE_NAME, filter.getPlatform(), placements, keywords);
                break;
        }
        
        LOGGER.info("generateManufacturerBrandSovQueryByFilter returning [{}]", query);

        return query;
	}

}
