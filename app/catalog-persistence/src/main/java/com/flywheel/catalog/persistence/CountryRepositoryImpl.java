package com.flywheel.catalog.persistence;

import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.region.CountryModel;
import com.flywheel.catalog.api.repository.CountryRepository;
import com.flywheel.catalog.persistence.entity.region.CountryEntity;
import com.flywheel.catalog.persistence.mapper.region.CountryPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;

@Repository
public class CountryRepositoryImpl extends AbstractRepositoryImpl<CountryEntity, CountryModel>
		implements CountryRepository {

	@Autowired
	private CountryPersistenceMapper mapper;

	@Override
	public AbstractPersistenceMapper<CountryEntity, CountryModel> getMapper() {
		return mapper;
	}

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {
		return query;
	}
}
