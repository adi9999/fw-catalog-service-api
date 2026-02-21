/**
 * 
 */
package com.flywheel.catalog.resource.mapper.RetailDashboard;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.retaildashboard.ChangesLevelASINSummaryModel;
import com.flywheel.catalog.resource.model.retaildashboard.ChangesLevelASINSummaryResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangesLevelASINSummaryResourceMapper {

	public ChangesLevelASINSummaryModel toModel(ChangesLevelASINSummaryResourceModel resourceModel);

	public ChangesLevelASINSummaryResourceModel toResourceModel(ChangesLevelASINSummaryModel model);

	public List<ChangesLevelASINSummaryResourceModel> toResourceModels(List<ChangesLevelASINSummaryModel> models);

}
