package com.flywheel.catalog.api.model.sov;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * @author akhawar
 */

public class SovDataModel {

    private String date;
    private Integer hour;
    private String timeZone;
    private String keyword;
    private String placement;
    private String brandName;
    private String asin;
    private String asinTitle;
    private Double sharePercentage;
    private Long rank;
    private Long sfr;
    private Double searchIndex;
    private Double weight;
    private Double exponent;
    private Boolean isMissingSfr = Boolean.FALSE;
    private String groupName;
    private String color;
    private Long groupId;
    private Long brandId;
    private Double groupSharePercentage;
    private Double asinShare ;
    private Long keywordCount;
    private Long asinCount;

    public SovDataModel() {

    }

    //copy constructor
    public SovDataModel(final SovDataModel model) {
        this.date = model.date;
        this.hour = model.hour;
        this.timeZone = model.timeZone;
        this.keyword = model.keyword;
        this.placement = model.placement;
        this.brandName = model.brandName;
        this.asin = model.asin;
        this.asinTitle = model.getAsinTitle();
        this.sharePercentage = model.sharePercentage;
        this.rank = model.rank;
        this.sfr = model.sfr;
        this.searchIndex = model.searchIndex;
        this.weight = model.weight;
        this.exponent = model.exponent;
        this.isMissingSfr = model.isMissingSfr;
        this.groupName = model.groupName;
        this.color = model.color;
        this.groupId = model.groupId;
        this.brandId = model.brandId;
        this.asinShare = model.asinShare;
        this.keywordCount = model.keywordCount;
        this.asinCount = model.asinCount;

    }

    private SovDataModel(Map<String, Object> row) {
        this.date =  (String) row.getOrDefault("dateKey", null);
        this.hour = row.getOrDefault("hour", null) == null ? null : (Integer) row.get("hour");
        this.timeZone = (String) row.getOrDefault("time_zone", null);
        this.keyword = (String) row.getOrDefault("keyword", null);
        this.placement = (String) row.getOrDefault("placement", null);
        this.brandName = (String) row.getOrDefault("brandName", null);
        this.asin = row.getOrDefault("asin", null) == null ? StringUtils.EMPTY : (String) row.get("asin");
        ;
        this.asinTitle = row.getOrDefault("title", null) == null ? StringUtils.EMPTY : (String) row.get("title");
        this.sharePercentage = row.getOrDefault("sharePercentage", null) == null ? null : ((BigDecimal) row.get("sharePercentage")).doubleValue();
        this.rank = row.getOrDefault("rank", null) == null ? null : (Long) row.get("rank");
        this.sfr = row.getOrDefault("sfr", null) == null ? null : (Long) row.get("sfr");
        this.searchIndex = row.getOrDefault("search_index", null) == null ? null : (Double) row.get("search_index");
        this.exponent = row.getOrDefault("exponent", null) == null ? null : ((BigDecimal) row.get("exponent")).doubleValue();
        this.groupName = row.getOrDefault("group_name", null) == null ? null : (String) row.get("group_name");
        this.color = row.getOrDefault("color", null) == null ? null : (String) row.get("color");
        this.groupId = row.getOrDefault("group_id", null) == null ? null : (Long) row.get("group_id");
        this.brandId = row.getOrDefault("brand_id", null) == null ? null : (Long) row.get("brand_id");
        this.asinShare = row.getOrDefault("share", null) == null ? 0 : ((BigDecimal) row.get("share")).doubleValue();
        this.keywordCount = row.getOrDefault("keyword_count_sum", null) == null ? 0 : Long.valueOf(row.get("keyword_count_sum").toString());
        this.asinCount = row.getOrDefault("asin_sku_count_sum", null) == null ? 0 : Long.valueOf(row.get("asin_sku_count_sum").toString());

    }

    public static SovDataModel build(Map<String, Object> row) {
        return new SovDataModel(row);
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Integer getHour() {
        return hour;
    }

    public void setHour(Integer hour) {
        this.hour = hour;
    }

    public String getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getPlacement() {
        return placement;
    }

    public void setPlacement(String placement) {
        this.placement = placement;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getAsin() {
        return asin;
    }

    public void setAsin(String asin) {
        this.asin = asin;
    }

    public String getAsinTitle() {
        return asinTitle;
    }

    public void setAsinTitle(String asinTitle) {
        this.asinTitle = asinTitle;
    }

    public Double getSharePercentage() {
        return sharePercentage;
    }

    public void setSharePercentage(Double sharePercentage) {
        this.sharePercentage = sharePercentage;
    }

    public Long getRank() {
        return rank;
    }

    public void setRank(Long rank) {
        this.rank = rank;
    }

    public LocalDate getParsedLocalDate() {
        return LocalDate.parse(this.date, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public Long getSfr() {
        return sfr;
    }

    public void setSfr(Long sfr) {
        this.sfr = sfr;
    }

    public Double getSearchIndex() {
        return searchIndex;
    }

    public void setSearchIndex(Double searchIndex) {
        this.searchIndex = searchIndex;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public Double getExponent() {
        return exponent;
    }

    public void setExponent(Double exponent) {
        this.exponent = exponent;
    }

    public Boolean getMissingSfr() {
        return isMissingSfr;
    }

    public void setMissingSfr(Boolean missingSfr) {
        isMissingSfr = missingSfr;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public Double getGroupSharePercentage() {
        return groupSharePercentage;
    }

    public void setGroupSharePercentage(Double groupSharePercentage) {
        this.groupSharePercentage = groupSharePercentage;
    }

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }

    public Double getAsinShare() {
        return asinShare;
    }

    public void setAsinShare(Double asinShare) {
        this.asinShare = asinShare;
    }

    public Long getKeywordCount() {
        return keywordCount;
    }

    public void setKeywordCount(Long keywordCount) {
        this.keywordCount = keywordCount;
    }

    public Long getAsinCount() {
        return asinCount;
    }

    public void setAsinCount(Long asinCount) {
        this.asinCount = asinCount;
    }
}
