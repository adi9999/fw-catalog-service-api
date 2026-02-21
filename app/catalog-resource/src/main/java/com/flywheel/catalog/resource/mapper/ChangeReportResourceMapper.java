/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportModel;
import com.flywheel.catalog.resource.mapper.pdp.PdpColumnResourceMapper;
import com.flywheel.catalog.resource.model.changereport.ChangeReportResourceModel;
import com.flywheel.catalog.resource.model.pdp.PdpColumnResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring", uses = { PdpColumnResourceMapper.class })
public interface ChangeReportResourceMapper {

	public ChangeReportModel toModel(ChangeReportResourceModel resourceModel);

	public ChangeReportResourceModel toResourceModel(ChangeReportModel model);

	public List<ChangeReportResourceModel> toResourceModels(List<ChangeReportModel> models);

}
