package com.flywheel.catalog.api.repository;


import com.flywheel.catalog.api.model.salescorrelationmodel.SalesCorrelationModelValueModel;
import com.flywheel.commons.filter.SalesCorrelationModelFilter;

import java.util.List;

/**
 * @author Connor McCarthy
 */

public interface SalesCorrelationModelRepository {

    /**
     * Pulls sales metrics for current period, the previous period, and the
     * Leverages a database Temp Table.
     *
     * @param filter
     * @param tempTableName
     */
    List<SalesCorrelationModelValueModel> getSalesMetrics(SalesCorrelationModelFilter filter, String tempTableName);

    /**
     * Pulls sales metrics for current period, the previous period, and the
     * Leverages a database Temp Table.
     *
     * @param filter
     * @param tempTableName
     */
    List<SalesCorrelationModelValueModel> getSalesByClientAccount(SalesCorrelationModelFilter filter, String tempTableName);

    /**
     * Pulls glance metrics for current period, the previous period, and the
     * Leverages a database Temp Table.
     *
     * @param filter
     * @param tempTableName
     */
    List<SalesCorrelationModelValueModel> getGlanceViewMetrics(SalesCorrelationModelFilter filter, String tempTableName);

    /**
     * Pulls sponsored product spend metrics
     *
     * @param filter
     */
    List<SalesCorrelationModelValueModel> getSponsoredProductSpendMetrics(SalesCorrelationModelFilter filter, String aggBUIds, String tempTableName);

    /**
     * BusinessUnit/clientaccount products most impacted by
     *
     * @param tempTableName
     */
    List<SalesCorrelationModelValueModel> getSalesCorrelationModelProducts(String tempTableName, String startDate, String endDate, String currencyCode, List<Long> clientAccountIds);

    public String generateTempTable(SalesCorrelationModelFilter filter, String aggBUIds);

    /**
     * Drops the provided table (Temporary Table) if it exists.
     *
     * @param tableName
     */
    void dropTempTable(String tableName);

    List<SalesCorrelationModelValueModel> getSalesCorrelationModelEvents(SalesCorrelationModelFilter filter, String table, String aggBuIds);
    Double getErrorRate(SalesCorrelationModelFilter filter);
    String getSalesCorrelationModelProductsQuery(String tempTableName, String startDate, String endDate, String currencyCode);
    String getTempTableQuery(SalesCorrelationModelFilter filter, String tempTableName);

}