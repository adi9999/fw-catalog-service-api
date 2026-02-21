/**
 * 
 */
package com.flywheel.catalog.resource.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.changereport.ChangeReportMainDashboardModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportMainDashboardResourceModel;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangeReportMainDashboardResourceMapper {

	public abstract ChangeReportMainDashboardModel toModel(ChangeReportMainDashboardResourceModel resourceModel);

	public abstract ChangeReportMainDashboardResourceModel toResourceModel(ChangeReportMainDashboardModel model);

	public abstract List<ChangeReportMainDashboardResourceModel> toResourceModels(List<ChangeReportMainDashboardModel> models);
}
