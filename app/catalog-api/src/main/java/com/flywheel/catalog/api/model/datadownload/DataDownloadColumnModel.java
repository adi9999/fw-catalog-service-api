package com.flywheel.catalog.api.model.datadownload;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.validation.constraints.Size.List;

import com.flywheel.commons.datatype.DataDownloadType;
import com.flywheel.commons.model.AbstractModel;

/**
 * 
 * @author mhameed
 *
 */
public class DataDownloadColumnModel extends AbstractModel {

	private String label;

	private String value;

	private DataDownloadType type;

	public DataDownloadColumnModel() {
	}

	private DataDownloadColumnModel(String label, String value, DataDownloadType type) {

		this.label = label;
		this.value = value;
		this.type = type;
	}

	public static DataDownloadColumnModel build(String label, String value, DataDownloadType type) {

		DataDownloadColumnModel model = new DataDownloadColumnModel(label, value, type);
		return model;
	}

	@NotNull(message = "Data download column label is required")
	@List({ @Size(min = 1, message = "Data download column label is required"),
			@Size(max = 100, message = "Data download column label should not be more than 100 characters long") })
	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	@NotNull(message = "Data download column value is required")
	@List({ @Size(min = 1, message = "Data download column value is required"),
			@Size(max = 100, message = "Data download column value should not be more than 100 characters long") })
	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	@NotNull(message = "Data download type is required")
	public DataDownloadType getType() {
		return type;
	}

	public void setType(DataDownloadType type) {
		this.type = type;
	}

}
