/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportDetailChartModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportDetailChartResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangeReportDetailChartResourceMapper {
	
	public ChangeReportDetailChartModel toModel(ChangeReportDetailChartResourceModel resourceModel);

	public ChangeReportDetailChartResourceModel toResourceModel(ChangeReportDetailChartModel model);

	public List<ChangeReportDetailChartResourceModel> toResourceModels(List<ChangeReportDetailChartModel> models);

}
