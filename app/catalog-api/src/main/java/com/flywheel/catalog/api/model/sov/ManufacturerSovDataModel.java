package com.flywheel.catalog.api.model.sov;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * @author aasghar
 */

public class ManufacturerSovDataModel {
	
	private String date;
    
    private String timeZone;
    
    private String keyword;
    
    private String placement;
    
    private String manufacturerName;
    
    private Double sharePercentage;
    
    public ManufacturerSovDataModel() {}
    
    public ManufacturerSovDataModel(Map<String, Object> row) {
    	this.date = (String) row.getOrDefault("dateKey", null);
//      this.timeZone = (String) row.getOrDefault("time_zone", null);
        this.keyword = (String) row.getOrDefault("keyword", null);
        this.placement = (String) row.getOrDefault("placement", null);
        this.manufacturerName = (String) row.getOrDefault("manufacturerName", null);
        this.sharePercentage = row.getOrDefault("sharePercentage", null) == null ? null : ((BigDecimal) row.get("sharePercentage")).doubleValue();
    }
    
    public static ManufacturerSovDataModel build(Map<String, Object> row) {
        return new ManufacturerSovDataModel(row);
    }
    
	/**
	 * @return the date
	 */
	public String getDate() {
		return date;
	}

	/**
	 * @param date the date to set
	 */
	public void setDate(String date) {
		this.date = date;
	}
	
	/**
	 * @return the timeZone
	 */
	public String getTimeZone() {
		return timeZone;
	}

	/**
	 * @param timeZone the timeZone to set
	 */
	public void setTimeZone(String timeZone) {
		this.timeZone = timeZone;
	}

	/**
	 * @return the keyword
	 */
	public String getKeyword() {
		return keyword;
	}

	/**
	 * @param keyword the keyword to set
	 */
	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}

	/**
	 * @return the placement
	 */
	public String getPlacement() {
		return placement;
	}

	/**
	 * @param placement the placement to set
	 */
	public void setPlacement(String placement) {
		this.placement = placement;
	}

	/**
	 * @return the manufacturerName
	 */
	public String getManufacturerName() {
		return manufacturerName;
	}

	/**
	 * @param manufacturerName the manufacturerName to set
	 */
	public void setManufacturerName(String manufacturerName) {
		this.manufacturerName = manufacturerName;
	}

	/**
	 * @return the sharePercentage
	 */
	public Double getSharePercentage() {
		return sharePercentage;
	}

	/**
	 * @param sharePercentage the sharePercentage to set
	 */
	public void setSharePercentage(Double sharePercentage) {
		this.sharePercentage = sharePercentage;
	}
	
	public LocalDate getParsedLocalDate() {
        return LocalDate.parse(this.date, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

}
