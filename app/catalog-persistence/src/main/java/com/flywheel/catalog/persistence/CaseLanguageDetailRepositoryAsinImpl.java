package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.casecreator.CaseLanguageDetailAsinModel;
import com.flywheel.catalog.api.repository.CaseLanguageDetailAsinRepository;
import com.flywheel.catalog.persistence.entity.casecreator.CaseLanguageDetailAsinEntity;
import com.flywheel.catalog.persistence.mapper.CaseLanguageDetailAsinPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

@Deprecated
@Repository
public class CaseLanguageDetailRepositoryAsinImpl extends AbstractRepositoryImpl<CaseLanguageDetailAsinEntity, CaseLanguageDetailAsinModel>
		implements CaseLanguageDetailAsinRepository {

	@Autowired
	private CaseLanguageDetailAsinPersistenceMapper mapper;

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {

		return query;
	}

	@Override
	public AbstractPersistenceMapper<CaseLanguageDetailAsinEntity, CaseLanguageDetailAsinModel> getMapper() {

		return mapper;
	}

}
