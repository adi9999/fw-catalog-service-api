package com.flywheel.catalog.api.repository;

import java.util.List;
import java.util.Map;

import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataSegmentationModel;
import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationAttachmentModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailFragmentModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeFragmentModel;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.filter.MasterDataFilter;
import com.flywheel.commons.filter.PoGoldenDataFilter;
import com.flywheel.commons.repository.AbstractRepository;
import org.apache.commons.lang3.tuple.Pair;

/**
 * @author akhawar
 */

public interface AsinSegmentationDetailRepository extends AbstractRepository<AsinSegmentationDetailModel> {


	/**
	 * Retrieves all AsinSegmentation based on provided filter and paging attributes
	 *
	 * @param filter
	 * @param isPaginationDue
	 * @return Pair<Long, List<AsinSegmentationModel>>
	 */
	Pair<Long, List<AsinSegmentationModel>> findAll(AsinSegmentationFilter filter, Boolean isPaginationDue);

	/**
	 * Retrieves all asins associated with the provided business unit id
	 *
	 * @param businessUnitId
	 * @return
	 */
	List<AsinModel> findAllAsinsByBusinessUnit(Long businessUnitId);

	/**
	 * Find AsinSegmentationDetail by asinId and asinSegmentationValueId
	 *
	 * @param asinId
	 * @param asinSegmentationValueId
	 * @return AsinSegmentationDetailModel
	 */
	AsinSegmentationDetailModel findByAsinAndValue(Long asinId, Long asinSegmentationValueId);

	/**
	 * Fetch Map<Long, List<AsinSegmentationDetailModel>> by asinIds and
	 * businessUnitId. The resultant map is grouped by asinId. The
	 * shouldFetchInactive when set to true will also fetch the inactive records.
	 *
	 * @param asinIds
	 * @param businessUnitId
	 * @param shouldFetchInactive
	 * @return Map<Long, List<AsinSegmentationDetailModel>>
	 */
	Map<Long, List<AsinSegmentationDetailModel>> getAsinSegmentationDetailMap(List<Long> asinIds, Long businessUnitId,
																			  boolean shouldFetchInactive);

	/**
	 * Fetch Map<Long, List<AsinSegmentationDetailModel>> by asinIds and
	 * businessUnitId. The resultant map is grouped by asinId.
	 *
	 * @param asinIds
	 * @param businessUnitId
	 * @return Map<Long, List<AsinSegmentationDetailModel>>
	 */
	Map<Long, List<SegmentationAttachmentModel>> getAsinSegmentationDetails(List<Long> asinIds, Long businessUnitId);


	/**
	 * Fetch List<AsinSegmentationDetailFragmentModel>by asinIds and businessUnitId.
	 *
	 * @param asinIds
	 * @param businessUnitId
	 * @return List<AsinSegmentationDetailFragmentModel>
	 */
	List<AsinSegmentationDetailFragmentModel> getAsinSegmentationDetailByAsinsAndBusinessUnit(List<Long> asinIds,
																							  Long businessUnitId);

	/**
	 * Insert new records in T_ASIN_SEGMENTATION_DETAIL via native Insert Statement
	 *
	 * @param models
	 * @param userId
	 */
	void bulkCreateDetail(List<AsinSegmentationDetailFragmentModel> models, Long userId);

	/**
	 * Updates records in T_ASIN_SEGMENTATION_DETAIL via native update Statement
	 * that joins on a TEMP table by id
	 *
	 * @param models
	 * @param userId
	 */
	void bulkUpdateDetail(List<AsinSegmentationDetailFragmentModel> models, Long userId);

	/**
	 *
	 * Get all active and non deleted AsinSegmentationDetails against the provided
	 * list of asinSegmentationValueIds.
	 *
	 * @param asinSegmentationValueIds
	 * @return List<AsinSegmentationDetailModel>
	 *
	 */
	List<AsinSegmentationDetailModel> getAsinSegmentationDetailByValueIds(List<Long> asinSegmentationValueIds);

	/**
	 *
	 * Get map of all asin segmentation types with a boolean intimating whether
	 * there are unsegmented asins against it for the provided businessUnitId.
	 *
	 * @param businessUnitId
	 * @return List<AsinSegmentationTypeFragmentModel>
	 *
	 */
	List<AsinSegmentationTypeFragmentModel> getTypeToUnsegmentedFlagMap(Long businessUnitId);

	/**
	 * Get list of all default asin segmentation types with a boolean intimating
	 * whether there are unsegmented asins against it across provided business units
	 *
	 * @param aggBUIds
	 * @return
	 */
	List<AsinSegmentationTypeFragmentModel> getUnsegmentedAsinStatusPerType(String aggBUIds);

	/**
	 * Retrieves all AsinSegmentation based on provided filter and paging attributes
	 *
	 * @param filter
	 * @param isPaginationDue
	 * @return Pair<Long, List<POGoldenDataSegmentationModel>>
	 */
	Pair<Long, List<PoGoldenDataSegmentationModel>> findAllPOData(PoGoldenDataFilter filter, Boolean isPaginationDue);

	/**
	 * Retrieves all AsinSegmentation based on provided filter and paging attributes
	 *
	 * @param filter
	 * @param isPaginationDue
	 * @return Pair<Long, List<MasterDataSegmentationModel>>
	 */
	Pair<Long, List<MasterDataSegmentationModel>> findAllMasterData(MasterDataFilter filter, Boolean isPaginationDue);

    List<AsinSegmentationDetailModel> getAllByTypeAsinIds(List<AsinSegmentationDetailModel> segmentationDetailModels);
}