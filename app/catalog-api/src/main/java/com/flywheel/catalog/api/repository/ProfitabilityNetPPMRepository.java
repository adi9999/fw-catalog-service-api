package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmModel;
import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmTotalModel;
import com.flywheel.commons.filter.ProfitabilityNetPPMFilter;
import com.flywheel.commons.filter.RetailDashboardsFilter;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

import java.util.List;

public interface ProfitabilityNetPPMRepository {

    Pair<String, MapSqlParameterSource> generateAllDataQuery(ProfitabilityNetPPMFilter filter);

    List<ProfitabilityNetPpmModel> findAll(ProfitabilityNetPPMFilter filter);

    ProfitabilityNetPpmTotalModel getTotalRowData(ProfitabilityNetPPMFilter filter);

}
