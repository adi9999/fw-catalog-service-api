/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityWidgetModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.AvailabilityWidgetResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface AvailabilityWidgetResourceMapper {

	public AvailabilityWidgetModel toModel(AvailabilityWidgetResourceModel resourceModel);

	public AvailabilityWidgetResourceModel toResourceModel(AvailabilityWidgetModel model);

	public List<AvailabilityWidgetResourceModel> toResourceModels(List<AvailabilityWidgetModel> models);

}
