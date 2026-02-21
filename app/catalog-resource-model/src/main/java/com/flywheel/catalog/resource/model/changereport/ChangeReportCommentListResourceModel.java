/**
 * 
 */
package com.flywheel.catalog.resource.model.changereport;

import java.util.List;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportCommentListResourceModel {

	private List<ChangeReportCommentResourceModel> changeReportComments;

	private ChangeReportCommentListResourceModel(List<ChangeReportCommentResourceModel> changeReportComments) {
		this.changeReportComments = changeReportComments;
	}

	public List<ChangeReportCommentResourceModel> getChangeReportComment() {
		return changeReportComments;
	}

	public static ChangeReportCommentListResourceModel build(
			List<ChangeReportCommentResourceModel> changeReportComments) {
		ChangeReportCommentListResourceModel ChangeReportListRM = new ChangeReportCommentListResourceModel(
				changeReportComments);
		return ChangeReportListRM;
	}

}
