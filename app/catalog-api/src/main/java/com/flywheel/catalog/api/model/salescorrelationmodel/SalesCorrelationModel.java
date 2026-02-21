package com.flywheel.catalog.api.model.salescorrelationmodel;

import com.flywheel.commons.datatype.PaginationListMetaData;

import java.util.ArrayList;
import java.util.List;

public class SalesCorrelationModel {
    List<SalesImpactModel> salesImpactModels = new ArrayList<>();
    List<ProductModel> products = new ArrayList<>();
    PaginationListMetaData meta;

    public List<SalesImpactModel> getSalesImpacts() {
        return salesImpactModels;
    }

    public void setSalesImpacts(List<SalesImpactModel> salesImpactModels) {
        this.salesImpactModels = salesImpactModels;
    }

    public List<ProductModel> getProducts() {
        return products;
    }

    public void setProducts(List<ProductModel> products) {
        this.products = products;
    }

    public PaginationListMetaData getMeta() {
        return meta;
    }

    public void setMeta(PaginationListMetaData meta) {
        this.meta = meta;
    }
}
