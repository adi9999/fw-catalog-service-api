package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.sov.SfrDateRangeModel;
import com.flywheel.catalog.api.model.sov.SovDataModel;
import com.flywheel.catalog.api.repository.BaseSovDataRepository;
import com.flywheel.commons.filter.SovReportFilter;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public abstract class BaseSovDataRepositoryImpl implements BaseSovDataRepository {

    @Autowired
    @Qualifier("redshiftJdbcTemplate")
    private JdbcTemplate redshiftJdbcTemplate;

    @Autowired
    @Qualifier("redshiftJdbcNamedTemplate")
    private NamedParameterJdbcTemplate redshiftNamedJdbcTemplate;

    public abstract String getWeightedBrandDailyQuery();
    public abstract String getWeightedBrandWeeklyQuery();
    public abstract String getWeightedBrandMonthlyQuery();
    public abstract String getSfrDateRangesQuery();
    public abstract List<SfrDateRangeModel> getSfrDateRanges(String region);
    protected abstract Pair<String, SqlParameterSource> generateWeightedBrandSovQueryAndArgs(SovReportFilter filter);

    @Override
    public List<SovDataModel> getWeightedBrandSovDataModels(SovReportFilter filter) {
        Pair<String, SqlParameterSource> queryAndArgs =
                generateWeightedBrandSovQueryAndArgs(filter);

        List<Map<String, Object>> queryResult =
                redshiftNamedJdbcTemplate.queryForList(queryAndArgs.getLeft(), queryAndArgs.getRight());

        List<SovDataModel> sovDataModels = new ArrayList<>();
        queryResult.forEach(row -> sovDataModels.add(SovDataModel.build(row)));

        return sovDataModels;
    }

    protected String getWeightedBrandSql(SovReportFilter filter) {
        switch (filter.getFrequency()) {
            case 2: return getWeightedBrandDailyQuery();
            case 3: return getWeightedBrandWeeklyQuery();
            case 4: return getWeightedBrandMonthlyQuery();
            default: throw new IllegalArgumentException();
        }
    }
    protected Long getParsedDate(String date) {
        return Long.parseLong(
                LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                        .format(DateTimeFormatter.ofPattern("yyyyMMdd"))
        );
    };

    protected JdbcTemplate getRedshiftJdbcTemplate() {
        return redshiftJdbcTemplate;
    }

    protected NamedParameterJdbcTemplate getRedshiftNamedJdbcTemplate() {
        return redshiftNamedJdbcTemplate;
    }

}
