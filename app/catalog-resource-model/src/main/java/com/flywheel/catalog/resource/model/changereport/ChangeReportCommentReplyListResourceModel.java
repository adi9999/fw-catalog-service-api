/**
 * 
 */
package com.flywheel.catalog.resource.model.changereport;

import java.util.List;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportCommentReplyListResourceModel {

	private List<ChangeReportCommentReplyResourceModel> changeReportReply;

	private ChangeReportCommentReplyListResourceModel(List<ChangeReportCommentReplyResourceModel> changeReportReply) {
		this.changeReportReply = changeReportReply;
	}

	public List<ChangeReportCommentReplyResourceModel> getChangeReportCommentReply() {
		return changeReportReply;
	}

	public static ChangeReportCommentReplyListResourceModel build(
			List<ChangeReportCommentReplyResourceModel> changeReportReply) {
		ChangeReportCommentReplyListResourceModel ChangeReportListRM = new ChangeReportCommentReplyListResourceModel(
				changeReportReply);
		return ChangeReportListRM;
	}

}
