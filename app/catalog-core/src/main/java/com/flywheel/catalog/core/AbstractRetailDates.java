package com.flywheel.catalog.core;

import com.flywheel.commons.datatype.Interval;
import com.flywheel.commons.filter.RetailDashboardsFilter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;

/**
 * @author akhawar
 *
 * This Abstract class is supposed to have the shared date manipulation logic in place for the Retail side dashboards.
 * The Retail side dashboards typically require a YOY, VS Previous Period, WOW, MOM, etc. comparison and we apply the
 * dates for query spans here.
 * */
abstract class AbstractRetailDates {

    /**
     * The method returns a normalized java.time.LocalDate Object with respect to provided Interval for
     * the passed dateToNormalize. We always want the WEEKLY intervals to have a Sunday start. For the MONTHLY interval,
     * we would require to normalize the date to the start of month.
     *
     * @param dateToNormalize
     * @param interval
     *
     * @return date
     * */
    LocalDate getNormalizedStartDate(String dateToNormalize, Interval interval){
        LocalDate date = LocalDate.parse(dateToNormalize, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return interval == Interval.WEEKLY ? date.with(WeekFields.SUNDAY_START.dayOfWeek(), 1L) :
               interval == Interval.MONTHLY ? date.withDayOfMonth(1) :
               interval == Interval.DAILY ? date : interval == Interval.HOURLY ? date : LocalDate.now();
    }

    /**
     * The method returns a normalized java.time.LocalDate Object with respect to provided Interval for
     * the passed dateToNormalize. We always want the WEEKLY intervals to have a Saturday end. For the MONTHLY interval,
     * we would require to normalize the date to the end of month.
     *
     * @param dateToNormalize
     * @param interval
     *
     * @return date
     * */
    LocalDate getNormalizedEndDate(String dateToNormalize, Interval interval) {
        LocalDate date = LocalDate.parse(dateToNormalize, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return interval == Interval.WEEKLY ? date.with(WeekFields.SUNDAY_START.dayOfWeek(), 7L) :
               interval == Interval.MONTHLY ? date.withDayOfMonth(date.lengthOfMonth()) :
               interval == Interval.DAILY ? date : interval == Interval.HOURLY ? date : LocalDate.now();
    }

    /**
     * This method is going to set the correct date ranges for current, previous, and last year based on what
     * is needed for AVG level comparison.
     *
     * We will always be considering the current span to be either latest week or latest month. The previous span
     * could be whatever has been selected by a user and last span would correspond to the same dates last year.
     *
     * Flag shouldMergeCurrentAndPriorSpans when true would set the startDate to the previousPeriodStartDate. This is
     * useful for the cases where we want to pull all the dates in one go that start from the previous period and end at
     * the current period's end date.
     *
     * The method will only be manipulating properties within the passed filter reference.
     *
     * @param filter
     * @param shouldMergeCurrentAndPriorSpans
     *
     */
    void transformFilterDatesForAvg(RetailDashboardsFilter filter, boolean shouldMergeCurrentAndPriorSpans) {

        LocalDate startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval());
        LocalDate endDate = getNormalizedEndDate(filter.getEndDate(), filter.getInterval());

		String maxDateKey = filter.getInterval() == Interval.MONTHLY ? filter.getMaxMonthlyDate()
				: filter.getInterval() == Interval.WEEKLY ? filter.getMaxWeeklyDate() : filter.getMaxDailyDate();
        LocalDate latestMonthOrWeekStart = getNormalizedStartDate(maxDateKey, filter.getInterval());
        boolean isLastMonthOrWeekInclusive = !latestMonthOrWeekStart.isBefore(startDate) && !latestMonthOrWeekStart.isAfter(endDate);

        LocalDate previousPeriodStartDate = null;
        LocalDate lastYearStartDate;
        LocalDate lastYearEndDate;

        switch (filter.getInterval()) {

            case WEEKLY:

                WeekFields weekFields = WeekFields.of(DayOfWeek.SUNDAY, 4);

                //We need to ensure that we do not include the latest available week in the date range.
                //If it is inclusive, we will implicitly shift the date range to week prior to that week.
                previousPeriodStartDate = isLastMonthOrWeekInclusive ?
                        startDate.with(weekFields.dayOfWeek(), 1L).minusWeeks(1L) : startDate;

                int currentStartWeek = previousPeriodStartDate.get(weekFields.weekOfWeekBasedYear());

                lastYearStartDate = LocalDate.of(previousPeriodStartDate.getYear(),
                        previousPeriodStartDate.getMonth().getValue(), previousPeriodStartDate.getDayOfMonth());

                //Computing the same range last year based on the week number.
                //We need to figure out the correct dates for last year based on the same week number last year.
                do{
                    lastYearStartDate = lastYearStartDate.minusWeeks(1);
                    if (startDate.get(weekFields.weekOfWeekBasedYear()) == 53
                            && lastYearStartDate.get(weekFields.weekOfWeekBasedYear()) == 1) {
                        lastYearStartDate = lastYearStartDate.minusWeeks(1);
                        break;
                    }
                } while(lastYearStartDate.get(weekFields.weekOfWeekBasedYear()) != currentStartWeek);

                lastYearEndDate = lastYearStartDate.plusDays(ChronoUnit.DAYS.between(startDate, endDate));

                filter.setLastYearStartDate(lastYearStartDate.toString());
                filter.setLastYearEndDate(lastYearEndDate.toString());

                filter.setPreviousPeriodStartDate(previousPeriodStartDate.toString());

                //We need to ensure that we do not include the latest available week in the date range.
                //If it is inclusive, we will implicitly shift the date range to week prior to that week.
                filter.setPreviousPeriodEndDate(isLastMonthOrWeekInclusive ? endDate.minusWeeks(1L).toString() : endDate.toString());

                break;

            case MONTHLY:

                //We need to ensure that we do not include the latest available month in the date range.
                //If it is inclusive, we will implicitly shift the date range to month prior to that month.
                previousPeriodStartDate = isLastMonthOrWeekInclusive ? startDate.minusMonths(1L).withDayOfMonth(1) : startDate;

                lastYearStartDate = previousPeriodStartDate.minusYears(1);

                //We need to ensure that we do not include the latest available month in the date range.
                //If it is inclusive, we will implicitly shift the date range to month prior to that month.
                lastYearEndDate = isLastMonthOrWeekInclusive ?
                        endDate.minusMonths(1L).withDayOfMonth(1).minusYears(1) : endDate.withDayOfMonth(1).minusYears(1L);

                lastYearEndDate = lastYearEndDate.withDayOfMonth(lastYearEndDate.lengthOfMonth());

                filter.setPreviousPeriodEndDate(isLastMonthOrWeekInclusive ? endDate.minusMonths(1L).toString() : endDate.toString());
                filter.setPreviousPeriodStartDate(previousPeriodStartDate.toString());
                filter.setLastYearStartDate(lastYearStartDate.toString());
                filter.setLastYearEndDate(lastYearEndDate.toString());

                break;
            
            case DAILY:

                //We need to ensure that we do not include the latest available week in the date range.
                //If it is inclusive, we will implicitly shift the date range to week prior to that week.
                previousPeriodStartDate = isLastMonthOrWeekInclusive ?
                        startDate.minusDays(1L) : startDate;

                lastYearStartDate = previousPeriodStartDate.minusYears(1);

                //We need to ensure that we do not include the latest available month in the date range.
                //If it is inclusive, we will implicitly shift the date range to month prior to that month.
                lastYearEndDate = isLastMonthOrWeekInclusive ?
                        endDate.minusDays(1L).minusYears(1) : endDate.minusYears(1L);

                filter.setPreviousPeriodEndDate(isLastMonthOrWeekInclusive ? endDate.minusDays(1L).toString() : endDate.toString());
                filter.setPreviousPeriodStartDate(previousPeriodStartDate.toString());
                filter.setLastYearStartDate(lastYearStartDate.toString());
                filter.setLastYearEndDate(lastYearEndDate.toString());

                break;    

            default:
                break;

        }

        if(shouldMergeCurrentAndPriorSpans ){
            //Manipulating the start date to shift to the start of the prior period.
            assert previousPeriodStartDate != null;
            filter.setStartDate(previousPeriodStartDate.toString());
            filter.setEndDate(getNormalizedEndDate(maxDateKey, filter.getInterval()).toString());
        } else {
            //Manipulating the start/end dates here to only reflect the max available week/month
            filter.setStartDate(getNormalizedStartDate(maxDateKey, filter.getInterval()).toString());
            filter.setEndDate(getNormalizedEndDate(maxDateKey, filter.getInterval()).toString());
        }
    }

    /**
     * This method is going to set the correct date ranges for current, previous, and last year based on what
     * is needed for SUM level comparison.
     *
     * We will always be considering the current span to be whatever a user has selected. The previous span
     * is going to be the same span prior to startDate and last span would correspond to the same dates last year.
     *
     * Required Parameters include RetailDashboardsFilter and the flag shouldMergeCurrentAndPriorSpans.
     *
     * Flag shouldMergeCurrentAndPriorSpans when true would set the startDate to the previousPeriodStartDate. This is
     * useful for the cases where we want to pull all the dates in one go that start from the previous period and end at
     * the current period's end date.
     *
     * The method will only be manipulating properties within the passed filter reference.
     *
     * @param filter
     * @param shouldMergeCurrentAndPriorSpans
     */
    void transformFilterDatesForSum(RetailDashboardsFilter filter, boolean shouldMergeCurrentAndPriorSpans){

        LocalDate startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval());
        LocalDate endDate = getNormalizedEndDate(filter.getEndDate(), filter.getInterval());
        LocalDate previousPeriodStartDate = null;
        LocalDate lastYearStartDate;
        LocalDate lastYearEndDate;

        switch (filter.getInterval()) {

            case WEEKLY:

                int weekSpan = (int) (ChronoUnit.DAYS.between(startDate, endDate) + 1) / 7;

                WeekFields weekFields = WeekFields.of(DayOfWeek.SUNDAY, 4);

                previousPeriodStartDate = startDate.with(weekFields.dayOfWeek(), 1L).minusWeeks(weekSpan);

                int currentStartWeek = startDate.with(weekFields.dayOfWeek(), 1L).get(weekFields.weekOfWeekBasedYear());

                lastYearStartDate = LocalDate.of(startDate.getYear(), startDate.getMonth().getValue(), startDate.getDayOfMonth());

                //Computing the same range last year based on the week number.
                //We need to figure out the correct dates for last year based on the same week number last year.
                do{
                    lastYearStartDate = lastYearStartDate.minusWeeks(1);
                    if (startDate.get(weekFields.weekOfWeekBasedYear()) == 53
                            && lastYearStartDate.get(weekFields.weekOfWeekBasedYear()) == 1) {
                        lastYearStartDate = lastYearStartDate.minusWeeks(1);
                        break;
                    }
                } while(lastYearStartDate.get(weekFields.weekOfWeekBasedYear()) != currentStartWeek);

                lastYearEndDate = lastYearStartDate.plusDays(ChronoUnit.DAYS.between(startDate, endDate));

                filter.setLastYearStartDate(lastYearStartDate.toString());
                filter.setLastYearEndDate(lastYearEndDate.toString());

                filter.setPreviousPeriodStartDate(previousPeriodStartDate.toString());
                filter.setPreviousPeriodEndDate(startDate.minusDays(1L).toString());

                break;

            case MONTHLY:

                if(filter.getRequiresMtd()){

                    startDate = LocalDate.of(LocalDate.now().getYear(), LocalDate.now().getMonthValue(), 1);
                    endDate = LocalDate.of(LocalDate.now().getYear(), LocalDate.now().getMonthValue(), LocalDate.now().getDayOfMonth());

                    previousPeriodStartDate = startDate.minusMonths(1).withDayOfMonth(1);
                    lastYearStartDate = startDate.withDayOfMonth(1).minusYears(1);
                    lastYearEndDate = LocalDate.of(lastYearStartDate.getYear(), lastYearStartDate.getMonthValue(), lastYearStartDate.lengthOfMonth());

                    filter.setPreviousPeriodEndDate(startDate.minusDays(1L).toString());
                    filter.setPreviousPeriodStartDate(previousPeriodStartDate.toString());
                    filter.setLastYearStartDate(lastYearStartDate.toString());
                    filter.setLastYearEndDate(lastYearEndDate.toString());
                }
                else{

                    int monthSpan = (int) ChronoUnit.MONTHS.between(startDate, endDate) + 1;
                    previousPeriodStartDate = startDate.minusMonths(monthSpan).withDayOfMonth(1);

                    lastYearStartDate = startDate.withDayOfMonth(1).minusYears(1);
                    lastYearEndDate = endDate.withDayOfMonth(1).minusYears(1);
                    lastYearEndDate = lastYearEndDate.withDayOfMonth(lastYearEndDate.lengthOfMonth());

                    filter.setPreviousPeriodEndDate(startDate.minusDays(1L).toString());
                    filter.setPreviousPeriodStartDate(previousPeriodStartDate.toString());
                    filter.setLastYearStartDate(lastYearStartDate.toString());
                    filter.setLastYearEndDate(lastYearEndDate.toString());
                }

                break;
                
            case DAILY:

            case HOURLY:

                int dailySpan = (int) (ChronoUnit.DAYS.between(startDate, endDate));

                previousPeriodStartDate = startDate.minusDays(dailySpan + 1L);

                lastYearStartDate = startDate.minusYears(1L);
                lastYearEndDate = endDate.minusYears(1L);

                filter.setLastYearStartDate(lastYearStartDate.toString());
                filter.setLastYearEndDate(lastYearEndDate.toString());

                filter.setPreviousPeriodStartDate(previousPeriodStartDate.toString());
                filter.setPreviousPeriodEndDate(startDate.minusDays(1L).toString());

                break;

            default:
                break;

        }

        if(shouldMergeCurrentAndPriorSpans){
            assert previousPeriodStartDate != null;
            filter.setStartDate(previousPeriodStartDate.toString());
            filter.setEndDate(endDate.toString());
        } else {
            filter.setStartDate(startDate.toString());
            filter.setEndDate(endDate.toString());
        }
    }

}
