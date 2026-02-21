package com.flywheel.catalog.api.model.availabilitybuybox;

public class AvailabilityWidgetModel {

	private String instockPercentage;

	private String stockExceptions;

	public static AvailabilityWidgetModel build(String instockPercentage, String stockExceptions) {

		AvailabilityWidgetModel model = new AvailabilityWidgetModel();
		model.setInstockPercentage(instockPercentage);
		model.setStockExceptions(stockExceptions);
		return model;
	}

	public String getInstockPercentage() {
		return instockPercentage;
	}

	public void setInstockPercentage(String instockPercentage) {
		this.instockPercentage = instockPercentage;
	}

	public String getStockExceptions() {
		return stockExceptions;
	}

	public void setStockExceptions(String stockExceptions) {
		this.stockExceptions = stockExceptions;
	}

}
