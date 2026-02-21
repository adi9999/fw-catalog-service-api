package com.flywheel.catalog.persistence;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.pdp.PdpColumnModel;
import com.flywheel.catalog.api.repository.ChangeReportColumnRepository;
import com.flywheel.catalog.api.repository.PdpColumnRepository;
import com.flywheel.catalog.persistence.entity.ChangeReportColumnEntity;
import com.flywheel.catalog.persistence.entity.PdpColumnEntity;
import com.flywheel.catalog.persistence.mapper.ChangeReportColumnPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.PdpColumnPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;

import java.util.List;

/**
 * @author fmushtaq
 *
 */
@Repository
public class ChangeReportColumnRepositoryImpl extends AbstractRepositoryImpl<ChangeReportColumnEntity, PdpColumnModel>
		implements ChangeReportColumnRepository {

	@Autowired
	private ChangeReportColumnPersistenceMapper mapper;

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {
		return query;
	}

	@Override
	public AbstractPersistenceMapper<ChangeReportColumnEntity, PdpColumnModel> getMapper() {
		return mapper;
	}

	@Override
	public List<PdpColumnModel> getAllByValues(List<String> values) {

		TypedQuery<ChangeReportColumnEntity> getQuery = getReplicaEntityManager()
				.createNamedQuery(ChangeReportColumnEntity.GET_ALL_CHANGE_REPORT_COLUMNS_BY_VALUES, ChangeReportColumnEntity.class);

		getQuery.setParameter("values", values);

		List<ChangeReportColumnEntity> results = getQuery.getResultList();

		return mapper.toModels(results);
	}
}
