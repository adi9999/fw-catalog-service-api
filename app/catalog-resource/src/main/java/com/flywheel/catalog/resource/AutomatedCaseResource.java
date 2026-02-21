package com.flywheel.catalog.resource;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.casecreator.*;
import com.flywheel.catalog.api.model.casegroup.AutomatedCaseModel;
import com.flywheel.catalog.api.service.AutomatedCaseService;
import com.flywheel.catalog.resource.mapper.AutomatedCaseResourceMapper;
import com.flywheel.catalog.resource.mapper.casecreator.AutomatedCaseDataResourceMapper;
import com.flywheel.catalog.resource.mapper.casecreator.CaseFrequencyResourceMapper;
import com.flywheel.catalog.resource.mapper.casecreator.CaseNotificationTypeResourceMapper;
import com.flywheel.catalog.resource.model.casecreator.*;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.AutomatedCaseFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.web.context.request.async.WebAsyncTask;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * @author nauzeb.akhtar
 */
@RestController
@RequestMapping(AutomatedCaseResource.RESOURCE_PATH)
public class AutomatedCaseResource {

    public static final String RESOURCE_PATH = "/automated/case";

    @Autowired
    private AutomatedCaseService service;

    @Autowired
    private AutomatedCaseResourceMapper automatedCaseResourceMapper;

    @Autowired
    private AutomatedCaseDataResourceMapper automatedCaseDataResourceMapper;

    @Autowired
    private CaseFrequencyResourceMapper caseFrequencyResourceMapper;

    @Autowired
    private CaseNotificationTypeResourceMapper caseNotificationTypeResourceMapper;

    @Autowired
    @Qualifier("asynchWebConcurrentTaskExecutor")
    public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

    @Value("${webAsynchTask.AutomatedCaseResource.export.timeUnits: MINUTES}")
    private TimeUnit exportWebAsynchTimeUnits;

    @Value("${webAsynchTask.AutomatedCaseResource.export.timeout: 10}")
    private Long exportWebAsynchTimeout;

    @Value("${webAsynchTask.AutomatedCaseResource.import.timeUnits: MINUTES}")
    private TimeUnit importWebAsynchTimeUnits;

    @Value("${webAsynchTask.AutomatedCaseResource.import.timeout: 10}")
    private Long importWebAsynchTimeout;

    /**
     * Creates Automated case object
     *
     * @param file
     * @param content
     * @param userDetails
     * @return
     */
    @RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<?> create(@RequestParam(value = "file", required = false) MultipartFile file,
                                    @RequestParam("content") String content,
                                    @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) throws IOException {

        ObjectMapper objectMapper = new ObjectMapper();
        AutomatedCaseResourceModel resourceModel = objectMapper.readValue(content, AutomatedCaseResourceModel.class);

        AutomatedCaseModel model;
        try (InputStream in = file == null || file.isEmpty() ? null : file.getInputStream()) {
            model = service.create(in, in != null ? file.getOriginalFilename() : StringUtils.EMPTY, resourceModel.getAsinId(), resourceModel.getCaseTypeId(), resourceModel.getCadence(), userDetails.getUserId());
        }

        return new ResponseEntity<>(resourceModel, model == null ? HttpStatus.BAD_REQUEST : HttpStatus.CREATED);
    }

    /**
     * Retrieves all automated cases bases on provided Business Unit Id
     *
     * @param filter
     * @param userDetails
     * @return
     */
    @PostMapping(value = "/businessunit")
    public ResponseEntity<?> getAutomatedCases(@RequestBody AutomatedCaseFilter filter,
                                               @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(filter.getBusinessUnitId());
        PaginationList<AutomatedCaseDataModel> models = service.getAutomatedCases(filter);
        List<AutomatedCaseResourceModel> automatedCaseResourceModels = automatedCaseDataResourceMapper.toResourceModels(models.getItems());

        PaginationList<AutomatedCaseResourceModel> resourceModels = new PaginationList<>();
        resourceModels.setItems(AutomatedCaseListResourceModel.build(automatedCaseResourceModels).getAutomatedCaseResourceList());
        resourceModels.setMeta(models.getMeta());

        return new ResponseEntity<>(resourceModels, HttpStatus.OK);
    }

    /**
     * Deletes provided Automated Case object
     *
     * @param id
     * @param userDetails
     * @return
     */
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ResponseEntity<?> delete(@PathVariable long id,
                                    @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {
        service.deleteById(id, userDetails.getUserId());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    /**
     * Retrieves all automated cases bases on provided Business Unit Id
     */
    @GetMapping(value = "/frequency")
    public ResponseEntity<?> getCaseFrequency() {

        List<CaseFrequencyModel> models = service.getCaseFrequency();
        List<CaseFrequencyResourceModel> resourceModels = caseFrequencyResourceMapper.toResourceModels(models);

        return new ResponseEntity<>(resourceModels, HttpStatus.OK);
    }

    /**
     * Retrieves all case notification types
     *
     * @return
     */
    @RequestMapping(value = "/notification/types", method = RequestMethod.GET)
    public ResponseEntity<?> getCaseNotificationTypes() {

        List<CaseNotificationTypeModel> models = service.getCaseNotificationTypes();
        List<CaseNotificationTypeResourceModel> resourceModels = caseNotificationTypeResourceMapper.toResourceModels(models);

        return new ResponseEntity<>(resourceModels, HttpStatus.OK);
    }

    /**
     * updates case for Grid check boxes for active/inactive
     *
     * @param automatedCaseResourceModel
     * @return
     */
    @PostMapping(value = "/update/mark")
    public ResponseEntity<?> markToggle(
            @RequestBody AutomatedCaseResourceModel automatedCaseResourceModel,
            @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        AutomatedCaseModel model = service.markToggle(
                automatedCaseResourceModel.getId(),
                automatedCaseResourceModel.getDisableAutomation(),
                userDetails.getUserId());

        return new ResponseEntity<>(automatedCaseResourceMapper.toResourceModel(model), HttpStatus.OK);
    }

    /**
     * updates case frequency
     *
     * @param automatedCaseResourceModel
     * @return
     */
    @PostMapping(value = "/update/frequency")
    public ResponseEntity<?> changeFrequency(
            @RequestBody AutomatedCaseResourceModel automatedCaseResourceModel,
            @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        AutomatedCaseModel model = service.changeFrequency(
                automatedCaseResourceModel.getId(),
                automatedCaseResourceModel.getCadence(),
                userDetails.getUserId());

        return new ResponseEntity<>(automatedCaseResourceMapper.toResourceModel(model), HttpStatus.OK);
    }

    @RequestMapping(value = "/export/{businessUnitId}", method = RequestMethod.GET)
    public Callable<UploadedFileResourceModel> exportAutomatedCase(@PathVariable Long businessUnitId,
                                                                   @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(businessUnitId);
        Callable<UploadedFileResourceModel> result = () -> {
            String fileUrl = service.exportAutomatedCase(businessUnitId);
            return new UploadedFileResourceModel(fileUrl);
        };
        return result;
    }

    /**
     * Imports asin segmentation data provided in CSV file
     *
     * @param file
     * @param businessUnitId
     * @return
     * @throws IOException
     */
    @RequestMapping(value = "/import/{businessUnitId}", method = RequestMethod.POST)
    public WebAsyncTask<String> importPoGoldenData(@RequestParam("file") MultipartFile file,
                                                   @PathVariable Long businessUnitId,
                                                   @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) throws IOException {

        userDetails.validateBusinessUnit(businessUnitId);
        Callable<String> callable = () -> {
            String fileUrl = service.importAutomatedCases(file.getInputStream(), businessUnitId, userDetails.getUserId());
            return fileUrl;
        };

        return new WebAsyncTask<String>(
                importWebAsynchTimeUnits.toMillis(importWebAsynchTimeout),
                asynchWebConcurrentTaskExecutor, callable);
    }

    @GetMapping(value = "/accounts/{businessUnitId}")
    public ResponseEntity<?> getInvalidClientAccounts(@PathVariable Long businessUnitId) {

        List<String> invalidClientAccounts = service.getInvalidClientAccounts(businessUnitId);

        return new ResponseEntity<>(invalidClientAccounts, HttpStatus.OK);
    }

    @RequestMapping(value ="/credentials", method = RequestMethod.GET)
    public ResponseEntity<?> getAccountCredentials(@RequestParam Long organizationId) {
        Credentials credentials = service.getAccountCredentials(organizationId);

        return new ResponseEntity<>(credentials, HttpStatus.OK);
    }

    @GetMapping(value = "/wfl/cases")
    public ResponseEntity<?> getWflRbsCases() {

        List<com.flywheel.catalog.api.model.casecreator.WflCase> wflCases = service.getWflRbsCases();

        return new ResponseEntity<>(wflCases, HttpStatus.OK);
    }

    @PutMapping(value = "/wfl/case")
    public ResponseEntity<?> updateWflCase(@RequestBody UpdateWflCaseRequest wflCase) {

        Boolean result =
                service.updateWflCaseId(wflCase.getCaseLanguageDetailId(), wflCase.getWflTicketId());

        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
