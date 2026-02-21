/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateStatusModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportUpdateStatusResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangeReportUpdateStatusResourceMapper {
	
	public ChangeReportUpdateStatusModel toModel(ChangeReportUpdateStatusResourceModel resourceModel);

	public ChangeReportUpdateStatusResourceModel toResourceModel(ChangeReportUpdateStatusModel model);

	public List<ChangeReportUpdateStatusResourceModel> toResourceModels(List<ChangeReportUpdateStatusModel> models);

}
