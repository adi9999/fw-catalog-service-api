package com.flywheel.catalog.persistence;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.persistence.Query;
import javax.persistence.StoredProcedureQuery;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationAttachmentModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailFragmentModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeFragmentModel;
import com.flywheel.catalog.persistence.entity.asin.AsinEntity;
import com.flywheel.catalog.persistence.mapper.asin.AsinPersistenceMapper;
import com.flywheel.commons.filter.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.repository.AsinSegmentationDetailRepository;
import com.flywheel.catalog.persistence.entity.segmentation.asin.AsinSegmentationDetailEntity;
import com.flywheel.catalog.persistence.mapper.segmentation.asin.AsinSegmentationDetailPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.transaction.annotation.Transactional;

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
	public Pair<Long, List<PoGoldenDataSegmentationModel>> findAllPOData(PoGoldenDataFilter filter, Boolean isPaginationDue) {

		Integer limit = filter.getPagingAttributes().getPageSize();
		Integer offset = (filter.getPagingAttributes().getPage() - 1) * limit;

		Long obsoleteAsinTypeId = filter.getTypeValueFilters() != null && !filter.getTypeValueFilters().isEmpty()
				&& filter.getTypeValueFilters().stream()
						.anyMatch(x -> x.getSegmentationTypeId().toString().equals(filter.getObsoleteAsinTypeId())) ? 0L
								: Long.parseLong(filter.getObsoleteAsinTypeId());

		// Remove obsolete asin type id from type value filters.
		if (filter.getTypeValueFilters() != null && !filter.getTypeValueFilters().isEmpty())
			filter.setTypeValueFilters(filter.getTypeValueFilters().stream()
					.filter(x -> !x.getSegmentationTypeId().toString().equals(filter.getObsoleteAsinTypeId()))
					.collect(Collectors.toList()));

		StoredProcedureQuery storedProcedureQuery = getMasterEntityManager()
				.createNamedStoredProcedureQuery(AsinSegmentationDetailEntity.SP_GET_PO_GOLDEN_DATA);

		storedProcedureQuery.setParameter("BUSINESS_UNIT_ID", filter.getBusinessUnitId());

		String typeIds = filter.getTypeValueFilters() == null || filter.getTypeValueFilters().isEmpty()
				? StringUtils.EMPTY
				: StringUtils.join(filter.getTypeValueFilters().stream().map(TypeValueFilter::getSegmentationTypeId)
						.collect(Collectors.toList()), ",");

		storedProcedureQuery.setParameter("SEG_TYPE_IDS", typeIds);

		String valueIds = filter.getTypeValueFilters() == null || filter.getTypeValueFilters().isEmpty()
				? StringUtils.EMPTY
				: StringUtils.join(filter.getTypeValueFilters().stream()
						.map(x -> StringUtils.join(x.getSegmentationValues(), ",")).collect(Collectors.toList()), "|");

		storedProcedureQuery.setParameter("SEG_VALUE_IDS", valueIds);

		storedProcedureQuery.setParameter("OBSOLETE_ASIN_TYPE_ID", obsoleteAsinTypeId);

		// Comma separated list of ASIN Ids
		String asinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty()
				? StringUtils.join(filter.getAsinIds(), ",")
				: StringUtils.EMPTY;

		storedProcedureQuery.setParameter("ASIN", asinFilter);

		storedProcedureQuery.setParameter("CLIENT_ACCOUNT_IDS",
				filter.getClientAccountIds() != null && !filter.getClientAccountIds().isEmpty()
						? filter.getClientAccountIds().stream().map(Object::toString).collect(Collectors.joining(","))
						: StringUtils.EMPTY);

		String segmentStatus = StringUtils.EMPTY;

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

		List<PoGoldenDataSegmentationModel> asinSegmentationList = new ArrayList<>();

		records.forEach(record -> asinSegmentationList.add(PoGoldenDataSegmentationModel.build(record)));

		return Pair.of(recordsCount, asinSegmentationList);
	}

	/**
	 * Performs DB update, NOT READ-ONLY
	 * @param filter
	 * @param isPaginationDue
	 * @return
	 */
	@Override
	public Pair<Long, List<MasterDataSegmentationModel>> findAllMasterData(MasterDataFilter filter, Boolean isPaginationDue) {

		Integer limit = filter.getPagingAttributes().getPageSize();
		Integer offset = (filter.getPagingAttributes().getPage() - 1) * limit;

		Long obsoleteAsinTypeId = filter.getTypeValueFilters() != null && !filter.getTypeValueFilters().isEmpty()
				&& filter.getTypeValueFilters().stream()
				.anyMatch(x -> x.getSegmentationTypeId().toString().equals(filter.getObsoleteAsinTypeId())) ? 0L
				: Long.parseLong(filter.getObsoleteAsinTypeId());

		// Remove obsolete asin type id from type value filters.
		if (filter.getTypeValueFilters() != null && !filter.getTypeValueFilters().isEmpty())
			filter.setTypeValueFilters(filter.getTypeValueFilters().stream()
					.filter(x -> !x.getSegmentationTypeId().toString().equals(filter.getObsoleteAsinTypeId()))
					.collect(Collectors.toList()));

		StoredProcedureQuery storedProcedureQuery = getMasterEntityManager()
				.createNamedStoredProcedureQuery(AsinSegmentationDetailEntity.SP_GET_MASTER_DATA);

		storedProcedureQuery.setParameter("BUSINESS_UNIT_ID", filter.getBusinessUnitId());

		String typeIds = filter.getTypeValueFilters() == null || filter.getTypeValueFilters().isEmpty()
				? StringUtils.EMPTY
				: StringUtils.join(filter.getTypeValueFilters().stream().map(TypeValueFilter::getSegmentationTypeId)
				.collect(Collectors.toList()), ",");

		storedProcedureQuery.setParameter("SEG_TYPE_IDS", typeIds);

		String valueIds = filter.getTypeValueFilters() == null || filter.getTypeValueFilters().isEmpty()
				? StringUtils.EMPTY
				: StringUtils.join(filter.getTypeValueFilters().stream()
				.map(x -> StringUtils.join(x.getSegmentationValues(), ",")).collect(Collectors.toList()), "|");

		storedProcedureQuery.setParameter("SEG_VALUE_IDS", valueIds);

		storedProcedureQuery.setParameter("OBSOLETE_ASIN_TYPE_ID", obsoleteAsinTypeId);

		// Comma separated list of ASIN Ids
		String asinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty()
				? StringUtils.join(filter.getAsinIds(), ",")
				: StringUtils.EMPTY;

		storedProcedureQuery.setParameter("ASIN", asinFilter);

		storedProcedureQuery.setParameter("CLIENT_ACCOUNT_IDS",
				filter.getClientAccountIds() != null && !filter.getClientAccountIds().isEmpty()
						? filter.getClientAccountIds().stream().map(Object::toString).collect(Collectors.joining(","))
						: StringUtils.EMPTY);

		String segmentStatus = StringUtils.EMPTY;

		storedProcedureQuery.setParameter("SEGMENT_STATUS", segmentStatus);

		String platform = filter.getPlatform() == null ? StringUtils.EMPTY : filter.getPlatform().replaceAll("'", "''");

		storedProcedureQuery.setParameter("PLATFORM", platform);

		storedProcedureQuery.setParameter("ORDERING_ATTRIBUTE",
				filter.getPagingAttributes().getOrderAttribute().replaceAll("'", "''"));

		storedProcedureQuery.setParameter("ORDER_ASC", filter.getPagingAttributes().getOrderAttribute().equals("active")? !(filter.getPagingAttributes().getOrderAscending()) : filter.getPagingAttributes().getOrderAscending());

		storedProcedureQuery.setParameter("LIMIT_FACTOR", limit);

		storedProcedureQuery.setParameter("OFFSET_FACTOR", offset);

		Boolean isUnassigned = filter.getRequiresProfitability() ? filter.getProfitabilityList().remove("Unassigned") : Boolean.FALSE;

		Boolean asinEnrolled = filter.getAsinEnrolledInRBS() == null ? Boolean.FALSE : filter.getAsinEnrolledInRBS();

		String profitability = filter.getRequiresProfitability() ? filter.getProfitabilityList().stream().map(x -> String.format("'%s'", x)).
				collect(Collectors.joining(",")) : StringUtils.EMPTY;

		storedProcedureQuery.setParameter("PROFITABILITY", profitability);

		storedProcedureQuery.setParameter("SHOULD_PAGINATE", isPaginationDue);

		storedProcedureQuery.setParameter("IS_UNASSIGNED",isUnassigned);

		storedProcedureQuery.setParameter("IS_ENROLLED", asinEnrolled);

		List<Object[]> records = storedProcedureQuery.getResultList();

		Long recordsCount = (Long) storedProcedureQuery.getOutputParameterValue("TOTAL_COUNT");

		List<MasterDataSegmentationModel> asinSegmentationList = new ArrayList<>();

		records.forEach(record -> asinSegmentationList.add(MasterDataSegmentationModel.build(record)));

		return Pair.of(recordsCount, asinSegmentationList);

	}

	@Override
	public List<AsinSegmentationDetailModel> getAllByTypeAsinIds(List<AsinSegmentationDetailModel> segmentationDetailModels) {

		List<String> compositeFilterList = segmentationDetailModels.stream()
				.map(detail -> String.format("%s, %s", detail.getAsinSegmentationValue().getAsinSegmentation().getId(), detail.getAsin().getId()))
				.collect(Collectors.toList());

		TypedQuery<AsinSegmentationDetailEntity> getQuery = getReplicaEntityManager().createNamedQuery(
				AsinSegmentationDetailEntity.GET_ASIN_SEGMENTATION_BY_ASIN_TYPE,
				AsinSegmentationDetailEntity.class);
		getQuery.setParameter("asinIds", segmentationDetailModels.stream().map(detail -> detail.getAsin().getId()).collect(Collectors.toList()));
		getQuery.setParameter("typeIds", segmentationDetailModels.stream().map(detail -> detail.getAsinSegmentationValue().getAsinSegmentation().getId()).collect(Collectors.toList()));
		getQuery.setParameter("typeAsinCompositeKey", compositeFilterList);

		return Optional.ofNullable(getQuery.getResultList()).map( record -> asinSegmentationDetailPersistenceMapper.toModels(record)).orElse(new ArrayList<>());
	}

	@SuppressWarnings("unchecked")
	@Override
	public Pair<Long, List<AsinSegmentationModel>> findAll(AsinSegmentationFilter filter, Boolean isPaginationDue) {

		Integer limit = filter.getPagingAttributes().getPageSize();
		Integer offset = (filter.getPagingAttributes().getPage() - 1) * limit;

		Long obsoleteAsinTypeId = filter.getTypeValueFilters() != null
				&& !filter.getTypeValueFilters().isEmpty()
				&& filter.getTypeValueFilters().stream()
				.anyMatch(x -> x.getSegmentationTypeId().toString().equals(filter.getObsoleteAsinTypeId()))
				? 0L
				: filter.getObsoleteAsinTypeId() != null ? Long.parseLong(filter.getObsoleteAsinTypeId()) : 0L;

		// Remove obsolete asin type id from type value filters.
		if (filter.getTypeValueFilters() != null && !filter.getTypeValueFilters().isEmpty())
			filter.setTypeValueFilters(filter.getTypeValueFilters().stream()
					.filter(x -> !x.getSegmentationTypeId().toString().equals(filter.getObsoleteAsinTypeId()))
					.collect(Collectors.toList()));

		StoredProcedureQuery storedProcedureQuery = getMasterEntityManager()
				.createNamedStoredProcedureQuery(AsinSegmentationDetailEntity.SP_GET_ASIN_SEGMENTATION);

		storedProcedureQuery.setParameter("BUSINESS_UNIT_ID", filter.getBusinessUnitId());

		String typeIds = filter.getTypeValueFilters() == null || filter.getTypeValueFilters().isEmpty()
				? StringUtils.EMPTY
				: StringUtils.join(filter.getTypeValueFilters().stream().map(TypeValueFilter::getSegmentationTypeId)
				.collect(Collectors.toList()), ",");

		storedProcedureQuery.setParameter("SEG_TYPE_IDS", typeIds);

		String valueIds = filter.getTypeValueFilters() == null || filter.getTypeValueFilters().isEmpty()
				? StringUtils.EMPTY
				: StringUtils.join(filter.getTypeValueFilters().stream()
				.map(x -> StringUtils.join(x.getSegmentationValues(), ",")).collect(Collectors.toList()), "|");

		storedProcedureQuery.setParameter("SEG_VALUE_IDS", valueIds);

		storedProcedureQuery.setParameter("OBSOLETE_ASIN_TYPE_ID", obsoleteAsinTypeId);

		// Comma separated list of ASIN Ids
		String asinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty()
				? StringUtils.join(filter.getAsinIds(), ",")
				: StringUtils.EMPTY;

		storedProcedureQuery.setParameter("ASIN", asinFilter);

		storedProcedureQuery.setParameter("CLIENT_ACCOUNT_IDS",
				filter.getClientAccountIds() != null && !filter.getClientAccountIds().isEmpty()
						? filter.getClientAccountIds().stream().map(Object::toString).collect(Collectors.joining(","))
						: StringUtils.EMPTY);

		String segmentStatus = filter.getSegmentStatus() == null ? StringUtils.EMPTY : filter.getSegmentStatus();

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
				AsinSegmentationDetailEntity.GET_ASIN_SEGMENTATION_DETAIL_ID_BY_ASIN_AND_VALUE,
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
	public Map<Long, List<SegmentationAttachmentModel>> getAsinSegmentationDetails(List<Long> asinIds,
																					 Long businessUnitId) {

		String query = "Select TASD.ASIN_ID,\n" +
				"       TASD.ID        DETAIL_ID,\n" +
				"       TASD.IS_ACTIVE DETAIL_IS_ACTIVE,\n" +
				"       TAST.ID        TYPE_ID,\n" +
				"       TAST.SEGMENTATION_LABEL,\n" +
				"       TASV.ID        VALUE_ID,\n" +
				"       TASV.SEGMENTATION_VALUE\n" +
				"from T_ASIN_SEGMENTATION_DETAIL TASD\n" +
				"         INNER JOIN T_ASIN TA ON TA.ID = TASD.ASIN_ID\n" +
				"         INNER JOIN T_ASIN_SEGMENTATION_VALUE TASV ON TASV.ID = TASD.ASIN_SEGMENTATION_VALUE_ID\n" +
				"         INNER JOIN T_ASIN_SEGMENTATION_TYPE TAST ON TAST.ID = TASV.ASIN_SEGMENTATION_TYPE_ID\n" +
				"         INNER JOIN T_BUSINESS_UNIT TBU ON TBU.ID = TAST.BUSINESS_UNIT_ID\n" +
				"WHERE TAST.IS_ACTIVE = 'Y'\n" +
				"  AND TAST.IS_DELETED = 'N'\n" +
				"  AND TASV.IS_ACTIVE = 'Y'\n" +
				"  AND TASD.IS_ACTIVE = 'Y'\n" +
				"  AND TASV.IS_DELETED = 'N'\n" +
				"  AND TASD.IS_DELETED = 'N'\n" +
				"  AND TA.is_active = 'Y'\n" +
				"  AND TA.is_deleted = 'N'\n" +
				"  AND TA.ID IN :asins \n" +
				"  and TBU.ID = :bu ;";

		Query nativeQuery = getReplicaEntityManager().createNativeQuery(query);
		nativeQuery.setParameter("bu", businessUnitId);
		nativeQuery.setParameter("asins", asinIds);

		List<Object[]> records = nativeQuery.getResultList();
		List<SegmentationAttachmentModel> results = new ArrayList<>();

		for(Object[] row : records)
		{
			results.add(new SegmentationAttachmentModel(((BigInteger) row[0]).longValue(),((BigInteger) row[1]).longValue(),
					Boolean.TRUE, ((BigInteger) row[3]).longValue(), (String) row[4], ((BigInteger) row[5]).longValue(), (String) row[6]));
		}

		return results.stream().collect(Collectors.groupingBy(SegmentationAttachmentModel::getAsin_id));
	}

	@Override
	public List<AsinSegmentationDetailFragmentModel> getAsinSegmentationDetailByAsinsAndBusinessUnit(List<Long> asinIds,
																									 Long businessUnitId) {

		String tableName = "tmp_bu_asin_ids_" + ((int) (Math.random() * 100000));

		mysqlJdbcTemplatePrimary.execute(String.format("DROP TEMPORARY TABLE IF EXISTS %s;", tableName));
		mysqlJdbcTemplatePrimary.execute(String.format(
				"CREATE TEMPORARY TABLE %s (ASIN_ID BIGINT(20), INDEX tmp_bu_asin_ids_idx(ASIN_ID));", tableName));

		StringBuilder stringBuilder = new StringBuilder();

		stringBuilder.append(String.format("INSERT INTO %s (ASIN_ID) VALUES ", tableName));

		for (int i = 0; i < asinIds.size(); i++) {

			stringBuilder.append(String.format("(%d)", asinIds.get(i)));

			if (i != asinIds.size() - 1)
				stringBuilder.append(",");
			else
				stringBuilder.append(";");
		}

		mysqlJdbcTemplatePrimary.execute(stringBuilder.toString());

		String fetchQuery = "SELECT \n" + "    A.ID, A.ASIN_ID, C.ID TYPE_ID, B.ID VALUE_ID, A.IS_ACTIVE\n" + "FROM\n"
				+ "\t%s tempIds\n" + "\t\tINNER JOIN\n"
				+ "    T_ASIN_SEGMENTATION_DETAIL A ON A.ASIN_ID = tempIds.ASIN_ID\n" + "        INNER JOIN\n"
				+ "    T_ASIN_SEGMENTATION_VALUE B ON A.ASIN_SEGMENTATION_VALUE_ID = B.ID\n" + "        INNER JOIN\n"
				+ "    T_ASIN_SEGMENTATION_TYPE C ON B.ASIN_SEGMENTATION_TYPE_ID = C.ID\n" + "WHERE\n"
				+ "    A.IS_DELETED = 'N' AND B.IS_ACTIVE = 'Y'\n" + "        AND B.IS_DELETED = 'N'\n"
				+ "        AND C.IS_ACTIVE = 'Y'\n" + "        AND C.IS_DELETED = 'N'\n"
				+ "        AND C.BUSINESS_UNIT_ID = %d;";

		List<Map<String, Object>> rows = mysqlJdbcTemplatePrimary
				.queryForList(String.format(fetchQuery, tableName, businessUnitId));

		mysqlJdbcTemplatePrimary.execute(String.format("DROP TEMPORARY TABLE IF EXISTS %s;", tableName));

		List<AsinSegmentationDetailFragmentModel> segmentationDetailFragmentModels = new ArrayList<>();

		rows.forEach(x -> segmentationDetailFragmentModels.add(AsinSegmentationDetailFragmentModel.build(x)));

		return segmentationDetailFragmentModels;
	}

	@Override
	public void bulkCreateDetail(List<AsinSegmentationDetailFragmentModel> models, Long userId) {

		StringBuilder stringBuilder = new StringBuilder();

		stringBuilder.append(
				"INSERT INTO T_ASIN_SEGMENTATION_DETAIL (IS_ACTIVE, IS_DELETED, ASIN_ID, ASIN_SEGMENTATION_VALUE_ID, CREATED_ON, CREATED_BY) VALUES ");

		for (int i = 0; i < models.size(); i++) {

			stringBuilder.append(String.format("('Y', 'N', %d, %d, NOW(), %d)", models.get(i).getAsinId(),
					models.get(i).getValueId(), userId));

			if (i != models.size() - 1)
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
		mysqlJdbcTemplatePrimary.execute(String.format(
				"CREATE TEMPORARY TABLE %s (DETAIL_ID BIGINT(20), VALUE_ID BIGINT(20), IS_ACTIVE CHAR(1), INDEX temp_table_index (DETAIL_ID));",
				tableName));

		StringBuilder stringBuilder = new StringBuilder();

		stringBuilder.append(String.format("INSERT INTO %s (DETAIL_ID, VALUE_ID, IS_ACTIVE) VALUES ", tableName));

		for (int i = 0; i < models.size(); i++) {

			stringBuilder.append(String.format("(%d, %d, '%s')", models.get(i).getId(), models.get(i).getValueId(),
					models.get(i).getActive() ? "Y" : "N"));

			if (i != models.size() - 1)
				stringBuilder.append(",");
			else
				stringBuilder.append(";");
		}

		mysqlJdbcTemplatePrimary.execute(stringBuilder.toString());

		mysqlJdbcTemplatePrimary.execute(String.format(
				"UPDATE T_ASIN_SEGMENTATION_DETAIL A, %s B SET A.ASIN_SEGMENTATION_VALUE_ID = B.VALUE_ID, "
						+ "A.IS_ACTIVE = B.IS_ACTIVE, A.MODIFIED_BY = %d, A.MODIFIED_ON = NOW() WHERE A.ID = B.DETAIL_ID;",
				tableName, userId));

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


	@Override
	public List<AsinSegmentationTypeFragmentModel> getUnsegmentedAsinStatusPerType(String aggBUIds) {

		StoredProcedureQuery storedProcedureQuery = getReplicaEntityManager()
				.createNamedStoredProcedureQuery(AsinSegmentationDetailEntity.SP_GET_UNSEGMENTED_ASIN_STATUS_PER_TYPE);

		storedProcedureQuery.setParameter("AGG_BU_IDS", aggBUIds);

		@SuppressWarnings("unchecked")
		List<Object[]> resultList = storedProcedureQuery.getResultList();

		List<AsinSegmentationTypeFragmentModel> statusPerType = new ArrayList<>();

		resultList.forEach(row -> statusPerType
				.add(new AsinSegmentationTypeFragmentModel((String) row[0], row[1].equals(BigInteger.ONE))));

		return statusPerType;
	}

}
