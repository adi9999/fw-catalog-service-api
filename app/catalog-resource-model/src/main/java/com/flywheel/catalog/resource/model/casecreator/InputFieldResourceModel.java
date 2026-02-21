package com.flywheel.catalog.resource.model.casecreator;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author z.shahid
 *
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class InputFieldResourceModel {

	private Long id;

	private String label;

	private String value;

	private Boolean optionalField;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public Boolean getOptionalField() {
		return optionalField;
	}

	public void setOptionalField(Boolean optionalField) {
		this.optionalField = optionalField;
	}
}
