/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportSummaryModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportSummaryResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangeReportSummaryResourceMapper {

	public ChangeReportSummaryModel toModel(ChangeReportSummaryResourceModel resourceModel);

	public ChangeReportSummaryResourceModel toResourceModel(ChangeReportSummaryModel model);

	public List<ChangeReportSummaryResourceModel> toResourceModels(List<ChangeReportSummaryModel> models);

}
