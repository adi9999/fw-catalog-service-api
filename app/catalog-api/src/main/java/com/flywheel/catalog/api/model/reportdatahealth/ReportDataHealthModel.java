package com.flywheel.catalog.api.model.reportdatahealth;

import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author oharoon
 *
 */

public class ReportDataHealthModel {

	private String clientAccountName;
	private String dataSource;
	private String distributorView;
	private String metric;
	private String issueIdentified;
	private String interval;
	private List<String> dates;
	private List<LocalDateTime> localDates;
	private String businessUnitName;

	public ReportDataHealthModel() { }

	private ReportDataHealthModel(Map<String, Object> row) {
		this.clientAccountName = (String) row.getOrDefault("client_account_name", null);
		this.dataSource = (String) row.getOrDefault("clientaccount_category", null);
		this.distributorView = (String) row.getOrDefault("distributorview", null);
		this.metric = (String) row.getOrDefault("table_name", null);
		this.issueIdentified = (String) row.getOrDefault("check_title", null);
		this.interval = (String) row.getOrDefault("interval", null);
		this.localDates = parseDetailedLog((String) row.getOrDefault("detailed_log", StringUtils.EMPTY));
		this.businessUnitName = (String) row.getOrDefault("business_unit_name", null);
	}
	
	private ReportDataHealthModel(Map<String, Object> row, Boolean isPOModel) {
		this.clientAccountName = (String) row.getOrDefault("client_account_name", null);
		this.dataSource = (String) row.getOrDefault("clientaccount_category", null);
		this.issueIdentified = (String) row.getOrDefault("check_title", null);
		this.interval = (String) row.getOrDefault("interval", null);
		this.localDates = Arrays.stream(((String) row.getOrDefault("detailed_log", StringUtils.EMPTY)).split(","))
				.map(x -> LocalDateTime.of(LocalDate.parse(x, DateTimeFormatter.ofPattern("yyyyMMdd")), LocalTime.MIDNIGHT))
				.collect(Collectors.toList());

		if (!isPOModel) {
			this.distributorView = (String) row.getOrDefault("distributorview", null);
			this.metric = (String) row.getOrDefault("table_name", null);
			
		}
	}

	public static ReportDataHealthModel build(Map<String, Object> row) {
		return new ReportDataHealthModel(row);
	}
	
	public static ReportDataHealthModel buildPOModel(Map<String, Object> row) {
		return new ReportDataHealthModel(row, Boolean.TRUE);
	}

	public static List<LocalDateTime> parseDetailedLog(String detailedLog) {
		return Arrays.stream(detailedLog.split(","))
				.map(ReportDataHealthModel::parseDateTime)
				.collect(Collectors.toList());
	}

	private static LocalDateTime parseDateTime(String str) {
		try {
			return LocalDateTime.parse(str, DateTimeFormatter.ofPattern("yyyyMMdd : H"));
		} catch (Exception e1) {
			try {
				LocalDate date = LocalDate.parse(str, DateTimeFormatter.ofPattern("yyyyMMdd"));
				return date.atStartOfDay();
			} catch (Exception e2) {
				throw new RuntimeException("Failed to parse date time string: " + str, e2);
			}
		}
	}

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}

	public String getDataSource() {
		return dataSource;
	}

	public void setDataSource(String dataSource) {
		this.dataSource = dataSource;
	}

	public String getDistributorView() {
		return distributorView;
	}

	public void setDistributorView(String distributorView) {
		this.distributorView = distributorView;
	}

	public String getMetric() {
		return metric;
	}

	public void setMetric(String metric) {
		this.metric = metric;
	}

	public String getIssueIdentified() {
		return issueIdentified;
	}

	public void setIssueIdentified(String issueIdentified) {
		this.issueIdentified = issueIdentified;
	}

	public String getInterval() {
		return interval;
	}

	public void setInterval(String interval) {
		this.interval = interval;
	}

	public List<String> getDates() {
		return dates;
	}

	public void setDates(List<String> dates) {
		this.dates = dates;
	}

	public List<LocalDateTime> getLocalDates() {
		return localDates;
	}

	public void setLocalDates(List<LocalDateTime> localDates) {
		this.localDates = localDates;
	}

	public String getBusinessUnitName() {
		return businessUnitName;
	}

	public void setBusinessUnitName(String businessUnitName) {
		this.businessUnitName = businessUnitName;
	}

	//	private String type;
//
//	private List<String> dates;
//
//	private List<LocalDate> localDates;
//
//	private String interval ;
//
//	private String distributorView;
//
//	private String dataSource;
//
//	public String getType()
//	{
//		return type;
//	}
//
//	public void setType(String type)
//	{
//		this.type = type;
//	}
//
//	public List<String> getDates()
//	{
//		return dates;
//	}
//
//	public void setDates(List<String> dates)
//	{
//		this.dates = dates;
//	}
//
//	public List<LocalDate> getLocalDates() {
//		return localDates;
//	}
//
//	public void setLocalDates(List<LocalDate> localDates) {
//		this.localDates = localDates;
//	}
//
//	public String getInterval() {
//		return interval;
//	}
//
//	public void setInterval(String interval) {
//		this.interval = interval;
//	}
//
//	public String getDistributorView() {
//		return distributorView;
//	}
//
//	public void setDistributorView(String distributorView) {
//		this.distributorView = distributorView;
//	}
//
//	public String getDataSource() {
//		return dataSource;
//	}
//
//	public void setDataSource(String dataSource) {
//		this.dataSource = dataSource;
//	}
//
//	public void sortDatesAscending() {
//		this.getDates().sort(Comparator.comparing(x -> LocalDate.parse(x, DateTimeFormatter.ofPattern("yyyy-MM-dd"))));
//	}
//
//	public static ReportDataHealthModel build(String type, List<String> dates) {
//
//		ReportDataHealthModel model = new ReportDataHealthModel();
//		model.setType(type);
//		model.setDates(dates);
//
//		return model;
//	}
//
//	public static ReportDataHealthModel build(String type, String interval, String distributorView, String dataSource, List<LocalDate> localDates) {
//
//		ReportDataHealthModel model = new ReportDataHealthModel();
//		model.setType(type);
//		model.setLocalDates(localDates);
//		model.setInterval(interval);
//		model.setDataSource(dataSource);
//		model.setDistributorView(distributorView);
//
//		return model;
//	}
}
