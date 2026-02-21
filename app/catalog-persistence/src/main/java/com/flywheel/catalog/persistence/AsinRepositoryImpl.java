package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.repository.AsinRepository;
import com.flywheel.catalog.persistence.entity.asin.AsinEntity;
import com.flywheel.catalog.persistence.mapper.asin.AsinPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * @author akhawar
 */

@Service
public class AsinRepositoryImpl extends AbstractRepositoryImpl<AsinEntity, AsinModel> implements AsinRepository {

	@Autowired
	@Qualifier("redshiftJdbcTemplate")
	private JdbcTemplate redshiftTemplate;

	@Autowired
	@Qualifier("mysqlJdbcNamedTemplatePrimary")
	protected NamedParameterJdbcTemplate mysqlNamedPrimary;

	@Autowired
	@Qualifier("mysqlJdbcNamedTemplateReplica")
	protected NamedParameterJdbcTemplate mysqlNamedReplica;

	@Autowired
	@Qualifier("mysqlJdbcTemplatePrimary")
	protected JdbcTemplate jdbcTemplatePrimary;


	@Autowired
	private AsinPersistenceMapper mapper;

	@Override
	public AbstractPersistenceMapper<AsinEntity, AsinModel> getMapper() {
		return mapper;
	}

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {
		return query;
	}

	@Override
	public List<AsinModel> getAsinsByClientAccountAndAsins(Long clientAccountId, List<String> asins) {

		TypedQuery<AsinEntity> getQuery = getReplicaEntityManager()
				.createNamedQuery(AsinEntity.GET_ASINS_BY_CLIENT_ACCOUNT_AND_ASINS, AsinEntity.class);

		getQuery.setParameter("clientAccountId", clientAccountId);
		getQuery.setParameter("asins", asins);

		List<AsinEntity> results = getQuery.getResultList();

		return mapper.toModels(results);
	}

	@Override
	public List<AsinModel> findAllByIds(List<Long> asinIds) {
		TypedQuery<AsinEntity> getQuery = getReplicaEntityManager().createNamedQuery(AsinEntity.GET_ALL_BY_ASIN_IDS,
				AsinEntity.class);

		getQuery.setParameter("asinIds", asinIds);

		List<AsinEntity> results = getQuery.getResultList();

		return mapper.toModels(results);
	}

	@Override
	public List<AsinModel> findByAsin(List<String> asins) {
		TypedQuery<AsinEntity> getQuery = getReplicaEntityManager().createNamedQuery(AsinEntity.GET_ASINS_BY_ASIN_STRING,
				AsinEntity.class);

		getQuery.setParameter("asins", asins);

		List<AsinEntity> results = getQuery.getResultList();

		return mapper.toModels(results);
	}




}
