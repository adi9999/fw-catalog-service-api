package com.flywheel.catalog.persistence;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import com.flywheel.catalog.api.model.casecreator.CaseTypeModel;
import com.flywheel.catalog.persistence.entity.casecreator.CaseTypeEntity_;
import com.flywheel.catalog.persistence.entity.casecreator.CaseTypeLocationEntity;
import com.flywheel.catalog.persistence.entity.casecreator.CaseTypeLocationEntity_;
import com.flywheel.commons.dbquery.RBSDBQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.repository.CaseTypeRepository;
import com.flywheel.catalog.persistence.entity.casecreator.CaseTypeEntity;
import com.flywheel.catalog.persistence.mapper.CaseTypePersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;

import java.util.ArrayList;
import java.util.List;

@Repository
public class CaseTypeRepositoryImpl extends AbstractRepositoryImpl<CaseTypeEntity, CaseTypeModel>
		implements CaseTypeRepository {

	@Autowired
	private CaseTypePersistenceMapper mapper;

	@Autowired
	@Qualifier("mysqlJdbcTemplatePrimary")
	private JdbcTemplate mysqlJdbcTemplate;

	private final Logger LOGGER = LoggerFactory.getLogger(this.getClass());

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {

		return query;
	}

	@Override
	public AbstractPersistenceMapper<CaseTypeEntity, CaseTypeModel> getMapper() {

		return mapper;
	}

}
