package com.flywheel.catalog.api.model.casecreator;

import com.flywheel.commons.model.AbstractModel;

/**
 * @author z.shahid
 *
 */
public class CaseTypeInputFieldModel extends AbstractModel {

	private String label;

	private String value;

	private Boolean active = Boolean.TRUE;

	private Boolean optionalField = Boolean.FALSE;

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

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public Boolean getOptionalField() {
		return optionalField;
	}

	public void setOptionalField(Boolean optionalField) {
		this.optionalField = optionalField;
	}
}
