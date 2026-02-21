package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.masterdata.*;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.MasterDataFilter;
import com.flywheel.commons.filter.MasterDataVcInformationFilter;

import java.io.InputStream;
import java.util.List;

/**
 * @author z.shahid
 *
 */
public interface MasterDataService {

	/**
	 * Retrieves all master data based on provided filter and paging attributes
	 *
	 * @param filter
	 * @return PaginationList<MasterDataSegmentationModel>
	 */
	PaginationList<MasterDataSegmentationModel> findAll(MasterDataFilter filter);

	/**
	 * Retrieves master data info based on provided ASIN Id
	 *
	 * @param asinId
	 * @return MasterDataSegmentationModel
	 */
	MasterDataModel getMasterDataByAsinId(Long asinId);

	/**
	 * Updates master data based on provided filter
	 *
	 * @param filter
	 * @param userId
	 * @return
	 */
	void updateByFilter(MasterDataFilter filter, Long userId);
	
	/**
	 * Exports all master data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	String exportMasterData(MasterDataFilter filter);
	
	/**
	 * Imports master data provided in CSV file
	 * 
	 * @param inputStream
	 * @param businessUnitId
	 * @param userId
	 * @return
	 */
	String importMasterData(InputStream inputStream, Long businessUnitId, Long userId);

	/**
	 * Imports variation data provided in XLS file
	 *
	 * @param inputStream
	 * @param businessUnitId
	 * @param userId
	 * @return
	 */
	String importVariationData(InputStream inputStream, String fileExtension, Long businessUnitId, Long userId, Boolean generateCases);


		/**
         * fetches the last update time for Master Data
         *
         * @param businessUnitId
         * @return
         */
	String fetchLastUpdateTime(Long businessUnitId);

	/**
	 * fetches file level history for Master Data
	 *
	 * @param businessUnitId
	 * @return
	 */
	List<MasterDataFileLogsModel> fetchMasterDataHistoryFiles(Long businessUnitId);
	
	/**
	 * fetches asin level history for Master Data
	 *
	 * @param businessUnitId
	 * @return
	 */
	List<MasterDataAsinLogModel> fetchMasterDataAsinHistory(Long businessUnitId, List<Long> asinIds);

	/**
	 * fetches asin count without profitability value for Master Data
	 *
	 * @param businessUnitId
	 * @return
	 */
	Boolean getProfitabilityStatusByBU(Long businessUnitId);
	Boolean getProfitabilityStatusByAggBUs(String aggBUIds);

	List<MasterDataVcClientAccountInformationModel> getVcAccountData(Long businessUnitId);

	void updateVcClientAccountInformation(MasterDataVcInformationFilter filter, Long userId);
}
