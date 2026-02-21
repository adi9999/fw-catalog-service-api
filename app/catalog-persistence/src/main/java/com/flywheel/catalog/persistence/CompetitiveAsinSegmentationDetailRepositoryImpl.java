package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.segmentation.competitiveasin.CompetitiveAsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.competitiveasin.CompetitiveAsinSegmentationModel;
import com.flywheel.catalog.api.repository.CompetitiveAsinSegmentationDetailRepository;
import com.flywheel.catalog.persistence.entity.segmentation.competitiveasin.CompetitiveAsinSegmentationDetailEntity;
import com.flywheel.catalog.persistence.mapper.segmentation.competitiveasin.CompetitiveAsinSegmentationDetailPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.filter.TypeValueFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.StoredProcedureQuery;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class CompetitiveAsinSegmentationDetailRepositoryImpl
		extends AbstractRepositoryImpl<CompetitiveAsinSegmentationDetailEntity, CompetitiveAsinSegmentationDetailModel>
		implements CompetitiveAsinSegmentationDetailRepository {

	@Autowired
	private CompetitiveAsinSegmentationDetailPersistenceMapper mapper;

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {

		return query;
	}

	@Override
	public AbstractPersistenceMapper<CompetitiveAsinSegmentationDetailEntity, CompetitiveAsinSegmentationDetailModel> getMapper() {

		return mapper;
	}

	@Override
	public CompetitiveAsinSegmentationDetailModel findByAsinAndValue(Long asinId, Long asinSegmentationValueId) {

		TypedQuery<CompetitiveAsinSegmentationDetailEntity> getQuery = getReplicaEntityManager().createNamedQuery(
				CompetitiveAsinSegmentationDetailEntity.GET_INACTIVE_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_ID_BY_ASIN_AND_VALUE,
				CompetitiveAsinSegmentationDetailEntity.class);

		getQuery.setParameter("asinId", asinId);
		getQuery.setParameter("segmentationValueId", asinSegmentationValueId);

		List<CompetitiveAsinSegmentationDetailEntity> recordsFetched = getQuery.getResultList();

		if (recordsFetched.size() > 0) {
			return mapper.toModel(recordsFetched.get(0));
		} else {
			return null;
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public Pair<Long, List<CompetitiveAsinSegmentationModel>> findAll(AsinSegmentationFilter filter, Boolean isPaginationDue) {

		Integer limit = filter.getPagingAttributes().getPageSize();
		Integer offset = (filter.getPagingAttributes().getPage() - 1) * limit;

		StoredProcedureQuery storedProcedureQuery = getReplicaEntityManager().createNamedStoredProcedureQuery(
				CompetitiveAsinSegmentationDetailEntity.SP_GET_COMPETITIVE_ASIN_SEGMENTATION);

		storedProcedureQuery.setParameter("BUSINESS_UNIT_ID", filter.getBusinessUnitId());

		storedProcedureQuery
				.setParameter("SEG_TYPE_IDS",
						filter.getTypeValueFilters() == null || filter.getTypeValueFilters().isEmpty()
								? StringUtils.EMPTY
								: StringUtils.join(filter.getTypeValueFilters().stream()
										.map(TypeValueFilter::getSegmentationTypeId).collect(Collectors.toList()),
										","));

		storedProcedureQuery.setParameter("SEG_VALUE_IDS",
				filter.getTypeValueFilters() == null || filter.getTypeValueFilters().isEmpty() ? StringUtils.EMPTY
						: StringUtils.join(filter.getTypeValueFilters().stream()
								.map(x -> StringUtils.join(x.getSegmentationValues(), ","))
								.collect(Collectors.toList()), "|"));

		//Comma separated list of ASIN Ids
		String asinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty() ?
				StringUtils.join(filter.getAsinIds(), ",") : StringUtils.EMPTY;

		storedProcedureQuery.setParameter("ASIN", asinFilter);

		storedProcedureQuery.setParameter("SEGMENT_STATUS",
				filter.getSegmentStatus() == null ? StringUtils.EMPTY : filter.getSegmentStatus());

		storedProcedureQuery.setParameter("PLATFORM",
				filter.getPlatform() == null ? StringUtils.EMPTY : filter.getPlatform().replaceAll("'", "''"));

		storedProcedureQuery.setParameter("ORDERING_ATTRIBUTE",
				filter.getPagingAttributes().getOrderAttribute().replaceAll("'", "''"));

		storedProcedureQuery.setParameter("ORDER_ASC", filter.getPagingAttributes().getOrderAscending());

		storedProcedureQuery.setParameter("LIMIT_FACTOR", limit);

		storedProcedureQuery.setParameter("OFFSET_FACTOR", offset);

		storedProcedureQuery.setParameter("SHOULD_PAGINATE", isPaginationDue);

		List<Object[]> records = storedProcedureQuery.getResultList();

		Long recordsCount = (Long) storedProcedureQuery.getOutputParameterValue("TOTAL_COUNT");

		List<CompetitiveAsinSegmentationModel> asinSegmentationList = new ArrayList<>();

		records.forEach(record -> asinSegmentationList.add(CompetitiveAsinSegmentationModel.build(record)));

		return Pair.of(recordsCount, asinSegmentationList);
	}

	@Override
	public Map<Long, List<CompetitiveAsinSegmentationDetailModel>> getAsinSegmentationDetail(List<Long> asinIds,
			Long businessUnitId, boolean shouldFetchInactive) {

		TypedQuery<CompetitiveAsinSegmentationDetailEntity> getQuery = getReplicaEntityManager().createNamedQuery(
				shouldFetchInactive
						? CompetitiveAsinSegmentationDetailEntity.GET_ALL_COMPETITIVE_ASIN_ACTIVE_AND_INACTIVE_SEGMENTATION
						: CompetitiveAsinSegmentationDetailEntity.GET_COMPETITIVE_ASIN_SEGMENTATION,
				CompetitiveAsinSegmentationDetailEntity.class);

		getQuery.setParameter("businessUnitId", businessUnitId);
		getQuery.setParameter("asinIds", asinIds);

		Map<Long, List<CompetitiveAsinSegmentationDetailModel>> recordsFetched = getQuery.getResultList().stream()
				.map(x -> mapper.toModel(x)).collect(Collectors.groupingBy(x -> x.getCompetitiveAsin().getId()));

		return recordsFetched;
	}

	@Override
	public List<CompetitiveAsinSegmentationDetailModel> getCompetitiveAsinSegmentationDetailByValueIds(List<Long> competitiveAsinSegmentationValueIds) {

		TypedQuery<CompetitiveAsinSegmentationDetailEntity> getQuery = getReplicaEntityManager()
				.createNamedQuery(CompetitiveAsinSegmentationDetailEntity.GET_ACTIVE_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_BY_VALUE,
						CompetitiveAsinSegmentationDetailEntity.class);

		getQuery.setParameter("segmentationValueIds", competitiveAsinSegmentationValueIds);

		List<CompetitiveAsinSegmentationDetailEntity> recordsFetched = getQuery.getResultList();

		return recordsFetched == null ? new ArrayList<>() : mapper.toModels(recordsFetched);
	}

}