package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.repository.AsinSegmentationValueRepository;
import com.flywheel.catalog.persistence.entity.segmentation.asin.AsinSegmentationValueEntity;
import com.flywheel.catalog.persistence.mapper.segmentation.asin.AsinSegmentationValuePersistenceMapper;
import com.flywheel.commons.dbquery.AdminDBQuery;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author akhawar
 */

@Repository
public class AsinSegmentationValueRepositoryImpl
		extends AbstractRepositoryImpl<AsinSegmentationValueEntity, AsinSegmentationValueModel>
		implements AsinSegmentationValueRepository {

	private final static Logger LOGGER = LoggerFactory.getLogger(AsinSegmentationValueRepositoryImpl.class);

	@Autowired
	private AsinSegmentationValuePersistenceMapper asinSegmentationValuePersistenceMapper;

	@Override
	public AbstractPersistenceMapper<AsinSegmentationValueEntity, AsinSegmentationValueModel> getMapper() {
		return asinSegmentationValuePersistenceMapper;
	}

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {
		return query;
	}

	@Override
	public List<AsinSegmentationValueModel> findAllByBusinessUnitId(Long businessUnitId) {
		TypedQuery<AsinSegmentationValueEntity> getQuery = getReplicaEntityManager()
				.createNamedQuery(AsinSegmentationValueEntity.GET_ASV_BY_BU, AsinSegmentationValueEntity.class);

		getQuery.setParameter("businessUnitId", businessUnitId);
		List<AsinSegmentationValueEntity> recordsFetched = getQuery.getResultList();

		if (recordsFetched.size() > 0) {
			return asinSegmentationValuePersistenceMapper.toModels(recordsFetched);
		} else {
			return new ArrayList<>();
		}
	}

	@Override
	public List<AsinSegmentationValueModel> findAllBySegmentationTypeIdAndSegmentationValue(Long segmentationTypeId, String segmentationValue) {
		TypedQuery<AsinSegmentationValueEntity> getQuery = getReplicaEntityManager()
				.createNamedQuery(AsinSegmentationValueEntity.GET_ASV_BY_TYPE_ID_AND_SEGMENTATION_VALUE, AsinSegmentationValueEntity.class);

		getQuery.setParameter("segmentationTypeId", segmentationTypeId);
		getQuery.setParameter("segmentationValue", segmentationValue);

		List<AsinSegmentationValueEntity> recordsFetched = getQuery.getResultList();

		if (recordsFetched.size() > 0) {
			return asinSegmentationValuePersistenceMapper.toModels(recordsFetched);
		} else {
			return new ArrayList<>();
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<AsinSegmentationValueModel> findAllByBusinessUnitIdGrouped(Long businessUnitId,
																		   List<String> requiredSegmentationTypes) {

		boolean shouldLimitToProvidedTypes = !requiredSegmentationTypes.isEmpty();

		String queryString = shouldLimitToProvidedTypes ? AdminDBQuery.GET_LEFT_JOINED_ASV_BY_BU_SUBSET :
				AdminDBQuery.GET_LEFT_JOINED_ASV_BY_BU;

        Query getQuery = getReplicaEntityManager().createNativeQuery(queryString);

        if(shouldLimitToProvidedTypes) {
			getQuery.setParameter("businessUnitId", businessUnitId);
			getQuery.setParameter("requiredSegmentationTypes", requiredSegmentationTypes);
		} else {
			getQuery.setParameter("businessUnitId", businessUnitId);
		}

        List<Object[]> records = getQuery.getResultList();

		if (records.size() > 0) {
			return records.stream().map(AsinSegmentationValueModel::build).
                    collect(Collectors.toList());
		} else {
			return new ArrayList<>();
		}
	}


	@SuppressWarnings("unchecked")
	@Override
	public List<AsinSegmentationValueModel> retrieveSegmentationTypesAndValues(String aggBUIds) {

		String queryString =
				"SELECT DISTINCT A.SEGMENTATION_LABEL,\n" +
				"                A.SEGMENTATION_NAME,\n" +
				"                B.SEGMENTATION_VALUE\n" +
				"FROM   T_ASIN_SEGMENTATION_TYPE A\n" +
				"       LEFT JOIN T_ASIN_SEGMENTATION_VALUE B\n" +
				"              ON A.ID = B.ASIN_SEGMENTATION_TYPE_ID\n" +
				"                 AND B.IS_ACTIVE = 'Y'\n" +
				"                 AND B.IS_DELETED = 'N'\n" +
				"WHERE  A.IS_ACTIVE = 'Y'\n" +
				"       AND A.IS_DELETED = 'N'\n" +
				"       AND A.SHOW_FILTER = 'Y'\n" +
				"       AND A.BUSINESS_UNIT_ID IN (%s);";

		queryString = String.format(queryString, aggBUIds);

		LOGGER.info("retrieveSegmentationTypesAndValues({})", queryString);

		Query selectQuery = getReplicaEntityManager().createNativeQuery(queryString);

		List<Object[]> records = selectQuery.getResultList();

		List<AsinSegmentationValueModel> models = new ArrayList<>();
		for (Object[] record : records) {
			models.add(AsinSegmentationValueModel.build(record));
		}

		return models;
	}

	@Override
	public List<AsinSegmentationValueModel> findAllByIds(List<Long> valueIds) {
		TypedQuery<AsinSegmentationValueEntity> getQuery = getReplicaEntityManager().
				createNamedQuery(
						AsinSegmentationValueEntity.GET_ALL_VALUES_BY_ASIN_IDS,
						AsinSegmentationValueEntity.class);

		getQuery.setParameter("valueIds", valueIds);

		List<AsinSegmentationValueEntity> results = getQuery.getResultList();

		return asinSegmentationValuePersistenceMapper.toModels(results);
	}

	@Override
	public List<AsinSegmentationValueModel> getAllBySegmentationType(Long asinSegmentationTypeId) {

		TypedQuery<AsinSegmentationValueEntity> getQuery = getReplicaEntityManager().
				createNamedQuery(
						AsinSegmentationValueEntity.GET_ALL_ASIN_SEGMENTATION_VALUES_BY_TYPE_ID,
						AsinSegmentationValueEntity.class);

		getQuery.setParameter("asinSegmentationTypeId", asinSegmentationTypeId);

		List<AsinSegmentationValueEntity> results = getQuery.getResultList();

		return results == null ? new ArrayList<>() : asinSegmentationValuePersistenceMapper.toModels(results);
	}

	@Override
	public List<AsinSegmentationValueModel> getAllByBusinessUnitsTypes(List<Long> businessUnitIds, List<String> segmentationNames) {

		TypedQuery<AsinSegmentationValueEntity> getQuery = getReplicaEntityManager().
				createNamedQuery(
						AsinSegmentationValueEntity.GET_ALL_ASIN_SEGMENTATION_VALUES_BY_TYPE_BUSINESS_UNIT,
						AsinSegmentationValueEntity.class);

		getQuery.setParameter("businessUnitIds", businessUnitIds);
		getQuery.setParameter("segmentationNames", segmentationNames);

		List<AsinSegmentationValueEntity> results = getQuery.getResultList();

		return Optional.ofNullable(results).map(result -> asinSegmentationValuePersistenceMapper.toModels(result)).orElse(null);
	}

	@Override
	public List<AsinSegmentationValueModel> getAllByBusinessUnits(List<Long> businessUnitIds) {

		TypedQuery<AsinSegmentationValueEntity> getQuery = getReplicaEntityManager().
				createNamedQuery(
						AsinSegmentationValueEntity.GET_ALL_ASIN_SEGMENTATION_VALUES_BY_BUSINESS_UNIT,
						AsinSegmentationValueEntity.class);

		getQuery.setParameter("businessUnitIds", businessUnitIds);

		List<AsinSegmentationValueEntity> results = getQuery.getResultList();

		return Optional.ofNullable(results).map(result -> asinSegmentationValuePersistenceMapper.toModels(result)).orElse(null);
	}

	@Override
	public List<AsinSegmentationValueModel> getAllBySegmentationTypes(List<Long> asinSegmentationTypeIds) {

		TypedQuery<AsinSegmentationValueEntity> getQuery = getReplicaEntityManager().
				createNamedQuery(
						AsinSegmentationValueEntity.GET_ALL_ASIN_SEGMENTATION_VALUES_BY_TYPE_IDS,
						AsinSegmentationValueEntity.class);

		getQuery.setParameter("asinSegmentationTypeIds", asinSegmentationTypeIds);

		List<AsinSegmentationValueEntity> results = getQuery.getResultList();

		return Optional.ofNullable(results).map(result -> asinSegmentationValuePersistenceMapper.toModels(result)).orElse(null);	}
}
