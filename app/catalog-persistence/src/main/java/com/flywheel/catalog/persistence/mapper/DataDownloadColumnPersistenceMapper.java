package com.flywheel.catalog.persistence.mapper;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.datadownload.DataDownloadColumnModel;
import com.flywheel.catalog.persistence.entity.DataDownloadColumnEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * 
 * @author mhameed
 *
 */
@Mapper(componentModel = "spring")
public interface DataDownloadColumnPersistenceMapper
		extends AbstractPersistenceMapper<DataDownloadColumnEntity, DataDownloadColumnModel> {

}