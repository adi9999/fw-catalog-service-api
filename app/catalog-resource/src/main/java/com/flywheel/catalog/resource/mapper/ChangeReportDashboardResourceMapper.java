/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;
import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportDashboardModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportDashboardResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public abstract class ChangeReportDashboardResourceMapper {

	public abstract ChangeReportDashboardModel toModel(ChangeReportDashboardResourceModel resourceModel);

	public abstract ChangeReportDashboardResourceModel toResourceModel(ChangeReportDashboardModel model);

	public abstract List<ChangeReportDashboardResourceModel> toResourceModels(List<ChangeReportDashboardModel> models);

}
