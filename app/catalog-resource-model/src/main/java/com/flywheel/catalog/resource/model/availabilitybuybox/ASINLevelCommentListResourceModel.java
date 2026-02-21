/**
 * 
 */
package com.flywheel.catalog.resource.model.availabilitybuybox;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author fmushtaq
 *
 */
public class ASINLevelCommentListResourceModel {

	private List<ASINLevelCommentResourceModel> asinLevelComment;

	private ASINLevelCommentListResourceModel(List<ASINLevelCommentResourceModel> asinLevelComment) {
		this.asinLevelComment = asinLevelComment;
	}

	@JsonProperty("asinLevelCommentData")
	public List<ASINLevelCommentResourceModel> getASINLevelComment() {
		return asinLevelComment;
	}

	public static ASINLevelCommentListResourceModel build(List<ASINLevelCommentResourceModel> asinLevelComment) {
		ASINLevelCommentListResourceModel listRM = new ASINLevelCommentListResourceModel(asinLevelComment);
		return listRM;
	}

}
