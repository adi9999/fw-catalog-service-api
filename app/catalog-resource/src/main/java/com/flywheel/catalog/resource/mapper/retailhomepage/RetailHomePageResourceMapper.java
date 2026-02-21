/**
 * 
 */
package com.flywheel.catalog.resource.mapper.retailhomepage;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.retailhomepage.RetailHomePageModel;
import com.flywheel.catalog.resource.model.retailhomepage.RetailHomePageResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface RetailHomePageResourceMapper {

	RetailHomePageModel toModel(RetailHomePageResourceModel resourceModel);

	RetailHomePageResourceModel toResourceModel(RetailHomePageModel model);

	List<RetailHomePageResourceModel> toResourceModels(List<RetailHomePageModel> models);

}
