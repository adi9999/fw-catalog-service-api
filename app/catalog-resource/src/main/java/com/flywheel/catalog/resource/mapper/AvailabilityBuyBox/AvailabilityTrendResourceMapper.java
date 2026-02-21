/**
 * 
 */
package com.flywheel.catalog.resource.mapper.AvailabilityBuyBox;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityTrendModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.AvailabilityTrendResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface AvailabilityTrendResourceMapper {
	
	public AvailabilityTrendModel toModel(AvailabilityTrendResourceModel resourceModel);

	public AvailabilityTrendResourceModel toResourceModel(AvailabilityTrendModel model);

	public List<AvailabilityTrendResourceModel> toResourceModels(List<AvailabilityTrendModel> models);

}
