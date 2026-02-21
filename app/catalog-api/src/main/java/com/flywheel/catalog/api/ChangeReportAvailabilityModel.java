/**
 * 
 */
package com.flywheel.catalog.api;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportAvailabilityModel {

	private String id;

	private String consumer_availability;

	private String orderPriority;

	public static ChangeReportAvailabilityModel build(String id, String consumer_availability, String orderPriority) {

		ChangeReportAvailabilityModel model = new ChangeReportAvailabilityModel();
		model.setId(id);
		model.setConsumer_availability(consumer_availability);
		model.setOrderPriority(orderPriority);

		return model;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getConsumer_availability() {
		return consumer_availability;
	}

	public void setConsumer_availability(String consumer_availability) {
		this.consumer_availability = consumer_availability;
	}

	public String getOrderPriority() {
		return orderPriority;
	}

	public void setOrderPriority(String orderPriority) {
		this.orderPriority = orderPriority;
	}

}
