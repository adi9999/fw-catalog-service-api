package com.flywheel.catalog.resource.model.segmentation;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AllOperationSegmentationResourceModel<T> {

    private T segmentationFilter;

    private List<SegmentationTypeValueResourceModel> segmentationTypeValues;

    private Boolean active;

    private Float cost;

    public T getSegmentationFilter() {
        return segmentationFilter;
    }

    public void setSegmentationFilter(T segmentationFilter) {
        this.segmentationFilter = segmentationFilter;
    }

    public List<SegmentationTypeValueResourceModel> getSegmentationTypeValues() {
        return segmentationTypeValues;
    }

    public void setSegmentationTypeValues(List<SegmentationTypeValueResourceModel> segmentationTypeValues) {
        this.segmentationTypeValues = segmentationTypeValues;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Float getCost() {
        return cost;
    }

    public void setCost(Float cost) {
        this.cost = cost;
    }
}
