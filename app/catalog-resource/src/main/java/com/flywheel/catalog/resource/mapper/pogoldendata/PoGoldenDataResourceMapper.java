package com.flywheel.catalog.resource.mapper.pogoldendata;


import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataModel;
import com.flywheel.catalog.resource.model.pogoldendata.PoGoldenDataResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * @author nauzeb.akhtar
 */
@Mapper(componentModel = "spring")
public interface PoGoldenDataResourceMapper {

    @Mappings({@Mapping(target = "asin", source = "asin.asin")})
    PoGoldenDataResourceModel toResourceModel(PoGoldenDataModel model);
}
