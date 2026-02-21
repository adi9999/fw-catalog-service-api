package com.flywheel.catalog.resource.mapper.roundup;

import com.flywheel.catalog.api.model.roundup.DistributorViewMaxDatesModel;
import com.flywheel.catalog.resource.model.roundup.DistributorViewMaxDatesResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring")
public interface DistributorViewMaxDatesResourceMapper {

    DistributorViewMaxDatesResourceModel toResourceModel(DistributorViewMaxDatesModel model);

    List<DistributorViewMaxDatesResourceModel> toResourceModels(List<DistributorViewMaxDatesModel> models);

}
