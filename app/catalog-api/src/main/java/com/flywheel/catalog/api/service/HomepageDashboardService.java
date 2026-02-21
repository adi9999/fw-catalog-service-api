package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.homepagedashboard.HomepageDashboardModel;
import com.flywheel.commons.filter.HomepageDashboardFilter;
import com.flywheel.commons.model.MonthlyTargetRequest;
import com.flywheel.commons.model.MonthlyTargetResponse;

public interface HomepageDashboardService {

     HomepageDashboardModel getHomepageDashboardData(HomepageDashboardFilter filter, String currency);

     Boolean saveMonthlyTarget(MonthlyTargetRequest monthlyTargetRequest);

     MonthlyTargetResponse getMonthlyTarget(Long businessUnitId, String currencyCode);

}
