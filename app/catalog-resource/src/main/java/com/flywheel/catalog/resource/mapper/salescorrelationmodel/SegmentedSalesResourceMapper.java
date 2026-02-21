package com.flywheel.catalog.resource.mapper.salescorrelationmodel;

import com.flywheel.catalog.api.model.salescorrelationmodel.SegmentedSalesModel;
import com.flywheel.catalog.resource.model.salescorrelationmodel.SegmentedSalesResourceModel;
import org.mapstruct.Mapper;

import java.util.ArrayList;
import java.util.Map;

/**
 * @author Connor McCarthy
 */

@Mapper(componentModel = "spring")
public interface SegmentedSalesResourceMapper {
    SegmentedSalesResourceModel toResourceModel(SegmentedSalesModel model);
    ArrayList<SegmentedSalesResourceModel> toResourceModels(ArrayList<SegmentedSalesModel> models);
    Map<String, ArrayList<SegmentedSalesResourceModel>> toResourceModels(Map<String, ArrayList<SegmentedSalesModel>> models);

}
