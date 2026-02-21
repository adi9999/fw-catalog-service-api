/**
 * 
 */
package com.flywheel.catalog.resource.mapper.masterdata;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.masterdata.MasterDataAsinLogModel;
import com.flywheel.catalog.resource.model.masterdata.MasterDataAsinLogResourceModel;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface MasterDataAsinLogResourceMapper {

	@Mappings(
			@Mapping(dateFormat = "yyyy-MM-dd HH:mm:ss", target = "asinCreatedOn", source = "asinCreatedOn")
	)
	public MasterDataAsinLogResourceModel toResourceModel(MasterDataAsinLogModel model);

	public List<MasterDataAsinLogResourceModel> toResourceModels(List<MasterDataAsinLogModel> models);

}
