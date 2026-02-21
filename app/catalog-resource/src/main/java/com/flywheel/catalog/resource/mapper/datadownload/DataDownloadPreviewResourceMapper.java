package com.flywheel.catalog.resource.mapper.datadownload;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.datadownload.DataDownloadPreviewModel;
import com.flywheel.catalog.resource.model.datadownload.DataDownloadPreviewResourceModel;

/**
 * @author mhameed
 *
 */
@Mapper(componentModel = "spring", uses = { DataDownloadColumnResourceMapper.class })
public interface DataDownloadPreviewResourceMapper {

	DataDownloadPreviewResourceModel toResourceModel(DataDownloadPreviewModel model);

	List<DataDownloadPreviewResourceModel> toResourceModels(List<DataDownloadPreviewModel> models);
}