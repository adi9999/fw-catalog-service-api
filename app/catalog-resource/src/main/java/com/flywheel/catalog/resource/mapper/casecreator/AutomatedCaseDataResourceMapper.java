package com.flywheel.catalog.resource.mapper.casecreator;

import com.flywheel.catalog.api.model.casecreator.AutomatedCaseDataModel;
import com.flywheel.catalog.resource.model.casecreator.AutomatedCaseResourceModel;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author z.shahid
 *
 */

@Mapper(componentModel = "spring")
public interface AutomatedCaseDataResourceMapper {

//	@Mappings({ @Mapping(dateFormat = "yyyy-MM-dd HH:mm:ss", target = "createdOn", source = "createdOn"),
//			@Mapping(dateFormat = "yyyy-MM-dd HH:mm:ss", target = "lastSubmittedTime", source = "lastSubmittedTime"),
//			@Mapping(dateFormat = "yyyy-MM-dd HH:mm:ss", target = "lastResolvedTime", source = "lastResolvedTime")})
	AutomatedCaseResourceModel toResourceModel(AutomatedCaseDataModel model);

	List<AutomatedCaseResourceModel> toResourceModels(List<AutomatedCaseDataModel> models);

}
