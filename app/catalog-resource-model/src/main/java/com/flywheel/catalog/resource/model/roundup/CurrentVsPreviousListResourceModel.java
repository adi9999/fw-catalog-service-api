package com.flywheel.catalog.resource.model.roundup;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CurrentVsPreviousListResourceModel {

    private List<CurrentVsPreviousResourceModel> resourceModels;

    private CurrentVsPreviousListResourceModel(List<CurrentVsPreviousResourceModel> resourceModels){
        this.resourceModels = resourceModels;
    }

    public static CurrentVsPreviousListResourceModel build(List<CurrentVsPreviousResourceModel> resourceModels){
        return new CurrentVsPreviousListResourceModel(resourceModels);
    }

    public List<CurrentVsPreviousResourceModel> getResourceModels() {
        return resourceModels;
    }

    public void setResourceModels(List<CurrentVsPreviousResourceModel> resourceModels) {
        this.resourceModels = resourceModels;
    }
}
