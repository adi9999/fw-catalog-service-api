package com.flywheel.catalog.api.model.pdp;

/**
 * @author z.shahid
 * 
 */

public class PdpColumnModel {

	String value;

	String label;

	public static PdpColumnModel build(String label, String value) {
		
		PdpColumnModel model = new PdpColumnModel();
		model.setLabel(label);
		model.setValue(value);
		
		return model;
	}
	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

}
