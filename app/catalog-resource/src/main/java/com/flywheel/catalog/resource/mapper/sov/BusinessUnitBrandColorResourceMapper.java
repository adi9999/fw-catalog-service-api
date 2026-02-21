package com.flywheel.catalog.resource.mapper.sov;

import com.flywheel.catalog.api.model.brandgrouping.BusinessUnitBrandColorModel;
import com.flywheel.catalog.resource.model.sov.BusinessUnitBrandColorResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 *
 * @author nauzeb.akhtar
 */

@Mapper(componentModel = "spring")
public interface BusinessUnitBrandColorResourceMapper {

    @Mappings({ @Mapping(target = "businessUnit", source = "businessUnit.id"),
            @Mapping(target = "sovBrandCountry", source = "sovBrandCountry.id") })
    BusinessUnitBrandColorResourceModel toResourceModel(BusinessUnitBrandColorModel model);
    List<BusinessUnitBrandColorResourceModel> toResourceModels(List<BusinessUnitBrandColorModel> models);
}
