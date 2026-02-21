package com.flywheel.catalog.api.model.rbstickettracker;

import com.flywheel.commons.model.AbstractModel;

public class RBSTicketTrackerModel extends AbstractModel {

	private Long asinId;

	private String ticketNo;

	private String name;

	public String getTicketNo() {
		return ticketNo;
	}

	public void setTicketNo(String ticketNo) {
		this.ticketNo = ticketNo;
	}

	public Long getAsinId() {
		return asinId;
	}

	public void setAsinId(Long asinId) {
		this.asinId = asinId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
