/**
 * 
 */
package com.flywheel.catalog.resource.mapper.AvailabilityBuyBox;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxOwnershipWidgetModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.BuyBoxOwnershipWidgetResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface BuyBoxOwnershipWidgetResourceMapper {
	
	public BuyBoxOwnershipWidgetModel toModel(BuyBoxOwnershipWidgetResourceModel resourceModel);

	public BuyBoxOwnershipWidgetResourceModel toResourceModel(BuyBoxOwnershipWidgetModel model);

	public List<BuyBoxOwnershipWidgetResourceModel> toResourceModels(List<BuyBoxOwnershipWidgetModel> models);


}
