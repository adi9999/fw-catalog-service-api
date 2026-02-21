package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.commons.repository.AbstractRepository;

import java.util.List;

/**
 * @author akhawar
 */

public interface AsinRepository extends AbstractRepository<AsinModel> {

	/**
	 * Retrieves all ASINs by clientAccountId and asins.
	 *
	 * @param clientAccountId
	 * @param asins
	 *
	 * @return List<AsinModel>
	 */
	List<AsinModel> getAsinsByClientAccountAndAsins(Long clientAccountId, List<String> asins);

	/**
	 * Retrieves all AsinModels against the provided Ids.
	 *
	 * @param asinIds
	 * @return List<AsinModel>
	 */
	List<AsinModel> findAllByIds(List<Long> asinIds);

	List<AsinModel> findByAsin(List<String> asins);
}
