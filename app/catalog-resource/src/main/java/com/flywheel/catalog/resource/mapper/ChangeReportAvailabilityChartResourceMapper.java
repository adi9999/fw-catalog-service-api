/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportAvailabilityChartModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportAvailabilityChartResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangeReportAvailabilityChartResourceMapper {

	public ChangeReportAvailabilityChartModel toModel(
			ChangeReportAvailabilityChartResourceModel resourceModel);

	public ChangeReportAvailabilityChartResourceModel toResourceModel(
			ChangeReportAvailabilityChartModel model);

	public List<ChangeReportAvailabilityChartResourceModel> toResourceModels(
			List<ChangeReportAvailabilityChartModel> models);

}
