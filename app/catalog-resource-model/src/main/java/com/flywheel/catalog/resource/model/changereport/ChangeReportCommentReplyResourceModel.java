/**
 * 
 */
package com.flywheel.catalog.resource.model.changereport;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author fmushtaq
 *
 */
@JsonInclude(Include.NON_NULL)
public class ChangeReportCommentReplyResourceModel {

	private Long id;

	private String createdOn;

	private String reply;

	private String replyFirstName;

	private String replyLastName;

	private String replyProfileImageURL;

	private Long commentId;

	private Long userId;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public String getReplyFirstName() {
		return replyFirstName;
	}

	public void setReplyFirstName(String replyFirstName) {
		this.replyFirstName = replyFirstName;
	}

	public String getReplyLastName() {
		return replyLastName;
	}

	public void setReplyLastName(String replyLastName) {
		this.replyLastName = replyLastName;
	}

	public String getReplyProfileImageURL() {
		return replyProfileImageURL;
	}

	public void setReplyProfileImageURL(String replyProfileImageURL) {
		this.replyProfileImageURL = replyProfileImageURL;
	}

	public Long getCommentId() {
		return commentId;
	}

	public void setCommentId(Long commentId) {
		this.commentId = commentId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

}
