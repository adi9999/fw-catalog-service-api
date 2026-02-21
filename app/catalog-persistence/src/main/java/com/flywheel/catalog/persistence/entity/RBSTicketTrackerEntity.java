package com.flywheel.catalog.persistence.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import com.flywheel.commons.entity.AbstractEntity;

@Entity
@NamedQueries({ @NamedQuery(query = "SELECT rbste FROM RBSTicketTrackerEntity AS rbste WHERE "
		+ "rbste.asinId = :asinId AND rbste.createdOn between :startDate AND :endDate", name = RBSTicketTrackerEntity.GET_RBS_NUMBERS_BY_ASIN_ID) })
@Table(name = "T_RBS_TICKET_TRACKER")
public class RBSTicketTrackerEntity extends AbstractEntity {

	public static final String GET_RBS_NUMBERS_BY_ASIN_ID = "GET_RBS_NUMBERS_BY_ASIN_ID";

	private Long asinId;

	private String ticketNo;

	@Column(name = "ASIN_ID")
	public Long getAsinId() {
		return asinId;
	}

	public void setAsinId(Long asinId) {
		this.asinId = asinId;
	}

	@Column(name = "TICKET_NO")
	public String getTicketNo() {
		return ticketNo;
	}

	public void setTicketNo(String ticketNo) {
		this.ticketNo = ticketNo;
	}

}
