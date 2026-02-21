package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.salescorrelationmodel.ProductModel;
import com.flywheel.catalog.api.model.salescorrelationmodel.SalesCorrelationModel;
import com.flywheel.catalog.api.model.salescorrelationmodel.SalesCorrelationModelDetailModel;
import com.flywheel.catalog.api.model.salescorrelationmodel.SalesCorrelationModelSummaryModel;
import com.flywheel.catalog.api.service.SalesCorrelationModelService;
import com.flywheel.catalog.resource.mapper.salescorrelationmodel.SalesCorrelationModelDetailResourceMapper;
import com.flywheel.catalog.resource.mapper.salescorrelationmodel.SalesCorrelationModelResourceMapper;
import com.flywheel.catalog.resource.mapper.salescorrelationmodel.SalesCorrelationModelSummaryResourceMapper;
import com.flywheel.catalog.resource.model.salescorrelationmodel.ProductResourceModel;
import com.flywheel.catalog.resource.model.salescorrelationmodel.SalesCorrelationModelResourceModel;
import com.flywheel.catalog.resource.model.salescorrelationmodel.SalesCorrelationModelSummaryResourceModel;
import com.flywheel.commons.context.TransactionContextFilter;
import com.flywheel.commons.filter.SalesCorrelationModelFilter;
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

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * @author Connor McCarthy
 */

@RestController
@RequestMapping(SalesCorrelationModelResource.RESOURCE_PATH)
public class SalesCorrelationModelResource {

    public static final String RESOURCE_PATH = "/scm";

    @Autowired
    private SalesCorrelationModelService service;

    @Autowired
    private SalesCorrelationModelSummaryResourceMapper salesCorrelationModelSummaryResourceMapper;

    @Autowired
    private SalesCorrelationModelDetailResourceMapper salesCorrelationModelDetailResourceMapper;

    @Autowired
    private SalesCorrelationModelResourceMapper salesCorrelationModelResourceMapper;

    @Autowired
    @Qualifier("asynchWebConcurrentTaskExecutor")
    public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

    @Value("${webAsynchTask.RoundupReportResource.export.timeUnits: MINUTES}")
    private TimeUnit exportWebAsynchTimeUnits;

    @Value("${webAsynchTask.RoundupReportResource.export.timeout: 15}")
    private Long exportWebAsynchTimeout;

    @RequestMapping(value = "/summary", method = RequestMethod.POST)
    public ResponseEntity<?> getSalesCorrelationSummaryMetrics(@RequestBody SalesCorrelationModelFilter filter, @RequestHeader("Authorization") String authToken) {

        String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
        filter.setCurrencyCode(TransactionContextFilter.getUserContext().getCurrencyContext());
        filter.setPreviousDates(filter);
        SalesCorrelationModelSummaryModel summaryInfo = service.getSalesCorrelationModelSummary(filter, aggBUIds, authToken);
        SalesCorrelationModelSummaryResourceModel summaryResourceModel = salesCorrelationModelSummaryResourceMapper.
                toResourceModel(summaryInfo);
        //summaryResourceModel.setErrorRate(summaryInfo.getErrorRate());
        return new ResponseEntity<>(summaryResourceModel,HttpStatus.OK);
    }

    @RequestMapping(value = "/detail", method = RequestMethod.POST)
    public ResponseEntity<?> getSalesCorrelationDetailMetrics(@RequestBody SalesCorrelationModelFilter filter, @RequestHeader("Authorization") String authToken) {

        String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
        filter.setCurrencyCode(TransactionContextFilter.getUserContext().getCurrencyContext());
        filter.setPreviousDates(filter);

        SalesCorrelationModelDetailModel detailInfo = service.getSalesCorrelationModelDetail(filter, aggBUIds, authToken);

        return new ResponseEntity<>(salesCorrelationModelDetailResourceMapper.toResourceModel(detailInfo), HttpStatus.OK);
    }

    @RequestMapping(value = "/all", method = RequestMethod.POST)
    public ResponseEntity<?> getSalesCorrelationModelResults(@RequestBody SalesCorrelationModelFilter filter, @RequestHeader("Authorization") String authToken) {

        String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
        filter.setCurrencyCode(TransactionContextFilter.getUserContext().getCurrencyContext());
        filter.setPreviousDates(filter);

        SalesCorrelationModel scmData = service.getSalesCorrelationModelResults(filter, aggBUIds);

        return new ResponseEntity<>(scmData, HttpStatus.OK);
    }

    @RequestMapping(value = "/export", method = RequestMethod.POST)
    public WebAsyncTask<UploadedFileResourceModel> export(@RequestBody SalesCorrelationModelFilter filter,
                                                          @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
        filter.setCurrencyCode(TransactionContextFilter.getUserContext().getCurrencyContext());
        filter.setPreviousDates(filter);

            Callable<UploadedFileResourceModel> callable = () -> {
                String fileUrl = service.generateExportByFilter(filter, aggBUIds);
                if (fileUrl.contains(".csv"))
                    return new UploadedFileResourceModel(fileUrl);
                else
                    return new UploadedFileResourceModel(StringUtils.EMPTY, fileUrl);
            };

        return new WebAsyncTask<>(
                exportWebAsynchTimeUnits.toMillis(exportWebAsynchTimeout),
                asynchWebConcurrentTaskExecutor, callable);
    }


}
