package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.competitiveasin.CompetitiveAsinModel;
import com.flywheel.commons.service.AbstractService;

public interface CompetitiveAsinService extends AbstractService<CompetitiveAsinModel>{

	/**
	 * Updates cost of provided competitive asin ids 
	 * 
	 * @param ids
	 * @param cost
	 * @return
	 */
	Integer updateCompetitiveAsinCost(String ids, Float cost);
}
