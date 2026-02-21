/**
 * 
 */
package com.flywheel.catalog.resource.mapper.RetailDashboard;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.retaildashboard.AvailabilityStatusTrendModel;
import com.flywheel.catalog.resource.model.retaildashboard.AvailabilityStatusTrendResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface AvailabilityStatusTrendResourceMapper {

	public AvailabilityStatusTrendModel toModel(AvailabilityStatusTrendResourceModel resourceModel);

	public AvailabilityStatusTrendResourceModel toResourceModel(AvailabilityStatusTrendModel model);

	public List<AvailabilityStatusTrendResourceModel> toResourceModels(List<AvailabilityStatusTrendModel> models);

}
