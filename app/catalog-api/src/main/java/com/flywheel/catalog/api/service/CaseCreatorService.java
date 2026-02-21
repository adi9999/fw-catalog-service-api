package com.flywheel.catalog.api.service;

import java.io.InputStream;
import java.util.List;

import com.flywheel.catalog.api.model.casecreator.CaseCreatorModel;
import com.flywheel.catalog.api.model.casecreator.CaseCreatorRequestModel;
import com.flywheel.commons.service.AbstractService;

/**
 * @author z.shahid
 *
 */

public interface CaseCreatorService extends AbstractService<CaseCreatorModel> {

	/**
	 * Retrieves all the Case Creator Data
	 * 
	 * @param
	 * @return List<CaseCreatorModel>
	 */
	List<CaseCreatorModel> getAllCaseCreatorData();

	/**
	 * Retrieves all the Case Creator Data By Region
	 *
	 * @param
	 * @return List<CaseCreatorModel>
	 */
	@Deprecated
	List<CaseCreatorModel> getAllCaseCreatorDataByRegion(Long businessUnitId);

	/**
	 * Save Case Creator Data based on provided Business Unit, Client Account, ASINs
	 *
	 * @param inputStream
	 * @param fileName
	 * @param requestModel
	 * @param userId
	 * @return
	 */
	@Deprecated
	void saveCaseCreatorData(InputStream inputStream, String fileName, CaseCreatorRequestModel requestModel, Long userId);

	/**
	 * create automatic cases export
	 *
	 * @return fileURL
	 */
	@Deprecated
	String createAutomatedCasesExport(Long businessUnitId);
}
