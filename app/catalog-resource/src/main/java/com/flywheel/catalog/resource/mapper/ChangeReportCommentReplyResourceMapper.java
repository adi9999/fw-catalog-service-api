/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.flywheel.catalog.api.model.changereport.ChangeReportCommentsReplyModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportCommentReplyResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangeReportCommentReplyResourceMapper {

	@Mapping(target = "updatedOn", ignore = true)
	public ChangeReportCommentsReplyModel toModel(ChangeReportCommentReplyResourceModel resourceModel);

	public ChangeReportCommentReplyResourceModel toResourceModel(ChangeReportCommentsReplyModel model);

	public List<ChangeReportCommentReplyResourceModel> toResourceModels(List<ChangeReportCommentsReplyModel> models);

}
