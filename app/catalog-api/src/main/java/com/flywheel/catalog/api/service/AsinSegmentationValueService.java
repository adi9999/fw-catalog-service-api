package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.segmentation.SegmentationTypeValuesModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.commons.service.AbstractService;

import java.util.List;

/**
 * @author akhawar
 */
public interface AsinSegmentationValueService extends AbstractService<AsinSegmentationValueModel> {

    /**
     * Creates AsinSegmentationValue and associates it with the provided AsinSegmentation
     *
     * @param asinSegmentationValue
     * @param asinSegmentationId
     * @return AsinSegmentationValueModel
     */

    AsinSegmentationValueModel create(AsinSegmentationValueModel asinSegmentationValue, Long asinSegmentationId);


    /**
     * Updates AsinSegmentationValue and associates it with the provided segmentationTypeId
     *
     * @param asinSegmentationValue
     * @param segmentationTypeId
     * @param userId
     * @return AsinSegmentationValueModel
     */

    AsinSegmentationValueModel updateBySegmentationTypeId(AsinSegmentationValueModel asinSegmentationValue, Long segmentationTypeId, Long userId);

    /**
     * Retrieves all records associated with the provided businessUnitId
     *
     * @param businessUnitId
     * @return List<AsinSegmentationValueModel>
     */
    List<AsinSegmentationValueModel> findAllByBusinessUnitId(Long businessUnitId);

    /**
     * Retrieves all records associated with the provided businessUnitUserId grouped by Segmentation Type.
     * List requiredSegmentationTypes will only limit the response to provided type names if not empty. All types will
     * be returned back when requiredSegmentationTypes list is empty.
     *
     * @param businessUnitId
     * @param requiredSegmentationTypes
     * @return List<AsinSegmentationValueModel>
     */
    List<SegmentationTypeValuesModel> findAllByBusinessUnitIdGrouped (Long businessUnitId, List<String> requiredSegmentationTypes);

	/**
	 * Retrieves all segmentation types and corresponding segmentation values based
	 * on provided business units
	 * 
	 * @param aggBUIds
	 * @return
	 */
	List<SegmentationTypeValuesModel> retrieveSegmentationTypesAndValues(String aggBUIds);
}
