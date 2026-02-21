package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.filter.ExternalUserFilterModel;
import com.flywheel.commons.datatype.ExternalFilterSection;
import com.flywheel.commons.datatype.ExternalFilterType;
import com.flywheel.commons.repository.AbstractRepository;

import java.util.List;

/**
 * 
 * @author nauzeb.akhtar
 *
 */
public interface ExternalUserFilterRepository extends AbstractRepository<ExternalUserFilterModel> {

	/**
	 * Retrieves all external user filters associated with the provided business
	 * unit
	 * 
	 * @param businessUnitId
	 * @return
	 */
	public List<ExternalUserFilterModel> findAllByBusinessUnit(long businessUnitId);

	/**
	 * Retrieves filter based on provided business unit, label, section and type
	 * 
	 * @param businessUnitId
	 * @param filterLabel
	 * @param filterSection
	 * @param filterType
	 * @return
	 */
	public ExternalUserFilterModel findByBuLabelSectionType(long businessUnitId, String filterLabel,
			ExternalFilterSection filterSection, ExternalFilterType filterType);

}