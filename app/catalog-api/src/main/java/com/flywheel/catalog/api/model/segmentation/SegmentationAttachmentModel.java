package com.flywheel.catalog.api.model.segmentation;

public class SegmentationAttachmentModel extends SegmentationDetailFragmentModel {

    private final Long asin_id;

    public Long getAsin_id() {
        return asin_id;
    }

    public SegmentationAttachmentModel(Long asin_id, Long detail_id, Boolean detail_is_active, Long typeId, String label, Long valueId, String segmentation_value) {
        this.asin_id = asin_id;
        this.setId(detail_id);
        this.setActive(detail_is_active);
        this.setSegmentationTypeId(typeId);
        this.setSegmentationLabel(label);
        SegmentationValueFragmentModel segmentationValue = new SegmentationValueFragmentModel();
        segmentationValue.setSegmentationValue(segmentation_value);
        segmentationValue.setSegmentationValueId(valueId);
        this.setSegmentationValue(segmentationValue);
    }
}
