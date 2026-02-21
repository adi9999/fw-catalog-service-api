package com.flywheel.catalog.api.repository;

import java.util.List;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.model.segmentation.asin.SegmentationTypeValueModel;
import com.flywheel.commons.repository.AbstractRepository;

/**
 * @author akhawar
 */

public interface AsinSegmentationTypeRepository extends AbstractRepository<AsinSegmentationTypeModel> {

	/**
	 * Retrieves all records associated with the provided businessUnitUserId
	 *
	 * @param businessUnitId
	 * @return List<AsinSegmentationTypeModel>
	 */
	List<AsinSegmentationTypeModel> findAllByBusinessUnitId(Long businessUnitId);

	/**
	 * Retrieves all records associated with the provided businessUnitUserId
	 *
	 * @param businessUnitId
	 * @return List<SegmentationTypeValueModel>
	 */
	List<SegmentationTypeValueModel> getAllAsinSegmentationTypeValues(Long businessUnitId);

	/**
	 * Retrives Query for all records associated with the provided businessUnitUserId
	 * @return String
	 */
	String getAllAsinSegmentationTypeValuesQuery();


	/**
	 * Retrieves all records associated with the provided businessUnitUserId
	 *
	 * @param businessUnitId
	 * @param segmentationLabel
	 * @return List<AsinSegmentationTypeModel>
	 */
	List<AsinSegmentationTypeModel> findAllByBusinessUnitIdAndLabel(Long businessUnitId, String segmentationLabel);

	/**
	 * Retrieves all records associated with the provided businessUnitUserIds and segmentationLabels
	 *
	 * @param businessUnitIds
	 * @param segmentationLabels
	 * @return List<AsinSegmentationTypeModel>
	 */
	List<AsinSegmentationTypeModel> findAllByBusinessUnitTypes(List<Long> businessUnitIds, List<String> segmentationNames);


}
