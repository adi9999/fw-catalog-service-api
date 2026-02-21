package com.flywheel.catalog.persistence;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.model.segmentation.asin.SegmentationTypeValueModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import com.flywheel.catalog.api.repository.AsinSegmentationTypeRepository;
import com.flywheel.catalog.persistence.entity.segmentation.asin.AsinSegmentationTypeEntity;
import com.flywheel.catalog.persistence.mapper.segmentation.asin.AsinSegmentationTypePersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;

/**
 * @author akhawar
 */

@Repository
public class AsinSegmentationTypeRepositoryImpl extends
		AbstractRepositoryImpl<AsinSegmentationTypeEntity, AsinSegmentationTypeModel> implements AsinSegmentationTypeRepository {

	@Autowired
	private AsinSegmentationTypePersistenceMapper asinSegmentationTypePersistenceMapper;

	@Override
	public AbstractPersistenceMapper<AsinSegmentationTypeEntity, AsinSegmentationTypeModel> getMapper() {
		return asinSegmentationTypePersistenceMapper;
	}

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {
		return query;
	}

	@Override
	public List<AsinSegmentationTypeModel> findAllByBusinessUnitId(Long businessUnitId) {
		TypedQuery<AsinSegmentationTypeEntity> getQuery = getReplicaEntityManager().createNamedQuery(
				AsinSegmentationTypeEntity.GET_ASIN_SEGMENTATION_BY_BUSINESS_UNIT, AsinSegmentationTypeEntity.class);

		getQuery.setParameter("businessUnitId", businessUnitId);
		List<AsinSegmentationTypeEntity> recordsFetched = getQuery.getResultList();

		if (recordsFetched.size() > 0) {
			return asinSegmentationTypePersistenceMapper.toModels(recordsFetched);
		} else {
			return new ArrayList<>();
		}
	}

	@Override
	public List<SegmentationTypeValueModel> getAllAsinSegmentationTypeValues(Long businessUnitId) {

		final String GET_ALL_ASIN_SEGMENTATION_TYPES_BY_BU = getAllAsinSegmentationTypeValuesQuery();
		Query nativeQuery = getReplicaEntityManager().createNativeQuery(GET_ALL_ASIN_SEGMENTATION_TYPES_BY_BU);

		nativeQuery.setParameter("businessUnitId", businessUnitId);
		List<Object[]> records = nativeQuery.getResultList();

		return SegmentationTypeValueModel.build(records);
	}


	public String getAllAsinSegmentationTypeValuesQuery(){
		return "SELECT A.ID TYPE_ID, A.SEGMENTATION_LABEL, A.SEGMENTATION_NAME, B.ID VALUE_ID, B.SEGMENTATION_VALUE FROM T_ASIN_SEGMENTATION_TYPE A LEFT JOIN T_ASIN_SEGMENTATION_VALUE B ON A.ID = B.ASIN_SEGMENTATION_TYPE_ID AND B.IS_ACTIVE = 'Y' AND B.IS_DELETED = 'N' WHERE A.BUSINESS_UNIT_ID = :businessUnitId AND A.IS_ACTIVE = 'Y' AND A.IS_DELETED = 'N';";
	}

	@Override
	public List<AsinSegmentationTypeModel> findAllByBusinessUnitIdAndLabel(Long businessUnitId, String segmentationLabel) {
		TypedQuery<AsinSegmentationTypeEntity> getQuery = getReplicaEntityManager().createNamedQuery(
				AsinSegmentationTypeEntity.GET_ASIN_SEGMENTATION_TYPE_BY_BUSINESS_UNIT_AND_LABEL, AsinSegmentationTypeEntity.class);

		getQuery.setParameter("businessUnitId", businessUnitId);
		getQuery.setParameter("segmentationLabel", segmentationLabel);
		List<AsinSegmentationTypeEntity> recordsFetched = getQuery.getResultList();

		if (recordsFetched.size() > 0) {
			return asinSegmentationTypePersistenceMapper.toModels(recordsFetched);
		} else {
			return new ArrayList<>();
		}
	}

	@Override
	public List<AsinSegmentationTypeModel> findAllByBusinessUnitTypes(List<Long> businessUnitIds, List<String> segmentationNames) {
		TypedQuery<AsinSegmentationTypeEntity> getQuery = getReplicaEntityManager().createNamedQuery(
				AsinSegmentationTypeEntity.GET_ASIN_SEGMENTATION_TYPE_BY_BUSINESS_UNITS_AND_SEGMENTATION_LABELS, AsinSegmentationTypeEntity.class);

		getQuery.setParameter("businessUnitIds", businessUnitIds);
		getQuery.setParameter("segmentationNames", segmentationNames);
		List<AsinSegmentationTypeEntity> recordsFetched = getQuery.getResultList();

		if (recordsFetched.size() > 0) {
			return asinSegmentationTypePersistenceMapper.toModels(recordsFetched);
		} else {
			return new ArrayList<>();
		}
	}
}
