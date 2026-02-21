package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportConfigModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportConfigResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangeReportConfigResourceMapper {

	public ChangeReportConfigModel toModel(ChangeReportConfigResourceModel resourceModel);

	public ChangeReportConfigResourceModel toResourceModel(ChangeReportConfigModel model);

	public List<ChangeReportConfigResourceModel> toResourceModels(List<ChangeReportConfigModel> models);

}
