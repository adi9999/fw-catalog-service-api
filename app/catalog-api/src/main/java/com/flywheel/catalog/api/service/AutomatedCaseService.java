package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.casecreator.*;
import com.flywheel.catalog.api.model.casegroup.AutomatedCaseModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.AutomatedCaseFilter;
import com.flywheel.commons.service.AbstractService;

import java.io.InputStream;
import java.util.List;

/**
 * @author nauzeb.akhtar
 */
public interface AutomatedCaseService extends AbstractService<AutomatedCaseModel> {

    /**
     * Retrieves Automated cases based on caseTypeId and AsinId.
     *
     * @param inputStream
     * @param fileName
     * @param asinId
     * @param caseTypeId
     * @param cadence
     * @param userId
     *
     * @return AutomatedCaseModel
     */
    public AutomatedCaseModel create(InputStream inputStream, String fileName, Long asinId, Long caseTypeId, Integer cadence, Long userId);

    /**
     * Retrieves all automated cases bases on provided filter
     *
     * @param filter
     * @return PaginationList<AutomatedCaseDataModel>
     */
    public PaginationList<AutomatedCaseDataModel> getAutomatedCases(AutomatedCaseFilter filter);

    /**
     * Retrieves all case frequencies
     *
     * @return List<CaseFrequency>
     */
    public List<CaseFrequencyModel> getCaseFrequency();

    /**
     * Retrieves all case notification types
     *
     * @return List<CaseNotificationTypeModel>
     */
    public List<CaseNotificationTypeModel> getCaseNotificationTypes();

    /**
     * marks record as active/inactive
     *
     * @return AutomatedCaseModel
     */
    AutomatedCaseModel markToggle(Long detailId, Boolean active, Long userId);

    /**
     * change frequency of case
     *
     * @return AutomatedCaseModel
     */
    AutomatedCaseModel changeFrequency(Long detailId, Integer frequencyId, Long userId);

    /**
     * export automatic cases
     *
     * @return fileURL
     */
    String exportAutomatedCase(Long businessUnitId);

    /**
     *
     * deleteby id
     */
    boolean deleteById(Long id, Long userId);

     /*
     * Import automated cases
     * @param inputStream
     * @param businessUnitId
     * @param userId
     * @return
     *
     */
    String importAutomatedCases(InputStream inputStream, Long businessUnitId, Long userId);

    /*
     * return list of client accounts for which we dont have credentials to submit RBS cases
     * @param businessUnitId
     *
     */
    List<String> getInvalidClientAccounts(Long businessUnitId);

    /*
     * return account credentials for cases
     * @param organizationId
     *
     */
    Credentials getAccountCredentials(Long organizationId);

    /*
     * return list of pending cases to send to wfl
     * @param businessUnitId
     *
     */
    List<WflCase> getWflRbsCases();

    Boolean updateWflCaseId(Long caseLanguageDetailId, String wflTicketId);
}
