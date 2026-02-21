/**
 * 
 */
package com.flywheel.catalog.api.model.changereport;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportCommentsModel {

	private Long id;

	private String createdOn;

	private String asin;

	private String country;

	private String comment;

	private String updatedOn;

	private Long userId;

	private String first_name;

	private String last_name;

	private String profileImageURL;

	private String reply;

	private String replyFirstName;

	private String replyLastName;

	private String replyProfileImageURL;

	private String replyCreatedOn;

	public static ChangeReportCommentsModel build(Long id, String createdOn, String asin, String country,
			String comment, Long userId, String first_name, String last_name, String profileImageURL, String reply,
			String replyFirstName, String replyLastName, String replyProfileImageURL, String replyCreatedOn) {

		ChangeReportCommentsModel model = new ChangeReportCommentsModel();

		model.setId(id);
		model.setCreatedOn(createdOn);
		model.setAsin(asin);
		model.setCountry(country);
		model.setComment(comment);
		model.setUserId(userId);
		model.setFirst_name(first_name);
		model.setLast_name(last_name);
		model.setProfileImageURL(profileImageURL);
		model.setReply(reply);
		model.setReplyFirstName(replyFirstName);
		model.setReplyLastName(replyLastName);
		model.setReplyProfileImageURL(replyProfileImageURL);
		model.setReplyCreatedOn(replyCreatedOn);

		return model;

	}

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

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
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

	public String getProfileImageURL() {
		return profileImageURL;
	}

	public void setProfileImageURL(String profileImageURL) {
		this.profileImageURL = profileImageURL;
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

	public String getReplyCreatedOn() {
		return replyCreatedOn;
	}

	public void setReplyCreatedOn(String replyCreatedOn) {
		this.replyCreatedOn = replyCreatedOn;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((asin == null) ? 0 : asin.hashCode());
		result = prime * result + ((comment == null) ? 0 : comment.hashCode());
		result = prime * result + ((country == null) ? 0 : country.hashCode());
		result = prime * result + ((createdOn == null) ? 0 : createdOn.hashCode());
		result = prime * result + ((first_name == null) ? 0 : first_name.hashCode());
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((last_name == null) ? 0 : last_name.hashCode());
		result = prime * result + ((updatedOn == null) ? 0 : updatedOn.hashCode());
		result = prime * result + ((userId == null) ? 0 : userId.hashCode());
		result = prime * result + ((profileImageURL == null) ? 0 : profileImageURL.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ChangeReportCommentsModel other = (ChangeReportCommentsModel) obj;
		if (asin == null) {
			if (other.asin != null)
				return false;
		} else if (!asin.equals(other.asin))
			return false;
		if (comment == null) {
			if (other.comment != null)
				return false;
		} else if (!comment.equals(other.comment))
			return false;
		if (country == null) {
			if (other.country != null)
				return false;
		} else if (!country.equals(other.country))
			return false;
		if (createdOn == null) {
			if (other.createdOn != null)
				return false;
		} else if (!createdOn.equals(other.createdOn))
			return false;
		if (first_name == null) {
			if (other.first_name != null)
				return false;
		} else if (!first_name.equals(other.first_name))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (last_name == null) {
			if (other.last_name != null)
				return false;
		} else if (!last_name.equals(other.last_name))
			return false;
		if (updatedOn == null) {
			if (other.updatedOn != null)
				return false;
		} else if (!updatedOn.equals(other.updatedOn))
			return false;
		if (userId == null) {
			if (other.userId != null)
				return false;
		} else if (!userId.equals(other.userId))
			return false;
		if (profileImageURL == null) {
			if (other.profileImageURL != null)
				return false;
		} else if (!profileImageURL.equals(other.profileImageURL))
			return false;
		return true;
	}

}
