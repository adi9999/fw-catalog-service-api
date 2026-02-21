package com.flywheel.catalog.api.model.segmentation;

import com.flywheel.commons.datatype.BulkImportRecordType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;


public class SegmentationTypeValueModel
{
    private final static Logger LOGGER = LoggerFactory.getLogger(SegmentationTypeValueModel.class);

	private Long typeId;
    private String segmentationLabel;
    private Long valueId;
    private String segmentationValue;
    private BulkImportRecordType bulkImportRecordType;
    private String message;
    private Boolean isSuccessful = Boolean.TRUE;
    
    
    public SegmentationTypeValueModel(){

    }

    public SegmentationTypeValueModel(SegmentationTypeValueModel segmentationTypeValueModel){
        this.typeId = segmentationTypeValueModel.typeId;
        this.segmentationLabel = segmentationTypeValueModel.segmentationLabel;
        this.valueId = segmentationTypeValueModel.valueId;
        this.segmentationValue = segmentationTypeValueModel.segmentationValue;
        this.bulkImportRecordType = segmentationTypeValueModel.bulkImportRecordType;
        this.message = segmentationTypeValueModel.message;
        this.isSuccessful = segmentationTypeValueModel.isSuccessful;
    }

    private SegmentationTypeValueModel(ResultSet resultSet){

        super();

        try {
            setTypeId(resultSet.getLong("TYPE_ID"));
            setSegmentationLabel(resultSet.getString("SEGMENTATION_LABEL"));
            setValueId(resultSet.getLong("VALUE_ID"));
            setSegmentationValue(resultSet.getString("SEGMENTATION_VALUE"));
        } catch (SQLException e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public static SegmentationTypeValueModel build(ResultSet resultSet){
        return new SegmentationTypeValueModel(resultSet);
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

    public BulkImportRecordType getBulkImportRecordType() {
        return bulkImportRecordType;
    }

    public void setBulkImportRecordType(BulkImportRecordType bulkImportRecordType) {
        this.bulkImportRecordType = bulkImportRecordType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Boolean getSuccessful() {
        return isSuccessful;
    }

    public void setSuccessful(Boolean successful) {
        isSuccessful = successful;
    }
}
