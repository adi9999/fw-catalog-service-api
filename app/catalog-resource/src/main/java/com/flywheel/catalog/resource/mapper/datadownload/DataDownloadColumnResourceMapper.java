package com.flywheel.catalog.resource.mapper.datadownload;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.datadownload.DataDownloadColumnModel;
import com.flywheel.catalog.resource.model.datadownload.DataDownloadColumnResourceModel;

/**
 * @author mhameed
 *
 */
@Mapper(componentModel = "spring")
public interface DataDownloadColumnResourceMapper {

	public DataDownloadColumnResourceModel toResourceModel(DataDownloadColumnModel model);

	public List<DataDownloadColumnResourceModel> toResourceModels(List<DataDownloadColumnModel> model);
}