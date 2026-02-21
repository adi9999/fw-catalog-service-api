package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.homeemail.CaseAutomationModel;
import com.flywheel.catalog.api.repository.HomeEmailServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class HomeEmailServiceRepositoryImpl implements HomeEmailServiceRepository {

    @Autowired
    @Qualifier("mysqlJdbcTemplatePrimary")
    private JdbcTemplate mysqlJdbcTemplatePrimary;

    @Override
    public List<CaseAutomationModel> getCaseAutomationModelList(long businessUnitId) {
        String queryBUIdsEmail = "SELECT DISTINCT CONCAT(E.NAME, ' - ', G.CODE) BUSINESS_UNIT_COUNTRY,E.ID, D.EMAIL\n" +
                "FROM T_BUSINESS_UNIT_USER A\n" +
                "         JOIN T_USER D ON A.USER_ID = D.ID\n" +
                "         JOIN T_BUSINESS_UNIT E ON E.ID = A.BUSINESS_UNIT_ID\n" +
                "         JOIN T_CLIENT_COUNTRY F ON F.ID = E.CLIENT_COUNTRY_ID\n" +
                "         JOIN T_COUNTRY G ON F.COUNTRY_ID = G.ID\n" +
                "WHERE E.ID = ? \n" +
                "  AND A.IS_DELETED = 'N'\n" +
                "  AND D.IS_ACTIVE = 'Y'\n" +
                "  AND D.IS_DELETED = 'N'\n" +
                "  AND D.IS_EXTERNAL_USER = 'N'\n" +
                "  AND E.IS_DELETED = 'N'\n" +
                "  AND F.IS_DELETED = 'N'\n" +
                "  AND G.IS_ACTIVE = 'Y'\n" +
                "  AND G.IS_DELETED = 'N'\n" +
                "  AND NOT EXISTS(SELECT 1\n" +
                "                 FROM T_USER_ROLE UR\n" +
                "                          JOIN T_ROLE TR ON UR.ROLE_ID = TR.ID\n" +
                "                 WHERE TR.NAME IN ('Admin', 'Administrator', 'Administration')\n" +
                "                   AND UR.USER_ID = D.ID\n" +
                "                   AND UR.IS_DELETED = 'N'\n" +
                "                   AND TR.IS_ACTIVE = 'Y'\n" +
                "                   AND TR.IS_DELETED = 'N');"; // it will provide BUs and email Ids
        List<Map<String,Object>> results = mysqlJdbcTemplatePrimary.queryForList(queryBUIdsEmail,businessUnitId);
        List<CaseAutomationModel> caseAutomationModelList = new ArrayList<>();
        results.forEach(
                result -> {
                    CaseAutomationModel  caseAutomationModel = new CaseAutomationModel();
                    caseAutomationModel.setBusinessUnitId(Long.toString((Long) result.get("ID")));
                    caseAutomationModel.setCode((String) result.get("BUSINESS_UNIT_COUNTRY"));
                    caseAutomationModel.setEmailAddress((String) result.get("EMAIL"));
                    caseAutomationModelList.add(caseAutomationModel);
                }
        );
        return caseAutomationModelList;
    }
}
