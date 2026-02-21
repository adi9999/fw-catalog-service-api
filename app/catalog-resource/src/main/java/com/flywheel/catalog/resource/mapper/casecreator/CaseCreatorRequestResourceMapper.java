package com.flywheel.catalog.resource.mapper.casecreator;

import com.flywheel.catalog.api.model.casecreator.CaseCreatorRequestModel;
import com.flywheel.catalog.resource.model.casecreator.CaseCreatorRequestResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author z.shahid
 *
 */

@Mapper(componentModel = "spring", uses = {InputFieldResourceMapper.class})
public interface CaseCreatorRequestResourceMapper {

	CaseCreatorRequestModel toModel(CaseCreatorRequestResourceModel resourceModel);

	CaseCreatorRequestResourceModel toResourceModel(CaseCreatorRequestModel model);

	List<CaseCreatorRequestResourceModel> toResourceModels(List<CaseCreatorRequestModel> models);

}
