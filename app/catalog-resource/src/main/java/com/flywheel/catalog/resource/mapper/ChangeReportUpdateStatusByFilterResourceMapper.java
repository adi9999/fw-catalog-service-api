/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateStatusByFilterModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateStatusModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportUpdateStatusByFilterResourceModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportUpdateStatusResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangeReportUpdateStatusByFilterResourceMapper {
	
	public ChangeReportUpdateStatusByFilterModel toModel(ChangeReportUpdateStatusByFilterResourceModel resourceModel);

	public ChangeReportUpdateStatusByFilterResourceModel toResourceModel(ChangeReportUpdateStatusByFilterModel model);

	public List<ChangeReportUpdateStatusByFilterResourceModel> toResourceModels(List<ChangeReportUpdateStatusByFilterModel> models);

}
