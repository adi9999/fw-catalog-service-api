package com.flywheel.catalog.resource.mapper.pogoldendata;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataSegmentationModel;
import com.flywheel.catalog.resource.mapper.segmentation.SegmentationDetailFragmentResourceMapper;
import com.flywheel.catalog.resource.model.segmentation.pogoldendata.PoGoldenDataSegmentationResourceModel;

@Mapper(componentModel = "spring", uses = { SegmentationDetailFragmentResourceMapper.class })
public interface POGoldenDataSegmentationResourceMapper {

	public PoGoldenDataSegmentationResourceModel toResourceModel(PoGoldenDataSegmentationModel model);
	
	public List<PoGoldenDataSegmentationResourceModel> toResourceModels(List<PoGoldenDataSegmentationModel> model);
}
