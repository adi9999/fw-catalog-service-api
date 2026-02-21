package com.flywheel.catalog.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.sov.ReverseSovDataModel;
import com.flywheel.catalog.api.repository.ReverseSovRepository;
import com.flywheel.commons.dbquery.ReverseSovDBQuery;
import com.flywheel.commons.filter.ReverseSovReportFilter;

/**
 * @author oharoon
 */

@Repository
public class ReverseSovRepositoryImpl implements ReverseSovRepository
{
	private final static Logger LOGGER = LoggerFactory.getLogger(ReverseSovRepositoryImpl.class);

	@Autowired
	@Qualifier("redshiftJdbcNamedTemplate")
	private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

	@Override
	public List<ReverseSovDataModel> getReverseSovDataByFilter(ReverseSovReportFilter filter)
	{
		String query = ReverseSovDBQuery.generateReverseSovQuery(filter);

		LOGGER.debug(query);

		MapSqlParameterSource params = new MapSqlParameterSource();
		params.addValue("businessUnitId",filter.getBusinessUnitId());
		params.addValue("startDate",filter.getStartDate());
		params.addValue("endDate",filter.getEndDate());
		params.addValue("placements",filter.getPlacements());
		params.addValue("brands",filter.getBrands().stream().map(String::toLowerCase).collect(Collectors.toList()));

		List<Map<String, Object>> rows	= namedParameterJdbcTemplate.queryForList(query, params);
		List<ReverseSovDataModel> dataModels = new ArrayList<>();
		rows.forEach(row -> dataModels.add(ReverseSovDataModel.build(row)));
		return dataModels;
	}

	@Override
	public List<String> getBrandFilterData(Long businessUnitId)
	{
		String query = ReverseSovDBQuery.getBrandFilterQuery();
		
		MapSqlParameterSource params = new MapSqlParameterSource();
		params.addValue("businessUnitId", businessUnitId);

		List<String> brands = namedParameterJdbcTemplate.queryForList(query, params, String.class);

        return brands;
	}

	@Override
	public List<String> getSegmentedBrands(Long businessUnitId) {
		String query = ReverseSovDBQuery.getSegmentedBrandFilterQuery();

		MapSqlParameterSource params = new MapSqlParameterSource();
		params.addValue("businessUnitId", businessUnitId);

		List<String> brands = namedParameterJdbcTemplate.queryForList(query, params, String.class);

		return brands;
	}

}
