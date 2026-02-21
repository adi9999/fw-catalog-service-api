package com.flywheel.catalog.api.model.clipper;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClipperTopGridModel  {
    private Long totalActiveRbsCases;
    private Double correctnessOfCatalog;
    private Double catalogWithCaseAutomation;
    private Double productDetailsFilledIn;
    private String lastSubmittedDate;

    public ClipperTopGridModel(Map<String, Object> row) {
        this.totalActiveRbsCases = row.getOrDefault("totalactiveRBScases", null) == null ? null
                : ((Long) row.get("totalactiveRBScases"));
        this.correctnessOfCatalog = row.getOrDefault("correctnessOfSite", null) == null ? null
                : ((BigDecimal) row.get("correctnessOfSite")).doubleValue();
        this.catalogWithCaseAutomation = row.getOrDefault("percentageOfCatalog", null) == null ? null
                : ((BigDecimal) row.get("percentageOfCatalog")).doubleValue();
        this.productDetailsFilledIn = row.getOrDefault("productsFilledIn", null) == null ? null
                : ((BigDecimal) row.get("productsFilledIn")).doubleValue();
        this.lastSubmittedDate = row.getOrDefault("lastSubmittedTime", null) == null ? null
                : (row.get("lastSubmittedTime")).toString().replaceAll("-","/");


    }

        public static ClipperTopGridModel build(Map<String, Object> row) {
        return new ClipperTopGridModel(row);
    }
    public Long getTotalActiveRbsCases() {
        return totalActiveRbsCases;
    }

    public void setTotalActiveRbsCases(Long totalActiveRbsCases) {
        this.totalActiveRbsCases = totalActiveRbsCases;
    }

    public Double getCorrectnessOfCatalog() {
        return correctnessOfCatalog;
    }

    public void setCorrectnessOfCatalog(Double correctnessOfCatalog) {
        this.correctnessOfCatalog = correctnessOfCatalog;
    }

    public Double getCatalogWithCaseAutomation() {
        return catalogWithCaseAutomation;
    }

    public void setCatalogWithCaseAutomation(Double catalogWithCaseAutomation) {
        this.catalogWithCaseAutomation = catalogWithCaseAutomation;
    }

    public Double getProductDetailsFilledIn() {
        return productDetailsFilledIn;
    }

    public void setProductDetailsFilledIn(Double productDetailsFilledIn) {
        this.productDetailsFilledIn = productDetailsFilledIn;
    }

    public String getLastSubmittedDate() {
        return lastSubmittedDate;
    }

    public void setLastSubmittedDate(String lastSubmittedDate) {
        this.lastSubmittedDate = lastSubmittedDate;
    }
}
