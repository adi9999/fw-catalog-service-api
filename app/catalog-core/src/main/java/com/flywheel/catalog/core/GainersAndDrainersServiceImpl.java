package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.gaineranddrainer.BasicAspModel;
import com.flywheel.catalog.api.model.gaineranddrainer.RetailGainerAndDrainerBySegmentModel;
import com.flywheel.catalog.api.model.gaineranddrainer.RetailGainerAndDrainerModel;
import com.flywheel.catalog.api.repository.GainersAndDrainersRepository;
import com.flywheel.catalog.api.service.GainersAndDrainersService;
import com.flywheel.commons.datatype.CalculationType;
import com.flywheel.commons.datatype.ClientAccountCategory;
import com.flywheel.commons.filter.RetailGainersAndDrainersFilter;
import com.flywheel.commons.service.TransactionHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static com.flywheel.commons.util.FlywheelUtils.getNullSafeNullsFirstComparator;
import static com.flywheel.commons.util.FlywheelUtils.getNullSafeNullsLastComparator;

/**
 * @author akhawar
 */

@Service
public class GainersAndDrainersServiceImpl extends AbstractRetailDates implements GainersAndDrainersService {

    @Autowired
    private GainersAndDrainersRepository gainersAndDrainersRepository;

    @Autowired
    @Qualifier("RedshiftTransactionHandler")
    private TransactionHandler transactionHandler;

    @Override
    public List<RetailGainerAndDrainerModel> getRetailGainersAndDrainersByAsins(RetailGainersAndDrainersFilter filter) {

        int totalDaysInMonth = LocalDate.now().lengthOfMonth();
        int daysConsumed = LocalDate.now().getDayOfMonth();

        filter.setMtdConsumedMonthDays(daysConsumed);
        filter.setMtdTotalMonthDays(totalDaysInMonth);

        /*
         * We will have to treat the case of SUM and AVG differently here.
         *
         * For SUM, we are okay to compute the G&D for currently selected date range against the same span previous period.
         * The date ranges for Current Period, Previous Period, and the same period Last Year will be generated with the
         * same number of weeks/months in each respective time span.
         *
         * For AVG, we will always have to compare the latest available week/month against whatever time span has been selected
         * to compute the G&D. The date range for Current Period is always going to be latest Week/Month while for the
         * previous period it will be whatever has been selected by the user. For the Last year, it will be user's selection
         * to corresponding dates last year.
         * */
        if(filter.getCalculationType() == CalculationType.SUM)
            transformFilterDatesForSum(filter, Boolean.FALSE);
        else if(filter.getCalculationType() == CalculationType.AVERAGE)
            transformFilterDatesForAvg(filter, Boolean.FALSE);

        List<RetailGainerAndDrainerModel> asinGainersAndDrainersResults = gainersAndDrainersRepository.
                fetchGainersAndDrainers((RetailGainersAndDrainersFilter) filter.normalize());

        if(filter.getRequiresMtd()){
            asinGainersAndDrainersResults.forEach(x ->
                x.setMtdPacing(x.getCurrentMetric() == null ? null : x.getCurrentMetric() / daysConsumed * totalDaysInMonth));
        }

        if(filter.getClientCategory() != ClientAccountCategory.PREMIUM)
            attachAspForBasic(asinGainersAndDrainersResults, filter);

        return asinGainersAndDrainersResults;
    }

    //TODO: forced to use a Transaction here due to underlying repository using a Temp table - Needs to shift to CTE
    @Override
    public List<RetailGainerAndDrainerBySegmentModel> getRetailGainersAndDrainersBySegmentation(RetailGainersAndDrainersFilter filter) {

        int daysConsumed = LocalDate.now().getDayOfMonth();
        int totalDaysInMonth = LocalDate.now().lengthOfMonth();

        filter.setMtdTotalMonthDays(totalDaysInMonth);
        filter.setMtdConsumedMonthDays(daysConsumed);

        /*
         * We will have to treat the case of SUM and AVG differently here.
         *
         * For SUM, we are okay to compute the G&D for currently selected date range against the same span previous period.
         * The date ranges for Current Period, Previous Period, and the same period Last Year will be generated with the
         * same number of weeks/months in each respective time span.
         *
         * For AVG, we will always have to compare the latest available week/month against whatever time span has been selected
         * to compute the G&D. The date range for Current Period is always going to be latest Week/Month while for the
         * previous period it will be whatever has been selected by the user. For the Last year, it will be user's selection
         * to corresponding dates last year.
         * */
        transformFilterDatesForSum(filter, Boolean.FALSE);
//        if(filter.getCalculationType() == CalculationType.SUM)
//            transformFilterDatesForSum(filter, Boolean.FALSE);
//        else if(filter.getCalculationType() == CalculationType.AVERAGE)
//            transformFilterDatesForAvg(filter, Boolean.FALSE);

        List<RetailGainerAndDrainerModel> asinGainersAndDrainersResults = transactionHandler.runInTransaction(() -> gainersAndDrainersRepository.
                fetchGainersAndDrainers((RetailGainersAndDrainersFilter) filter.normalize()));

        if(filter.getRequiresMtd()){
            asinGainersAndDrainersResults.forEach(x ->
                    x.setMtdPacing(x.getCurrentMetric() == null ? null : x.getCurrentMetric() / daysConsumed * totalDaysInMonth));
        }

        //For Basic/Hybrid clients, we will have to pull the AOP/ASP from PDP data.
        //Doing that here as a separate repository level invocation.
        if(filter.getClientCategory() != ClientAccountCategory.PREMIUM)
            attachAspForBasic(asinGainersAndDrainersResults, filter);

        List<RetailGainerAndDrainerBySegmentModel> results = new ArrayList<>();

        asinGainersAndDrainersResults.stream().collect(Collectors.groupingBy(
                RetailGainerAndDrainerModel::getSegmentationValue, LinkedHashMap::new, Collectors.toList())).
                forEach((key, value) -> {

                    List<RetailGainerAndDrainerModel> gainers = new ArrayList<>();
                    List<RetailGainerAndDrainerModel> drainers = new ArrayList<>();

                    //The gainers will always have a positive difference value. Classifying G&D based on this fact.
                    value.forEach(x -> {
                        if(x.getDifference() > 0)
                            gainers.add(x);
                        else
                            drainers.add(x);
                    });

                    gainers.sort(Comparator.comparing(RetailGainerAndDrainerModel::getDifference,
                            getNullSafeNullsFirstComparator(Double::compareTo)).reversed());

                    drainers.sort(Comparator.comparing(RetailGainerAndDrainerModel::getDifference,
                            getNullSafeNullsLastComparator(Double::compareTo)));

                    results.add(new RetailGainerAndDrainerBySegmentModel(key, gainers, drainers));
                });

        results.sort(Comparator.comparing(RetailGainerAndDrainerBySegmentModel::getSegmentationValue,
                getNullSafeNullsLastComparator(String::compareTo)));

        return results;
    }

    private void attachAspForBasic(List<RetailGainerAndDrainerModel> asinGainersAndDrainers, RetailGainersAndDrainersFilter filter){

        List<Long> distinctAsins = asinGainersAndDrainers.stream().map(RetailGainerAndDrainerModel::getAsinId).
                distinct().collect(Collectors.toList());

        if(!distinctAsins.isEmpty()){

            List<BasicAspModel> basicAspModels = gainersAndDrainersRepository.fetchAspForBasicByAsinIds(distinctAsins, filter);

            asinGainersAndDrainers.forEach(x -> {
                x.setCurrentAsp(basicAspModels.stream().filter(f -> f.getAsinId().equals(x.getAsinId()) && f.getSpan().equals("CURRENT")).
                        findFirst().map(BasicAspModel::getAverageSellingPrice).orElse(null));
                x.setPreviousAsp(basicAspModels.stream().filter(f -> f.getAsinId().equals(x.getAsinId()) && f.getSpan().equals("PREVIOUS")).
                        findFirst().map(BasicAspModel::getAverageSellingPrice).orElse(null));
                x.setLastAsp(basicAspModels.stream().filter(f -> f.getAsinId().equals(x.getAsinId()) && f.getSpan().equals("LAST")).
                        findFirst().map(BasicAspModel::getAverageSellingPrice).orElse(null));
            });
        }
    }
}