/**
 * 
 */
package com.flywheel.catalog.resource.mapper.asinavailability;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.asinavailability.AsinAvailabilityPriceInfoModel;
import com.flywheel.catalog.resource.model.asinavailibilty.AsinAvailabilityPriceInfoResourceModel;

/**
 * @author z.shahid
 *
 */
@Mapper(componentModel = "spring")
public interface AsinAvailabilityPriceInfoResourceMapper {

	public AsinAvailabilityPriceInfoResourceModel toResourceModel (AsinAvailabilityPriceInfoModel model);
}
