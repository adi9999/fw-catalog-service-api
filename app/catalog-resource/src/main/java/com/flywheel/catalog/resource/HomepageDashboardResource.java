package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.homepagedashboard.HomepageDashboardModel;
import com.flywheel.catalog.api.service.HomepageDashboardService;
import com.flywheel.catalog.resource.mapper.homepagedashboard.HomepageDashboardResourceMapper;
import com.flywheel.catalog.resource.model.homepagedashboard.HomepageDashboardResourceModel;
import com.flywheel.commons.context.TransactionContextFilter;
import com.flywheel.commons.filter.HomepageDashboardFilter;
import com.flywheel.commons.model.MonthlyTargetRequest;
import com.flywheel.commons.model.MonthlyTargetResponse;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(HomepageDashboardResource.RESOURCE_PATH)
public class HomepageDashboardResource {

    public static final String RESOURCE_PATH = "/homepage";

    @Autowired
    private HomepageDashboardService homepageDashboardService;

    @Autowired
    private HomepageDashboardResourceMapper homepageDashboardResourceMapper;

    @Autowired
    @Qualifier("asynchWebConcurrentTaskExecutor")
    public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

    @PostMapping(value = "/dashboard/metrics")
    public ResponseEntity<?> getAllMetrics(@RequestBody HomepageDashboardFilter filter,
                                           @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(filter.getBusinessUnitId());
        String currencyCode = TransactionContextFilter.getUserContext().getCurrencyContext();

        HomepageDashboardModel homepageDashboardModel = homepageDashboardService.getHomepageDashboardData(filter, currencyCode);

        HomepageDashboardResourceModel homepageDashboardResourceModel = new HomepageDashboardResourceModel();
        homepageDashboardResourceModel = homepageDashboardResourceMapper.toResourceModel(homepageDashboardModel);

        homepageDashboardResourceModel.setChangeMetrics(homepageDashboardModel.getChangeMetrics());

        return new ResponseEntity<>(homepageDashboardResourceModel, HttpStatus.OK);
    }

    @PostMapping(value = "/dashboard/monthly-target")
    public ResponseEntity<?> saveMonthlyTarget(@RequestBody MonthlyTargetRequest monthlyTargetRequest,
                                               @AuthenticationPrincipal FlywheelUserDetails userDetails) {
        userDetails.validateBusinessUnit(monthlyTargetRequest.getBusinessUnitId());
        Boolean isSaved = homepageDashboardService.saveMonthlyTarget(monthlyTargetRequest);
        return  ResponseEntity.ok(isSaved);
    }

    @GetMapping(value = "/dashboard/monthly-target")
    public ResponseEntity<?> getMonthlyTarget(@RequestParam Long businessUnitId,
                                              @AuthenticationPrincipal FlywheelUserDetails userDetails) {
        userDetails.validateBusinessUnit(businessUnitId);
        String currencyCode = TransactionContextFilter.getUserContext().getCurrencyContext();
        MonthlyTargetResponse monthlyTargetResponse = homepageDashboardService.getMonthlyTarget(businessUnitId,currencyCode);
        return ResponseEntity.ok(monthlyTargetResponse);
    }
}

