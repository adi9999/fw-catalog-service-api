/**
 * 
 */
package com.flywheel.catalog.resource.mapper.asinavailability;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.asinavailability.AsinAvailabilityPriceModel;
import com.flywheel.catalog.resource.model.asinavailibilty.AsinAvailabilityPriceResourceModel;

/**
 * @author z.shahid
 *
 */
@Mapper(componentModel = "spring", uses = { AsinAvailabilityPriceInfoResourceMapper.class })
public interface AsinAvailabilityPriceResourceMapper {

	public AsinAvailabilityPriceResourceModel toResourceModel(AsinAvailabilityPriceModel model);
	
	public List<AsinAvailabilityPriceResourceModel> toResourceModels(List<AsinAvailabilityPriceModel> models);
}
