package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.casecreator.CaseTypeInputFieldValueModel;
import com.flywheel.catalog.api.repository.CaseTypeInputFieldValueRepository;
import com.flywheel.catalog.persistence.entity.casecreator.CaseTypeInputFieldValueEntity;
import com.flywheel.catalog.persistence.mapper.CaseTypeInputFieldValuePersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

@Deprecated
@Repository
public class CaseTypeInputFieldValueRepositoryImpl extends AbstractRepositoryImpl<CaseTypeInputFieldValueEntity, CaseTypeInputFieldValueModel>
		implements CaseTypeInputFieldValueRepository {

	@Autowired
	private CaseTypeInputFieldValuePersistenceMapper mapper;

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {

		return query;
	}

	@Override
	public AbstractPersistenceMapper<CaseTypeInputFieldValueEntity, CaseTypeInputFieldValueModel> getMapper() {

		return mapper;
	}

}
