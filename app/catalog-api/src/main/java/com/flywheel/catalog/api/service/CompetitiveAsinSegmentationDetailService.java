package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.segmentation.competitiveasin.CompetitiveAsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.competitiveasin.CompetitiveAsinSegmentationModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.service.AbstractService;
import org.apache.commons.lang3.tuple.Pair;

import java.io.InputStream;
import java.util.List;

public interface CompetitiveAsinSegmentationDetailService
		extends AbstractService<CompetitiveAsinSegmentationDetailModel> {

	/**
	 * Updates an existing record or creates a new one based on provided asinId and
	 * asinSegmentationValueId
	 *
	 * @param asinId
	 * @param asinSegmentationValueId
	 * @param userId
	 * @return CompetitiveAsinSegmentationDetailModel
	 */
	CompetitiveAsinSegmentationDetailModel upsert(Long asinId, Long asinSegmentationValueId, Long userId);

	/**
	 * Creates CompetitiveAsinSegmentationDetail
	 *
	 * @param competitiveAsinSegmentationDetail
	 * @param asinId
	 * @param asinSegmentationValueId
	 * @param userId
	 * @return CompetitiveAsinSegmentationDetailModel
	 */

	CompetitiveAsinSegmentationDetailModel create(
			CompetitiveAsinSegmentationDetailModel competitiveAsinSegmentationDetail, Long asinId,
			Long asinSegmentationValueId, Long userId);

	/**
	 * Updates ComeptitiveAsinSegmentationDetail
	 *
	 * @param model
	 * @param asinId
	 * @param asinSegmentationValueId
	 * @param userId
	 * @return CompetitiveAsinSegmentationDetailModel
	 */
	CompetitiveAsinSegmentationDetailModel update(CompetitiveAsinSegmentationDetailModel model, Long asinId,
			Long asinSegmentationValueId, Long userId);

	/**
	 * Retrieves all CompetitiveAsinSegmentation based on provided filter and paging
	 * attributes
	 *
	 * @param filter
	 * @return PaginationList<CompetitiveAsinSegmentationModel>
	 */
	PaginationList<CompetitiveAsinSegmentationModel> findAll(AsinSegmentationFilter filter);

	/**
	 * Updates all CompetitiveAsinSegmentation based on provided filter
	 *
	 * @param filter
	 * @param segmentationTypeValueIds
	 * @param active
	 * @param userId
	 * @return
	 */
	void updateAllByFilter(AsinSegmentationFilter filter,
						   List<Pair<Long, Long>> segmentationTypeValueIds, Boolean active, Long userId);

	/**
	 * Exports all competitive asin segmentation data to CSV file based on provided
	 * filter
	 * 
	 * @param filter
	 * @return
	 */
	String exportAsinSegmentation(AsinSegmentationFilter filter);

	/**
	 * Imports competitive asin segmentation data provided in CSV file
	 * 
	 * @param inputStream
	 * @param businessUnitId
	 * @param userId
	 * @return
	 */
	String importAsinSegmentation(InputStream inputStream, Long businessUnitId, Long userId);
}
