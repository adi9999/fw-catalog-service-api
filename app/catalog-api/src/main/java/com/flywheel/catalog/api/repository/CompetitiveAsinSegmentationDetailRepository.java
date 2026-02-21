package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.segmentation.competitiveasin.CompetitiveAsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.competitiveasin.CompetitiveAsinSegmentationModel;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.repository.AbstractRepository;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;
import java.util.Map;

public interface CompetitiveAsinSegmentationDetailRepository
		extends AbstractRepository<CompetitiveAsinSegmentationDetailModel> {

	/**
	 * Find CompetitiveAsinSegmentationDetail by asinId and asinSegmentationValueId
	 *
	 * @param asinId
	 * @param asinSegmentationValueId
	 * @return CompetitiveAsinSegmentationDetailModel
	 */
	CompetitiveAsinSegmentationDetailModel findByAsinAndValue(Long asinId, Long asinSegmentationValueId);

	/**
	 * Fetch Map<Long, List<CompetitiveAsinSegmentationDetailModel>> by asinIds and
	 * businessUnitId. The resultant map is grouped by asinId. The
	 * shouldFetchInactive when set to true will also fetch the inactive records.
	 *
	 * @param asinIds
	 * @param businessUnitId
	 * @param shouldFetchInactive
	 * @return Map<Long, List<CompetitiveAsinSegmentationDetailModel>>
	 */
	Map<Long, List<CompetitiveAsinSegmentationDetailModel>> getAsinSegmentationDetail(List<Long> asinIds,
			Long businessUnitId, boolean shouldFetchInactive);

	/**
	 * Retrieves all CompetitiveAsinSegmentation based on provided filter and paging
	 * attributes
	 *
	 * @param filter
	 * @param isPaginationDue
	 *
	 * @return Pair<Long, List<CompetitiveAsinSegmentationModel>>
	 */
	Pair<Long, List<CompetitiveAsinSegmentationModel>> findAll(AsinSegmentationFilter filter, Boolean isPaginationDue);

	/**
	 *
	 * Get all active and non deleted AsinSegmentationDetails against the provided list of competitiveAsinSegmentationValueIds.
	 *
	 * @param competitiveAsinSegmentationValueIds
	 * @return List<CompetitiveAsinSegmentationDetailModel>
	 *
	 * */
	List<CompetitiveAsinSegmentationDetailModel> getCompetitiveAsinSegmentationDetailByValueIds(List<Long> competitiveAsinSegmentationValueIds);

}
