package com.flywheel.catalog.api.model.sov;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.Map;

/**
 * @author oharoon
 * 
 */

public class ReverseSovDataModel
{
	
	private String keyword;
	
	private String placement;
	
	private Integer hour;
	
	private Double share;
	
	private String startDate;
	
	private Long searchFrequencyRank;

	private Integer keywordCount;

	private Integer brandCount;

	public ReverseSovDataModel(Map<String, Object> row) {
        this.keyword = (String) row.getOrDefault("keyword", null);
        this.placement = (String) row.getOrDefault("placement", null);
        this.hour = (Integer) row.getOrDefault("hour", null);
        this.share = row.getOrDefault("sum_share", null) == null ? null : ((BigDecimal) row.get("sum_share")).doubleValue();
        this.startDate = row.getOrDefault("date", null) == null ? null : ((Date) row.get("date")).toString();
        this.searchFrequencyRank = (Long) row.getOrDefault("search_frequency_rank", null);
        this.keywordCount = (Integer) row.getOrDefault("category_rank", null);
		this.brandCount = (Integer) row.getOrDefault("brand_rank", null);
    }
	
	public static ReverseSovDataModel build(Map<String, Object> row)
	{
		return new ReverseSovDataModel(row);
	}

	public String getKeyword()
	{
		return keyword;
	}

	public String getPlacement()
	{
		return placement;
	}

	public Integer getHour()
	{
		return hour;
	}

	public Double getShare()
	{
		return share;
	}

	public String getStartDate()
	{
		return startDate;
	}

	public Long getSearchFrequencyRank()
	{
		return searchFrequencyRank;
	}

	public Integer getKeywordCount()
	{
		return keywordCount;
	}

	public Integer getBrandCount()
	{
		return brandCount;
	}

}
