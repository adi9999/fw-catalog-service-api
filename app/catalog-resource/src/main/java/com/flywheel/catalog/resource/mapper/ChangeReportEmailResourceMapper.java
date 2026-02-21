package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportEmailModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportEmailResourceModel;


/**
 * @author oharoon
 *
 */

@Mapper(componentModel = "spring")
public interface ChangeReportEmailResourceMapper
{
	public ChangeReportEmailModel toModel(ChangeReportEmailResourceModel resourceModel);

	public ChangeReportEmailResourceModel toResourceModel(ChangeReportEmailModel model);

	public List<ChangeReportEmailResourceModel> toResourceModels(List<ChangeReportEmailModel> models);
}
