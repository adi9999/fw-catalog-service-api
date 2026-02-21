package com.flywheel.catalog.api.repository;

import java.util.List;

import com.flywheel.catalog.api.model.scratchpad.RetailAsinLevelScratchpadModel;
import com.flywheel.catalog.api.model.scratchpad.RetailScratchPadModel;
import com.flywheel.commons.filter.RetailScratchPadFilter;
import com.flywheel.commons.model.MonthlyTargetRequest;
import com.flywheel.commons.model.MonthlyTargetResponse;

public interface RetailScratchPadRepository {

	/**
	 * Retrieves scratch pad data based on provided filter attributes
	 * 
	 * @param filter
	 * @return List<RetailScratchPadModel>
	 */
	List<RetailScratchPadModel> getScratchPadData(RetailScratchPadFilter filter);
	List<RetailScratchPadModel> getScratchPadDataAggBU(RetailScratchPadFilter filter, String aggBUIds);
	/**
	 * Retrieves ASIN level scratchpad data based on provided filter attributes
	 *
	 * @param filter
	 *
	 * @return List<RetailAsinLevelScratchpadModel>
	 */
	List<RetailAsinLevelScratchpadModel> getAsinScratchpadData(RetailScratchPadFilter filter);
	List<RetailAsinLevelScratchpadModel> getAsinScratchpadDataAggBU(RetailScratchPadFilter filter, String aggBUIds);
}
