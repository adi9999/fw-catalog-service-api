package com.flywheel.catalog.api.model.clipper;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.Map;

public class ClipperVariatedGraphModel {

    private String dateKey;
    private String brand;
    private Long value;

    public ClipperVariatedGraphModel(String dateKey, String brand, Long value) {
        this.dateKey = dateKey;
        this.brand = brand;
        this.value = value;
    }

    public ClipperVariatedGraphModel(Map<String, Object> row) {
        this.dateKey = row.get("datekey") == null ? StringUtils.EMPTY : ((Date) (row.get("datekey"))).toString();
        this.brand = row.getOrDefault("brand", null) == null ? null
                : ( row.get("brand")).toString();
        this.value = row.getOrDefault("value", null) == null ? null
                : ((Long) row.get("value")).longValue();
    }

    public static ClipperVariatedGraphModel build(Map<String, Object> row) {
        return new ClipperVariatedGraphModel(row);
    }

    public String getDateKey() {
        return dateKey;
    }

    public void setDateKey(String dateKey) {
        this.dateKey = dateKey;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public Long getValue() {
        return value;
    }

    public void setValue(Long value) {
        this.value = value;
    }
}
