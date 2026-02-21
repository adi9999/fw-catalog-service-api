package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.masterdata.MasterDataAsinLogModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataFileLogsModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataVcClientAccountInformationModel;
import com.flywheel.catalog.api.repository.MasterDataRepository;
import com.flywheel.catalog.persistence.entity.MasterDataEntity;
import com.flywheel.catalog.persistence.mapper.MasterDataPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.filter.MasterDataVcInformationFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author z.shahid
 *
 */

@Repository
public class MasterDataRepositoryImpl extends AbstractRepositoryImpl<MasterDataEntity, MasterDataModel>
		implements MasterDataRepository {

	@Autowired
	private MasterDataPersistenceMapper mapper;

	@SuppressWarnings(value = { "rawtypes" })
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {
		return query;
	}

	@Override
	public AbstractPersistenceMapper<MasterDataEntity, MasterDataModel> getMapper() {

		return mapper;
	}

	@Override
	public Map<Long, MasterDataModel> getMasterDataMap(List<Long> asinIds) {

		Map<Long, MasterDataModel> recordsFetched = new HashMap<Long, MasterDataModel>();

		if (asinIds != null && asinIds.size() > 0) {
			TypedQuery<MasterDataEntity> getQuery = getReplicaEntityManager()
					.createNamedQuery(MasterDataEntity.GET_MASTER_DATA, MasterDataEntity.class);

			getQuery.setParameter("asinIds", asinIds);

			getQuery.getResultList().stream().forEach(x -> {

				recordsFetched.put(x.getAsin().getId(), mapper.toModel(x));
			});

		}

		return recordsFetched;
	}

	@Override
	public MasterDataModel getMasterDataByAsinId(Long asinId) {

		if (asinId != null && asinId > 0L) {
			TypedQuery<MasterDataEntity> getQuery = getReplicaEntityManager()
					.createNamedQuery(MasterDataEntity.GET_MASTER_DATA, MasterDataEntity.class);

			getQuery.setParameter("asinIds", asinId);

			List<MasterDataEntity> result = getQuery.getResultList();
			if(result.isEmpty())
			{
				return null;
			}
			else
			{
				return mapper.toModel(result.get(0));
			}

		}

		return null;
	}

	@Override
	public String fetchLastUpdateTime(Long businessUnitId) {
		final String Main_Query = fetchLastUpdateTimeQuery();

		Query nativeQuery = getReplicaEntityManager().createNativeQuery(Main_Query);
		nativeQuery.setParameter("asinBu", businessUnitId);

		List<Object[]> records = nativeQuery.getResultList();

		String lastUpdate = null;
		if (records.get(0) != null) {
			Object dateTime = records.get(0);
			lastUpdate = dateTime.toString();
		}

		return lastUpdate;
	}

	@Override
	public List<MasterDataFileLogsModel> fetchMasterDataHistoryFiles(Long businessUnitId) {

		final String Main_Query = fetchMasterDataHistoryFilesQuery();

		Query nativeQuery = getReplicaEntityManager().createNativeQuery(Main_Query);
		nativeQuery.setParameter("bu", businessUnitId);

		List<Object[]> records = nativeQuery.getResultList();
		List<MasterDataFileLogsModel> results = new ArrayList<>();

		String lastUpdate = null;
		for (Object[] row : records) {
			Object dateTime = row[3];
			lastUpdate = dateTime.toString();
			results.add(new MasterDataFileLogsModel(((BigInteger) row[0]).longValue(), (String) row[1], (String) row[2],
					lastUpdate, (String) row[4], (String) row[5]));
		}

		return results;
	}

	@Override
	public List<MasterDataAsinLogModel> fetchMasterDataAsinHistory(Long businessUnitId, List<Long> asinIds) {

		final String Main_Query = fetchMasterDataAsinHistoryQuery();

		Query nativeQuery = getReplicaEntityManager().createNativeQuery(Main_Query);
		nativeQuery.setParameter("bu", businessUnitId);
		nativeQuery.setParameter("Ids", asinIds);
		
		List<Object[]> records = nativeQuery.getResultList();
		List<MasterDataAsinLogModel> results = new ArrayList<>();

		for (Object[] row : records) {
			results.add(new MasterDataAsinLogModel(((BigInteger) row[0]).longValue(), (String) row[1], (String) row[2], (String) row[3], (String) row[4],
					(String) row[5], (String) row[6], (String) row[7], (String) row[8], (String) row[9],
					(String) row[10], (Double) row[11], (String) row[12], (Double) row[13], (Double) row[14],
					(Double) row[15], (Double) row[16], (String) row[17], (Double) row[18], (String) row[19],
					(String) row[20], (String) row[21], (String) row[22], (String) row[23], (String) row[24],
					(String) row[25], (String) row[26], (String) row[27], (String) row[28], (String) row[29],
					(String) row[30], (String) row[31], (String) row[32], (String) row[33], (String) row[34],
					(String) row[35], (String) row[36], (Double) row[37], (Double) row[38], (Double) row[39],
					(Double) row[40], (Double) row[41], (Double) row[42], (Double) row[43], (Double) row[44],
					(Double) row[45], (Double) row[46], (Double) row[47], (Double) row[48], (Integer) row[49],
					(String) row[50], (String) row[51], (Integer) row[52], (String) row[53],
					(String) row[54], (String) row[55], (String) row[56], (String) row[57], (String) row[58],
					row[59] == null ? null : (Timestamp) row[59], (String) row[60], (String) row[61], (String) row[62],
					(String) row[63],(String) row[64], (String) row[65], (String) row[66], (String) row[67],(String) row[68],
			        (String) row[69],(String) row[70],(String) row[71],(String) row[72],(String) row[73],(String) row[74],
					(String) row[75],(String) row[76],(String) row[77]));

		}

		return results;

	}

	@Override
	public Long getAsinCountWithoutProfitabiltyValue(Long businessUnitId) {
		final String Main_Query = getAsinCountWithoutProfitabilityValueByBUQuery();

		Query nativeQuery = getReplicaEntityManager().createNativeQuery(Main_Query);
		nativeQuery.setParameter("bu", businessUnitId);

		List<Object[]> records = nativeQuery.getResultList();

		Long asinCount = null;
		if (records.get(0) != null) {
			Object count = records.get(0);
			asinCount = Long.valueOf(count.toString());
		}

		return asinCount;
	}

	public String fetchMasterDataAsinHistoryQuery() {

		final String Main_Query = "SELECT distinct logs.ASIN_ID, TA.asin, CA.NAME CLIENT_ACCOUNT_NAME, CA.REGION, logs.PRODUCT_TITLE, logs.PARENT_ASIN, logs.UPC, logs.COLOR, logs.SIZE, logs.STYLE, logs.FLAVOR, logs.WHOLE_SALE_PRICE, logs.IS_ACTIVE, logs.AMAZON_COST, logs.PGD_COST, logs.MSRP, logs.MAP, logs.DIRECT_FULFILLMENT,\r\n"
				+ "logs.DIRECT_IMPORT_COST, logs.BULLET_1, logs.BULLET_2, logs.BULLET_3, logs.BULLET_4, logs.BULLET_5, logs.DESCRIPTION, logs.KEYWORDS, logs.INGREDIENTS, logs.SHELF_LIFE,\r\n"
				+ "logs.DIRECTIONS, logs.A_PLUS, logs.VIDEO, logs.IMAGE_360, logs.HAZMAT, logs.PROP_65, logs.COO, logs.HTS_CODE, logs.PREPARATION_TYPE, logs.PRODUCT_LENGTH, logs.PRODUCT_WIDTH,\r\n"
				+ "logs.PRODUCT_HEIGHT, logs.PRODUCT_WEIGHT, logs.PACKAGED_LENGTH, logs.PACKAGED_WIDTH, logs.PACKAGED_HEIGHT, logs.PACKAGED_WEIGHT, logs.CASE_LENGTH, logs.CASE_WIDTH,\r\n"
				+ "logs.CASE_HEIGHT, logs.CASE_WEIGHT, logs.CASE_QTY, logs.CASE_GTIN_14, logs.INNER_GTIN_14, logs.INNER_GTIN_QTY, logs.ITK, logs.PRIMARY_BROWSE_NODE,\r\n"
				+ "logs.SECONDARY_BROWSE_NODE, logs.IS_PANTRY_ASIN, logs.VARIATED_ASINS, logs.VARIATED_BY, logs.CREATED_ON 'ASIN_CREATED_ON',\r\n"
				+ "user.FIRST_NAME 'USER', logs.PROFITABILITY, TA.asin_title 'LATEST_TITLE', logs.PARENT_ASIN_TITLE, logs.EAN, logs.SCENT, logs.VARIATION_GROUP, logs.ITEM_TYPE_KEYWORD, logs.ITEM_TYPE_NAME,\r\n" +
				"logs.MODEL_NAME, logs.PRODUCT_TYPE, logs.DEPARTMENT, logs.MODEL_NAME_OPT, logs.STYLE_OPT_GROUPING, logs.CLOSURE_TYPE,\r\n" +
				"logs.ITEM_FORM, logs.MODEL_NUMBER, logs.BULLET_6 from T_PRODUCT_DETAILS_ASIN_LOGS logs "
				+ "\n INNER Join T_USER user ON logs.User_ID= user.ID "
				+ "\n JOIN T_ASIN TA ON TA.ID = logs.ASIN_ID AND TA.is_active = 'Y' AND TA.is_deleted = 'N' "
				+ "\n JOIN T_CLIENT_ACCOUNT CA ON CA.ID = TA.client_account_id AND CA.IS_ACTIVE = 'Y'"
				+ "\n JOIN T_PRODUCT_DETAILS TPD ON TPD.ASIN_ID = logs.ASIN_ID"
				+ "\n JOIN T_BUSINESS_UNIT_CLIENT_ACCOUNT BCA ON BCA.CLIENT_ACCOUNT_ID = TA.client_account_id"
				+ "\n WHERE BCA.BUSINESS_UNIT_ID = :bu AND TA.ID in :Ids ORDER BY logs.CREATED_ON ;";
		
		return Main_Query;
	}

	public String fetchLastUpdateTimeQuery() {
		final String Main_Query = "select case when logs.modified_on is not null then logs.modified_on else logs.created_on end last_update from ( SELECT MAX(TPD.CREATED_ON) created_on, MAX(TPD.MODIFIED_ON) modified_on from T_PRODUCT_DETAILS TPD JOIN T_ASIN TA ON TA.ID = TPD.ASIN_ID AND TA.is_active = 'Y' AND TA.is_deleted = 'N' JOIN T_BUSINESS_UNIT_CLIENT_ACCOUNT BCA ON BCA.CLIENT_ACCOUNT_ID = TA.client_account_id JOIN T_CLIENT_ACCOUNT CA ON CA.ID = BCA.CLIENT_ACCOUNT_ID AND CA.IS_ACTIVE = 'Y' where BCA.BUSINESS_UNIT_ID = :asinBu ) logs;";

		return Main_Query;
	}

	public String fetchMasterDataHistoryFilesQuery() {

		final String Main_Query = "SELECT logs.ID,logs.FILE_NAME,logs.S3_PATH,logs.CREATED_ON,user.FIRST_NAME 'USER', logs.UPDATED_FILE_S3_PATH from T_PRODUCT_DETAILS_FILE_LOGS logs INNER Join T_USER user ON logs.User_ID= user.ID WHERE BUSINESS_UNIT_ID = :bu ORDER BY CREATED_ON DESC LIMIT 3;";

		return Main_Query;
	}

	public String getAsinCountWithoutProfitabilityValueByBUQuery() {

		final String Main_Query = "SELECT\n" +
				"   COUNT(distinct DETAIL.ASIN_ID) CNT \n" +
				"FROM\n" +
				"   T_ASIN_SEGMENTATION_DETAIL DETAIL \n" +
				"   INNER JOIN\n" +
				"      T_ASIN_SEGMENTATION_VALUE ASIN_SEG_VALUE \n" +
				"      ON DETAIL.ASIN_SEGMENTATION_VALUE_ID = ASIN_SEG_VALUE.ID \n" +
				"   INNER JOIN\n" +
				"      T_ASIN_SEGMENTATION_TYPE ASIN_SEG_TYPE \n" +
				"      ON ASIN_SEG_TYPE.ID = ASIN_SEG_VALUE.ASIN_SEGMENTATION_TYPE_ID \n" +
				"   INNER JOIN\n" +
				"      T_PRODUCT_DETAILS TPD \n" +
				"      ON TPD.ASIN_ID = DETAIL.ASIN_ID \n" +
				"WHERE\n" +
				"   ASIN_SEG_TYPE.BUSINESS_UNIT_ID = :bu \n" +
				"   AND \n" +
				"   (\n" +
				"      TPD.PROFITABILITY IS NULL \n" +
				"      OR TPD.PROFITABILITY = '' \n" +
				"   )\n" +
				"   AND ASIN_SEG_VALUE.IS_DELETED = 'N' \n" +
				"   AND ASIN_SEG_VALUE.IS_ACTIVE = 'Y' \n" +
				"   AND ASIN_SEG_TYPE.IS_DELETED = 'N' \n" +
				"   AND ASIN_SEG_TYPE.IS_ACTIVE = 'Y' \n" +
				"   AND DETAIL.IS_DELETED = 'N' \n" +
				"   AND DETAIL.IS_ACTIVE = 'Y' ;";

		return Main_Query;
	}

	@Override
	public Long getAsinCountWithoutProfitabiltyValueAggBUs(String aggBUIds) {
		final String Main_Query = getAsinCountWithoutProfitabilityValueByBUQuery();

		Query nativeQuery = getReplicaEntityManager().createNativeQuery(Main_Query);
		nativeQuery.setParameter("bu", aggBUIds);

		List<Object[]> records = nativeQuery.getResultList();

		Long asinCount = null;
		if (records.get(0) != null) {
			Object count = records.get(0);
			asinCount = Long.valueOf(count.toString());
		}

		return asinCount;
	}

	@Override
	public List<MasterDataVcClientAccountInformationModel> getVcAccountData(Long businessUnitId) {

		final String Main_Query = "SELECT TFCA.NAME, TFCA.USERNAME, TFCA.PASSWORD, TFCA.QRCODE\n" +
				"FROM T_BUSINESS_UNIT_CLIENT_ACCOUNT TBUCA\n" +
				"         INNER JOIN T_CLIENT_ACCOUNT TCA ON TBUCA.CLIENT_ACCOUNT_ID = TCA.ID\n" +
				"         INNER JOIN T_FW_CLIENT_ACCOUNT TFCA ON TFCA.NAME = TCA.NAME\n" +
				"WHERE TCA.IS_ACTIVE = 'Y'\n" +
				"  AND BUSINESS_UNIT_ID = :bu ;";

		Query nativeQuery = getReplicaEntityManager().createNativeQuery(Main_Query);
		nativeQuery.setParameter("bu", businessUnitId);

		List<Object[]> records = nativeQuery.getResultList();
		List<MasterDataVcClientAccountInformationModel> results = new ArrayList<>();

		for (Object[] row : records) {
			results.add(new MasterDataVcClientAccountInformationModel((String) row[0], (String) row[1], (String) row[2], (String) row[3]));
		}
			return results;
	}

	@Override
	public List<String> getClientAccountByBu(Long businessUnitId) {

		final String query = "SELECT TCA.NAME\n" +
				"FROM T_BUSINESS_UNIT_CLIENT_ACCOUNT TBUCA\n" +
				"         INNER JOIN T_CLIENT_ACCOUNT TCA ON TBUCA.CLIENT_ACCOUNT_ID = TCA.ID\n" +
				"         INNER JOIN T_FW_CLIENT_ACCOUNT TFCA ON TFCA.NAME = TCA.NAME\n" +
				"WHERE TCA.IS_ACTIVE = 'Y'\n" +
				"  AND BUSINESS_UNIT_ID = :bu ;";

		Query nativeQuery = getReplicaEntityManager().createNativeQuery(query);
		nativeQuery.setParameter("bu", businessUnitId);

		List<Object[]> records = nativeQuery.getResultList();
		List<String> results = new ArrayList<>();

		for (Object row : records) {
			results.add((String) row);
		}
		return results;
	}

	@Override
	public void updateVcClientAccountInformation(MasterDataVcInformationFilter filter, Long userId) {
		String query = "update T_FW_CLIENT_ACCOUNT\n" +
				"set\n" +
				"    USERNAME = ':userName',\n" +
				"    PASSWORD = ':password',\n" +
				"    QRCODE = ':qrCode',\n" +
				"	 MODIFIED_ON = current_timestamp ,\n" +
				"    MODIFIED_BY = ':userId' \n" +
				"where name = ':clientAccountName';";


		query = query.replace(":userName", filter.getUserName());
		query = query.replace(":password", filter.getPassword());
		query = query.replace(":qrCode", filter.getQrCode());
		query = query.replace(":userId", userId.toString());
		query = query.replace(":clientAccountName", filter.getClientAccountName());

		Query nativeQuery = getMasterEntityManager().createNativeQuery(query);

		 nativeQuery.executeUpdate();

	}

	@Override
	public void insertVcClientAccountInformation(MasterDataVcInformationFilter filter, Long userId) {

		 String query = "\n" +
				"insert into T_FW_CLIENT_ACCOUNT (NAME, USERNAME, PASSWORD, REGION, QRCODE, CREATED_BY)\n" +
				"values\n" +
				"(':clientAccountName', ':userName', ':password', ':region', ':qrCode', ':userId');";

		query = query.replace(":userName", filter.getUserName());
		query = query.replace(":password", filter.getPassword());
		query = query.replace(":qrCode", filter.getQrCode());
		query = query.replace(":userId", userId.toString());
		query = query.replace(":clientAccountName", filter.getClientAccountName());
		query = query.replace(":region", filter.getRegion());

		Query nativeQuery = getMasterEntityManager().createNativeQuery(query);

		nativeQuery.executeUpdate();


	}

}
