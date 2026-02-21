/**
 * 
 */
package com.flywheel.catalog.resource.mapper.AvailabilityBuyBox;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxOwnershipTrendModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.BuyBoxOwnershipTrendResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface BuyBoxOwnershipTrendResourceMapper {

	public BuyBoxOwnershipTrendModel toModel(BuyBoxOwnershipTrendResourceModel resourceModel);

	public BuyBoxOwnershipTrendResourceModel toResourceModel(BuyBoxOwnershipTrendModel model);

	public List<BuyBoxOwnershipTrendResourceModel> toResourceModels(List<BuyBoxOwnershipTrendModel> models);

}
