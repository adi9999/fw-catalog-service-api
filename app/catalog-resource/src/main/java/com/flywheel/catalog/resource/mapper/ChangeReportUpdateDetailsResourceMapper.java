/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateDetailsModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportUpdateDetailsResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangeReportUpdateDetailsResourceMapper {
	
	public ChangeReportUpdateDetailsModel toModel(ChangeReportUpdateDetailsResourceModel resourceModel);

	public ChangeReportUpdateDetailsResourceModel toResourceModel(ChangeReportUpdateDetailsModel model);

	public List<ChangeReportUpdateDetailsResourceModel> toResourceModels(List<ChangeReportUpdateDetailsModel> models);


}
