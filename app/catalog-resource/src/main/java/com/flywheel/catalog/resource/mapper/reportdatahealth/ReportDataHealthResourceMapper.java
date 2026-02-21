package com.flywheel.catalog.resource.mapper.reportdatahealth;

import java.util.List;

import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthResultModel;
import com.flywheel.catalog.resource.model.reportdatahealth.ReportDataHealthResultResourceModel;
import org.mapstruct.Mapper;

/**
 * @author fmushtaq
 *
 */


@Mapper(componentModel = "spring", uses = { ReportDataHealthIntervalDatesResourceMapper.class, ReportDataHealthGroupingResourceMapper.class })
public interface ReportDataHealthResourceMapper {

	ReportDataHealthResultResourceModel toResourceModel(ReportDataHealthResultModel model);
	
	List<ReportDataHealthResultResourceModel> toResourceModels(List<ReportDataHealthResultModel> models);
}
