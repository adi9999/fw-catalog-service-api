package com.flywheel.catalog.resource.mapper.reportdatahealth;

import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthGroupingModel;
import com.flywheel.catalog.resource.model.reportdatahealth.ReportDataHealthGroupingResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring")
public interface ReportDataHealthGroupingResourceMapper {

    ReportDataHealthGroupingResourceModel toResourceModel(ReportDataHealthGroupingModel model);

    List<ReportDataHealthGroupingResourceModel> toResourceModels(List<ReportDataHealthGroupingModel> models);
}
