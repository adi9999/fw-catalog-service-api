package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.filter.ExternalUserFilterModel;
import com.flywheel.catalog.api.repository.ExternalUserFilterRepository;
import com.flywheel.catalog.persistence.entity.filter.ExternalUserFilterEntity;
import com.flywheel.catalog.persistence.mapper.filter.ExternalUserFilterPersistenceMapper;
import com.flywheel.commons.datatype.ExternalFilterSection;
import com.flywheel.commons.datatype.ExternalFilterType;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author nauzeb.akhtar
 *
 */
@Repository
public class ExternalUserFilterRepositoryImpl
		extends AbstractRepositoryImpl<ExternalUserFilterEntity, ExternalUserFilterModel>
		implements ExternalUserFilterRepository {

	@Autowired
	private ExternalUserFilterPersistenceMapper mapper;

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {
		return query;
	}

	@Override
	public AbstractPersistenceMapper<ExternalUserFilterEntity, ExternalUserFilterModel> getMapper() {
		return mapper;
	}

	@Override
	public List<ExternalUserFilterModel> findAllByBusinessUnit(long businessUnitId) {

		TypedQuery<ExternalUserFilterEntity> getQuery = getReplicaEntityManager().createNamedQuery(
				ExternalUserFilterEntity.GET_FILTERS_BY_BUSINESS_UNIT, ExternalUserFilterEntity.class);
		getQuery.setParameter("businessUnitId", businessUnitId);

		List<ExternalUserFilterEntity> recordsFetched = getQuery.getResultList();
		if (recordsFetched.size() > 0) {
			return mapper.toModels(recordsFetched);
		} else {
			return new ArrayList<>();
		}
	}

	@Override
	public ExternalUserFilterModel findByBuLabelSectionType(long businessUnitId, String filterLabel,
			ExternalFilterSection filterSection, ExternalFilterType filterType) {

		TypedQuery<ExternalUserFilterEntity> getQuery = getReplicaEntityManager().createNamedQuery(
				ExternalUserFilterEntity.GET_FILTER_BY_BU_LABEL_NAME_SECTION, ExternalUserFilterEntity.class);
		getQuery.setParameter("businessUnitId", businessUnitId);
		getQuery.setParameter("filterLabel", filterLabel);
		getQuery.setParameter("filterSection", filterSection);
		getQuery.setParameter("filterType", filterType);

		List<ExternalUserFilterEntity> recordsFetched = getQuery.getResultList();
		if (recordsFetched.size() > 0) {
			return mapper.toModel(recordsFetched.get(0));
		} else {
			return null;
		}
	}

}
