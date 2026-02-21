package com.flywheel.catalog.api.model.sov;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
*
* @author oharoon
*
*/

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReverseSovModel
{
	private List<String> dateTime;

	private List<ReverseSovKeywordGroupingModel> keywords;

	public List<String> getDateTime() {
		return dateTime;
	}

	public void setDateTime(List<String> dateTime) {
		this.dateTime = dateTime;
	}

	public List<ReverseSovKeywordGroupingModel> getKeywords() {
		return keywords;
	}

	public void setKeywords(List<ReverseSovKeywordGroupingModel> keywords) {
		this.keywords = keywords;
	}
}
