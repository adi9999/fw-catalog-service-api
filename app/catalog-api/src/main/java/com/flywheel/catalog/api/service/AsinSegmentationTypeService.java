package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.commons.service.AbstractService;

import java.util.List;

/**
 * @author akhawar
 */
public interface AsinSegmentationTypeService extends AbstractService<AsinSegmentationTypeModel> {

    /**
     * Creates AsinSegmentation and associates it with the provided BusinessUnitUser
     *
     * @param asinSegmentation
     * @param businessUnitId
     * @return AsinSegmentationTypeModel
     */

    AsinSegmentationTypeModel create(AsinSegmentationTypeModel asinSegmentation, Long businessUnitId);


    AsinSegmentationTypeModel updateByBusinessUnit(AsinSegmentationTypeModel asinSegmentation, Long businessUnitId, Long userId);

    /**
     * Retrieves all records associated with the provided business unit user id
     *
     * @param businessUnitId
     * @return List<AsinSegmentationTypeModel>
     */

    List<AsinSegmentationTypeModel> findAllByBusinessUnit(Long businessUnitId);

}
