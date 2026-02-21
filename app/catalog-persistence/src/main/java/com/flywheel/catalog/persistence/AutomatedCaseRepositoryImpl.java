package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.casecreator.*;
import com.flywheel.catalog.api.model.casegroup.AutomatedCaseModel;
import com.flywheel.catalog.api.repository.AutomatedCaseRepository;
import com.flywheel.catalog.persistence.entity.AutomatedCaseEntity;
import com.flywheel.catalog.persistence.mapper.AutomatedCasePersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.filter.AutomatedCaseFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.Query;
import javax.persistence.StoredProcedureQuery;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@Repository
public class AutomatedCaseRepositoryImpl extends AbstractRepositoryImpl<AutomatedCaseEntity, AutomatedCaseModel>
        implements AutomatedCaseRepository {

    @Autowired
    private AutomatedCasePersistenceMapper mapper;

    @Autowired
    @Qualifier("redshiftJdbcNamedTemplate")
    private NamedParameterJdbcTemplate redshiftNamedJdbcTemplate;

    @Override
    public AbstractPersistenceMapper<AutomatedCaseEntity, AutomatedCaseModel> getMapper() {
        return mapper;
    }

    @Override
    public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending, Boolean addSorting, Root root, CriteriaQuery query) {
        return query;
    }

    @Override
    public AutomatedCaseModel getAutomatedCaseModel(Long asinId, Long caseTypeId) {

        TypedQuery<AutomatedCaseEntity> getQuery = getReplicaEntityManager()
                .createNamedQuery(AutomatedCaseEntity.GET_AUTOMATED_CASE, AutomatedCaseEntity.class);

        getQuery.setParameter("asinId", asinId);
        getQuery.setParameter("caseTypeId", caseTypeId);
        Boolean empty = getQuery.getResultList().isEmpty();
        if (empty) {
            return null;
        }
        return mapper.toModel(getQuery.getResultList().get(0));
    }

    @Override
    public AutomatedCaseModel getAutomatedCasesByAsinAndCaseType(Long asinId, String caseType) {
        TypedQuery<AutomatedCaseEntity> getQuery = getReplicaEntityManager()
                .createNamedQuery(AutomatedCaseEntity.GET_AUTOMATED_CASES_BY_ASIN_CASE_TYPE, AutomatedCaseEntity.class);

        getQuery.setParameter("asinId", asinId);
        getQuery.setParameter("caseType", "%" + caseType + "%");
        Boolean empty = getQuery.getResultList().isEmpty();
        if (empty) {
            return null;
        }
        return mapper.toModel(getQuery.getResultList().get(0));
    }

    /**
     * DB Mutator, do not mark calling methods as readOnly
     *
     * @param filter
     * @return
     */
    @Override
    public Pair<Long, List<AutomatedCaseDataModel>> getAutomatedCaseDataModelByBU(AutomatedCaseFilter filter) {

        Integer limit = filter.getPagingAttributes().getPageSize();
        Integer offset = (filter.getPagingAttributes().getPage() - 1) * limit;

        StoredProcedureQuery storedProcedureQuery = getMasterEntityManager()
                .createNamedStoredProcedureQuery(AutomatedCaseEntity.SP_GET_AUTOMATED_CASES);

        storedProcedureQuery.setParameter("BUSINESS_UNIT_ID", filter.getBusinessUnitId());

        String asinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty()
                ? StringUtils.join(filter.getAsinIds(), ",")
                : StringUtils.EMPTY;

        storedProcedureQuery.setParameter("ASIN_ID", asinFilter);

        storedProcedureQuery.setParameter("ORDERING_ATTRIBUTE",
                filter.getPagingAttributes().getOrderAttribute().replaceAll("'", "''"));

        storedProcedureQuery.setParameter("ORDER_ASC", filter.getPagingAttributes().getOrderAscending());

        storedProcedureQuery.setParameter("LIMIT_FACTOR", limit);

        storedProcedureQuery.setParameter("OFFSET_FACTOR", offset);

        List<Object[]> records = storedProcedureQuery.getResultList();

        Long recordsCount = (Long) storedProcedureQuery.getOutputParameterValue("TOTAL_COUNT");

        List<AutomatedCaseDataModel> results = new ArrayList<>();

        for (Object[] row : records) {
            results.add(new AutomatedCaseDataModel(((BigInteger) row[0]).longValue(), ((BigInteger) row[1]).longValue(), (String) row[2], ((BigInteger) row[3]).longValue(),
                    (String) row[4], (String) row[5], (Integer) row[6], !(Boolean) row[7], (Integer) row[8], (Timestamp) row[9],
                    (Integer) row[10], (Timestamp) row[11], (String) row[12], (Timestamp) row[13]));
        }
        return Pair.of(recordsCount, results);
    }

    @Override
    public List<CaseFrequencyModel> getCaseFrequency() {
        final String mainQuery = getCaseFrequencyQuery();

        Query nativeQuery = getReplicaEntityManager().createNativeQuery(mainQuery);

        List<Object[]> records = nativeQuery.getResultList();

        List<CaseFrequencyModel> results = new ArrayList<>();

        for (Object[] row : records) {
            results.add(new CaseFrequencyModel(((BigInteger) row[0]).longValue(), (String) row[1]));
        }
        return results;
    }

    @Override
    public List<CaseNotificationTypeModel> getCaseNotificationTypes() {

        final String mainQuery = getCaseNotificationTypesQuery();

        Query nativeQuery = getReplicaEntityManager().createNativeQuery(mainQuery);

        List<Object[]> records = nativeQuery.getResultList();

        List<CaseNotificationTypeModel> results = new ArrayList<>();

        for (Object[] row : records) {
            results.add(new CaseNotificationTypeModel(((BigInteger) row[0]).longValue(), (String) row[1]));
        }
        return results;
    }

    @Override
    public List<AutomatedCaseExportModel> exportAutomatedCase(Long businessUnitId) {

        String mainQuery = getExportAutomatedCasesQuery(businessUnitId);
        Query nativeQuery = getReplicaEntityManager().createNativeQuery(mainQuery);
        List<Object[]> records = nativeQuery.getResultList();

        List<AutomatedCaseExportModel> resultSet = new ArrayList<>();
        for (Object[] row : records) {
            AutomatedCaseExportModel model = new AutomatedCaseExportModel();
            model.setBusinessUnit((String) row[0]);
            model.setClientAccount((String) row[1]);
            model.setCaseType((String) row[2]);
            model.setSubjectLine((String) row[3]);
            model.setCaseFrequency((String) row[4]);
            model.setLastSubmitted((String) row[5]);
            model.setAsin((String) row[6]);
            model.setCaseLanguage((String) row[7]);
            model.setCorrectValue((String) row[8]);
            model.setValueCurrentlyShowing((String) row[9]);
            resultSet.add(model);
        }
        return resultSet;
    }

    @Override
    public String getExportAutomatedCasesQuery(Long businessUnitId) {
        return String.format("SELECT DISTINCT TBU.NAME BUSINESS_UNIT, TCA.NAME CLIENT_ACCOUNT, COALESCE(TCT.TYPE , ' ') CASE_TYPE, COALESCE(TCOD.SUBJECT, ' ') SUBJECT_LINE, COALESCE(BL.Code , ' ')  CASE_FREQUENCY, COALESCE(TAC.LAST_SUBMITTED_TIME, ' ') LAST_SUBMITTED_TIME, COALESCE(TA.ASIN, ' ') ASIN, COALESCE(TCT.LANGUAGE, ' ') CASE_LANGUAGE, COALESCE(TCOD.COMPARISON_VALUE, ' ') CORRECT_VALUE, COALESCE(TCOD.OTHER_DETAILS, ' ') VALUE_CURENTLY_SHOWING FROM T_AUTOMATED_CASES TAC INNER JOIN T_ASIN TA ON TAC.ASIN_ID = TA.ID INNER JOIN T_CASE_TYPE TCT ON TAC.CASE_TYPE_ID = TCT.ID INNER JOIN T_BUSINESS_UNIT_CLIENT_ACCOUNT TBUCA ON TBUCA.CLIENT_ACCOUNT_ID = TA.client_account_id LEFT JOIN ( SELECT TD.ASIN_ID, TD.OTHER_DETAILS, TD.COMPARISON_VALUE, TCLD.CASE_TYPE_ID, TCLD.SUBJECT, result.CREATED_ON FROM T_CASE_OTHER_DETAILS TD JOIN (SELECT TCOD.ASIN_ID, TCLD.CASE_TYPE_ID, max(TCOD.CREATED_ON) CREATED_ON FROM T_CASE_OTHER_DETAILS TCOD JOIN T_ASIN T on TCOD.ASIN_ID = T.ID JOIN T_BUSINESS_UNIT_CLIENT_ACCOUNT BUCA on T.client_account_id = BUCA.CLIENT_ACCOUNT_ID JOIN T_CASE_LANGUAGE_DETAIL TCLD on TCLD.ID = TCOD.CASE_LANGUAGE_DETAIL_ID AND TCLD.BUSINESS_UNIT_ID = BUCA.BUSINESS_UNIT_ID WHERE BUCA.BUSINESS_UNIT_ID = %d and T.is_deleted = 'N' and T.is_active = 'Y' GROUP BY TCOD.ASIN_ID, TCLD.CASE_TYPE_ID ) result ON result.ASIN_ID = TD.ASIN_ID AND result.CREATED_ON = TD.CREATED_ON JOIN T_CASE_LANGUAGE_DETAIL TCLD ON TCLD.ID = TD.CASE_LANGUAGE_DETAIL_ID) TCOD ON TCOD.ASIN_ID = TAC.ASIN_ID AND TCOD.CASE_TYPE_ID = TAC.CASE_TYPE_ID AND TCOD.CREATED_ON > TAC.CREATED_ON INNER JOIN T_BUSINESS_UNIT TBU ON TBUCA.BUSINESS_UNIT_ID = TBU.ID INNER JOIN T_CLIENT_ACCOUNT TCA ON TCA.ID = TBUCA.CLIENT_ACCOUNT_ID INNER JOIN BASE_Lookups BL ON BL.ID = TAC.CADENCE WHERE TBU.ID = %d AND BL.IsDeleted = 'N' AND TBU.IS_DELETED = 'N' AND TCA.IS_ACTIVE = 'Y' AND TA.is_active = 'Y' AND TA.is_deleted = 'N' AND TAC.IS_DELETED = 'N' ORDER BY TAC.ID;", businessUnitId, businessUnitId);
    }

    @Override
    public List<String> getInvalidClientAccounts(Long businessUnitId) {
        String mainQuery = String.format("SELECT TCA.NAME FROM T_BUSINESS_UNIT_CLIENT_ACCOUNT TBUCA INNER JOIN T_CLIENT_ACCOUNT TCA ON TBUCA.CLIENT_ACCOUNT_ID = TCA.ID LEFT JOIN T_FW_CLIENT_ACCOUNT TFCA ON TFCA.NAME = TCA.NAME LEFT JOIN T_VC_CLIENT_ACCOUNT_MAPPING MAP ON TCA.ID = MAP.ClientAccountId WHERE TCA.IS_ACTIVE = 'Y' AND (TFCA.NAME IS NULL OR MAP.ClientAccountId IS NULL) AND BUSINESS_UNIT_ID = %d;", businessUnitId);
        Query nativeQuery = getReplicaEntityManager().createNativeQuery(mainQuery);

        var records = nativeQuery.getResultList();

        List<String> results = new ArrayList<>();

        for (Object str : records) {
            results.add((String) str);
        }
        return results;
    }

    @Override
    public List<WflCase> getWflRbsCases() {

        final String wflPendingCasesQuery = "SELECT CLD.ID T_CASE_LANGUAGE_DETAIL_ID, GROUP_CONCAT(TA.asin SEPARATOR ',') ASINS, CT.TYPE CASE_TYPE, CLD.SUBJECT, CLD.Language LANGUAGE\n" +
                "                    , WTCA.ORGANIZATION_ID as ORGANIZATION_ID, TCA.NAME CLIENT_ACCOUNT_NAME, GROUP_CONCAT(TA.id SEPARATOR ',') ASIN_IDS, CT.ID CASE_TYPE_ID \n" +
                "                    FROM T_CASE_LANGUAGE_DETAIL CLD\n" +
                "                    JOIN T_CLIENT_ACCOUNT TCA ON TCA.ID = CLD.CLIENT_ACCOUNT_ID AND TCA.IS_ACTIVE = 'Y'\n" +
                "                    JOIN T_CLIENT_ACCOUNT_WFL_ORGANIZATION WTCA ON TCA.ID = WTCA.CLIENT_ACCOUNT_ID AND TCA.IS_ACTIVE = 'Y' AND WTCA.IS_ACTIVE = 'Y'\n" +
                "                    JOIN T_CASE_TYPE CT ON CT.ID = CLD.CASE_TYPE_ID AND CT.IS_ACTIVE = 'Y'\n" +
                "                    JOIN T_CASE_LANGUAGE_DETAIL_ASIN TCLDA ON CLD.ID = TCLDA.T_CASE_LANGUAGE_DETAIL_ID\n" +
                "                    LEFT JOIN T_ASIN TA ON TA.ID = TCLDA.ASIN_ID AND TA.is_active = 'Y'\n" +
                "                    LEFT JOIN T_ASIN_DETAIL TAD ON TAD.asin_id = TA.ID\n" +
                "                WHERE TCLDA.STATUS = 'Pending For WFL' AND TCLDA.CREATED_ON >= NOW() - INTERVAL 3 DAY \n" +
                "                GROUP BY T_CASE_LANGUAGE_DETAIL_ID, TAD.vcl_product_group ;";


        Query nativeQuery = getReplicaEntityManager().createNativeQuery(wflPendingCasesQuery);

        List<Object[]> records = nativeQuery.getResultList();

        List<WflCase> results = new ArrayList<>();

        for (Object[] row : records) {
            results.add(new WflCase(((BigInteger) row[0]).longValue(), (String) row[1], (String) row[2],
                    (String) row[3], (String) row[4], ((BigInteger) row[5]).longValue(), (String) row[6],
                    Long.valueOf((String) row[7]),((BigInteger) row[8]).longValue()));
        }
        return results;
    }

    @Override
    public String getCaseAttachmentS3Path(Long caseLanguageDetailId) {
        final String getAttachmentQuery = "SELECT INPUT_FIELD_VALUE\n" +
                "from T_CASE_TYPE_INPUT_FIELDS TCTIF\n" +
                "         JOIN T_CASE_TYPE_INPUT_FIELDS_VALUES TCTIFV ON TCTIF.ID = TCTIFV.T_CASE_TYPE_INPUT_FIELDS_ID\n" +
                "WHERE TCTIFV.T_CASE_LANGUAGE_DETAIL_ID = :caseLanguageDetailId AND LABEL = 'Attachment' ;";

        Query nativeQuery = getReplicaEntityManager().createNativeQuery(getAttachmentQuery);
        nativeQuery.setParameter("caseLanguageDetailId", caseLanguageDetailId);

        List<Object[]> records = nativeQuery.getResultList();

        String s3Path = StringUtils.EMPTY;
        if (!records.isEmpty() && records.get(0) != null) {
            Object attachment = records.get(0);
            s3Path = attachment.toString();
        }

        return s3Path;
    }

    @Override
    public Integer updateTicketIdForCase(Long caseLanguageDetailId, String ticketId) {
        final String updateTicketIdQuery = "UPDATE T_CASE_LANGUAGE_DETAIL\n" +
                "SET WFL_TICKET_ID = :ticketId \n" +
                "WHERE ID = :caseLanguageDetailId ";

        Query nativeQuery = getMasterEntityManager().createNativeQuery(updateTicketIdQuery);
        nativeQuery.setParameter("caseLanguageDetailId", caseLanguageDetailId);
        nativeQuery.setParameter("ticketId", ticketId);

        return nativeQuery.executeUpdate();
    }

    @Override
    public void updateCaseStatus(String status, Long caseLanguageDetailId, Long asinId) {
        final String updateCaseStatusQuery = "UPDATE T_CASE_LANGUAGE_DETAIL_ASIN TCLDA\n" +
                "SET STATUS            = :status ,\n" +
                "    TCLDA.MODIFIED_ON = NOW()\n" +
                "WHERE TCLDA.T_CASE_LANGUAGE_DETAIL_ID = :caseLanguageDetailId \n" +
                "  AND TCLDA.ASIN_ID = :asinId ;";

        Query nativeQuery = getMasterEntityManager().createNativeQuery(updateCaseStatusQuery);
        nativeQuery.setParameter("caseLanguageDetailId", caseLanguageDetailId);
        nativeQuery.setParameter("asinId", asinId);
        nativeQuery.setParameter("status", status);

        nativeQuery.executeUpdate();
    }

    @Override
    public void updateSubmittedCountAndTime(Long asinId, Long caseTypeId) {
        final String updateSubmittedCountAndTime = "UPDATE T_AUTOMATED_CASES TAC\n" +
                "SET TAC.LAST_SUBMITTED_TIME  = NOW(),\n" +
                "    TAC.SUBMITTED_CASE_COUNT = TAC.SUBMITTED_CASE_COUNT + 1,\n" +
                "    TAC.MODIFIED_ON          = NOW()\n" +
                "WHERE TAC.CASE_TYPE_ID = :caseTypeId \n" +
                "  AND ASIN_ID = :asinId \n" +
                "  AND TAC.IS_ACTIVE = 1\n" +
                "  and TAC.IS_DELETED = 'N';";

        Query nativeQuery = getMasterEntityManager().createNativeQuery(updateSubmittedCountAndTime);
        nativeQuery.setParameter("caseTypeId", caseTypeId);
        nativeQuery.setParameter("asinId", asinId);

        nativeQuery.executeUpdate();
    }


    public Long getClientAccountId(Long organizationId) {
        String sql = "select " +
                " ca.ID clientAccountId " +
                " from T_CLIENT_ACCOUNT ca " +
                "         join T_CLIENT_ACCOUNT_WFL_ORGANIZATION wfl " +
                "              on wfl.CLIENT_ACCOUNT_ID = ca.ID " +
                " where ORGANIZATION_ID = ? " +
                " and wfl.IS_ACTIVE = 'Y' ";

        List<Object[]> records = getReplicaEntityManager()
                .createNativeQuery(sql)
                .setParameter(1, organizationId)
                .getResultList();

        Long id = 0L;
        if (!records.isEmpty() && records.get(0) != null) {
            Object row = records.get(0);
            id = Long.valueOf(row.toString());
        }

        return id;
    }

    @Override
    public Credentials getAccountCredentials(Long clientAccountId) {
        String sql = "SELECT\n" +
                "    username,\n" +
                "    password,\n" +
                "    \"secret key\" as qrCode\n" +
                "from ams.vw_client_account_credentials_mapping\n" +
                "WHERE client_account_id = :clientAccountId";

        SqlParameterSource parameters = new MapSqlParameterSource("clientAccountId", clientAccountId);

        return redshiftNamedJdbcTemplate.query(
                sql,
                parameters,
                (rs, rowNum) -> new Credentials(rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("qrCode"))).get(0);

    }

    @Override
    public String getCaseFrequencyQuery() {
        return "SELECT BL.ID, BL.Code FROM BASE_Lookups BL\n" +
                "    JOIN BASE_LookupCategories BLC on BL.LookupCatID = BLC.ID\n" +
                "    WHERE BLC.Code = 'Case Automation Cadence' AND BL.IsDeleted = false AND BLC.IsDeleted = false";
    }

    @Override
    public String getCaseNotificationTypesQuery() {
        return "SELECT BL.ID, BL.Code FROM BASE_Lookups BL\n" +
                "    JOIN BASE_LookupCategories BLC on BL.LookupCatID = BLC.ID\n" +
                "    WHERE BLC.Code = 'Status Update Type' AND BL.IsDeleted = false AND BLC.IsDeleted = false";
    }
}
