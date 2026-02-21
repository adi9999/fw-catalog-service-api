/**
 * 
 */
package com.flywheel.catalog.resource.mapper.AvailabilityBuyBox;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.availabilitybuybox.ASINHealthWidgetModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.ASINHealthWidgetResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ASINHealthWidgetResourceMapper {

	public ASINHealthWidgetModel toModel(ASINHealthWidgetResourceModel resourceModel);

	public ASINHealthWidgetResourceModel toResourceModel(ASINHealthWidgetModel model);

	public List<ASINHealthWidgetResourceModel> toResourceModels(List<ASINHealthWidgetModel> models);

}
