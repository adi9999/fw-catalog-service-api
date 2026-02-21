package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.homepagedashboard.HomepageDashboardModel;
import com.flywheel.catalog.api.repository.HomepageDashboardRepository;
import com.flywheel.catalog.api.service.HomepageDashboardService;
import com.flywheel.commons.filter.HomepageDashboardFilter;
import com.flywheel.commons.model.MonthlyTargetRequest;
import com.flywheel.commons.model.MonthlyTargetResponse;
import com.flywheel.commons.service.TransactionHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class HomepageDashboardServiceImpl extends AbstractRetailDates implements HomepageDashboardService {

    @Autowired
    @Qualifier("RedshiftTransactionHandler")
    private TransactionHandler transactionHandler;

    @Autowired
    private HomepageDashboardRepository homepageDashboardRepository;

    @Override
    public HomepageDashboardModel getHomepageDashboardData(HomepageDashboardFilter filter, String currency) {

        LocalDate startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval());
        LocalDate endDate = LocalDate.parse(filter.getEndDate());

        int monthSpan = (int) ChronoUnit.MONTHS.between(startDate, endDate);
        LocalDate latestMonthStartDate = endDate.minusMonths(monthSpan).withDayOfMonth(1);
        LocalDate latestMonthEndDate = endDate.withDayOfMonth(1).minusDays(1);
        LocalDate previousMonthStartDate = latestMonthStartDate.minusMonths(monthSpan).withDayOfMonth(1);
        LocalDate previousMonthEndDate = latestMonthStartDate.minusDays(1);
        LocalDate lastYearStartDate = startDate.withDayOfMonth(1).minusYears(1);
        LocalDate lastYearEndDate = endDate.minusYears(1);
        filter.setPreviousMonthStartDate(previousMonthStartDate.toString().replace("-",""));
        filter.setPreviousMonthEndDate(previousMonthEndDate.toString().replace("-",""));
        filter.setLastYearStartDate(lastYearStartDate.toString().replace("-",""));
        filter.setLastYearEndDate(lastYearEndDate.toString().replace("-",""));
        filter.setLatestMonthStartDate(latestMonthStartDate.toString().replace("-", ""));
        filter.setLatestMonthEndDate(latestMonthEndDate.toString().replace("-", ""));


        return homepageDashboardRepository.getHomepageDashboardData(filter,currency);
    }

    //TODO: doing a CRUD on Redshift directly - needs mitigation
    @Override
    public Boolean saveMonthlyTarget(MonthlyTargetRequest monthlyTargetRequest) {
        return transactionHandler.runInTransaction(() -> homepageDashboardRepository.saveMonthlyTarget(monthlyTargetRequest));
    }

    @Override
    public MonthlyTargetResponse getMonthlyTarget(Long businessUnitId, String currencyCode) {
        return homepageDashboardRepository.getMonthlyTarget(businessUnitId,currencyCode);
    }
}
