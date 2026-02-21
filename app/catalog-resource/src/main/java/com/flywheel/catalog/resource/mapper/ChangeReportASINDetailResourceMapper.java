/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportASINDetailModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportASINDetailResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangeReportASINDetailResourceMapper {

	public ChangeReportASINDetailModel toModel(ChangeReportASINDetailResourceModel resourceModel);

	public ChangeReportASINDetailResourceModel toResourceModel(ChangeReportASINDetailModel model);

	public List<ChangeReportASINDetailResourceModel> toResourceModels(List<ChangeReportASINDetailModel> models);

}
