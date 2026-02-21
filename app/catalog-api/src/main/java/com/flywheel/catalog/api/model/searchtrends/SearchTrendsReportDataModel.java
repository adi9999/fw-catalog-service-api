package com.flywheel.catalog.api.model.searchtrends;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.Map;


/**
* @author oharoon
*
*/

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SearchTrendsReportDataModel
{
	private String countryDepartment;

	private String mostRecentWeek;
	
	private String searchTerm;
	
	private String fourWkAgoDate;
	
	private Long SFRLW;
	
	private Long SFR4WkAgo;
	
	private Long SFRLY;
	
	private Double avgRating;
	
	private Long avgReviews;
	
	private Double avgSalesPrice;

	private Long SFRLWminusSFR4WkAgo;

	private Long SFRLWminusSFRLY;
	
	
	public SearchTrendsReportDataModel(){

    }

    private SearchTrendsReportDataModel(Map<String, Object> row)
	{
        this.countryDepartment = (String) row.getOrDefault("country-department", null);
        this.mostRecentWeek = row.getOrDefault("most_recent_date", null) == null ? null : ((Date) row.get("most_recent_date")).toString();
        this.searchTerm = (String) row.getOrDefault("ytdst", null);
        this.fourWkAgoDate = row.getOrDefault("4wa_date", null) == null ? null : ((Date) row.get("4wa_date")).toString();
        this.SFRLW = row.getOrDefault("search_frequency_rank", null) == null ? null : (Long) row.get("search_frequency_rank");
        this.SFR4WkAgo = row.getOrDefault("sfr_4wa", null) == null ? null : (Long) row.get("sfr_4wa");
        this.SFRLY = row.getOrDefault("ytd_sfr", null) == null ? null : (Long) row.get("ytd_sfr");
        this.avgRating = row.getOrDefault("avg_rating", null) == null ? null : (Double) row.get("avg_rating");
        this.avgReviews = row.getOrDefault("avg_reviews", null) == null ? null : (Long) row.get("avg_reviews");
        this.avgSalesPrice = row.getOrDefault("avg_sales_price", null) == null ? null : ((BigDecimal) row.get("avg_sales_price")).doubleValue();
		this.SFRLWminusSFR4WkAgo = row.getOrDefault("sfrlw_minus_4wa", null) == null ? null : (Long) row.get("sfrlw_minus_4wa");
		this.SFRLWminusSFRLY = row.getOrDefault("sfrlw_minus_sfrly", null) == null ? null : (Long) row.get("sfrlw_minus_sfrly");
        
    }

    public static SearchTrendsReportDataModel build(Map<String, Object> row) {
        return new SearchTrendsReportDataModel(row);
    }

	public String getCountryDepartment()
	{
		return countryDepartment;
	}

	public String getMostRecentWeek()
	{
		return mostRecentWeek;
	}

	public String getSearchTerm()
	{
		return searchTerm;
	}

	public String getFourWkAgoDate()
	{
		return fourWkAgoDate;
	}

	public Long getSFRLW()
	{
		return SFRLW;
	}

	public Long getSFR4WkAgo()
	{
		return SFR4WkAgo;
	}

	public Long getSFRLY()
	{
		return SFRLY;
	}

	public Double getAvgRating()
	{
		return avgRating;
	}

	public Long getAvgReviews() {
		return avgReviews;
	}

	public Double getAvgSalesPrice()
	{
		return avgSalesPrice;
	}

	public Long getSFRLWminusSFR4WkAgo() {
		return SFRLWminusSFR4WkAgo;
	}

	public Long getSFRLWminusSFRLY() {
		return SFRLWminusSFRLY;
	}

}
