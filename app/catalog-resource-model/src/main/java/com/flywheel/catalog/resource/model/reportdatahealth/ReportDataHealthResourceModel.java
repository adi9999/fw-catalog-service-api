package com.flywheel.catalog.resource.model.reportdatahealth;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author oharoon
 *
 */
@JsonInclude(Include.NON_NULL)
public class ReportDataHealthResourceModel {

	private String type;
	
	private String interval;
	
	private String distributorView;
	
	private List<String> dates;

	public String getType()
	{
		return type;
	}

	public void setType(String type)
	{
		this.type = type;
	}

	public List<String> getDates()
	{
		return dates;
	}

	public void setDates(List<String> dates)
	{
		this.dates = dates;
	}

	public String getInterval() {
		return interval;
	}

	public void setInterval(String interval) {
		this.interval = interval;
	}

	public String getDistributorView() {
		return distributorView;
	}

	public void setDistributorView(String distributorView) {
		this.distributorView = distributorView;
	}
	
}
