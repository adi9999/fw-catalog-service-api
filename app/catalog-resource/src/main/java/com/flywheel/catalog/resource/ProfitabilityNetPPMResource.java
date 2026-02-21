package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmModel;
import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmTotalModel;
import com.flywheel.catalog.api.service.ProfitabilityNetPPMService;
import com.flywheel.catalog.resource.mapper.profitability.ProfitabilityNetPpmResourceMapper;
import com.flywheel.catalog.resource.mapper.profitability.ProfitabilityNetPpmTotalResourceMapper;
import com.flywheel.catalog.resource.model.profitability.ProfitabilityNetPpmResourceModel;
import com.flywheel.catalog.resource.model.profitability.ProfitabilityNetPpmTotalResourceModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ProfitabilityNetPPMFilter;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.WebAsyncTask;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping(ProfitabilityNetPPMResource.RESOURCE_PATH)
public class ProfitabilityNetPPMResource {

    public static final String RESOURCE_PATH = "/profitability/netppm";

    @Autowired
    private ProfitabilityNetPPMService profitabilityNetPPMService;

    @Autowired
    private ProfitabilityNetPpmResourceMapper profitabilityNetPpmResourceMapper;

    @Autowired
    private ProfitabilityNetPpmTotalResourceMapper profitabilityNetPpmTotalResourceMapper;

    @Autowired
    @Qualifier("asynchWebConcurrentTaskExecutor")
    public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

    @Value("${webAsynchTask.ProfitabilityNetPPMResource.export.timeUnits: MINUTES}")
    private TimeUnit exportWebAsynchTimeUnits;

    @Value("${webAsynchTask.ProfitabilityNetPPMResource.export.timeout: 10}")
    private Long exportWebAsynchTimeout;

    @RequestMapping(value = "/export", method = RequestMethod.POST)
    public WebAsyncTask<UploadedFileResourceModel> export(@RequestBody ProfitabilityNetPPMFilter filter,
                                                          @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(filter.getBusinessUnitId());

        Callable<UploadedFileResourceModel> callable = () -> {
            String fileUrl = profitabilityNetPPMService.generateExportByFilter(filter);
            if(fileUrl.contains(".csv"))
                return new UploadedFileResourceModel(fileUrl);
            else
                return new UploadedFileResourceModel(StringUtils.EMPTY, fileUrl);
        };

        return new WebAsyncTask<>(
                exportWebAsynchTimeUnits.toMillis(exportWebAsynchTimeout),
                asynchWebConcurrentTaskExecutor, callable);
    }

    @RequestMapping(value = "/all", method = RequestMethod.POST)
    public ResponseEntity<?> getAllAsinData(@RequestBody ProfitabilityNetPPMFilter filter,
                                            @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(filter.getBusinessUnitId());
        PaginationList<ProfitabilityNetPpmModel> models = profitabilityNetPPMService.findAll(filter);
        List<ProfitabilityNetPpmResourceModel> profitabilityNetPpmResourceModels = profitabilityNetPpmResourceMapper
                .toResourceModels(models.getItems());

        PaginationList<ProfitabilityNetPpmResourceModel> resourceModel = new PaginationList<>();
        resourceModel.setItems(ProfitabilityNetPpmResourceModel.build(profitabilityNetPpmResourceModels).getResourceModels());
        resourceModel.setMeta(models.getMeta());

        return new ResponseEntity<>(resourceModel, HttpStatus.OK);
    }

    @RequestMapping(value = "/total", method = RequestMethod.POST)
    public ResponseEntity<?> getTotalRowData(@RequestBody ProfitabilityNetPPMFilter filter,
                                             @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(filter.getBusinessUnitId());
        ProfitabilityNetPpmTotalModel model = profitabilityNetPPMService.getTotalRowData(filter);
        ProfitabilityNetPpmTotalResourceModel resourceModel = profitabilityNetPpmTotalResourceMapper
                .toResourceModel(model);


        return new ResponseEntity<>(resourceModel, HttpStatus.OK);
    }

}
