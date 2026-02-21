package com.flywheel.catalog.resource;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.casecreator.CaseCreatorModel;
import com.flywheel.catalog.api.model.casecreator.CaseCreatorRequestModel;
import com.flywheel.catalog.api.service.CaseCreatorService;
import com.flywheel.catalog.resource.mapper.casecreator.CaseCreatorRequestResourceMapper;
import com.flywheel.catalog.resource.mapper.casecreator.CaseCreatorResourceMapper;
import com.flywheel.catalog.resource.model.casecreator.CaseCreatorRequestResourceModel;
import com.flywheel.catalog.resource.model.casecreator.CaseCreatorResourceModel;
import com.flywheel.commons.context.TransactionContextFilter;
import com.flywheel.commons.exception.business.BusinessUnitContextInvalidFormatException;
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
import org.springframework.web.context.request.async.WebAsyncTask;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * @author z.shahid
 */

@RestController
@RequestMapping(CaseCreatorResource.RESOURCE_PATH)
public class CaseCreatorResource {

    public static final String RESOURCE_PATH = "/case/creator";

    @Autowired
    private CaseCreatorService service;

    @Autowired
    private CaseCreatorResourceMapper mapper;

    @Autowired
    private CaseCreatorRequestResourceMapper requestResourceMapper;

    @Autowired
    @Qualifier("asynchWebConcurrentTaskExecutor")
    public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

    @Value("${webAsynchTask.CaseCreatorResource.export.timeUnits: MINUTES}")
    private TimeUnit exportWebAsynchTimeUnits;

    @Value("${webAsynchTask.CaseCreatorResource.export.timeout: 5}")
    private Long exportWebAsynchTimeout;

    /**
     * Returns all the case creator data
     * <p>
     * Endpoint: catalog/case/creator/all Method: GET Response:
     * ------List<CaseCreatorModel>
     */
    @RequestMapping(value = "/all", method = RequestMethod.GET)
    public ResponseEntity<?> getAllCaseCreatorData() {

        List<CaseCreatorModel> models = service.getAllCaseCreatorData();
        List<CaseCreatorResourceModel> resourceModels = mapper.toResourceModels(models);

        return new ResponseEntity<>(resourceModels, HttpStatus.OK);

    }

    /**
     * Returns all the case creator data by Region
     * <p>
     * Endpoint: catalog/case/creator/allByRegion Method: GET Response:
     * ------List<CaseCreatorModel>
     */
    @Deprecated
    @RequestMapping(value = "/allByRegion", method = RequestMethod.GET)
    public ResponseEntity<?> getAllCaseCreatorDataByRegion() {

        final Long businessUnitId = TransactionContextFilter.getUserContext()
                .getValidatedBusinessUnitIds().stream().findFirst()
                .orElseThrow(BusinessUnitContextInvalidFormatException::new);

        List<CaseCreatorModel> models = service.getAllCaseCreatorDataByRegion(businessUnitId);
        List<CaseCreatorResourceModel> resourceModels = mapper.toResourceModels(models);

        return new ResponseEntity<>(resourceModels, HttpStatus.OK);

    }

    /**
     * Saves case creator data against provided Business Unit, Client Account, ASINs
     *
     * Endpoint: catalog/case/creator/save Method: POST
     * @param file
     * @param content
     */
    @Deprecated
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public ResponseEntity<?> saveCaseCreatorData(
            @RequestParam(value = "file", required = false) MultipartFile file, @RequestParam("content") String content,
            @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) throws IOException {

        ObjectMapper objectMapper = new ObjectMapper();
        CaseCreatorRequestResourceModel resourceModel = objectMapper.readValue(content, CaseCreatorRequestResourceModel.class);
        userDetails.validateBusinessUnit(resourceModel.getBusinessUnitId());
        CaseCreatorRequestModel model = requestResourceMapper.toModel(resourceModel);

        try (InputStream in = file == null || file.isEmpty() ? null : file.getInputStream()) {
            service.saveCaseCreatorData(in, in != null ? file.getOriginalFilename() : StringUtils.EMPTY, model, userDetails.getUserId());
        }

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Deprecated
    @RequestMapping(value = "/export/{businessUnitId}", method = RequestMethod.GET)
    public WebAsyncTask<UploadedFileResourceModel> exportAutomatedCase(@PathVariable Long businessUnitId,
                                                                       @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(businessUnitId);
        Callable<UploadedFileResourceModel> result = () -> {
            String fileUrl = service.createAutomatedCasesExport(businessUnitId);
            return new UploadedFileResourceModel(fileUrl);
        };

        return new WebAsyncTask<>(
                exportWebAsynchTimeUnits.toMillis(exportWebAsynchTimeout),
                asynchWebConcurrentTaskExecutor, result);
    }
}
