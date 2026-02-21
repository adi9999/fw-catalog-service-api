package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.competitiveasin.CompetitiveAsinModel;
import com.flywheel.catalog.api.repository.CompetitiveAsinRepository;
import com.flywheel.catalog.persistence.entity.competitiveasin.CompetitiveAsinEntity;
import com.flywheel.catalog.persistence.mapper.segmentation.competitiveasin.CompetitiveAsinPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.List;

@Repository
public class CompetitiveAsinRepositoryImpl extends AbstractRepositoryImpl<CompetitiveAsinEntity, CompetitiveAsinModel>
		implements CompetitiveAsinRepository {

	@Autowired
	@Qualifier("redshiftJdbcTemplate")
	private JdbcTemplate redshiftTemplate;

	@Autowired
	private CompetitiveAsinPersistenceMapper mapper;

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {

		return query;
	}

	@Override
	public AbstractPersistenceMapper<CompetitiveAsinEntity, CompetitiveAsinModel> getMapper() {

		return mapper;
	}

	@Override
	public Integer updateOnRedshift(String query) {
		
		return redshiftTemplate.update(query);
	}

	@Override
	public List<CompetitiveAsinModel> findAllByIds(List<Long> competitiveAsinIds) {
		TypedQuery<CompetitiveAsinEntity> getQuery = getReplicaEntityManager().
				createNamedQuery(
						CompetitiveAsinEntity.GET_ALL_BY_COMPETITIVE_ASIN_IDS,
						CompetitiveAsinEntity.class);

		getQuery.setParameter("competitiveAsinIds", competitiveAsinIds);

		List<CompetitiveAsinEntity> results = getQuery.getResultList();

		return mapper.toModels(results);
	}
}
