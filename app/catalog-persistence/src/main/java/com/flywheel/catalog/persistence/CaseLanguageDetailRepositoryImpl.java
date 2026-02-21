package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.casecreator.CaseLanguageDetailModel;
import com.flywheel.catalog.api.repository.CaseLanguageDetailRepository;
import com.flywheel.catalog.persistence.entity.casecreator.CaseLanguageDetailEntity;
import com.flywheel.catalog.persistence.mapper.CaseLanguageDetailPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

@Repository
public class CaseLanguageDetailRepositoryImpl extends AbstractRepositoryImpl<CaseLanguageDetailEntity, CaseLanguageDetailModel>
		implements CaseLanguageDetailRepository {

	@Autowired
	private CaseLanguageDetailPersistenceMapper mapper;

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {

		return query;
	}

	@Override
	public AbstractPersistenceMapper<CaseLanguageDetailEntity, CaseLanguageDetailModel> getMapper() {

		return mapper;
	}

}
