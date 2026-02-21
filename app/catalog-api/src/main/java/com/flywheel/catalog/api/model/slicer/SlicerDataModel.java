package com.flywheel.catalog.api.model.slicer;

import com.flywheel.commons.datatype.RetailSlicerMetric;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author akhawar
 */

public class SlicerDataModel {

	private final static Logger LOGGER = LoggerFactory.getLogger(SlicerDataModel.class);

	private String dateKey;
	private Long segmentationValueId;
	private String segmentationValue;

	public Long getBusinessUnitId() {
		return businessUnitId;
	}

	public void setBusinessUnitId(Long businessUnitId) {
		this.businessUnitId = businessUnitId;
	}

	private Long businessUnitId;

	public String getBusinessUnitName() {
		return businessUnitName;
	}

	public void setBusinessUnitName(String businessUnitName) {
		this.businessUnitName = businessUnitName;
	}

	private String businessUnitName;
	private Double value;
	private Long asinId;
	private String asin;
	private String asinTitle;
	private String clientAccountName;
	private Map<String, Double> dateValues;
	private Double percentage;
	private String distributorView;

	public static SlicerDataModel buildForSegmentAggregate(ResultSet resultSet, RetailSlicerMetric retailSlicerMetric) {
		SlicerDataModel slicerDataModel = new SlicerDataModel();
		try {
			int columnCount = resultSet.getMetaData().getColumnCount();
			java.util.List<String> columns = new ArrayList<>();
			for (int i = 1; i <= columnCount; i++) // skipping total count column at index 1
			{
				columns.add(resultSet.getMetaData().getColumnLabel(i));
			}

			slicerDataModel.dateKey = resultSet.getString("dateKey");
			if (StringUtils.join(columns, ",").contains("segmentationvalueid"))
				slicerDataModel.segmentationValueId = resultSet.getLong("segmentationValueId");
			if (StringUtils.join(columns, ",").contains("segmentationvalue"))
				slicerDataModel.segmentationValue = resultSet.getString("segmentationValue");
			if (StringUtils.join(columns, ",").contains("businessunit_bk"))
				slicerDataModel.businessUnitId = resultSet.getLong("businessunit_bk");
			if (StringUtils.join(columns, ",").contains("businessunitname"))
				slicerDataModel.businessUnitName = resultSet.getString("businessunitname");
			slicerDataModel.value = resultSet.getDouble(retailSlicerMetric.getAlias());
			slicerDataModel.value = resultSet.wasNull() ? null : slicerDataModel.value;
			slicerDataModel.percentage = resultSet.getDouble(retailSlicerMetric.getAlias() + "Percentage");
			slicerDataModel.percentage = resultSet.wasNull() ? null : slicerDataModel.percentage;
			if (StringUtils.join(columns, ",").contains("distributorview"))
				slicerDataModel.distributorView = resultSet.getString("distributorView");
			if (StringUtils.join(columns, ",").contains("asin_bk"))
				slicerDataModel.asin = resultSet.getString("asin_bk").trim();

		} catch (SQLException e) {
			LOGGER.error(e.getMessage(), e);
		}
		return slicerDataModel;
	}

	public static SlicerDataModel buildForAsinAggregate(ResultSet resultSet) {
		SlicerDataModel slicerDataModel = new SlicerDataModel();
		try {
			slicerDataModel.asinId = resultSet.getLong("asinId");
			slicerDataModel.asin = resultSet.getString("asin");
			slicerDataModel.asinTitle = resultSet.getString("asinTitle");
			slicerDataModel.clientAccountName = resultSet.getString("clientAccountName");
			slicerDataModel.dateValues = new LinkedHashMap<>();
			for (int column = 6; column <= resultSet.getMetaData().getColumnCount(); column++) {
				String columnKey = resultSet.getMetaData().getColumnLabel(column);
				Double value = resultSet.getDouble(columnKey);
				value = resultSet.wasNull() ? null : value;
				String dateKey = LocalDate
						.parse(columnKey.replace("_", StringUtils.EMPTY), DateTimeFormatter.ofPattern("yyyyMMdd"))
						.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
				slicerDataModel.dateValues.put(dateKey, value);
			}
		} catch (SQLException e) {
			LOGGER.error(e.getMessage(), e);
		}
		return slicerDataModel;
	}

	public static SlicerDataModel buildForAsinAggregate(Long asinId, String asin, String asinTitle, String clientAccountName, Map<String, Double> dateValues) {

		SlicerDataModel slicerDataModel = new SlicerDataModel();
		slicerDataModel.asinId = asinId;
		slicerDataModel.asin = asin;
		slicerDataModel.asinTitle = asinTitle;
		slicerDataModel.clientAccountName = clientAccountName;
		slicerDataModel.dateValues = dateValues;
//					new LinkedHashMap<>();
//			for (int column = 6; column <= resultSet.getMetaData().getColumnCount(); column++) {
//				String columnKey = resultSet.getMetaData().getColumnLabel(column);
//				Double value = resultSet.getDouble(columnKey);
//				value = resultSet.wasNull() ? null : value;
//				String dateKey = LocalDate
//						.parse(columnKey.replace("_", StringUtils.EMPTY), DateTimeFormatter.ofPattern("yyyyMMdd"))
//						.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
//				slicerDataModel.dateValues.put(dateKey, value);

		return slicerDataModel;
	}

	public static SlicerDataModel buildForAsinAggregateAggBU(Long asinId, String asin,Long businessUnitId, String businessUnit, String asinTitle, String clientAccountName, Map<String, Double> dateValues) {

		SlicerDataModel slicerDataModel = new SlicerDataModel();
		slicerDataModel.asinId = asinId;
		slicerDataModel.asin = asin;
		slicerDataModel.asinTitle = asinTitle;
		slicerDataModel.clientAccountName = clientAccountName;
		slicerDataModel.dateValues = dateValues;
		slicerDataModel.businessUnitId=businessUnitId;
		slicerDataModel.businessUnitName = businessUnit;
		return slicerDataModel;
	}

	public String getDateKey() {
		return dateKey;
	}

	public void setDateKey(String dateKey) {
		this.dateKey = dateKey;
	}

	public Long getSegmentationValueId() {
		return segmentationValueId;
	}

	public void setSegmentationValueId(Long segmentationValueId) {
		this.segmentationValueId = segmentationValueId;
	}

	public String getSegmentationValue() {
		return segmentationValue;
	}

	public void setSegmentationValue(String segmentationValue) {
		this.segmentationValue = segmentationValue;
	}

	public Double getValue() {
		return value;
	}

	public void setValue(Double value) {
		this.value = value;
	}

	public LocalDate getLocalDate() {
		return LocalDate.parse(this.dateKey, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
	}

	public Long getAsinId() {
		return asinId;
	}

	public void setAsinId(Long asinId) {
		this.asinId = asinId;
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

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}

	public Map<String, Double> getDateValues() {
		return dateValues;
	}

	public void setDateValues(Map<String, Double> dateValues) {
		this.dateValues = dateValues;
	}

	public Double getPercentage() {
		return percentage;
	}

	public void setPercentage(Double percentage) {
		this.percentage = percentage;
	}

	public String getDistributorView() {
		return distributorView;
	}

	public void setDistributorView(String distributorView) {
		this.distributorView = distributorView;
	}

}
