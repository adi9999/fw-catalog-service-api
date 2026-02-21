package com.flywheel.catalog.resource.model.casecreator;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AutomatedCaseListResourceModel {

    private List<AutomatedCaseResourceModel> automatedCaseResourceList;

    private AutomatedCaseListResourceModel(List<AutomatedCaseResourceModel> automatedCaseResourceList) {
        this.automatedCaseResourceList = automatedCaseResourceList;
    }

    public static AutomatedCaseListResourceModel build(List<AutomatedCaseResourceModel> resourceModelList) {
        return new AutomatedCaseListResourceModel(resourceModelList);
    }

    public List<AutomatedCaseResourceModel> getAutomatedCaseResourceList() {
        return automatedCaseResourceList;
    }

    public void setAutomatedCaseResourceList(List<AutomatedCaseResourceModel> automatedCaseResourceList) {
        this.automatedCaseResourceList = automatedCaseResourceList;
    }

}
