package com.flywheel.catalog.persistence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.searchtrends.SearchTrendsReportDataModel;
import com.flywheel.catalog.api.repository.SearchTrendsReportRepository;
import com.flywheel.commons.dbquery.SearchTrendsReportDBQuery;
import com.flywheel.commons.filter.SearchTrendsReportFilter;

/**
 * @author oharoon
 *
 */

@Repository
public class SearchTrendsReportRepositoryImpl implements SearchTrendsReportRepository
{

	private final static Logger LOGGER = LoggerFactory.getLogger(SearchTrendsReportRepositoryImpl.class);

	@Autowired
    @Qualifier("redshiftJdbcTemplate")
    private JdbcTemplate redshiftTemplate;

	@Autowired
	@Qualifier("redshiftJdbcNamedTemplate")
	private NamedParameterJdbcTemplate redshiftNamedParameterJdbcTemplate;
	
	@Override
	public Pair<Long, List<SearchTrendsReportDataModel>> getSearchTrendsData(SearchTrendsReportFilter filter, Boolean shouldPaginate)
	{
		var temp_query_pair = SearchTrendsReportDBQuery.generateSearchTrendsTempTableQuery(filter);

		String tempTableQuery = temp_query_pair.getLeft();
		MapSqlParameterSource params = temp_query_pair.getRight();

		var subQueries = tempTableQuery.split(";");

		LOGGER.info("generateTempTable({})", tempTableQuery);

		redshiftTemplate.execute(subQueries[0]+ " ; " + subQueries[1]+";");
		redshiftNamedParameterJdbcTemplate.update( subQueries[2], params);

		var consolidatedTempTableQuery = SearchTrendsReportDBQuery.generateSearchTrendsConsolidatedTempTableQuery(filter);

		redshiftNamedParameterJdbcTemplate.update( consolidatedTempTableQuery.getLeft(), consolidatedTempTableQuery.getRight());

		String query = SearchTrendsReportDBQuery.generateSearchTrendsQuery(filter, shouldPaginate);

		LOGGER.debug("SearchTrends Dashboard Data Query: " + query);
		
		List<Map<String, Object>> rows = redshiftTemplate.queryForList(query);

        List<SearchTrendsReportDataModel> dataModels = new ArrayList<>();

        rows.forEach(row -> dataModels.add(SearchTrendsReportDataModel.build(row)));

        if(rows.size() > 0)
			return Pair.of((Long) rows.get(0).getOrDefault("total_row_count", null), dataModels);
        else
        	return Pair.of(0L, dataModels);
	}

	@Override
	public List<String> getCountryDepartmentFilterData(Long businessUnitId)
	{
		var query_param_pair = SearchTrendsReportDBQuery.generateSearchTrendsFilterQuery(businessUnitId);

		List<Map<String, Object>> rows = redshiftNamedParameterJdbcTemplate.queryForList(query_param_pair.getLeft(),query_param_pair.getRight());
		
		List<String> dataModels = new ArrayList<>();

        rows.forEach(row -> dataModels.add((String) row.getOrDefault("country-department", null)));
		
		return dataModels;
	}

}
