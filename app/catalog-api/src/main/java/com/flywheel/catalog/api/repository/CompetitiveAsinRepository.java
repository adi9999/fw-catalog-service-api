package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.competitiveasin.CompetitiveAsinModel;
import com.flywheel.commons.repository.AbstractRepository;

import java.util.List;

public interface CompetitiveAsinRepository extends AbstractRepository<CompetitiveAsinModel>{


//    /**
//     * Retrieves all CompetitiveAsinModels against the provided Ids.
//     *
//     * @param competitiveAsinIds
//     * @return List<CompetitiveAsinModel>
//     */
//    List<CompetitiveAsinModel> findAllByIds(List<Long> competitiveAsinIds);

	/**
	 * executes update query on redshift
	 *
	 * @param query
	 * @return
	 */
	Integer updateOnRedshift(String query);

    /**
     * Retrieves all CompetitiveAsinModels against the provided Ids.
     *
     * @param competitiveAsinIds
     * @return List<CompetitiveAsinModel>
     */
    List<CompetitiveAsinModel> findAllByIds(List<Long> competitiveAsinIds);

}
