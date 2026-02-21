package com.flywheel.admin.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.Query;
import javax.persistence.StoredProcedureQuery;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import com.flywheel.admin.api.model.segmentation.asin.AsinSegmentationDetailFragmentModel;
import com.flywheel.admin.api.model.segmentation.asin.AsinSegmentationTypeFragmentModel;
import com.flywheel.commons.filter.TypeValueFilter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.flywheel.admin.api.model.asin.AsinModel;
import com.flywheel.admin.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.admin.api.model.segmentation.asin.AsinSegmentationModel;
import com.flywheel.admin.api.repository.AsinSegmentationDetailRepository;
import com.flywheel.admin.persistence.entity.asin.AsinEntity;
import com.flywheel.admin.persistence.entity.segmentation.asin.AsinSegmentationDetailEntity;
import com.flywheel.admin.persistence.mapper.asin.AsinPersistenceMapper;
import com.flywheel.admin.persistence.mapper.segmentation.asin.AsinSegmentationDetailPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;

/**
 * @author akhawar
 */

@Repository
public class AsinSegmentationDetailRepositoryImpl
		extends AbstractRepositoryImpl<AsinSegmentationDetailEntity, AsinSegmentationDetailModel>
		implements AsinSegmentationDetailRepository {

	@Autowired
	@Qualifier("mysqlJdbcTemplateReplica")
	private JdbcTemplate mysqlJdbcTemplateReplica;

	@Autowired
	@Qualifier("mysqlJdbcTemplatePrimary")
	private JdbcTemplate mysqlJdbcTemplatePrimary;

	@Autowired
	private AsinSegmentationDetailPersistenceMapper asinSegmentationDetailPersistenceMapper;

	@Autowired
	private AsinPersistenceMapper asinMapper;

	@Override
	public AbstractPersistenceMapper<AsinSegmentationDetailEntity, AsinSegmentationDetailModel> getMapper() {
		return asinSegmentationDetailPersistenceMapper;
	}

	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {
		return query;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Pair<Long, List<AsinSegmentationModel>> findAll(AsinSegmentationFilter filter, Boolean isPaginationDue) {

        Integer limit = filter.getPagingAttributes().getPageSize();
        Integer offset = (filter.getPagingAttributes().getPage() - 1) * limit;

        Long obsoleteAsinTypeId = filter.getTypeValueFilters() != null && !filter.getTypeValueFilters().isEmpty() &&
                filter.getTypeValueFilters().stream().anyMatch(x -> x.getSegmentationTypeId().toString().
                        equals(filter.getObsoleteAsinTypeId())) ? 0L : Long.parseLong(filter.getObsoleteAsinTypeId());

        //Remove obsolete asin type id from type value filters.
        if(filter.getTypeValueFilters() != null && !filter.getTypeValueFilters().isEmpty())
            filter.setTypeValueFilters(filter.getTypeValueFilters().stream().
                    filter(x -> !x.getSegmentationTypeId().toString().equals(filter.getObsoleteAsinTypeId())).
                    collect(Collectors.toList()));


        StoredProcedureQuery storedProcedureQuery = getMasterEntityManager()
                .createNamedStoredProcedureQuery(AsinSegmentationDetailEntity.SP_GET_ASIN_SEGMENTATION);

        storedProcedureQuery.setParameter("BUSINESS_UNIT_ID", filter.getBusinessUnitId());

        String typeIds = filter.getTypeValueFilters() == null ||
                filter.getTypeValueFilters().isEmpty() ? StringUtils.EMPTY :
                StringUtils.join(filter.getTypeValueFilters().stream().
                        map(TypeValueFilter::getSegmentationTypeId).collect(Collectors.toList()), ",");

        storedProcedureQuery.setParameter("SEG_TYPE_IDS", typeIds);

        String valueIds = filter.getTypeValueFilters() == null || filter.getTypeValueFilters().isEmpty() ? StringUtils.EMPTY
                : StringUtils.join(filter.getTypeValueFilters().stream()
                .map(x -> StringUtils.join(x.getSegmentationValues(), ","))
                .collect(Collectors.toList()), "|");

        storedProcedureQuery.setParameter("SEG_VALUE_IDS", valueIds);

        storedProcedureQuery.setParameter("OBSOLETE_ASIN_TYPE_ID", obsoleteAsinTypeId);

        //Comma separated list of ASIN Ids
        String asinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty() ?
                StringUtils.join(filter.getAsinIds(), ",") : StringUtils.EMPTY;

        storedProcedureQuery.setParameter("ASIN", asinFilter);

        storedProcedureQuery.setParameter("CLIENT_ACCOUNT_IDS", filter.getClientAccountIds() != null && !filter.getClientAccountIds().isEmpty() ?
				filter.getClientAccountIds().stream().map(Object::toString).collect(Collectors.joining(",")) : StringUtils.EMPTY);

        String segmentStatus = filter.getSegmentStatus() == null ?
                StringUtils.EMPTY : filter.getSegmentStatus();

        storedProcedureQuery.setParameter("SEGMENT_STATUS", segmentStatus);

        String platform = filter.getPlatform() == null ? StringUtils.EMPTY : filter.getPlatform().replaceAll("'", "''");

        storedProcedureQuery.setParameter("PLATFORM", platform);

        storedProcedureQuery.setParameter("ORDERING_ATTRIBUTE",
                filter.getPagingAttributes().getOrderAttribute().replaceAll("'", "''"));

        storedProcedureQuery.setParameter("ORDER_ASC", filter.getPagingAttributes().getOrderAscending());

        storedProcedureQuery.setParameter("LIMIT_FACTOR", limit);

        storedProcedureQuery.setParameter("OFFSET_FACTOR", offset);

        storedProcedureQuery.setParameter("SHOULD_PAGINATE", isPaginationDue);

        List<Object[]> records = storedProcedureQuery.getResultList();

        Long recordsCount = (Long) storedProcedureQuery.getOutputParameterValue("TOTAL_COUNT");

        List<AsinSegmentationModel> asinSegmentationList = new ArrayList<>();

        records.forEach(record -> asinSegmentationList.add(AsinSegmentationModel.build(record)));

        return Pair.of(recordsCount, asinSegmentationList);
    }

	@Override
	public List<AsinModel> findAllAsinsByBusinessUnit(Long businessUnitId) {

		TypedQuery<AsinEntity> getQuery = getReplicaEntityManager()
				.createNamedQuery(AsinSegmentationDetailEntity.GET_ASIN_SEGMENTATION_DETAIL_BY_BU, AsinEntity.class);
		getQuery.setParameter("businessUnitId", businessUnitId);
		List<AsinEntity> recordsFetched = getQuery.getResultList();
		if (recordsFetched.size() > 0) {
			return asinMapper.toModels(recordsFetched);
		} else {
			return new ArrayList<>();
		}
	}

	@Override
	public AsinSegmentationDetailModel findByAsinAndValue(Long asinId, Long asinSegmentationValueId) {

		TypedQuery<AsinSegmentationDetailEntity> getQuery = getReplicaEntityManager().createNamedQuery(
				AsinSegmentationDetailEntity.GET_INACTIVE_ASIN_SEGMENTATION_DETAIL_ID_BY_ASIN_AND_VALUE,
				AsinSegmentationDetailEntity.class);

		getQuery.setParameter("asinId", asinId);
		getQuery.setParameter("segmentationValueId", asinSegmentationValueId);

		List<AsinSegmentationDetailEntity> recordsFetched = getQuery.getResultList();

		if (recordsFetched.size() > 0) {
			return asinSegmentationDetailPersistenceMapper.toModel(recordsFetched.get(0));
		} else {
			return null;
		}
	}

	@Override
	public Map<Long, List<AsinSegmentationDetailModel>> getAsinSegmentationDetailMap(List<Long> asinIds,
																					 Long businessUnitId, boolean shouldFetchInactive) {

		TypedQuery<AsinSegmentationDetailEntity> getQuery = getReplicaEntityManager()
				.createNamedQuery(
						shouldFetchInactive ? AsinSegmentationDetailEntity.GET_ALL_ASIN_ACTIVE_AND_INACTIVE_SEGMENTATION
								: AsinSegmentationDetailEntity.GET_ASIN_SEGMENTATION,
						AsinSegmentationDetailEntity.class);

		getQuery.setParameter("businessUnitId", businessUnitId);
		getQuery.setParameter("asinIds", asinIds);

		Map<Long, List<AsinSegmentationDetailModel>> recordsFetched = getQuery.getResultList().stream()
				.map(x -> asinSegmentationDetailPersistenceMapper.toModel(x))
				.collect(Collectors.groupingBy(x -> x.getAsin().getId()));

		return recordsFetched;
	}

	@Override
	public List<AsinSegmentationDetailFragmentModel> getAsinSegmentationDetailByAsinsAndBusinessUnit(List<Long> asinIds, Long businessUnitId) {

		String tableName = "tmp_bu_asin_ids_" + ((int) (Math.random() * 100000));

		mysqlJdbcTemplateReplica.execute(String.format("DROP TEMPORARY TABLE IF EXISTS %s;", tableName));
		mysqlJdbcTemplateReplica.execute(String.format("CREATE TEMPORARY TABLE %s (ASIN_ID BIGINT(20), INDEX tmp_bu_asin_ids_idx(ASIN_ID));", tableName));

		StringBuilder stringBuilder = new StringBuilder();

		stringBuilder.append(String.format("INSERT INTO %s (ASIN_ID) VALUES ", tableName));

		for(int i = 0; i < asinIds.size(); i++){

			stringBuilder.append(String.format("(%d)", asinIds.get(i)));

			if(i != asinIds.size() - 1)
				stringBuilder.append(",");
			else
				stringBuilder.append(";");
		}

		mysqlJdbcTemplateReplica.execute(stringBuilder.toString());

		String fetchQuery =
				"SELECT \n" +
				"    A.ID, A.ASIN_ID, C.ID TYPE_ID, B.ID VALUE_ID, A.IS_ACTIVE\n" +
				"FROM\n" +
				"\t%s tempIds\n" +
				"\t\tINNER JOIN\n" +
				"    T_ASIN_SEGMENTATION_DETAIL A ON A.ASIN_ID = tempIds.ASIN_ID\n" +
				"        INNER JOIN\n" +
				"    T_ASIN_SEGMENTATION_VALUE B ON A.ASIN_SEGMENTATION_VALUE_ID = B.ID\n" +
				"        INNER JOIN\n" +
				"    T_ASIN_SEGMENTATION_TYPE C ON B.ASIN_SEGMENTATION_TYPE_ID = C.ID\n" +
				"WHERE\n" +
				"    A.IS_DELETED = 'N' AND B.IS_ACTIVE = 'Y'\n" +
				"        AND B.IS_DELETED = 'N'\n" +
				"        AND C.IS_ACTIVE = 'Y'\n" +
				"        AND C.IS_DELETED = 'N'\n" +
				"        AND C.BUSINESS_UNIT_ID = %d;";

		List<Map<String, Object>> rows = mysqlJdbcTemplateReplica.queryForList(String.format(fetchQuery, tableName, businessUnitId));

		mysqlJdbcTemplateReplica.execute(String.format("DROP TEMPORARY TABLE IF EXISTS %s;", tableName));

		List<AsinSegmentationDetailFragmentModel> segmentationDetailFragmentModels = new ArrayList<>();

		rows.forEach(x -> segmentationDetailFragmentModels.add(AsinSegmentationDetailFragmentModel.build(x)));

		return segmentationDetailFragmentModels;
	}

	@Override
	public void bulkCreateDetail(List<AsinSegmentationDetailFragmentModel> models, Long userId) {

		StringBuilder stringBuilder = new StringBuilder();

		stringBuilder.append("INSERT INTO T_ASIN_SEGMENTATION_DETAIL (IS_ACTIVE, IS_DELETED, ASIN_ID, ASIN_SEGMENTATION_VALUE_ID, CREATED_ON, CREATED_BY) VALUES ");

		for(int i = 0; i < models.size(); i++) {

			stringBuilder.append(String.format("('Y', 'N', %d, %d, NOW(), %d)",
					models.get(i).getAsinId(),
					models.get(i).getValueId(),
					userId));

			if(i != models.size() - 1)
				stringBuilder.append(",");
			else
				stringBuilder.append(";");
		}

		mysqlJdbcTemplatePrimary.execute(stringBuilder.toString());
	}

	@Override
	public void bulkUpdateDetail(List<AsinSegmentationDetailFragmentModel> models, Long userId) {

		String tableName = "tmp_asin_detail_" + ((int) (Math.random() * 100000));

		mysqlJdbcTemplatePrimary.execute(String.format("DROP TEMPORARY TABLE IF EXISTS %s;", tableName));
		mysqlJdbcTemplatePrimary.execute(String.format("CREATE TEMPORARY TABLE %s (DETAIL_ID BIGINT(20), VALUE_ID BIGINT(20), IS_ACTIVE CHAR(1), INDEX temp_table_index (DETAIL_ID));", tableName));

		StringBuilder stringBuilder = new StringBuilder();

		stringBuilder.append(String.format("INSERT INTO %s (DETAIL_ID, VALUE_ID, IS_ACTIVE) VALUES ", tableName));

		for(int i = 0; i < models.size(); i++){

			stringBuilder.append(String.format("(%d, %d, '%s')",
					models.get(i).getId(),
					models.get(i).getValueId(),
					models.get(i).getActive() ? "Y" : "N"));

			if(i != models.size() - 1)
				stringBuilder.append(",");
			else
				stringBuilder.append(";");
		}

		mysqlJdbcTemplatePrimary.execute(stringBuilder.toString());

		mysqlJdbcTemplatePrimary.execute(String.format("UPDATE T_ASIN_SEGMENTATION_DETAIL A, %s B SET A.ASIN_SEGMENTATION_VALUE_ID = B.VALUE_ID, " +
				"A.IS_ACTIVE = B.IS_ACTIVE, A.MODIFIED_BY = %d, A.MODIFIED_ON = NOW() WHERE A.ID = B.DETAIL_ID;", tableName, userId));

		mysqlJdbcTemplatePrimary.execute(String.format("DROP TEMPORARY TABLE IF EXISTS %s;", tableName));
	}

	@Override
	public List<AsinSegmentationDetailModel> getAsinSegmentationDetailByValueIds(List<Long> asinSegmentationValueIds) {

		TypedQuery<AsinSegmentationDetailEntity> getQuery = getReplicaEntityManager().createNamedQuery(
				AsinSegmentationDetailEntity.GET_ACTIVE_ASIN_SEGMENTATION_DETAIL_BY_VALUE,
				AsinSegmentationDetailEntity.class);

		getQuery.setParameter("segmentationValueIds", asinSegmentationValueIds);

		List<AsinSegmentationDetailEntity> recordsFetched = getQuery.getResultList();

		return recordsFetched == null ? new ArrayList<>()
				: asinSegmentationDetailPersistenceMapper.toModels(recordsFetched);
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<AsinSegmentationTypeFragmentModel> getTypeToUnsegmentedFlagMap(Long businessUnitId) {

		StoredProcedureQuery storedProcedureQuery = getReplicaEntityManager()
				.createNamedStoredProcedureQuery(AsinSegmentationDetailEntity.SP_GET_ASIN_UNSEGMENTED_TYPES);

		storedProcedureQuery.setParameter("BUSINESS_UNIT_ID", businessUnitId);

		List<Object[]> resultList = storedProcedureQuery.getResultList();

		List<AsinSegmentationTypeFragmentModel> results = new ArrayList<>();

		resultList.forEach(x -> results.add(AsinSegmentationTypeFragmentModel.build(x)));

		return results;
	}
}
