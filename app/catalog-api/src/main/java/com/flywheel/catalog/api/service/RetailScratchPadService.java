package com.flywheel.catalog.api.service;

import java.util.List;

import com.flywheel.catalog.api.model.scratchpad.RetailAsinLevelScratchpadModel;
import com.flywheel.catalog.api.model.scratchpad.RetailScratchpadDataModel;
import com.flywheel.commons.filter.RetailScratchPadFilter;
import com.flywheel.commons.model.MonthlyTargetRequest;
import com.flywheel.commons.model.MonthlyTargetResponse;

/**
 * @author fmushtaq
 *
 */
public interface RetailScratchPadService {

	/**
	 * Retrieves scratch pad data based on provided filter attributes
	 * 
	 * @param filter
	 * @return RetailScratchpadDataModel
	 */
	RetailScratchpadDataModel getScratchPadData(RetailScratchPadFilter filter);
	RetailScratchpadDataModel getScratchPadDataAggBUs(RetailScratchPadFilter filter, String aggBUIds);

	/**
	 * Retrieves ASIN level scratch pad data based on provided filter attributes
	 *
	 * @param filter
	 * @return List<RetailAsinLevelScratchpadModel>
	 */
	List<RetailAsinLevelScratchpadModel> getAsinLevelScratchpadData(RetailScratchPadFilter filter);
	List<RetailAsinLevelScratchpadModel> getAsinLevelScratchpadDataAggBU(RetailScratchPadFilter filter, String aggBU);

}
