package com.flywheel.catalog.resource.mapper.masterdata;

import com.flywheel.catalog.api.model.masterdata.MasterDataSegmentationModel;
import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataSegmentationModel;
import com.flywheel.catalog.resource.mapper.segmentation.SegmentationDetailFragmentResourceMapper;
import com.flywheel.catalog.resource.model.segmentation.masterdata.MasterDataSegmentationResourceModel;
import com.flywheel.catalog.resource.model.segmentation.pogoldendata.PoGoldenDataSegmentationResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

@Mapper(componentModel = "spring", uses = {SegmentationDetailFragmentResourceMapper.class})
public interface MasterDataSegmentationResourceMapper {

    @Mappings({
            @Mapping(dateFormat = "yyyy-MM-dd HH:mm:ss", target = "asinCreatedOn", source = "asinCreatedOn")
    })
    public MasterDataSegmentationResourceModel toResourceModel(MasterDataSegmentationModel model);

    public List<MasterDataSegmentationResourceModel> toResourceModels(List<MasterDataSegmentationModel> model);
}
