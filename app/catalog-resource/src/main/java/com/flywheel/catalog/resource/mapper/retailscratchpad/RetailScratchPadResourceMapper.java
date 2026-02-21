package com.flywheel.catalog.resource.mapper.retailscratchpad;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.scratchpad.RetailScratchPadModel;
import com.flywheel.catalog.resource.model.scratchpad.RetailScratchPadResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface RetailScratchPadResourceMapper {

	RetailScratchPadModel toModel(RetailScratchPadResourceModel resourceModel);

	RetailScratchPadResourceModel toResourceModel(RetailScratchPadModel model);

	List<RetailScratchPadResourceModel> toResourceModels(List<RetailScratchPadModel> models);

}
