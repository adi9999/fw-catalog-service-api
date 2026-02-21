package com.flywheel.catalog.persistence;

import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import com.flywheel.catalog.api.model.casecreator.CaseTypeInputFieldModel;
import com.flywheel.catalog.persistence.entity.casecreator.CaseTypeInputFieldEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.repository.CaseTypeInputFieldRepository;
import com.flywheel.catalog.persistence.mapper.CaseTypeInputFieldPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;

@Repository
public class CaseTypeInputFieldRepositoryImpl extends AbstractRepositoryImpl<CaseTypeInputFieldEntity, CaseTypeInputFieldModel>
		implements CaseTypeInputFieldRepository {

	@Autowired
	private CaseTypeInputFieldPersistenceMapper mapper;

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {

		return query;
	}

	@Override
	public AbstractPersistenceMapper<CaseTypeInputFieldEntity, CaseTypeInputFieldModel> getMapper() {

		return mapper;
	}

}
