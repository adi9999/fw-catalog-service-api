package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeFragmentModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.service.AbstractService;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * @author akhawar
 */
public interface AsinSegmentationDetailService extends AbstractService<AsinSegmentationDetailModel> {

	/**
	 * Updates all AsinnSegmentation based on provided filter
	 *
	 * @param filter
	 * @param segmentationTypeValueIds
	 * @param active
	 * @param cost
	 * @param userId
	 * @return
	 */
	void updateAllByFilter(AsinSegmentationFilter filter, List<Pair<Long, Long>> segmentationTypeValueIds,
			Boolean active, Float cost, Long userId);

	/**
	 * Retrieves all AsinSegmentation based on provided filter and paging attributes
	 *
	 * @param filter
	 * @return PaginationList<AsinSegmentationModel>
	 */
	PaginationList<AsinSegmentationModel> findAll(AsinSegmentationFilter filter);

	/**
	 * Retrieves all asins associated with the provided business unit id
	 * 
	 * @param businessUnitId
	 * @return
	 */
	List<AsinModel> findAllAsinsByBusinessUnit(Long businessUnitId);

	/**
	 * Exports all asin segmentation data to CSV file based on provided filter
	 *
	 * @param filter
	 * @return
	 */
	String exportAsinSegmentation(AsinSegmentationFilter filter);

	/**
	 * Exports all asin segmentation meta data to CSV file based on provided
	 * business unit id
	 *
	 * @param businessUnitId
	 * @return
	 */
	String exportAsinSegmentationMetaData(Long businessUnitId);

	/**
	 * Updates an existing record or creates a new one based on provided asinId and
	 * asinSegmentationValueId
	 *
	 * @param asinId
	 * @param asinSegmentationValueId
	 * @param userId
	 * @return AsinSegmentationDetailModel
	 */
	AsinSegmentationDetailModel upsert(Long asinId, Long asinSegmentationValueId, Long userId);

	/**
	 * Imports asin segmentation data provided in CSV file
	 * 
	 * @param inputStream
	 * @param businessUnitId
	 * @param userId
	 * @return
	 */
	String importAsinSegmentation(InputStream inputStream, Long businessUnitId, Long userId);

	/**
	 * Imports asin segmentation meta data provided in CSV file
	 *
	 * @param file
	 * @param businessUnitId
	 * @param userId
	 * @return
	 */
	String importAsinSegmentationMetaData(MultipartFile file, Long businessUnitId, Long userId) throws IOException;

	AsinSegmentationDetailModel markToggle(Long detailId, Long valueId, Long asinId, Boolean active, Long userId);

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
}
