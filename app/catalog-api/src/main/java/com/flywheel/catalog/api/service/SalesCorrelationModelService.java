package com.flywheel.catalog.api.service;


import com.flywheel.catalog.api.model.salescorrelationmodel.SalesCorrelationModel;
import com.flywheel.catalog.api.model.salescorrelationmodel.SalesCorrelationModelDetailModel;
import com.flywheel.catalog.api.model.salescorrelationmodel.SalesCorrelationModelSummaryModel;
import com.flywheel.commons.filter.SalesCorrelationModelFilter;

/**
 * @author Connor McCarthy
 */

public interface SalesCorrelationModelService {
    SalesCorrelationModelSummaryModel getSalesCorrelationModelSummary(SalesCorrelationModelFilter filter, String aggBUIds, String authToken);

    SalesCorrelationModelDetailModel getSalesCorrelationModelDetail(SalesCorrelationModelFilter filter, String aggBUIds, String authToken);

    SalesCorrelationModel getSalesCorrelationModelResults(SalesCorrelationModelFilter filter, String aggBUIds);

    String generateExportByFilter(SalesCorrelationModelFilter filter, String aggBUIds);
}
