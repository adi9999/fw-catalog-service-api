package com.flywheel.catalog.api.model.segmentation.asin;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class SegmentationTypeValueModel {

    private Long typeId;

    private String segmentationLabel;

    private Long valueId;

    private String segmentationValue;

    public SegmentationTypeValueModel(Long typeId, String segmentationLabel, Long valueId, String segmentationValue) {
        this.typeId = typeId;
        this.segmentationLabel = segmentationLabel;
        this.valueId = valueId;
        this.segmentationValue = segmentationValue;
    }

    public static List<SegmentationTypeValueModel> build(List<Object[]> records){
        List<SegmentationTypeValueModel> models = new ArrayList<>();
        for (Object[] row : records) {
            models.add(new SegmentationTypeValueModel(row[0] != null ? ((BigInteger) row[0]).longValue() : null, row[1] != null ? (String) row[1] : null, row[3] != null ? ((BigInteger) row[3]).longValue() : null, row[4] != null ? (String) row[4] : null));
        }
        return models;
    }

    public Long getTypeId() {
        return typeId;
    }

    public void setTypeId(Long typeId) {
        this.typeId = typeId;
    }

    public String getSegmentationLabel() {
        return segmentationLabel;
    }

    public void setSegmentationLabel(String segmentationLabel) {
        this.segmentationLabel = segmentationLabel;
    }

    public Long getValueId() {
        return valueId;
    }

    public void setValueId(Long valueId) {
        this.valueId = valueId;
    }

    public String getSegmentationValue() {
        return segmentationValue;
    }

    public void setSegmentationValue(String segmentationValue) {
        this.segmentationValue = segmentationValue;
    }
}
