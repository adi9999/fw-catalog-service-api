package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.filter.ExternalUserFilterModel;
import com.flywheel.commons.service.AbstractService;

import java.util.List;

/**
 * 
 * @author mhameed
 *
 */
public interface ExternalUserFilterService extends AbstractService<ExternalUserFilterModel> {


	/**
	 * Creates new record if show to external user filter is enabled and deletes if
	 * disabled
	 * 
	 * @param businessUnitId
	 * @param model
	 * @return
	 */
	public Boolean createOrDelete(Long businessUnitId, ExternalUserFilterModel model);

}
