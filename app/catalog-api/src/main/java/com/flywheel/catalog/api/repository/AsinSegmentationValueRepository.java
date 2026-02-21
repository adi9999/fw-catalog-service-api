package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.commons.repository.AbstractRepository;

import java.util.List;

/**
 * @author akhawar
 */
public interface AsinSegmentationValueRepository extends AbstractRepository<AsinSegmentationValueModel> {

	/**
	 * Retrieves all records associated with the provided businessUnitUserId
	 *
	 * @param businessUnitId
	 * @return List<AsinSegmentationValueModel>
	 */
	List<AsinSegmentationValueModel> findAllByBusinessUnitId(Long businessUnitId);

	/**
	 * Retrieves all records associated with the provided businessUnitUserId
	 *
	 * @param segmentationTypeId
	 * @param segmentationValue
	 * @return List<AsinSegmentationValueModel>
	 */
	List<AsinSegmentationValueModel> findAllBySegmentationTypeIdAndSegmentationValue(Long segmentationTypeId,
			String segmentationValue);

	/**
	 * Retrieves all records associated with the provided businessUnitId grouped by
	 * Segmentation Type. The requiredSegmentationTypes List when empty will pull
	 * all types and when not empty will only limit the result set to provided
	 * segmentation names.
	 *
	 * @param businessUnitId
	 * @param requiredSegmentationTypes
	 * @return List<AsinSegmentationValueModel>
	 */
	List<AsinSegmentationValueModel> findAllByBusinessUnitIdGrouped(Long businessUnitId,
			List<String> requiredSegmentationTypes);

	/**
	 * Retrieves all segmentation types and corresponding segmentation values based
	 * on provided business units
	 * 
	 * @param aggBUIds
	 * @return
	 */
	List<AsinSegmentationValueModel> retrieveSegmentationTypesAndValues(String aggBUIds);

	/**
	 * Retrieves all AsinSegmentationValueModels against the provided Ids.
	 *
	 * @param valueIds
	 * @return List<AsinSegmentationValueModel>
	 */
	List<AsinSegmentationValueModel> findAllByIds(List<Long> valueIds);

	/**
	 * Retrieves all AsinSegmentationValueModels against the provided
	 * asinSegmentationTypeId.
	 *
	 * @param asinSegmentationTypeId
	 * @return List<AsinSegmentationValueModel>
	 */
	List<AsinSegmentationValueModel> getAllBySegmentationType(Long asinSegmentationTypeId);


	/**
	 * Retrieves all AsinSegmentationValueModels against the provided
	 * asinSegmentationTypeLabel list and BusinessUnitId List.
	 *
	 * @return List<AsinSegmentationValueModel>
	 */
	List<AsinSegmentationValueModel> getAllByBusinessUnitsTypes(List<Long> businessUnitIds, List<String> segmentationLabels);

	List<AsinSegmentationValueModel> getAllByBusinessUnits(List<Long> businessUnitIds);

	List<AsinSegmentationValueModel> getAllBySegmentationTypes(List<Long> asinSegmentationTypeIds);
}
