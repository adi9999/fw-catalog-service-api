/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import static java.util.stream.Collectors.groupingBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.flywheel.catalog.api.model.changereport.ChangeReportCommentsModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportCommentReplyResourceModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportCommentResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public abstract class ChangeReportCommentResourceMapper {

	@Mapping(target = "updatedOn", ignore = true)
	public abstract ChangeReportCommentsModel toModel(ChangeReportCommentResourceModel resourceModel);

	public abstract ChangeReportCommentResourceModel toResourceModel(ChangeReportCommentsModel model);

	public List<ChangeReportCommentResourceModel> toResourceModels(List<ChangeReportCommentsModel> models) {

		List<ChangeReportCommentResourceModel> resourceModels = new ArrayList<>();
		Map<Integer, List<ChangeReportCommentsModel>> repliesGroupByComment = models.stream()
				.collect(groupingBy(ChangeReportCommentsModel::hashCode));
		
		repliesGroupByComment.forEach((k,v) -> {
			
			ChangeReportCommentResourceModel resourceModel = new ChangeReportCommentResourceModel();
			resourceModel.setId(v.get(0).getId());
			resourceModel.setAsin(v.get(0).getAsin());
			resourceModel.setCreatedOn(v.get(0).getCreatedOn());
			resourceModel.setComment(v.get(0).getComment());
			resourceModel.setUserId(v.get(0).getUserId());
			resourceModel.setFirstName(v.get(0).getFirst_name());
			resourceModel.setLastName(v.get(0).getLast_name());
			resourceModel.setProfileImageURL(v.get(0).getProfileImageURL());
			
			List<ChangeReportCommentReplyResourceModel> replies = new ArrayList<>();
			v.forEach(record -> {
				
				ChangeReportCommentReplyResourceModel reply = new ChangeReportCommentReplyResourceModel();
				reply.setReply(record.getReply());
				reply.setCreatedOn(record.getReplyCreatedOn());
				reply.setReplyFirstName(record.getReplyFirstName());
				reply.setReplyLastName(record.getReplyLastName());
				reply.setReplyProfileImageURL(record.getReplyProfileImageURL());
				
				replies.add(reply);
			});
			resourceModel.setReplies(replies);
			resourceModels.add(resourceModel);
		});
		return resourceModels;
	}

}
