package com.flywheel.catalog.resource.mapper.masterdata;

import com.flywheel.catalog.api.model.masterdata.MasterDataModel;
import com.flywheel.catalog.resource.model.masterdata.MasterDataResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author z.shahid
 */

@Mapper(componentModel = "spring")
public interface MasterDataResourceMapper {

    @Mappings({
            @Mapping(target = "asinId", source = "asin.id"),
            @Mapping(target = "asin", source = "asin.asin")
    })
    public MasterDataResourceModel toResourceModel(MasterDataModel model);

    public List<MasterDataResourceModel> toResourceModels(List<MasterDataModel> models);
}
