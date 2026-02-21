package com.flywheel.catalog.persistence;


import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.flywheel.catalog.api.model.casecreator.CaseGroupModel;
import com.flywheel.catalog.api.repository.CaseGroupRepository;
import com.flywheel.catalog.persistence.entity.casecreator.CaseGroupEntity;
import com.flywheel.catalog.persistence.mapper.CaseGroupPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import com.flywheel.commons.dbquery.RBSDBQuery;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CaseGroupRepositoryImpl extends AbstractRepositoryImpl<CaseGroupEntity, CaseGroupModel>
		implements CaseGroupRepository {

	private final Logger LOGGER = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private CaseGroupPersistenceMapper mapper;

	@Autowired
	@Qualifier("mysqlJdbcTemplatePrimary")
	private JdbcTemplate mysqlJdbcTemplate;

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {

		return query;
	}

	@Override
	public AbstractPersistenceMapper<CaseGroupEntity, CaseGroupModel> getMapper() {

		return mapper;
	}

	@Deprecated
	@Override
	public List<CaseGroupModel> findAllByRegion(String region) {

		List<CaseGroupEntity> entities = new ArrayList<CaseGroupEntity>();
		CriteriaBuilder cb = getReplicaEntityManager().getCriteriaBuilder();
		CriteriaQuery<CaseGroupEntity> cq = cb.createQuery(CaseGroupEntity.class);
		Root<CaseGroupEntity> caseGroupEntity = cq.from(CaseGroupEntity.class);
		Predicate regionPredicate = cb.equal(caseGroupEntity.join("caseTypes").join("caseTypeLocations").get("region"), region);
		cq.where(regionPredicate).distinct(true);
		TypedQuery<CaseGroupEntity> queryForCaseGroup = getReplicaEntityManager().createQuery(cq);
		entities = queryForCaseGroup.getResultList();
		return getMapper().toModels(entities);
	}

	@Deprecated
	@Override
	public String getRegionByBusinessUnit(Long businessUnitId){
		String region = null;
		try {
			String query = String.format(RBSDBQuery.GET_REGION_BY_BUSINESS_UNIT, businessUnitId);
			region = mysqlJdbcTemplate.queryForObject(query, String.class);
		} catch (EmptyResultDataAccessException e) {
			LOGGER.error("Exception {} thrown GET_REGION_BY_BUSINESS_UNIT, {}", e.getClass().getSimpleName(), e.getMessage());
		}
		return region;
	}
}
