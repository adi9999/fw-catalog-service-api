/**
 * 
 */
package com.flywheel.catalog.resource.mapper.AvailabilityBuyBox;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxWinnersModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.BuyBoxWinnersResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface BuyBoxWinnersResourceMapper {

	public BuyBoxWinnersModel toModel(BuyBoxWinnersResourceModel resourceModel);

	public BuyBoxWinnersResourceModel toResourceModel(BuyBoxWinnersModel model);

	public List<BuyBoxWinnersResourceModel> toResourceModels(List<BuyBoxWinnersModel> models);

}
