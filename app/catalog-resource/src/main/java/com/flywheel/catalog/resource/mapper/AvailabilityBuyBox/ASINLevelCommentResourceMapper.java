/**
 * 
 */
package com.flywheel.catalog.resource.mapper.AvailabilityBuyBox;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.availabilitybuybox.ASINLevelCommentModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.ASINLevelCommentResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ASINLevelCommentResourceMapper {

	public ASINLevelCommentModel toModel(ASINLevelCommentResourceModel resourceModel);

	public ASINLevelCommentResourceModel toResourceModel(ASINLevelCommentModel model);

	public List<ASINLevelCommentResourceModel> toResourceModels(List<ASINLevelCommentModel> models);

}
