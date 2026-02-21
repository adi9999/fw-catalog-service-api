package com.flywheel.catalog.resource.mapper.casecreator;

import com.flywheel.catalog.api.model.casecreator.CaseCreatorModel;
import com.flywheel.catalog.api.model.casecreator.CaseTypeInputFieldModel;
import com.flywheel.catalog.resource.model.casecreator.CaseCreatorResourceModel;
import com.flywheel.catalog.resource.model.casecreator.InputFieldResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author z.shahid
 *
 */

@Mapper(componentModel = "spring")
public interface InputFieldResourceMapper {

	CaseTypeInputFieldModel toModel(InputFieldResourceModel resourceModel);

	InputFieldResourceModel toResourceModel(CaseTypeInputFieldModel model);

	List<CaseCreatorResourceModel> toResourceModels(List<CaseCreatorModel> models);

}
