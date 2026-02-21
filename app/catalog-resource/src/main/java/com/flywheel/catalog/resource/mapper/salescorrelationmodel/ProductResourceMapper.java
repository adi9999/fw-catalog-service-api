package com.flywheel.catalog.resource.mapper.salescorrelationmodel;

import com.flywheel.catalog.api.model.salescorrelationmodel.ProductModel;
import com.flywheel.catalog.resource.model.salescorrelationmodel.ProductResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface  ProductResourceMapper {
    ProductResourceModel map(ProductModel value);

    List<ProductResourceModel> map(List<ProductModel> value);
}
