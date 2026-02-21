package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.clipper.*;
import com.flywheel.catalog.api.service.ClipperService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ClipperFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.context.request.async.WebAsyncTask;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * @author nauzeb.akhtar
 */

@RestController
@RequestMapping(ClipperResource.RESOURCE_PATH)
public class ClipperResource {

    public static final String RESOURCE_PATH = "/clipper";

    @Autowired
    private ClipperService clipperService;

    @Autowired
    @Qualifier("asynchWebConcurrentTaskExecutor")
    public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

    @Value("${webAsynchTask.AutomatedCaseResource.export.timeUnits: MINUTES}")
    private TimeUnit exportWebAsynchTimeUnits;

    @Value("${webAsynchTask.AutomatedCaseResource.export.timeout: 15}")
    private Long exportWebAsynchTimeout;

    @Value("${webAsynchTask.AutomatedCaseResource.import.timeUnits: MINUTES}")
    private TimeUnit importWebAsynchTimeUnits;

    @Value("${webAsynchTask.AutomatedCaseResource.import.timeout: 15}")
    private Long importWebAsynchTimeout;

    /*@RequestMapping(value = "/topGrid", method = RequestMethod.POST)
    public ResponseEntity<?> getTopGridData(@RequestBody ClipperFilter filter,
                                            @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(filter.getBusinessUnitId().get(0));
        ClipperTopGridModel clipperTopGridModel = clipperService.getTopGridData(filter);

        return new ResponseEntity<>(clipperTopGridModel, HttpStatus.OK);
    }*/

    @RequestMapping(value = "/timegraph/topGrid", method = RequestMethod.POST)
    public ResponseEntity<?> getTimeGraphTopGridData(@RequestBody ClipperFilter filter,
                                                     @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(filter.getBusinessUnitId().get(0));
        ClipperTimeGraphTopGridModel clipperTopGridModel = clipperService.getTimeGraphTopGridData(filter);

        return new ResponseEntity<>(clipperTopGridModel, HttpStatus.OK);
    }

    @RequestMapping(value = "/case", method = RequestMethod.POST)
    public ResponseEntity<?> createCase(@RequestBody ClipperAutomatedCaseModel content,
                                        @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(content.getBusinessUnitId());
        content.setUserId(userDetails.getUserId());
        Boolean status = clipperService.create(content);
        return new ResponseEntity<>(status? HttpStatus.CREATED: HttpStatus.BAD_REQUEST);

    }

    @GetMapping(value = "/accounts/{businessUnitId}")
    public ResponseEntity<?> getAllClientAccounts(@PathVariable Long businessUnitId) {

        List<String> invalidClientAccounts = clipperService.getClientAccounts(businessUnitId);

        return new ResponseEntity<>(invalidClientAccounts, HttpStatus.OK);
    }

    @PostMapping(value = "/graph")
    public ResponseEntity<?> getClipperGraph(@RequestBody ClipperFilter filter,
                                             @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails){
        userDetails.validateBusinessUnit(filter.getBusinessUnitId().get(0));

        if(filter.getGraphType().equals("Correctness on site")) {
            var clippergraphlist = clipperService.getClipperGraph(filter);
            return new ResponseEntity<>(clippergraphlist, HttpStatus.OK);
        }
        else if(filter.getGraphType().equals("Time Graph")) {
            var clippergraphlist = clipperService.getClipperTimeGraph(filter);
            return new ResponseEntity<>(clippergraphlist, HttpStatus.OK);
        }
        else{
            ClipperVariatedGraphAggregatedModel resultList = clipperService.getClipperVariationGraph(filter);
            return new ResponseEntity<>(resultList, HttpStatus.OK);

        }
    }

    @RequestMapping(value = "/caseLog", method = RequestMethod.POST)
    public ResponseEntity<?> getCaseLogData(@RequestBody ClipperFilter filter,
                                            @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(filter.getBusinessUnitId().get(0));
        PaginationList<ClipperCaseLogModel> clipperCaseLogModel = clipperService.getCaseLogData(filter);

        return new ResponseEntity<>(clipperCaseLogModel, HttpStatus.OK);
    }

    @RequestMapping(value = "/export", method = RequestMethod.POST)
    public WebAsyncTask<UploadedFileResourceModel> export(@RequestBody ClipperFilter filter,
                                                          @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(filter.getBusinessUnitId().get(0));

        Callable<UploadedFileResourceModel> callable = () -> {
            String fileUrl = clipperService.generateExportByFilter(filter);
            if (fileUrl.contains(".csv"))
                return new UploadedFileResourceModel(fileUrl);
            else
                return new UploadedFileResourceModel(StringUtils.EMPTY, fileUrl);

        };
        return new WebAsyncTask<>(
                exportWebAsynchTimeUnits.toMillis(exportWebAsynchTimeout),
                asynchWebConcurrentTaskExecutor, callable);
    }

    @RequestMapping(value = "/automatedCases/export", method = RequestMethod.POST)
    public WebAsyncTask<UploadedFileResourceModel> exportAutomatedCaseClipper(@RequestBody ClipperEditAutomatedCaseModel filter,
                                                                              @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(filter.getBusinessUnitId().get(0));
        filter.setUserId(userDetails.getUserId());
        Callable<UploadedFileResourceModel> result = () -> {
            String fileUrl = clipperService.createAutomatedCasesClipperExport(filter);
            return new UploadedFileResourceModel(fileUrl);

        };

        return new WebAsyncTask<>(
                exportWebAsynchTimeUnits.toMillis(exportWebAsynchTimeout),
                asynchWebConcurrentTaskExecutor, result);
    }

    @RequestMapping(value = "/editCase/import/{businessUnitId}", method = RequestMethod.POST)
    public WebAsyncTask<String> importClipperEditCaseData(@RequestParam("file") MultipartFile file,
                                                          @PathVariable Long businessUnitId,
                                                          @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) throws IOException {

        userDetails.validateBusinessUnit(businessUnitId);
        Callable<String> callable = () -> {
            String fileUrl = clipperService.importClipperAutomatedCases(file.getInputStream(), businessUnitId, userDetails.getUserId());
            return fileUrl;
        };

        return new WebAsyncTask<>(
                importWebAsynchTimeUnits.toMillis(importWebAsynchTimeout),
                asynchWebConcurrentTaskExecutor, callable);
    }

}
