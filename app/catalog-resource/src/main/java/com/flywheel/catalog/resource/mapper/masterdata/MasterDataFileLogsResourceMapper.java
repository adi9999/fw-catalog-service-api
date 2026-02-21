package com.flywheel.catalog.resource.mapper.masterdata;

import com.flywheel.catalog.api.model.masterdata.MasterDataFileLogsModel;
import com.flywheel.catalog.resource.mapper.segmentation.SegmentationDetailFragmentResourceMapper;
import com.flywheel.catalog.resource.model.segmentation.masterdata.MasterDataFileLogsResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@Mapper(componentModel = "spring")
public interface MasterDataFileLogsResourceMapper {

    public MasterDataFileLogsResourceModel toResourceModel(MasterDataFileLogsModel model);

    public List<MasterDataFileLogsResourceModel> toResourceModels(List<MasterDataFileLogsModel> models);
}
