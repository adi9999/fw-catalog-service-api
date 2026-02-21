package com.flywheel.catalog.persistence;

import java.util.List;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.datadownload.DataDownloadColumnModel;
import com.flywheel.catalog.api.repository.DataDownloadColumnRepository;
import com.flywheel.catalog.persistence.entity.DataDownloadColumnEntity;
import com.flywheel.catalog.persistence.mapper.DataDownloadColumnPersistenceMapper;
import com.flywheel.commons.datatype.DataDownloadType;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;

/**
 * @author mhameed
 *
 */
@Repository
public class DataDownloadColumnRepositoryImpl
		extends AbstractRepositoryImpl<DataDownloadColumnEntity, DataDownloadColumnModel>
		implements DataDownloadColumnRepository {

	@Autowired
	private DataDownloadColumnPersistenceMapper mapper;

	@Override
	public List<DataDownloadColumnModel> getLabelsByValues(DataDownloadType type, List<String> values) {

		TypedQuery<DataDownloadColumnEntity> getQuery = getReplicaEntityManager().createNamedQuery(
				DataDownloadColumnEntity.GET_COLUMNS_BY_TYPE_AND_VALUES, DataDownloadColumnEntity.class);

		getQuery.setParameter("type", type);
		getQuery.setParameter("values", values);

		List<DataDownloadColumnEntity> results = getQuery.getResultList();
		List<DataDownloadColumnModel> models = mapper.toModels(results);
		return models;
	}

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {
		return query;
	}

	@Override
	public AbstractPersistenceMapper<DataDownloadColumnEntity, DataDownloadColumnModel> getMapper() {
		return mapper;
	}
}