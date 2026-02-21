package com.flywheel.catalog.api.model.segmentation.asin;

import java.util.Map;

/**
 * @author akhawar
 */

public class AsinSegmentationDetailFragmentModel {

    private Long id;
    private Long asinId;
    private Long typeId;
    private Long valueId;
    private Boolean isActive;

    public AsinSegmentationDetailFragmentModel(){

    }

    public AsinSegmentationDetailFragmentModel(Long asinId, Long valueId){

        super();

        this.asinId = asinId;
        this.valueId = valueId;
    }

    private AsinSegmentationDetailFragmentModel(Map<String, Object> row){
        this.id = (Long) row.getOrDefault("ID", null);
        this.asinId = (Long)  row.getOrDefault("ASIN_ID", null);
        this.typeId = (Long)  row.getOrDefault("TYPE_ID", null);
        this.valueId = (Long)  row.getOrDefault("VALUE_ID", null);
        this.isActive = row.getOrDefault("IS_ACTIVE", null).equals("Y");
    }

    public static AsinSegmentationDetailFragmentModel build(Map<String, Object> row){
        return new AsinSegmentationDetailFragmentModel(row);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAsinId() {
        return asinId;
    }

    public void setAsinId(Long asinId) {
        this.asinId = asinId;
    }

    public Long getTypeId() {
        return typeId;
    }

    public void setTypeId(Long typeId) {
        this.typeId = typeId;
    }

    public Long getValueId() {
        return valueId;
    }

    public void setValueId(Long valueId) {
        this.valueId = valueId;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    @Override
    public boolean equals(Object o) {

        // If the object is compared with itself then return true
        if (o == this) {
            return true;
        }

        if (!(o instanceof AsinSegmentationDetailFragmentModel)) {
            return false;
        }

        AsinSegmentationDetailFragmentModel c = (AsinSegmentationDetailFragmentModel) o;

        return this.id.equals(c.id);
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((id == null) ? 0 : id.hashCode());
        return result;
    }
}
