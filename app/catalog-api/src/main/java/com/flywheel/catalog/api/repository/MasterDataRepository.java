package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.masterdata.MasterDataAsinLogModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataFileLogsModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataVcClientAccountInformationModel;
import com.flywheel.commons.filter.MasterDataVcInformationFilter;
import com.flywheel.commons.repository.AbstractRepository;

import java.util.List;
import java.util.Map;

/**
 * @author z.shahid
 *
 */
public interface MasterDataRepository extends AbstractRepository<MasterDataModel>{

	/**
	 * Fetch Map<Long, MasterDataModel> by asinIds.
	 * The resultant map is grouped by asinId.
	 *
	 * @param asinIds
	 * @return Map<Long, List < MasterDataModel>>
	 */
	Map<Long, MasterDataModel> getMasterDataMap(List<Long> asinIds);

	/**
	 * Fetch master data by asin id.
	 *
	 * @param asinId
	 * @return MasterDataModel
	 */
	MasterDataModel getMasterDataByAsinId(Long asinId);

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
	Long getAsinCountWithoutProfitabiltyValue(Long businessUnitId);
	Long getAsinCountWithoutProfitabiltyValueAggBUs(String aggBUIds);

	List<MasterDataVcClientAccountInformationModel> getVcAccountData(Long businessUnitId);

	List<String> getClientAccountByBu(Long businessUnitId);

	void updateVcClientAccountInformation(MasterDataVcInformationFilter filter, Long userId);

	void insertVcClientAccountInformation(MasterDataVcInformationFilter filter, Long userId);
}
