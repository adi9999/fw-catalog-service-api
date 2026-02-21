/**
 * 
 */
package com.flywheel.catalog.resource.mapper.AvailabilityBuyBox;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityStatusPanelModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.AvailabilityStatusPanelResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface AvailabilityStatusPanelResourceMapper {
	
	public AvailabilityStatusPanelModel toModel(AvailabilityStatusPanelResourceModel resourceModel);

	public AvailabilityStatusPanelResourceModel toResourceModel(AvailabilityStatusPanelModel model);

	public List<AvailabilityStatusPanelResourceModel> toResourceModels(List<AvailabilityStatusPanelModel> models);

}
