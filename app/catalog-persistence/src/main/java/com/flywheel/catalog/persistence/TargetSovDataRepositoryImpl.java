package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.sov.SfrDateRangeModel;
import com.flywheel.catalog.api.repository.TargetSovDataRepository;
import com.flywheel.commons.datatype.Retailer;
import com.flywheel.commons.filter.SovReportFilter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Repository
@Qualifier(Retailer.RETAILER_STRING.TARGET)
public class TargetSovDataRepositoryImpl extends BaseSovDataRepositoryImpl implements TargetSovDataRepository {

    @Override
    public String getWeightedBrandDailyQuery() {
        return WEIGHTED_BRAND_SOV_DAILY_SQL;
    }

    @Override
    public String getWeightedBrandWeeklyQuery() {
        return WEIGHTED_BRAND_SOV_WEEKLY_SQL;
    }

    @Override
    public String getWeightedBrandMonthlyQuery() {
        return WEIGHTED_BRAND_SOV_MONTHLY_SQL;
    }

    @Override
    public String getSfrDateRangesQuery() {
        return SFR_DATE_RANGES_SQL;
    }

    @Override
    public List<SfrDateRangeModel> getSfrDateRanges(String region) {
        throw new IllegalArgumentException();
    }

    @Override
    protected Pair<String, SqlParameterSource> generateWeightedBrandSovQueryAndArgs(SovReportFilter filter) {
        throw new IllegalArgumentException();
    }

    private static final String SFR_DATE_RANGES_SQL =
            "";

    private static final String WEIGHTED_BRAND_SOV_DAILY_SQL =
            "";
    private static final String WEIGHTED_BRAND_SOV_WEEKLY_SQL =
            "";
    private static final String WEIGHTED_BRAND_SOV_MONTHLY_SQL =
            "";

}
