package com.flywheel.catalog.api.repository;

import java.util.List;
import java.util.Map;

import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataModel;
import com.flywheel.commons.repository.AbstractRepository;

/**
 * @author z.shahid
 *
 */
public interface PoGoldenDataRepository extends AbstractRepository<PoGoldenDataModel>{

	/**
	 * Fetch Map<Long, POGoldenDataModel> by asinIds.
	 * The resultant map is grouped by asinId.
	 *
	 * @param asinIds
	 * @return Map<Long, List<POGoldenDataModel>>
	 */
	Map<Long, PoGoldenDataModel> getPoGoldenDataMap(
			List<Long> asinIds);

	/**
	 * Fetch Map<Long, POGoldenDataModel> by asinIds.
	 * The resultant map is grouped by asinId.
	 *
	 * @param asinId
	 * @return POGoldenDataModel
	 */
	PoGoldenDataModel getPoGoldenDataByAsinId(Long asinId);
}
