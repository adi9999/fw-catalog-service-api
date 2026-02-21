/**
 * 
 */
package com.flywheel.catalog.resource.model.availabilitybuybox;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author fmushtaq
 *
 */
@JsonInclude(Include.NON_NULL)
public class AvailabilityWidgetResourceModel {

	private String instockPercentage;

	private String stockExceptions;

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
