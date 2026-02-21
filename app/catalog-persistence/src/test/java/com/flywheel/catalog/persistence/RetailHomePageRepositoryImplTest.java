package com.flywheel.catalog.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.dbquery.RetailHomePageDBQuery;
import com.flywheel.commons.filter.RetailHomePageFilter;
import com.flywheel.commons.filter.RoundupReportFilter;
import org.junit.Assert;
import org.testng.annotations.Test;

public class RetailHomePageRepositoryImplTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Test
    public void testHomePageMaxDate() throws JsonProcessingException {

        final String JSON_INPUT_HOME_PAGE_MAX_DATE =
                "{\"businessUnitId\":39,\"distributorView\":\"Manfucaturing\"}";

        final String EXPECTED_OUTPUT_HOME_PAGE_MAX_DATE = "select max(home.week_start_dt) week_start_dt from vc.retail_homescreen home where home.business_unit_id = 39 and home.distributorview = 'Manfucaturing' ";

        RetailHomePageRepositoryImpl homePageRepository = new RetailHomePageRepositoryImpl();

        RetailHomePageFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_HOME_PAGE_MAX_DATE, RetailHomePageFilter.class);

        String query = RetailHomePageDBQuery.homePageMaxDateQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT_HOME_PAGE_MAX_DATE, query);

    }

    @Test
    public void testRetailHomePageData() throws JsonProcessingException{

        final String JSON_INPUT_HOME_PAGE_VENDOR_PREMIUM =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":68,\"page\":1,\"orderAttribute\":\"lwCogs\",\"orderAscending\":false},\"showCogs\":true,\"businessUnitId\":39,\"clientCategory\":\"PREMIUM\",\"clientAccountType\":\"VENDOR\",\"segmentationFilters\":[{\"segmentationTypeId\":2297,\"segmentationValues\":[7851]}],\"obsoleteAsinTypeId\":3917,\"priorityAsinSegmentId\":7851,\"availabilityGroup\":\"\",\"dateRange\":{\"label\":\"Last 7 Days\",\"startDate\":\"2020-12-19T19:00:00.000Z\",\"endDate\":\"2020-12-25T19:00:00.000Z\"},\"startDate\":\"2020-12-20\",\"endDate\":\"2020-12-26\",\"distributorView\":\"Manufacturing\"}";

        final String EXPECTED_OUTPUT_HOME_PAGE_VENDOR_PREMIUM = "SELECT *, Count(*) over (Partition By 1) \"TotalRows\" FROM ( SELECT home.client_account_name, home.asin, home.asin_title, home.asin_url, home.lw_cogs, home.lw_cogs_chg_pct, home.calendar_ytd_cogs, home.glance_views, home.ams_clicks, home.availability_issue, home.corrupt_variation, home.conversion_rate, home.asp, home.lw_ppu, home.lw_available_inv, home.wos, home.ordered_inventory, home.distributorview, home.week_start_dt, home.price_chg_indicator, home.availability_group, home.asin_id, home.corrupt_variation_group, vendor_or_seller AS account_type, home.glance_views_chg_indicator, home.ams_clicks_chg_indicator, home.conversion_rate_chg_indicator, home.lw_ppu_chg_indicator, home.lw_available_inv_chg_indicator, home.lw_procurableoos FROM vc.retail_homescreen home WHERE (home.sellingprogramname IS NULL OR home.sellingprogramname = 'AMAZON_RETAIL') AND home.business_unit_id = 39 and home.distributorview = 'Manufacturing'   AND home.obsolete_asin = false AND home.priority_asin = true UNION ALL SELECT home.client_account_name, home.asin, home.asin_title, home.asin_url, home.lw_cogs, home.lw_cogs_chg_pct, home.calendar_ytd_cogs, home.glance_views, home.ams_clicks, home.availability_issue, home.corrupt_variation, home.conversion_rate, home.asp, home.lw_ppu, home.lw_available_inv, home.wos, home.ordered_inventory, home.distributorview, home.week_start_dt, home.price_chg_indicator, home.availability_group, home.asin_id, home.corrupt_variation_group, vendor_or_seller AS account_type, home.glance_views_chg_indicator, home.ams_clicks_chg_indicator, home.conversion_rate_chg_indicator, home.lw_ppu_chg_indicator, home.lw_available_inv_chg_indicator, home.lw_procurableoos FROM vc.retail_homescreen home WHERE (home.sellingprogramname IS NULL OR home.sellingprogramname = 'AMAZON_RETAIL') AND home.business_unit_id = 39 and home.distributorview IS NULL   AND home.obsolete_asin = false AND home.priority_asin = true ) \n" +
                " ORDER BY \"lw_cogs\" DESC NULLS LAST LIMIT 100 \n" +
                " OFFSET 0";

        RetailHomePageFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_HOME_PAGE_VENDOR_PREMIUM, RetailHomePageFilter.class);

        String query = RetailHomePageDBQuery.homePageQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT_HOME_PAGE_VENDOR_PREMIUM, query);


    }


}
