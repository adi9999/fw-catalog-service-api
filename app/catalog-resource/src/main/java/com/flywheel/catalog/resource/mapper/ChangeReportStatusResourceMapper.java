/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportStatusModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportStatusResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangeReportStatusResourceMapper {

	public ChangeReportStatusModel toModel(ChangeReportStatusResourceModel resourceModel);

	public ChangeReportStatusResourceModel toResourceModel(ChangeReportStatusModel model);

	public List<ChangeReportStatusResourceModel> toResourceModels(List<ChangeReportStatusModel> models);

}
