package com.flywheel.catalog.persistence;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import com.flywheel.catalog.persistence.entity.MasterDataEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataModel;
import com.flywheel.catalog.api.repository.PoGoldenDataRepository;
import com.flywheel.catalog.persistence.entity.PoGoldenDataEntity;
import com.flywheel.catalog.persistence.mapper.PoGoldenDataPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;

/**
 * @author z.shahid
 *
 */

@Repository
public class PoGoldenDataRepositoryImpl extends AbstractRepositoryImpl<PoGoldenDataEntity, PoGoldenDataModel> implements PoGoldenDataRepository {

	
	@Autowired
	private PoGoldenDataPersistenceMapper mapper;
	
	@SuppressWarnings(value = { "rawtypes" })
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {
		return query;
	}

	@Override
	public AbstractPersistenceMapper<PoGoldenDataEntity, PoGoldenDataModel> getMapper() {
		
		return mapper;
	}
	
	@Override
	public Map<Long, PoGoldenDataModel> getPoGoldenDataMap(List<Long> asinIds) {

		Map<Long, PoGoldenDataModel> recordsFetched = new HashMap<Long, PoGoldenDataModel>();

		if (asinIds != null && asinIds.size() > 0) {
			TypedQuery<PoGoldenDataEntity> getQuery = getReplicaEntityManager()
					.createNamedQuery(PoGoldenDataEntity.GET_PO_GOLDEN_DATA,
							PoGoldenDataEntity.class);

			getQuery.setParameter("asinIds", asinIds);

			getQuery.getResultList().stream().forEach(x -> {

				recordsFetched.put(x.getAsin().getId(), mapper.toModel(x));
			});
		}

		return recordsFetched;
	}

	@Override
	public PoGoldenDataModel getPoGoldenDataByAsinId(Long asinId) {
		if (asinId != null && asinId > 0L) {
			TypedQuery<PoGoldenDataEntity> getQuery = getReplicaEntityManager()
					.createNamedQuery(PoGoldenDataEntity.GET_PO_GOLDEN_DATA_BY_ASIN_ID, PoGoldenDataEntity.class);

			getQuery.setParameter("asinIds", asinId);

			List<PoGoldenDataEntity> result = getQuery.getResultList();
			if (result.isEmpty()) {
				return null;
			} else {
				return mapper.toModel(result.get(0));
			}

		}
		return null;
	}
}
