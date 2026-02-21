package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import com.flywheel.catalog.api.model.rbstickettracker.RBSTicketTrackerModel;
import com.flywheel.catalog.resource.model.rbstickettracker.RBSTicketTrackerResourceModel;

@Mapper(componentModel = "spring")
public interface RBSTicketTrackerResourceMapper {

	@Mappings({ @Mapping(target = "createdOn", ignore = true), @Mapping(target = "modifiedOn", ignore = true),
			@Mapping(target = "modifiedBy", ignore = true), @Mapping(target = "name", ignore = true)})
	RBSTicketTrackerModel toModel(RBSTicketTrackerResourceModel model);

	@Mappings({
		@Mapping(dateFormat = "yyyy-MM-dd HH:mm:ss", target = "createdOn", source = "createdOn"),
		@Mapping(dateFormat = "yyyy-MM-dd HH:mm:ss", target = "modifiedOn", source = "modifiedOn")
	})
	RBSTicketTrackerResourceModel toResourceModel(RBSTicketTrackerModel model);

	List<RBSTicketTrackerResourceModel> toResourceModels(List<RBSTicketTrackerModel> models);

}
