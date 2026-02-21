package com.flywheel.catalog.api.model.clipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.StringUtils;

import java.sql.Date;
import java.util.Map;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClipperTimeGraphModel {

    private String datekey;

    private Long casesSubmitted;

    public ClipperTimeGraphModel(Map<String, Object> row) {
        this.datekey = row.get("date_key") == null ? StringUtils.EMPTY : ((Date) (row.get("date_key"))).toString();
        this.casesSubmitted = row.getOrDefault("totalSubmittedCases", null) == null ? null
                : ((Long) row.get("totalSubmittedCases"));
    }

    public static ClipperTimeGraphModel build(Map<String, Object> row){
        return new ClipperTimeGraphModel(row);
    }

    public String getDatekey() {
        return datekey;
    }

    public void setDatekey(String datekey) {
        this.datekey = datekey;
    }

    public Long getCasesSubmitted() {
        return casesSubmitted;
    }

    public void setCasesSubmitted(Long casesSubmitted) {
        this.casesSubmitted = casesSubmitted;
    }
}
