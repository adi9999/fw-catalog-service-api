package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmModel;
import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmTotalModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ProfitabilityNetPPMFilter;

import java.util.List;

public interface ProfitabilityNetPPMService {

    /**
     * returns export file url
     * @param filter
     * @return
     */
    String generateExportByFilter(ProfitabilityNetPPMFilter filter);

    /**
     * Retrieves all asin level data based on provided filter and paging attributes
     *
     * @param filter
     * @return PaginationList<ProfitabilityNetPpmModel>
     */
    PaginationList<ProfitabilityNetPpmModel> findAll(ProfitabilityNetPPMFilter filter);

    ProfitabilityNetPpmTotalModel getTotalRowData(ProfitabilityNetPPMFilter filter);
}
