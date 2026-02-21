package com.flywheel.catalog.persistence;

import java.util.Date;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.repository.AsinForecastingRepository;

/**
 * @author fmushtaq
 */
@Repository
public class AsinForecastingRepositoryImpl implements AsinForecastingRepository {

    @Autowired
    @Qualifier("redshiftJdbcTemplate")
    private JdbcTemplate redshiftTemplate;

    @Autowired
    @Qualifier("redshiftJdbcNamedTemplate")
    private NamedParameterJdbcTemplate redshiftNamedJdbcTemplate;

    @Override
    public String fetchStatus(Long businessUnitId) {

        String query = "select max(fm.start_date) latest_date from vc.fw_asin_forecast_monthly fm join ams.t_asin ta on ta.asin = fm.asin_bk and ta.is_active = 'Y' and ta.is_deleted = 'N'\r\n" +
                "join ams.t_business_unit_client_account buca on buca.client_account_id = ta.client_account_id\r\n" +
                "join ams.t_client_account ca on ca.id = buca.client_account_id and ca.is_active = 'Y'\r\n" +
                "join ams.t_business_unit bu on bu.id = buca.business_unit_id and bu.is_deleted = 'N'\r\n" +
                "WHERE bu.id = :businessUnitId;";

        List<Date> result = new ArrayList<>();

        MapSqlParameterSource sqlParameters = new MapSqlParameterSource();
        sqlParameters.addValue("businessUnitId", businessUnitId);

        redshiftNamedJdbcTemplate.queryForList(query, sqlParameters).forEach(x ->
                result.add((Date) x.get("latest_date")));

        return result.get(0) == null ? "" : result.get(0).toString();
    }

}
