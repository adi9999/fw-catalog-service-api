package com.flywheel.catalog.resource.mapper.roundup;

import com.flywheel.catalog.api.model.roundup.FiscalYearAndMonthToDatesModel;
import com.flywheel.catalog.resource.model.roundup.FiscalYearAndMonthToDatesResourceModel;
import org.mapstruct.Mapper;

/**
 * @author akhawar
 */


@Mapper(componentModel = "spring")
public interface FiscalYearAndMonthToDatesResourceMapper {

    FiscalYearAndMonthToDatesResourceModel toResourceModel(FiscalYearAndMonthToDatesModel model);

    FiscalYearAndMonthToDatesModel toModel(FiscalYearAndMonthToDatesResourceModel resourceModel);

}
