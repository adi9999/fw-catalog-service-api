package com.flywheel.catalog.api.model.clipper;

import java.util.List;

public class ClipperVariatedGraphAggregatedModel {

    private List<String> dateKeys;
    private List<ClipperGroupByTypeModel> graphData;

    public List<String> getDateKeys() {
        return dateKeys;
    }

    public void setDateKeys(List<String> dateKeys) {
        this.dateKeys = dateKeys;
    }

    public List<ClipperGroupByTypeModel> getGraphData() {
        return graphData;
    }

    public void setGraphData(List<ClipperGroupByTypeModel> graphData) {
        this.graphData = graphData;
    }
}

