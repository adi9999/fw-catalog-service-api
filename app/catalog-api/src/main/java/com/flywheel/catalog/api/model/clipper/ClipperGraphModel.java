package com.flywheel.catalog.api.model.clipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.Map;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClipperGraphModel {

     private String datekey;

     private Double percentageCorrectVariations;

     private Double percentageFreeOf3PViolation;

     private Double percentageCorrectCases;

     private Double percentageCorrectBulletsCases;

     private Double percentageCorrectDescriptionCases;

     public ClipperGraphModel(Map<String, Object> row) {
        this.datekey = row.get("date_key") == null ? StringUtils.EMPTY : ((Date) (row.get("date_key"))).toString();
        this.percentageCorrectVariations = row.getOrDefault("percentageCorrectVariations", null) == null ? null
                : ((BigDecimal) row.get("percentageCorrectVariations")).doubleValue();
        this.percentageFreeOf3PViolation = row.getOrDefault("percentageFreeOf3PViolation", null) == null ? null
                : ((BigDecimal) row.get("percentageFreeOf3PViolation")).doubleValue();;
        this.percentageCorrectCases = row.getOrDefault("percentageCorrectCases", null) == null ? null
                : ((BigDecimal) row.get("percentageCorrectCases")).doubleValue();;
        this.percentageCorrectBulletsCases = row.getOrDefault("percentageCorrectBulletsCases", null) == null ? null
                : ((BigDecimal) row.get("percentageCorrectBulletsCases")).doubleValue();;
        this.percentageCorrectDescriptionCases = row.getOrDefault("percentageCorrectDescriptionCases", null) == null ? null
                : ((BigDecimal) row.get("percentageCorrectDescriptionCases")).doubleValue();;
    }

    public static ClipperGraphModel build(Map<String, Object> row){
         return new ClipperGraphModel(row);
    }

    public String getDatekey() {
        return datekey;
    }

    public void setDatekey(String datekey) {
        this.datekey = datekey;
    }

    public Double getPercentageCorrectVariations() {
        return percentageCorrectVariations;
    }

    public void setPercentageCorrectVariations(Double percentageCorrectVariations) {
        this.percentageCorrectVariations = percentageCorrectVariations;
    }

    public Double getPercentageFreeOf3PViolation() {
        return percentageFreeOf3PViolation;
    }

    public void setPercentageFreeOf3PViolation(Double percentageFreeOf3PViolation) {
        this.percentageFreeOf3PViolation = percentageFreeOf3PViolation;
    }

    public Double getPercentageCorrectCases() {
        return percentageCorrectCases;
    }

    public void setPercentageCorrectCases(Double percentageCorrectCases) {
        this.percentageCorrectCases = percentageCorrectCases;
    }

    public Double getPercentageCorrectBulletsCases() {
        return percentageCorrectBulletsCases;
    }

    public void setPercentageCorrectBulletsCases(Double percentageCorrectBulletsCases) {
        this.percentageCorrectBulletsCases = percentageCorrectBulletsCases;
    }

    public Double getPercentageCorrectDescriptionCases() {
        return percentageCorrectDescriptionCases;
    }

    public void setPercentageCorrectDescriptionCases(Double percentageCorrectDescriptionCases) {
        this.percentageCorrectDescriptionCases = percentageCorrectDescriptionCases;
    }
}
