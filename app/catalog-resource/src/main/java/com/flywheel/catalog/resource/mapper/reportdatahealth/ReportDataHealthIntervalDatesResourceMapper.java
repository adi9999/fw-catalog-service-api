package com.flywheel.catalog.resource.mapper.reportdatahealth;

import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthIntervalDatesModel;
import com.flywheel.catalog.resource.model.reportdatahealth.ReportDataHealthIntervalDatesResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring")
public interface ReportDataHealthIntervalDatesResourceMapper {

    ReportDataHealthIntervalDatesResourceModel toResourceModel(ReportDataHealthIntervalDatesModel model);

    List<ReportDataHealthIntervalDatesResourceModel> toResourceModels(List<ReportDataHealthIntervalDatesModel> models);

}
