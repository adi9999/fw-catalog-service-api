package com.flywheel.catalog.resource.model.salescorrelationmodel;

import java.util.ArrayList;
import java.util.List;

public class SalesCorrelationModelResourceModel {
    List<SalesImpactResourceModel> salesImpacts = new ArrayList<>();
    List<ProductResourceModel> products = new ArrayList<>();

    public List<SalesImpactResourceModel> getSalesImpacts() {
        return salesImpacts;
    }

    public void setSalesImpacts(List<SalesImpactResourceModel> salesImpacts) {
        this.salesImpacts = salesImpacts;
    }

    public List<ProductResourceModel> getProducts() {
        return products;
    }

    public void setProducts(List<ProductResourceModel> products) {
        this.products = products;
    }
}
