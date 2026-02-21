package com.flywheel.catalog.api.service;

import java.io.InputStream;

import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataModel;
import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataSegmentationModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.filter.PoGoldenDataFilter;

/**
 * @author z.shahid
 *
 */
public interface PoGoldenDataService {

	/**
	 * Retrieves all PO Golden data based on provided filter and paging attributes
	 *
	 * @param filter
	 * @return PaginationList<POGoldenDataSegmentationModel>
	 */
	PaginationList<PoGoldenDataSegmentationModel> findAll(PoGoldenDataFilter filter);
	
	/**
	 * Updates po golden data based on provided filter
	 *
	 * @param filter
	 * @param userId
	 * @return
	 */
	void updateByFilter(PoGoldenDataFilter filter, Long userId);
	
	/**
	 * Exports all po golden data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	String exportPoGoldenData(PoGoldenDataFilter filter);
	
	/**
	 * Imports po golden data provided in CSV file
	 * 
	 * @param inputStream
	 * @param businessUnitId
	 * @param userId
	 * @return
	 */
	String importPoGoldenData(InputStream inputStream, Long businessUnitId, Long userId);

	/**
	 * Fetch Map<Long, POGoldenDataModel> by asinIds.
	 * The resultant map is grouped by asinId.
	 *
	 * @param asinId
	 * @return POGoldenDataModel
	 */
	PoGoldenDataModel getPoGoldenDataByAsinId(Long asinId);
}
