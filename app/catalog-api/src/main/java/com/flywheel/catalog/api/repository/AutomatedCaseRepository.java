package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.casecreator.*;
import com.flywheel.catalog.api.model.casegroup.AutomatedCaseModel;
import com.flywheel.commons.filter.AutomatedCaseFilter;
import com.flywheel.commons.repository.AbstractRepository;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */
public interface AutomatedCaseRepository extends AbstractRepository<AutomatedCaseModel> {

    /**
     * Retrieves Automated cases based on caseTypeId and AsinId.
     *
     * @param asinId
     * @param caseTypeId
     *
     * @return AutomatedCaseModel
     */
    AutomatedCaseModel getAutomatedCaseModel(Long asinId,Long caseTypeId);

    /**
     * Retrieves Automated cases based on AsinId and CaseType text.
     *
     * @param asinId
     * @param caseType
     *
     * @return AutomatedCaseModel
     */
    AutomatedCaseModel getAutomatedCasesByAsinAndCaseType(Long asinId,String caseType);

    /**
     * Retrieves all automated cases bases on provided businessUnitId
     *
     * @param filter
     * @return List<AutomatedCaseDataModel>
     */
    Pair<Long, List<AutomatedCaseDataModel>> getAutomatedCaseDataModelByBU(AutomatedCaseFilter filter);

    /**
     * Retrieves all case frequencies
     *
     * @return List<CaseFrequency>
     */
    List<CaseFrequencyModel> getCaseFrequency();

    /**
     *
     * Get Case frequency Query
     *
     */
    String getCaseFrequencyQuery();

    /**
     * Retrieves all case notification types
     *
     * @return List<CaseNotificationTypeModel>
     */
    List<CaseNotificationTypeModel> getCaseNotificationTypes();

    /**
     *
     * Get Case Notification Types Query
     *
     */
    String getCaseNotificationTypesQuery();

    /**
     * export automatic cases
     *
     * @return List<AutomatedCaseExportModel>
     */
    List<AutomatedCaseExportModel> exportAutomatedCase(Long businessUnitId);


    /**
     *
     * Get Query for Exporting Automated cases
     */
    String getExportAutomatedCasesQuery(Long businessUnitId);

    /*
     * return list of client accounts for which we dont have credentials to submit RBS cases
     * @param businessUnitId
     *
     */
    List<String> getInvalidClientAccounts(Long businessUnitId);

    List<WflCase> getWflRbsCases();

    String getCaseAttachmentS3Path(Long caseLanguageDetailId);

    Integer updateTicketIdForCase(Long caseLanguageDetailId, String ticketId);

    void updateCaseStatus(String status, Long caseLanguageDetailId, Long asinId);

    void updateSubmittedCountAndTime(Long asinId, Long caseTypeId);
    /*
     * return client account Id
     * @param organizationId
     *
     */
    Long getClientAccountId(Long organizationId);

    /*
     * return client amazon account credentials
     * @param organizationId
     *
     */
    Credentials getAccountCredentials(Long clientAccountId);
}
