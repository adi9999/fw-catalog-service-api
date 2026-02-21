package com.flywheel.catalog.resource.model.retaildashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public class AsinCommentRbsTicketNumberInputResourceModel {

	private Long userId;
	private Boolean competitors = Boolean.FALSE;

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Boolean getCompetitors() {
		return competitors;
	}

	public void setCompetitors(Boolean competitors) {
		this.competitors = competitors;
	}

}
