/**
 * 
 */
package com.flywheel.catalog.api.model.changereport;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportCommentsReplyModel {
	
	private Long id;
	
	private Long commentId;

	private String createdOn;

	private String reply;

	private String updatedOn;

	private Long userId;

	private String first_name;

	private String last_name;
	
	public static ChangeReportCommentsReplyModel build(Long id, String createdOn,
			Long commentId, String reply, Long userId, String first_name, String last_name) {

		ChangeReportCommentsReplyModel model = new ChangeReportCommentsReplyModel();

		model.setId(id);
		model.setCreatedOn(createdOn);
		model.setCommentId(commentId);
		model.setUserId(userId);
		model.setFirst_name(first_name);
		model.setLast_name(last_name);
		model.setReply(reply);

		return model;

	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getCommentId() {
		return commentId;
	}

	public void setCommentId(Long commentId) {
		this.commentId = commentId;
	}

	public String getCreatedOn() {
		return createdOn;
	}

	public void setCreatedOn(String createdOn) {
		this.createdOn = createdOn;
	}

	public String getReply() {
		return reply;
	}

	public void setReply(String reply) {
		this.reply = reply;
	}

	public String getUpdatedOn() {
		return updatedOn;
	}

	public void setUpdatedOn(String updatedOn) {
		this.updatedOn = updatedOn;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getFirst_name() {
		return first_name;
	}

	public void setFirst_name(String first_name) {
		this.first_name = first_name;
	}

	public String getLast_name() {
		return last_name;
	}

	public void setLast_name(String last_name) {
		this.last_name = last_name;
	}
	
	

}
