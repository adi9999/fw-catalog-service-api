package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.clipper.*;
import com.flywheel.catalog.api.repository.ClipperRepository;
import com.flywheel.commons.datatype.Interval;
import com.flywheel.commons.filter.ClipperFilter;
import com.flywheel.commons.filter.TypeValueByNameFilter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @author nauzeb.akhtar
 */

@Repository
public class ClipperRepositoryImpl implements ClipperRepository {

    @Autowired
    @Qualifier("redshiftJdbcTemplate")
    private JdbcTemplate redshiftTemplate;

    @Autowired
    @Qualifier("mysqlJdbcTemplatePrimary")
    private JdbcTemplate mysqlJdbcTemplatePrimary;

    @Autowired
    @Qualifier("redshiftJdbcNamedTemplate")
    private NamedParameterJdbcTemplate redshiftNamedParameterJdbcTemplate;

    @Autowired
    @Qualifier("mysqlJdbcNamedTemplatePrimary")
    private NamedParameterJdbcTemplate mysqlNamedJdbcTemplate;

    @Autowired
    @Qualifier("mysqlJdbcNamedTemplateReplica")
    private NamedParameterJdbcTemplate mysqlJdbcNamedTemplateReplica;


    /*  @Override
    public ClipperTopGridModel getTopGridData(ClipperFilter filter) {

        String query = StringUtils.EMPTY;

        switch (filter.getRequireMetric()){
            case "totalActiveRbsCases":
                query = generateTotalActiveRbsCasesQuery(filter);
                break;
            case "correctnessOfCatalog":
                query = generateCorrectnessOfCatalogQuery(filter);
                break;
            case "catalogWithCaseAutomation":
                query = generateCatalogWithCaseAutomationQuery(filter);
                break;
            case "productDetailsFilledIn":
                query = generateProductDetailsFilledInQuery(filter);
                break;
            case "lastSubmittedDate":
                query = generateLastSubmittedDateQuery(filter);
                break;

        }
        List<Map<String, Object>> results = redshiftTemplate.queryForList(query);
        final List<ClipperTopGridModel> dataModels = new ArrayList<>();
        results.forEach(row -> dataModels.add(ClipperTopGridModel.build(row)));

        return dataModels.size()>0 ? dataModels.get(0) : null;
    }
*/
    @Override
    public ClipperTimeGraphTopGridModel getTimeGraphTopGridData(ClipperFilter filter) {

        transformFilterDates(filter);
        ClipperTimeGraphTopGridModel clipperTimeGraphTopGridModel = new ClipperTimeGraphTopGridModel();

        getTotalCasesData(filter, clipperTimeGraphTopGridModel);

        if(clipperTimeGraphTopGridModel.getTotalAutomatedCases() !=null) {
            int estimatedTime = Math.round((clipperTimeGraphTopGridModel.getTotalAutomatedCases() * 2) / 60f);
            clipperTimeGraphTopGridModel.setTimeSaved(Long.valueOf(estimatedTime));

            if (clipperTimeGraphTopGridModel.getAutomatedCasesCountPP() != null) {
                int estimatedPreviousTime = Math.round((clipperTimeGraphTopGridModel.getAutomatedCasesCountPP() * 2) / 60f);
                if(estimatedPreviousTime !=0) {
                    Double previousPeriodPercentage = (clipperTimeGraphTopGridModel.getTimeSaved() - estimatedPreviousTime) * 100D / estimatedPreviousTime;
                    clipperTimeGraphTopGridModel.setTimeSavedPreviousPeriod(previousPeriodPercentage);
                }
            }
        }

        getConversionRateData(filter, clipperTimeGraphTopGridModel);

        return clipperTimeGraphTopGridModel;
    }

    public void getTotalCasesData(ClipperFilter filter, ClipperTimeGraphTopGridModel model)
    {
        var queryAndArgs = generateTotalCasesQuery(filter);
        String totalCasesQuery = queryAndArgs.getLeft();


        final List<ClipperTimeGraphTopGridModel> dataModels =  redshiftNamedParameterJdbcTemplate.queryForList(totalCasesQuery, queryAndArgs.getRight()).stream().
                map(x -> ClipperTimeGraphTopGridModel.build(x)).collect(Collectors.toList());

        model.setTotalAutomatedCases(dataModels.get(0).getTotalAutomatedCases());
        model.setAutomatedCasesCountPP(dataModels.get(0).getAutomatedCasesCountPP());
        model.setAutomatedCasePreviousPeriod(dataModels.get(0).getAutomatedCasePreviousPeriod());
    }

    public void getConversionRateData(ClipperFilter filter, ClipperTimeGraphTopGridModel model)
    {
        var queryAndArgs =generateConversionRateQuery(filter);
        String conversionRateQuery =    queryAndArgs.getLeft();

        final List<ClipperTimeGraphTopGridModel> dataModels =  redshiftNamedParameterJdbcTemplate.queryForList(conversionRateQuery, queryAndArgs.getRight()).stream().
                map(x -> ClipperTimeGraphTopGridModel.build(x)).collect(Collectors.toList());

        model.setConversionRate(dataModels.get(0).getConversionRate());
        model.setConversionRatePreviousPeriod(dataModels.get(0).getConversionRatePreviousPeriod());
    }


    public void transformFilterDates(ClipperFilter filter){

        LocalDate startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval());
        LocalDate endDate = getNormalizedEndDate(filter.getEndDate(), filter.getInterval());
        LocalDate previousStartDate = null;
        LocalDate previousEndDate = null;

        switch (filter.getInterval()) {

            case WEEKLY:

                int weekSpan = (int) (ChronoUnit.DAYS.between(startDate, endDate) + 1) / 7;

                WeekFields weekFields = WeekFields.of(DayOfWeek.SUNDAY, 4);

                previousStartDate = startDate.with(weekFields.dayOfWeek(), 1L).minusWeeks(weekSpan);

                filter.setPreviousPeriodStartDate(previousStartDate.toString());
                filter.setPreviousPeriodEndDate(startDate.minusDays(1L).toString());

                break;

            case MONTHLY:

                int monthSpan = (int) ChronoUnit.MONTHS.between(startDate, endDate) + 1;
                previousStartDate = startDate.minusMonths(monthSpan).withDayOfMonth(1);

                filter.setPreviousPeriodStartDate(startDate.minusDays(1L).toString());
                filter.setPreviousPeriodEndDate(previousStartDate.toString());

                break;

            case DAILY:

                int dailySpan = (int) (ChronoUnit.DAYS.between(startDate, endDate));

                previousStartDate = startDate.minusDays(dailySpan + 1L);

                filter.setPreviousPeriodStartDate(previousStartDate.toString());
                filter.setPreviousPeriodEndDate(startDate.minusDays(1L).toString());

                break;

            default:
                break;

        }
    }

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
                        interval == Interval.DAILY ? date : LocalDate.now();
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
                        interval == Interval.DAILY ? date : LocalDate.now();
    }
    @Override
    public List<ClipperCaseLogModel> getCaseLogData(ClipperFilter filter) {
        var queryAndArgs = getCaseLogQuery(filter);
        String query = queryAndArgs.getLeft();
        final List<ClipperCaseLogModel> dataModels =  redshiftNamedParameterJdbcTemplate.queryForList(query, queryAndArgs.getRight()).stream().
                map(x -> ClipperCaseLogModel.build(x)).collect(Collectors.toList());

        return dataModels.size()>0 ? dataModels : null;
    }


   /* private String generateTotalActiveRbsCasesQuery(ClipperFilter filter) {
        String query = "select count(tclda.id) as totalactiveRBScases\n" +
                "from ams.t_case_language_detail_asin tclda\n" +
                "         join ams.t_case_language_detail tcld on tclda.t_case_language_detail_id = tcld.id\n" +
                "         join ams.t_automated_cases tac on tclda.asin_id = tac.asin_id and tcld.case_type_id = tac.case_type_id\n" +
                "         JOIN fw.populate_asin_segmentation_daily pasd\n" +
                "              on pasd.asin_id = tclda.asin_id and tcld.business_unit_id = pasd.business_unit_id %s %s\n" +
                "where tcld.business_unit_id = %s\n" +
                "  and tac.is_active = 1\n" +
                "  and tac.is_deleted = 'N'\n" +
                "  and tclda.status = 'Submitted' %s %s \n" +
                "  and CAST(tac.created_on as Date) between '%s' and '%s' %s\n";

        String profitabilityJoin = filter.getProfitability() != null ? " JOIN ams.t_product_details TPD ON TPD.asin_id = tclda.asin_id" : StringUtils.EMPTY;
        String profitabilityFilter = filter.getProfitability() != null ? String.format(" AND LOWER(TPD.profitability) IN (%s) ", StringUtils.join(filter.getProfitability().stream().map(x -> String.format("'%s'", x.toLowerCase())).collect(Collectors.toList()), ",")) : StringUtils.EMPTY;

        boolean shouldOmitObsoleteAsins = true;
        for (int i =0 ; i < filter.getSegmentationFilters().size();i++){
            if(filter.getSegmentationFilters().get(i).getSegmentationType().toLowerCase().equals("exclude from reporting")){
                shouldOmitObsoleteAsins = false;
                filter.getSegmentationFilters().remove(i);
            }
        }

        String obsoleteAsinOmissionSql = " AND pasd.fwcustomasinmetadata7 IS NULL";

        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();

        query = String.format(query,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId().get(0), filter.getSegmentationFilters(),"tclda") : StringUtils.EMPTY,
                filter.getBusinessUnitId().get(0),
                requiresAsinFilter ? String.format(" AND tclda.asin_id IN (%s)", filter.getAsinIds().stream().map(Object::toString).collect(Collectors.joining(","))) : StringUtils.EMPTY,
                profitabilityFilter, filter.getStartDate(), filter.getEndDate(),
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY);
                return query;
    }

    private String generateCorrectnessOfCatalogQuery(ClipperFilter filter) {

        String query = "WITH scraped AS\n" +
                "         (\n" +
                "             SELECT business_unit_id, \n asin_id,\n" +
                "                   MAX(VarViolationScrapeCount) + MAX(Violation3PScrapeCount) + MAX(TitleScrapeCount) " +
                "                   + MAX(DescScrapeCount) + MAX(BulletsScrapeCount) scraped_stats\n" +
                "             FROM (\n" +
                "                      SELECT business_unit_id,\n"+
                "                      asin_id,\n" +
                "                             CASE WHEN case_type_id = 94 THEN scrape_count ELSE 0 END  AS VarViolationScrapeCount,\n" +
                "                             CASE WHEN case_type_id = 109 THEN scrape_count ELSE 0 END AS Violation3PScrapeCount,\n" +
                "                             CASE WHEN case_type_id = 104 THEN scrape_count ELSE 0 END AS TitleScrapeCount,\n" +
                "                             CASE WHEN case_type_id = 105 THEN scrape_count ELSE 0 END AS DescScrapeCount,\n" +
                "                             CASE WHEN case_type_id = 106 THEN scrape_count ELSE 0 END AS BulletsScrapeCount\n" +
                "                      FROM (\n" +
                "                               SELECT case_type_id,\n" +
                "                                      asin_id,\n" +
                "                                      business_unit_id,\n" +
                "                                      SUM(scrape_count) AS scrape_count\n" +
                "                               FROM ams.rbs_kpis_scrape_daily rksd\n" +
                "                                        INNER JOIN\n" +
                "                                    ams.dimdate dd\n" +
                "                                    ON\n" +
                "                                        rksd.date_key = dd.fulldate\n" +
                "                               where rksd.business_unit_id = %s %s\n" +
                "                               and rksd.date_key between '%s' and '%s'\n" +
                "                               GROUP BY rksd.business_unit_id, rksd.asin_id\n" +
                "                                      , case_type_id) scrape_count_data\n" +
                "                      GROUP BY case_type_id,\n" +
                "                               business_unit_id,\n" +
                "                               asin_id,\n" +
                "                               scrape_count) scrape_count_data\n" +
                "             GROUP BY business_unit_id, asin_id\n" +
                "         )\n" +
                ",kpi_daily_stats\n" +
                " AS\n" +
                " (\n" +
                " SELECT\n" +
                "          rkw.BUSINESS_UNIT_ID,asin_id ," +
                " sum(CORRECT_VARIATION_COUNT+correct_3pviolation_count+correct_title_count+correct_featurebullets_count+correct_description_count) kpi_stats\n" +
                " FROM\n" +
                "          ams.rbs_kpis_daily rkw %s %s\n" +
                " WHERE rkw.business_unit_id = %s  %s %s\n" +
                "  and rkw.date_key  between '%s' and '%s'\n" +
                " GROUP BY\t\n" +
                "          rkw.BUSINESS_UNIT_ID,asin_id\t\n" +
                " )" +
                " SELECT rkw.BUSINESS_UNIT_ID,round((sum(kpi_stats)/NULLIF(sum(scraped_stats),0) :: numeric(18, 2) * 100), 2) as correctnessOfSite \n" +
                " from kpi_daily_stats rkw\n" +
                "         LEFT JOIN\n" +
                "     scraped s\n" +
                "     ON\n" +
                "         s.business_unit_id = rkw.BUSINESS_UNIT_ID \n" +
                "         AND s.asin_id = rkw.asin_id \n" +
                "    join fw.populate_asin_segmentation_daily pasd on pasd.asin_id = rkw.asin_id\n" +
                " %s \n" +
                " group by rkw.BUSINESS_UNIT_ID";

        String profitabilityJoin = filter.getProfitability() != null ? " JOIN ams.t_product_details TPD ON TPD.asin_id = rkw.asin_id" : StringUtils.EMPTY;
        String profitabilityFilter = filter.getProfitability() != null ? String.format(" AND LOWER(TPD.profitability) IN (%s) ", StringUtils.join(filter.getProfitability().stream().map(x -> String.format("'%s'", x.toLowerCase())).collect(Collectors.toList()), ",")) : StringUtils.EMPTY;

        boolean shouldOmitObsoleteAsins = true;
        for (int i =0 ; i < filter.getSegmentationFilters().size();i++){
            if(filter.getSegmentationFilters().get(i).getSegmentationType().toLowerCase().equals("exclude from reporting")){
                shouldOmitObsoleteAsins = false;
                filter.getSegmentationFilters().remove(i);
            }
        }

        String obsoleteAsinOmissionSql = " where pasd.fwcustomasinmetadata7 IS NULL";

        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();


        query = String.format(query, filter.getBusinessUnitId().get(0),
                requiresAsinFilter ? String.format(" AND rksd.asin_id IN (%s)", filter.getAsinIds().stream().map(Object::toString).collect(Collectors.joining(","))) : StringUtils.EMPTY,
                filter.getStartDate(), filter.getEndDate(),
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId().get(0), filter.getSegmentationFilters(),"rkw") : StringUtils.EMPTY,
                filter.getBusinessUnitId().get(0),
                requiresAsinFilter ? String.format(" AND rkw.asin_id IN (%s)", filter.getAsinIds().stream().map(Object::toString).collect(Collectors.joining(","))) : StringUtils.EMPTY,
                profitabilityFilter, filter.getStartDate(), filter.getEndDate(),
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY
        );
        return query;
    }

    private String generateCatalogWithCaseAutomationQuery(ClipperFilter filter) {
        String query = "select round(((count(distinct tac.asin_id):: Numeric(18, 2)  / nullif(count(distinct pasd.asin_id),0) :: Numeric(18, 2)) * 100) , 2) percentageOfCatalog\n" +
                "from fw.populate_asin_segmentation_daily pasd\n" +
                "         left join ams.t_automated_cases tac\n" +
                "                   on pasd.asin_id = tac.asin_id and tac.is_active = 1\n" +
                "                       and tac.is_deleted = 'N' %s %s\n" +
                "where pasd.business_unit_id = %s %s %s %s";

        String profitabilityJoin = filter.getProfitability() != null ? " JOIN ams.t_product_details TPD ON TPD.asin_id = pasd.asin_id" : StringUtils.EMPTY;
        String profitabilityFilter = filter.getProfitability() != null ? String.format(" AND LOWER(TPD.profitability) IN (%s) ", StringUtils.join(filter.getProfitability().stream().map(x -> String.format("'%s'", x.toLowerCase())).collect(Collectors.toList()), ",")) : StringUtils.EMPTY;

        boolean shouldOmitObsoleteAsins = true;
        for (int i =0 ; i < filter.getSegmentationFilters().size();i++){
            if(filter.getSegmentationFilters().get(i).getSegmentationType().toLowerCase().equals("exclude from reporting")){
                shouldOmitObsoleteAsins = false;
                filter.getSegmentationFilters().remove(i);
            }
        }

        String obsoleteAsinOmissionSql = " AND pasd.fwcustomasinmetadata7 IS NULL";

        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();

        query = String.format(query,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId().get(0), filter.getSegmentationFilters(),"pasd") : StringUtils.EMPTY,
                filter.getBusinessUnitId().get(0),
                requiresAsinFilter ? String.format(" AND pasd.asin_id IN (%s)", filter.getAsinIds().stream().map(Object::toString).collect(Collectors.joining(","))) : StringUtils.EMPTY,
                profitabilityFilter,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY);
        return query;
    }

    private String generateProductDetailsFilledInQuery(ClipperFilter filter) {
        String query = "SELECT count(distinct pasd.asin_id) * 15                                                totalAsins,\n" +
                "       cast(sum(CASE WHEN product_title <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN bullet_1 <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN bullet_2 <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN bullet_3 <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN bullet_4 <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN bullet_5 <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN description <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN color <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN size <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN style <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN flavor <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN scent <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN variation_group <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN variated_by <> '' THEN 1 ELSE 0 END) +\n" +
                "            sum(CASE WHEN variated_asins <> '' THEN 1 ELSE 0 END) as decimal(18, 6)) as nullValuesCount,\n" +
                "       round(nullValuesCount / NULLIF(totalAsins,0) * 100, 2)                                     productsFilledIn\n" +
                "\n" +
                "FROM fw.populate_asin_segmentation_daily pasd\n" +
                "         left join ams.t_product_details tpd\n" +
                "                   on tpd.asin_id = pasd.asin_id %s\n" +
                "where business_unit_id = %s %s %s %s";

        String profitabilityFilter = filter.getProfitability() != null ? String.format(" AND LOWER(TPD.profitability) IN (%s) ", StringUtils.join(filter.getProfitability().stream().map(x -> String.format("'%s'", x.toLowerCase())).collect(Collectors.toList()), ",")) : StringUtils.EMPTY;

        boolean shouldOmitObsoleteAsins = true;
        for (int i =0 ; i < filter.getSegmentationFilters().size();i++){
            if(filter.getSegmentationFilters().get(i).getSegmentationType().toLowerCase().equals("exclude from reporting")){
                shouldOmitObsoleteAsins = false;
                filter.getSegmentationFilters().remove(i);
            }
        }

        String obsoleteAsinOmissionSql = " AND pasd.fwcustomasinmetadata7 IS NULL";

        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();


        query = String.format(query,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId().get(0), filter.getSegmentationFilters(),"tpd") : StringUtils.EMPTY,
                filter.getBusinessUnitId().get(0),
                requiresAsinFilter ? String.format(" AND tpd.asin_id IN (%s)", filter.getAsinIds().stream().map(Object::toString).collect(Collectors.joining(","))) : StringUtils.EMPTY,
                profitabilityFilter,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY);
        return query;

    }

    private String generateLastSubmittedDateQuery(ClipperFilter filter) {
        String query = "select CAST(max(tac.last_submitted_time) as date) lastSubmittedTime\n" +
                "from ams.t_case_language_detail_asin tclda\n" +
                "         join ams.t_case_language_detail tcld on tclda.t_case_language_detail_id = tcld.id\n" +
                "         join ams.t_automated_cases tac on tclda.asin_id = tac.asin_id and tcld.case_type_id = tac.case_type_id %s %s\n" +
                "    join fw.populate_asin_segmentation_daily pasd on pasd.asin_id = tac.asin_id\n" +
                "where tcld.business_unit_id = %s\n" +
                "  and tac.is_active = 1\n" +
                "  and tac.is_deleted = 'N'\n" +
                "  and tclda.status = 'Submitted' %s %s %s";

        String profitabilityJoin = filter.getProfitability() != null ? " JOIN ams.t_product_details TPD ON TPD.asin_id = tclda.asin_id" : StringUtils.EMPTY;

        String profitabilityFilter = filter.getProfitability() != null ? String.format(" AND LOWER(TPD.profitability) IN (%s) ", StringUtils.join(filter.getProfitability().stream().map(x -> String.format("'%s'", x.toLowerCase())).collect(Collectors.toList()), ",")) : StringUtils.EMPTY;
        boolean shouldOmitObsoleteAsins = true;
        for (int i =0 ; i < filter.getSegmentationFilters().size();i++){
            if(filter.getSegmentationFilters().get(i).getSegmentationType().toLowerCase().equals("exclude from reporting")){
                shouldOmitObsoleteAsins = false;
                filter.getSegmentationFilters().remove(i);
            }
        }

        String obsoleteAsinOmissionSql = " AND pasd.fwcustomasinmetadata7 IS NULL";

        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();


        query = String.format(query,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId().get(0), filter.getSegmentationFilters(), "tclda") : StringUtils.EMPTY,
                filter.getBusinessUnitId().get(0),
                requiresAsinFilter ? String.format(" AND tclda.asin_id IN (%s)", filter.getAsinIds().stream().map(Object::toString).collect(Collectors.joining(","))) : StringUtils.EMPTY,
                profitabilityFilter,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY);
        return query;
    }
*/
    @Override
    public List<ClipperGraphModel> getClipperGraph(ClipperFilter filter) {

        var queryAndArgs = getCorrectnessOnSiteGraphQuery(filter);
        final String query = queryAndArgs.getLeft();


        final List<ClipperGraphModel> list =  redshiftNamedParameterJdbcTemplate.queryForList(query, queryAndArgs.getRight()).stream().
                map(x -> ClipperGraphModel.build(x)).collect(Collectors.toList());

        return list;
    }

    @Override
    public List<ClipperTimeGraphModel> getClipperTimeGraph(ClipperFilter filter) {

        var queryAndArgs =  getTimeGraphQuery(filter);
        final String query = queryAndArgs.getLeft();


        final List<ClipperTimeGraphModel> list =  redshiftNamedParameterJdbcTemplate.queryForList(query, queryAndArgs.getRight()).stream().
                map(x -> ClipperTimeGraphModel.build(x)).collect(Collectors.toList());

        return list;
    }

    @Override
    public List<ClipperVariatedGraphModel> getClipperVariationGraph(ClipperFilter filter) {

        var queryAndArgs = getVariationOrAsinGraphQuery(filter);
        final String query = queryAndArgs.getLeft();

        final List<ClipperVariatedGraphModel> list =  redshiftNamedParameterJdbcTemplate.queryForList(query, queryAndArgs.getRight()).stream().
                map(x -> ClipperVariatedGraphModel.build(x)).collect(Collectors.toList());

        return list;

    }


    private Pair<String, MapSqlParameterSource> getVariationOrAsinGraphQuery(ClipperFilter filter){

        String query = "select pasd.brand, CAST(tac.created_on as date) datekey, count(tac.id) value\n" +
                "from ams.t_automated_cases tac\n" +
                "         join fw.populate_asin_segmentation_daily pasd on tac.asin_id = pasd.asin_id %s %s\n" +
                "where pasd.business_unit_id = :businessUnitId\n" +
                "  and tac.is_active = 1\n" +
                "  and tac.is_deleted = 'N'\n" +
                "  and CAST(tac.created_on as Date) between :startDate and :endDate\n" +
                "  %s\n" +
                "  and pasd.brand is not null %s %s %s \n" +
                "group by pasd.brand, CAST(tac.created_on as Date) \n" +
                "order by datekey;";

        String profitabilityJoin = filter.getProfitability() != null ? " JOIN ams.t_product_details TPD ON TPD.asin_id = tac.asin_id" : StringUtils.EMPTY;
        String profitabilityFilter = filter.getProfitability() != null ? " AND LOWER(TPD.profitability) IN (:profitability) " : StringUtils.EMPTY;

        boolean shouldOmitObsoleteAsins = true;
        for (int i =0 ; i < filter.getSegmentationFilters().size();i++){
            if(filter.getSegmentationFilters().get(i).getSegmentationType().toLowerCase().equals("exclude from reporting")){
                shouldOmitObsoleteAsins = false;
                filter.getSegmentationFilters().remove(i);
            }
        }

        String obsoleteAsinOmissionSql = " AND pasd.fwcustomasinmetadata7 IS NULL";

        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();

        String caseTypeSql = filter.getGraphType().equals("Variations Enrolled") ? " and case_type_id = 94 " : StringUtils.EMPTY;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("startDate", filter.getStartDate());
        parameters.addValue("endDate", filter.getEndDate());
        parameters.addValue("businessUnitId", filter.getBusinessUnitId().get(0));

        if(requiresAsinFilter)
            parameters.addValue("asinIds",new HashSet<Long>(filter.getAsinIds()));
        if(filter.getProfitability()!=null)
            parameters.addValue("profitability",new HashSet<String>(filter.getProfitability().stream().map(String::toLowerCase).collect(Collectors.toList())));

        final int[] aliasCounter = { 0 };

        filter.getSegmentationFilters().forEach(segmentationFilter -> {

            parameters.addValue("segmentationLabel" + aliasCounter[0],segmentationFilter.getSegmentationType());
            parameters.addValue("segmentationValue" + aliasCounter[0],new HashSet<String>(segmentationFilter.getSegmentationValues()));
            aliasCounter[0]++;
        });

        query = String.format(query,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId().get(0), filter.getSegmentationFilters(),"tac") : StringUtils.EMPTY,
                caseTypeSql,
                requiresAsinFilter ? " AND tac.asin_id IN (:asinIds)" : StringUtils.EMPTY,
                profitabilityFilter,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY);

        return Pair.of(query,parameters);
    }

    @Override
    public Pair<String, MapSqlParameterSource> getCaseLogQuery(ClipperFilter filter) {
        String query = "Select ta.id, ta.asin asin, max(ta.asin_title) asinTitle, CAST(min (tclda.created_on) AS date ) createdOn, tct.type caseType, tclda.modified_on submittedTime, \n" +
                "       b.case_id                            rbsCaseNumber,\n" +
                "       b.case_status                        caseStatus \n" +
                "   from ams.t_case_language_detail_asin tclda\n" +
                "         join ams.t_case_language_detail tcld on tclda.t_case_language_detail_id = tcld.id\n" +
                "         join ams.t_automated_cases tac\n" +
                "              on tclda.asin_id = tac.asin_id and tcld.case_type_id = tac.case_type_id and tac.is_active = 1\n" +
                "                  and tac.is_deleted = 'N'\n" +
                "         JOIN fw.populate_asin_segmentation_daily pasd\n" +
                "              on pasd.asin_id = tclda.asin_id and tcld.business_unit_id = pasd.business_unit_id\n" +
                "         join ams.t_asin ta on tclda.asin_id = ta.id and ta.is_active = 'Y' and ta.is_deleted = 'N'\n" +
                "         join ams.t_case_type tct on tcld.case_type_id = tct.id and tct.is_active = 'Y' \n" +
                "left join vc.clipper_case_logs b on tcld.subject = b.case_short_description and b.is_current = true %s %s \n" +
                "where tcld.business_unit_id = :businessUnitId %s %s %s %s\n" +
                " and CAST(tclda.created_on as Date) between :startDate and :endDate and tclda.status = 'Submitted' \n" +
                "group by ta.id, ta.asin, tct.type, b.case_id, b.case_status, tclda.modified_on;";

        String profitabilityJoin = filter.getProfitability() != null ? " JOIN ams.t_product_details TPD ON TPD.asin_id = tclda.asin_id" : StringUtils.EMPTY;
        String profitabilityFilter = filter.getProfitability() != null ? " AND LOWER(TPD.profitability) IN (:profitability) " : StringUtils.EMPTY;

        boolean shouldOmitObsoleteAsins = true;
        for (int i =0 ; i < filter.getSegmentationFilters().size();i++){
            if(filter.getSegmentationFilters().get(i).getSegmentationType().toLowerCase().equals("exclude from reporting")){
                shouldOmitObsoleteAsins = false;
                filter.getSegmentationFilters().remove(i);
            }
        }

        String obsoleteAsinOmissionSql = " AND pasd.fwcustomasinmetadata7 IS NULL";


        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();
        boolean requireAsinCheck = filter.getSearch() != null;


        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("startDate", filter.getStartDate());
        parameters.addValue("endDate", filter.getEndDate());
        parameters.addValue("businessUnitId", filter.getBusinessUnitId().get(0));
        parameters.addValue("searchId", filter.getSearch());

        if(requiresAsinFilter)
            parameters.addValue("asinIds",new HashSet<Long>(filter.getAsinIds()));
        if(filter.getProfitability()!=null)
            parameters.addValue("profitability",new HashSet<String>(filter.getProfitability().stream().map(String::toLowerCase).collect(Collectors.toList())));

        final int[] aliasCounter = { 0 };

        filter.getSegmentationFilters().forEach(segmentationFilter -> {

            parameters.addValue("segmentationLabel" + aliasCounter[0],segmentationFilter.getSegmentationType());
            parameters.addValue("segmentationValue" + aliasCounter[0],new HashSet<String>(segmentationFilter.getSegmentationValues()));
            aliasCounter[0]++;
        });


        query = String.format(query,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId().get(0), filter.getSegmentationFilters(), "tclda") : StringUtils.EMPTY,
                requiresAsinFilter ? " AND tclda.asin_id IN (:asinIds)" : StringUtils.EMPTY,
                profitabilityFilter,
                requireAsinCheck? "and ( ta.asin in (:searchId) or b.case_id in (:searchId))" : StringUtils.EMPTY,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY);

        return Pair.of(query,parameters);
    }

    public Pair<String, MapSqlParameterSource> getCorrectnessOnSiteGraphQuery(ClipperFilter filter)
    {
        String query = "WITH\n" +
                "\n" +
                "        scraped AS\n" +
                "        (\n" +
                "                SELECT\n" +
                "                        date_key                                            ,\n" +
                "                        business_unit_id                                    ,\n" +
                "                        MAX(VarViolationScrapeCount) VarViolationScrapeCount,\n" +
                "                        MAX(Violation3PScrapeCount)  Violation3PScrapeCount ,\n" +
                "                        MAX(TitleScrapeCount)        TitleScrapeCount       ,\n" +
                "                        MAX(DescScrapeCount)         DescScrapeCount        ,\n" +
                "                        MAX(BulletsScrapeCount)      BulletsScrapeCount\n" +
                "                FROM\n" +
                "                        (\n" +
                "                                SELECT\n" +
                "                                        date_key                                                                         ,\n" +
                "                                        business_unit_id                                                                   ,\n" +
                "                                        CASE WHEN case_type_id = 94 THEN scrape_count ELSE 0 END  AS VarViolationScrapeCount,\n" +
                "                                        CASE WHEN case_type_id = 109 THEN scrape_count ELSE 0 END AS Violation3PScrapeCount ,\n" +
                "                                        CASE WHEN case_type_id = 104 THEN scrape_count ELSE 0 END AS TitleScrapeCount       ,\n" +
                "                                        CASE WHEN case_type_id = 105 THEN scrape_count ELSE 0 END AS DescScrapeCount        ,\n" +
                "                                        CASE WHEN case_type_id = 106 THEN scrape_count ELSE 0 END AS BulletsScrapeCount\n" +
                "                                FROM\n" +
                "                                        (\n" +
                "                                                SELECT\n" +
                "                                                        rksd.date_key,\n" +
                "                                                        business_unit_id           ,\n" +
                "                                                        case_type_id               ,\n" +
                "                                                        SUM(scrape_count) AS scrape_count\n" +
                "                                                FROM\n" +
                "                                                        ams.rbs_kpis_scrape_daily rksd\n" +
                "                                                WHERE   rksd.business_unit_id = :businessUnitId %s\n" +
                "                                                AND     rksd.date_key       >= :startDate\n" +
                "                                                AND     rksd.date_key       <= :endDate\n" +
                "                                                GROUP BY\n" +
                "                                                        rksd.date_key,\n" +
                "                                                        case_type_id  ,\n" +
                "                                                        rksd.business_unit_id ) scrape_count_data\n" +
                "                                GROUP BY\n" +
                "                                        date_key       ,\n" +
                "                                        case_type_id    ,\n" +
                "                                        business_unit_id,\n" +
                "                                        scrape_count ) scrape_count_data\n" +
                "                GROUP BY\n" +
                "                        date_key,\n" +
                "                        business_unit_id\n" +
                "        )\n" +
                "SELECT\n" +
                "        s.date_key,\n" +
                "        rkd.BUSINESS_UNIT_ID ,\n" +
                "         ROUND((SUM(CORRECT_VARIATION_COUNT)      / NULLIF(s.VarViolationScrapeCount, 0)::NUMERIC(18, 2) * 100), 2) AS percentageCorrectVariations  ,\n" +
                "                        ROUND((SUM(CORRECT_3PVIOLATION_COUNT)    / NULLIF(s.Violation3PScrapeCount, 0)::NUMERIC(18, 2) * 100), 2)  AS percentageFreeOf3PViolation  ,\n" +
                "                        ROUND((SUM(CORRECT_TITLE_COUNT)          / NULLIF(s.TitleScrapeCount, 0)::NUMERIC(18, 2) * 100), 2)        AS percentageCorrectCases       ,\n" +
                "                        ROUND((SUM(CORRECT_FEATUREBULLETS_COUNT) / NULLIF(s.BulletsScrapeCount, 0)::NUMERIC(18, 2) * 100), 2)      AS percentageCorrectBulletsCases,\n" +
                "                        ROUND((SUM(CORRECT_DESCRIPTION_COUNT)    / NULLIF(s.DescScrapeCount, 0)::NUMERIC(18, 2) * 100), 2)         AS percentageCorrectDescriptionCases\n" +
                "FROM\n" +
                "        ams.rbs_kpis_daily rkd\n" +
                "LEFT JOIN\n" +
                "        scraped s\n" +
                "ON\n" +
                "        s.business_unit_id = rkd.BUSINESS_UNIT_ID\n" +
                "AND     s.date_key        = rkd.date_key\n" +
                "    join fw.populate_asin_segmentation_daily pasd on pasd.asin_id = rkd.asin_id %s %s\n" +
                "WHERE\n" +
                "        rkd.business_unit_id = :businessUnitId\n" +
                "AND     rkd.date_key       >= :startDate\n" +
                "AND     rkd.date_key       <= :endDate %s %s %s \n" +
                "GROUP BY\n" +
                "        s.date_key,\n" +
                "        rkd.business_unit_id     ,\n" +
                "        s.VarViolationScrapeCount,\n" +
                "        s.Violation3PScrapeCount ,\n" +
                "        s.TitleScrapeCount       ,\n" +
                "        s.DescScrapeCount        ,\n" +
                "        s.BulletsScrapeCount \n" +
                "ORDER BY s.date_key;";

        String profitabilityJoin = filter.getProfitability() != null ? " JOIN ams.t_product_details TPD ON TPD.asin_id = rkd.asin_id" : StringUtils.EMPTY;
        String profitabilityFilter = filter.getProfitability() != null ? " AND LOWER(TPD.profitability) IN (:profitability) " : StringUtils.EMPTY;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        boolean shouldOmitObsoleteAsins = true;
        for (int i =0 ; i < filter.getSegmentationFilters().size();i++){
            if(filter.getSegmentationFilters().get(i).getSegmentationType().toLowerCase().equals("exclude from reporting")){
                shouldOmitObsoleteAsins = false;
                filter.getSegmentationFilters().remove(i);
            }
        }

        String obsoleteAsinOmissionSql = " AND pasd.fwcustomasinmetadata7 IS NULL";

        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();

        parameters.addValue("startDate", filter.getStartDate());
        parameters.addValue("endDate", filter.getEndDate());
        parameters.addValue("businessUnitId", filter.getBusinessUnitId().get(0));

        if(requiresAsinFilter)
            parameters.addValue("asinIds",new HashSet<Long>(filter.getAsinIds()));
        if(filter.getProfitability()!=null)
            parameters.addValue("profitability",new HashSet<String>(filter.getProfitability().stream().map(String::toLowerCase).collect(Collectors.toList())));

        final int[] aliasCounter = { 0 };

        filter.getSegmentationFilters().forEach(segmentationFilter -> {

            parameters.addValue("segmentationLabel" + aliasCounter[0],segmentationFilter.getSegmentationType());
            parameters.addValue("segmentationValue" + aliasCounter[0],new HashSet<String>(segmentationFilter.getSegmentationValues()));
            aliasCounter[0]++;
        });

        query =  String.format(query,
                requiresAsinFilter ? " AND rksd.asin_id IN (:asinIds)" : StringUtils.EMPTY,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId().get(0), filter.getSegmentationFilters(),"rkd") : StringUtils.EMPTY,
                requiresAsinFilter ? " AND rkd.asin_id IN (:asinIds)" : StringUtils.EMPTY,
                profitabilityFilter,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY);

        return Pair.of(query,parameters);
    }


    private String generateSegmentationFiltersQuery(Long businessUnitId,
                                                    List<TypeValueByNameFilter> segmentationFilters, String joinTable) {


        for (int i = 0; i < segmentationFilters.size(); i++) {
            for (int j = 0; j < segmentationFilters.get(i).getSegmentationValues().size(); j++) {
                segmentationFilters.get(i).getSegmentationValues().set(j,segmentationFilters.get(i).getSegmentationValues().get(j).replaceAll("'","''"));
            }
        }
        int index = 0;

        final String SEGMENTATION_FILTER_QUERY = "\nSELECT A_%d.asinId FROM ams.vw_asin_segmentation A_%d WHERE A_%d.business_unit_id = :businessUnitId AND lower(A_%d.segmentation_label) = lower(:segmentationLabel%d) AND A_%d.segmentation_value IN (:segmentationValue%d)\n";

        StringBuilder stringBuilder = new StringBuilder();


        stringBuilder.append(String.format(SEGMENTATION_FILTER_QUERY,
                index,
                index,
                index,
                index, index,
                //segmentationFilters.get(index).getSegmentationType(),
                index,index));
                //StringUtils.join( "'" + StringUtils.join(segmentationFilters.get(index).getSegmentationValues(), "','") + "'")));

        index++;
        for (; index < segmentationFilters.size(); index++) {

            stringBuilder.append("\n INTERSECT \n");

            stringBuilder.append(String.format(SEGMENTATION_FILTER_QUERY,
                    index,
                    index,
                    index,
                    index, index,
                    index, index));
        }

        return String.format(
                "\nINNER JOIN ( \n%s\n ) AS SEGMENTATION_FILTERS ON %s.asin_id = SEGMENTATION_FILTERS.asinId\n",
                stringBuilder.toString(),joinTable);
    }

    private Pair<String,MapSqlParameterSource> generateTotalCasesQuery(ClipperFilter filter) {
        String query = "Select distinct sum(totalAutomatedCases) as totalAutomatedCases, sum(totalAutomatedPreviousCases) as totalAutomatedPreviousCases from (\n" +
                "              select count(tclda.id) as totalAutomatedCases, 0 totalAutomatedPreviousCases\n" +
                "              from ams.t_case_language_detail_asin tclda\n" +
                "              join ams.t_case_language_detail tcld on tclda.t_case_language_detail_id = tcld.id\n" +
                "              join ams.t_automated_cases tac on tclda.asin_id = tac.asin_id and tcld.case_type_id = tac.case_type_id\n" +
                "              JOIN fw.populate_asin_segmentation_daily pasd\n" +
                "              on pasd.asin_id = tclda.asin_id and tcld.business_unit_id = pasd.business_unit_id %s %s\n" +
                "              where tcld.business_unit_id = :businessUnitId %s %s\n" +
                "              and tclda.status = 'Submitted'\n" +
                "              and CAST(tclda.created_on as Date) between :startDate and :endDate %s\n" +
                "    UNION ALL\n" +
                "              select distinct 0 totalAutomatedCases, count(tclda.id) as totalAutomatedPreviousCases\n" +
                "              from ams.t_case_language_detail_asin tclda\n" +
                "              join ams.t_case_language_detail tcld on tclda.t_case_language_detail_id = tcld.id\n" +
                "              join ams.t_automated_cases tac on tclda.asin_id = tac.asin_id and tcld.case_type_id = tac.case_type_id\n" +
                "              JOIN fw.populate_asin_segmentation_daily pasd\n" +
                "              on pasd.asin_id = tclda.asin_id and tcld.business_unit_id = pasd.business_unit_id %s %s\n" +
                "              where tcld.business_unit_id = :businessUnitId %s %s\n" +
                "              and tclda.status = 'Submitted'\n" +
                "              and CAST(tclda.created_on as Date) between :previousStartDate and :previousEndDate %s\n)";

        String profitabilityJoin = filter.getProfitability() != null ? " JOIN ams.t_product_details TPD ON TPD.asin_id = tclda.asin_id" : StringUtils.EMPTY;
        String profitabilityFilter = filter.getProfitability() != null ? " AND LOWER(TPD.profitability) IN (:profitability) " : StringUtils.EMPTY;
        MapSqlParameterSource parameters = new MapSqlParameterSource();

        boolean shouldOmitObsoleteAsins = true;
        for (int i =0 ; i < filter.getSegmentationFilters().size();i++){
            if(filter.getSegmentationFilters().get(i).getSegmentationType().toLowerCase().equals("exclude from reporting")){
                shouldOmitObsoleteAsins = false;
                filter.getSegmentationFilters().remove(i);
            }
        }

        String obsoleteAsinOmissionSql = " AND pasd.fwcustomasinmetadata7 IS NULL";

        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();

        parameters.addValue("startDate", filter.getStartDate());
        parameters.addValue("endDate", filter.getEndDate());
        parameters.addValue("previousStartDate", filter.getPreviousPeriodStartDate());
        parameters.addValue("previousEndDate", filter.getPreviousPeriodEndDate());
        parameters.addValue("businessUnitId", filter.getBusinessUnitId().get(0));

        if(requiresAsinFilter)
            parameters.addValue("asinIds",new HashSet<Long>(filter.getAsinIds()));
        if(filter.getProfitability()!=null)
            parameters.addValue("profitability",new HashSet<String>(filter.getProfitability().stream().map(String::toLowerCase).collect(Collectors.toList())));

        final int[] aliasCounter = { 0 };

        filter.getSegmentationFilters().forEach(segmentationFilter -> {

            parameters.addValue("segmentationLabel" + aliasCounter[0],segmentationFilter.getSegmentationType());
            parameters.addValue("segmentationValue" + aliasCounter[0],new HashSet<String>(segmentationFilter.getSegmentationValues()));
            aliasCounter[0]++;
        });



        query = String.format(query,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId().get(0), filter.getSegmentationFilters(),"tclda") : StringUtils.EMPTY,
                requiresAsinFilter ? " AND tclda.asin_id IN (:asinIds)" : StringUtils.EMPTY,
                profitabilityFilter,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId().get(0), filter.getSegmentationFilters(),"tclda") : StringUtils.EMPTY,
                requiresAsinFilter ? " AND tclda.asin_id IN (:asinIds)": StringUtils.EMPTY,
                profitabilityFilter,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY);

        return Pair.of(query, parameters);
    }


    private Pair<String, MapSqlParameterSource> generateConversionRateQuery(ClipperFilter filter) {
        String query = "WITH previousperiod AS\n" +
                "     (\n" +
                "            SELECT\n" +
                "                   dbu.businessunit_bk\n" +
                "                 , un.date_sk\n" +
                "                 , ta.id asin_id\n" +
                "                 , un.orderedunits\n" +
                "                 , traffic.glanceviews glanceviews\n" +
                "            FROM\n" +
                "                   vc.fact_arap_api_salesdiagnostic_orderedrevenue_daily un\n" +
                "                   JOIN\n" +
                "                          vc.fact_arap_api_trafficdiagnostic_daily traffic\n" +
                "                          ON\n" +
                "                                 traffic.link_clientaccount_asin_sk = un.link_clientaccount_asin_sk\n" +
                "                                 AND un.date_sk                     = traffic.date_sk\n" +
                "                                 AND un.sellingprogramname = traffic.sellingprogramname\n" +
                "                   JOIN\n" +
                "                          vc.link_clientaccount_asin lca\n" +
                "                          ON\n" +
                "                                 lca.link_clientaccount_asin_sk = un.link_clientaccount_asin_sk\n" +
                "                   JOIN\n" +
                "                          vc.link_businessunit_asin lba\n" +
                "                          ON\n" +
                "                                 lba.link_clientaccount_asin_sk = lca.link_clientaccount_asin_sk\n" +
                "                   JOIN\n" +
                "                          vc.dim_businessunit dbu\n" +
                "                          ON\n" +
                "                                 dbu.businessunit_sk = lba.businessunit_sk\n" +
                "                   JOIN\n" +
                "                          vc.dim_asin da\n" +
                "                          ON\n" +
                "                                 da.asin_sk = lba.asin_sk\n" +
                "                   JOIN\n" +
                "                          vc.dim_clientaccount dca\n" +
                "                          ON\n" +
                "                                 dca.clientaccount_sk = lca.clientaccount_sk\n" +
                "                   JOIN\n" +
                "                          ams.t_asin ta\n" +
                "                          ON\n" +
                "                                 ta.client_account_id = dca.clientaccount_bk\n" +
                "                                 AND ta.asin          = da.asin_bk\n" +
                "            WHERE\n" +
                "                   dbu.businessunit_bk            = :businessUnitId %s\n" + //bu, asin filter
                "                   AND un.sellingprogramname      = 'AMAZON_RETAIL'\n" +
                "                   AND traffic.sellingprogramname = 'AMAZON_RETAIL'\n" +
                "                   AND un.date_sk                >= :previousStartDate \n" + // previous period start date
                "                   AND un.date_sk                <= :endDate \n" + // current period end date
                "                   AND dbu.isactive               = true\n" +
                "                   AND lba.isactive               = true\n" +
                "                   AND lca.isactive               = true\n" +
                "                   AND un.iscurrent               = true\n" +
                "                   AND traffic.iscurrent          = true\n" +
                "                   AND da.isactive                = true\n" +
                "                   AND dca.isactive               = true\n" +
                "                   AND ta.is_active               = 'Y'\n" +
                "                   AND ta.is_deleted              = 'N'\n" +
                "                   AND\n" +
                "                   (\n" +
                "                          orderedunits   > 0\n" +
                "                          OR glanceviews > 0\n" +
                "                   )\n" +
                "     )\n" +
                "   , cte AS\n" +
                "     (\n" +
                "                              SELECT\n" +
                "                                     businessunit_bk\n" +
                "                                   , date_sk\n" +
                "                                   , asin_id\n" +
                "                                   , orderedunits\n" +
                "                                   , glanceviews\n" +
                "                                   , 0 previousperiod_orderedunits\n" +
                "                                   , 0 previousperiod_glanceviews\n" +
                "                              FROM\n" +
                "                                     previousperiod\n" +
                "                              WHERE\n" +
                "                                     date_sk     >= :startDate\n" + //current period start date
                "                                     AND date_sk <= :endDate\n" + //current period end date
                "                              UNION ALL\n" +
                "                              SELECT\n" +
                "                                     businessunit_bk\n" +
                "                                   , date_sk\n" +
                "                                   , asin_id\n" +
                "                                   , 0            orderedunits\n" +
                "                                   , 0            glanceviews\n" +
                "                                   , orderedunits previousperiod_orderedunits\n" +
                "                                   , glanceviews  previousperiod_glanceviews\n" +
                "                              FROM\n" +
                "                                     previousperiod pp\n" +
                "                              WHERE\n" +
                "                                     date_sk     >= :previousStartDate\n" + //previous period start date
                "                                     AND date_sk <= :previousEndDate\n" + // previous period end date
                "     )\n" +
                "   , automatedCases AS (Select distinct\n" +
                "                     tclda.asin_id\n" +
                "              from\n" +
                "                     ams.t_case_language_detail_asin tclda\n" +
                "                     join\n" +
                "                            ams.t_case_language_detail tcld\n" +
                "                            on\n" +
                "                                   tclda.t_case_language_detail_id = tcld.id\n" +
                "                     join\n" +
                "                            ams.t_automated_cases tac\n" +
                "                            on\n" +
                "                                   tclda.asin_id         = tac.asin_id\n" +
                "                                   and tcld.case_type_id = tac.case_type_id\n" +
                "                     JOIN\n" +
                "                            fw.populate_asin_segmentation_daily pasd\n" +
                "                            on\n" +
                "                                   pasd.asin_id              = tclda.asin_id\n" +
                "                                   and tcld.business_unit_id = pasd.business_unit_id\n" +
                " %s %s \n" + //profitability join, segmentation join
                "       JOIN\n" +
                "              cte c\n" +
                "              ON\n" +
                "                     c.businessunit_bk                                 = tcld.business_unit_id\n" +
                "                     AND c.asin_id                                     = tclda.asin_id\n" +
                "WHERE\n" +
                "       tcld.business_unit_id             = :businessUnitId %s %s\n" + // bu, profitability filter, asin filter
                "       AND tclda.status                  = 'Submitted'\n" +
                "       AND CAST(tclda.created_on as Date) >= :previousStartDateWithDash\n" + // previous period start date with -
                "       AND CAST(tclda.created_on as Date) <= :EndDateWithDash\n" + // current period end date with dashes
                " %s\n)" + //obsleteAsin filter
                "\n" +
                "SELECT\n" +
                "       ROUND((SUM(c.orderedunits)                /NULLIF(SUM(c.glanceviews), 0) ::numeric(18,2) * 100),0)                conversionrate\n" +
                "       , ROUND((SUM(c.previousperiod_orderedunits) /NULLIF(SUM(c.previousperiod_glanceviews), 0) ::numeric(18,2) * 100),0) previousweek_conversionrate\n" +
                "FROM\n" +
                "       automatedCases a\n" +
                " join cte c on a.asin_id = c.asin_id\n" +
                ";";

        String profitabilityJoin = filter.getProfitability() != null ? " JOIN ams.t_product_details TPD ON TPD.asin_id = tclda.asin_id" : StringUtils.EMPTY;
        String profitabilityFilter = filter.getProfitability() != null ? " AND LOWER(TPD.profitability) IN (:profitability) " : StringUtils.EMPTY;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        boolean shouldOmitObsoleteAsins = true;
        for (int i =0 ; i < filter.getSegmentationFilters().size();i++){
            if(filter.getSegmentationFilters().get(i).getSegmentationType().toLowerCase().equals("exclude from reporting")){
                shouldOmitObsoleteAsins = false;
                filter.getSegmentationFilters().remove(i);
            }
        }

        String obsoleteAsinOmissionSql = " AND pasd.fwcustomasinmetadata7 IS NULL";

        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();

        parameters.addValue("startDate", filter.getStartDate().replace("-", ""));
        parameters.addValue("endDate", filter.getEndDate().replace("-", ""));
        parameters.addValue("previousStartDate", filter.getPreviousPeriodStartDate().replace("-", ""));
        parameters.addValue("previousEndDate", filter.getPreviousPeriodEndDate().replace("-", ""));
        parameters.addValue("previousStartDateWithDash", filter.getPreviousPeriodStartDate());
        parameters.addValue("EndDateWithDash", filter.getEndDate());
        parameters.addValue("businessUnitId", filter.getBusinessUnitId().get(0));

        if(requiresAsinFilter)
            parameters.addValue("asinIds",new HashSet<Long>(filter.getAsinIds()));
        if(filter.getProfitability()!=null)
            parameters.addValue("profitability",new HashSet<String>(filter.getProfitability().stream().map(String::toLowerCase).collect(Collectors.toList())));

        final int[] aliasCounter = { 0 };

        filter.getSegmentationFilters().forEach(segmentationFilter -> {

            parameters.addValue("segmentationLabel" + aliasCounter[0],segmentationFilter.getSegmentationType());
            parameters.addValue("segmentationValue" + aliasCounter[0],new HashSet<String>(segmentationFilter.getSegmentationValues()));
            aliasCounter[0]++;
        });

        query = String.format(query,
                requiresAsinFilter ? " AND ta.id IN (:asinIds)" : StringUtils.EMPTY,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId().get(0), filter.getSegmentationFilters(),"tclda") : StringUtils.EMPTY,
                requiresAsinFilter ? " AND tclda.asin_id IN (:asinIds)" : StringUtils.EMPTY,
                profitabilityFilter,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY);

        return Pair.of(query, parameters);
    }

    private Pair<String, MapSqlParameterSource> getTimeGraphQuery(ClipperFilter filter) {
        String query = "Select distinct CAST(tclda.created_on as Date) as date_key, count(tclda.id) as totalSubmittedCases\n" +
                "              from ams.t_case_language_detail_asin tclda\n" +
                "              join ams.t_case_language_detail tcld on tclda.t_case_language_detail_id = tcld.id\n" +
                "              join ams.t_automated_cases tac on tclda.asin_id = tac.asin_id and tcld.case_type_id = tac.case_type_id\n" +
                "              JOIN fw.populate_asin_segmentation_daily pasd\n" +
                "              on pasd.asin_id = tclda.asin_id and tcld.business_unit_id = pasd.business_unit_id %s %s\n" +
                "              where tcld.business_unit_id = :businessUnitId %s %s\n" +
                "              and tclda.status = 'Submitted'\n" +
                "              and CAST(tclda.created_on as Date) between :startDate and :endDate %s\n" +
                "       group by date_key\n" +
                " ORDER BY date_key";

        String profitabilityJoin = filter.getProfitability() != null ? " JOIN ams.t_product_details TPD ON TPD.asin_id = tclda.asin_id" : StringUtils.EMPTY;
        String profitabilityFilter = filter.getProfitability() != null ? " AND LOWER(TPD.profitability) IN (:profitability) " : StringUtils.EMPTY;

        boolean shouldOmitObsoleteAsins = true;
        for (int i =0 ; i < filter.getSegmentationFilters().size();i++){
            if(filter.getSegmentationFilters().get(i).getSegmentationType().toLowerCase().equals("exclude from reporting")){
                shouldOmitObsoleteAsins = false;
                filter.getSegmentationFilters().remove(i);
            }
        }

        String obsoleteAsinOmissionSql = " AND pasd.fwcustomasinmetadata7 IS NULL";

        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("startDate", filter.getStartDate());
        parameters.addValue("endDate", filter.getEndDate());
        parameters.addValue("businessUnitId", filter.getBusinessUnitId().get(0));

        if(requiresAsinFilter)
            parameters.addValue("asinIds",new HashSet<Long>(filter.getAsinIds()));
        if(filter.getProfitability()!=null)
            parameters.addValue("profitability",new HashSet<String>(filter.getProfitability().stream().map(String::toLowerCase).collect(Collectors.toList())));

        final int[] aliasCounter = { 0 };

        filter.getSegmentationFilters().forEach(segmentationFilter -> {

            parameters.addValue("segmentationLabel" + aliasCounter[0],segmentationFilter.getSegmentationType());
            parameters.addValue("segmentationValue" + aliasCounter[0],new HashSet<String>(segmentationFilter.getSegmentationValues()));
            aliasCounter[0]++;
        });

        query = String.format(query,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId().get(0), filter.getSegmentationFilters(),"tclda") : StringUtils.EMPTY,
                requiresAsinFilter ? " AND tclda.asin_id IN (:asinIds)" : StringUtils.EMPTY,
                profitabilityFilter,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY);

        return Pair.of(query,parameters);
    }

    @Override
    public Boolean createClipperCase (List<Long> asins, List<Long> caseTypes, Integer cadence, Long businessUnitId, Long userId) {
        String tempTableName = createTempTable(asins,caseTypes,businessUnitId);

        var queryAndParams = insertClipperCase(asins,caseTypes, cadence,businessUnitId, userId, tempTableName);

        mysqlNamedJdbcTemplate.update( queryAndParams.getLeft(), queryAndParams.getRight());

       return  true;
    }

    public String createTempTable(List<Long> asins, List<Long> caseTypes, Long businessUnitId) {
        String filteredAsins = (asins == null || asins.isEmpty()) ? StringUtils.EMPTY : " AND TASD.ASIN_ID IN (:asinIds)";

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        String filteredcaseTypes = (caseTypes == null || caseTypes.isEmpty()) ? StringUtils.EMPTY : " AND TCT.ID IN (:caseTypeIds)";

        parameters.addValue("businessUnitIds", businessUnitId);
        parameters.addValue("asinIds",new HashSet<Long>(asins));
        parameters.addValue("caseTypeIds",new HashSet<Long>(caseTypes));

        String tempTableName = String.format("ASIN_CASE_TYPE_%s", UUID.randomUUID().toString().replace("-", StringUtils.EMPTY));
        String sql = "DROP TABLE IF EXISTS " + tempTableName;
        mysqlJdbcTemplatePrimary.execute(sql);
        sql = "CREATE TEMPORARY TABLE " + tempTableName + "\n" +
                "(\n" +
                "       SELECT TCT.ID AS CASE_TYPE_ID\n" +
                "             , TASD.ASIN_ID\n" +
                "       FROM\n" +
                "                      T_ASIN_SEGMENTATION_DETAIL TASD\n" +
                "                      JOIN\n" +
                "                                 T_ASIN_SEGMENTATION_VALUE TASV\n" +
                "                                 ON\n" +
                "                                            TASV.ID            = TASD.ASIN_SEGMENTATION_VALUE_ID\n" +
                "                                            and TASD.is_active ='Y'\n" +
                "                                            and TASD.IS_DELETED='N'\n" +
                "                                            and TASV.is_active ='Y'\n" +
                "                                            and TASV.IS_DELETED='N'\n" +
                "                      JOIN\n" +
                "                                 T_ASIN_SEGMENTATION_TYPE TAST\n" +
                "                                 ON\n" +
                "                                            TAST.ID            = TASV.ASIN_SEGMENTATION_TYPE_ID\n" +
                "                                            and TAST.is_active ='Y'\n" +
                "                                            and TAST.IS_DELETED='N'\n" +
                "                      cross JOIN\n" +
                "                                 T_CASE_TYPE TCT\n" +
                "                                 ON\n" +
                "                                            TCT.CASE_GROUP_ID = 9\n" +
                "       WHERE\n" +
                "              TAST.BUSINESS_UNIT_ID = :businessUnitIds"  + filteredAsins + filteredcaseTypes + "" +
                "       GROUP BY TCT.ID, TASD.ASIN_ID);";

        mysqlNamedJdbcTemplate.update( sql, parameters);

        return tempTableName;
    }

    public Pair<String, MapSqlParameterSource> insertClipperCase(List<Long> asins, List<Long> caseTypes, Integer cadence, Long businessUnitId,
                                                                 Long userId, String tempTableName) {
        String filteredAsins = (asins == null || asins.isEmpty()) ? StringUtils.EMPTY : " AND TAC.ASIN_ID IN (:asinIds)";

        String filteredcaseTypes = (caseTypes == null || caseTypes.isEmpty()) ? StringUtils.EMPTY : " AND TAC.CASE_TYPE_ID IN (:caseTypeIds)";
        MapSqlParameterSource parameters = new MapSqlParameterSource();

        String select_sql = "SELECT DISTINCT\n" +
                "           ACT.ASIN_ID\n" +
                "         , ACT.CASE_TYPE_ID, "+ cadence +" , 0 , 0, "+ userId +", 'N' , 'Y'\n" +
                " FROM \n" + tempTableName+ " ACT\n" +
                "            WHERE not exists \n" +
                " (select 1 from T_AUTOMATED_CASES TAC where ASIN_ID = ACT.ASIN_ID " +
                " AND CASE_TYPE_ID = ACT.CASE_TYPE_ID " + filteredAsins + filteredcaseTypes  + " );";


        parameters.addValue("asinIds",new HashSet<Long>(asins));
        parameters.addValue("caseTypeIds",new HashSet<Long>(caseTypes));

        String insert_sql = "INSERT INTO T_AUTOMATED_CASES " +
                "(ASIN_ID, CASE_TYPE_ID, CADENCE, SUBMITTED_CASE_COUNT, RESOLVE_CASE_COUNT, CREATED_BY, IS_DELETED, GENERATE_ATTACHMENT) " +
                 select_sql;

        return Pair.of(insert_sql,parameters);
    }

    @Override
    public List<String> getClientAccounts(Long businessUnitId) {
        String query ="SELECT TFCA.NAME FROM T_BUSINESS_UNIT_CLIENT_ACCOUNT TBUCA\n" +
                "     JOIN T_CLIENT_ACCOUNT TCA ON TBUCA.CLIENT_ACCOUNT_ID = TCA.ID\n" +
                "     JOIN T_FW_CLIENT_ACCOUNT TFCA ON TFCA.NAME = TCA.NAME\n" +
                " WHERE TCA.IS_ACTIVE = 'Y' AND BUSINESS_UNIT_ID = :businessUnitId;";

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("businessUnitId",businessUnitId);

        List<String> accounts = new ArrayList<>();
        mysqlJdbcNamedTemplateReplica.queryForList(query, parameters).stream().
                map(row -> accounts.add(row.getOrDefault("NAME", null) == null ? null
                        : row.get("NAME").toString()));

        return accounts;
    }

}
