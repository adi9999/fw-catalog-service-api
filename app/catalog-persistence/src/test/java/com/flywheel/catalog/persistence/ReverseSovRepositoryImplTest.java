package com.flywheel.catalog.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.sov.ReverseSovDataModel;
import com.flywheel.commons.dbquery.ReverseSovDBQuery;
import com.flywheel.commons.filter.ReverseSovReportFilter;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.testng.Assert;
import org.testng.annotations.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.*;

public class ReverseSovRepositoryImplTest {

    @Mock
    private NamedParameterJdbcTemplate redshiftNamedParameterJdbcTemplate;

    @InjectMocks
    ReverseSovRepositoryImpl reverseSovRepository;

    @BeforeMethod
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testInstantiation() {
        Assert.assertNotNull(reverseSovRepository);
    }
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static final String JSON_INPUT = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":true,\"orderAttribute\":\"avgSearchFrequencyRank\"},\"interval\":\"WEEKLY\",\"lowerLimit\":0,\"midLimit\":25,\"midUpperLimit\":75,\"upperLimit\":100,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2021-08-14T19:00:00.000Z\",\"endDate\":\"2021-11-13T18:59:59.999Z\"},\"startDate\":\"2021-08-15\",\"endDate\":\"2021-11-13\",\"businessUnitId\":39,\"keywords\":[],\"frequency\":\"WEEKLY\",\"placements\":[\"SP ATF\"],\"BrandsWithinBU\":true,\"brands\":[\"KRAVE\",\"5th Avenue\"]}";

    private final String EXPECTED_REVERSE_SOV_QUERY = "WITH CTE_DEPT\n" +
            "AS (\n" +
            "\t\t\tSELECT department\n" +
            "\t\t\tFROM vc.fact_search_terms_weekly\n" +
            "\t\t\tWHERE department LIKE 'Amazon.%'\n" +
            "\t\t\tGROUP BY department )\n" +
            ", CTE_FILTER\n" +
            "AS (\n" +
            "\t\tSELECT ct.code \"country\" , K.KEYWORD AS keyword_x \t\t\t\t\n" +
            "\t\t,CASE\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'US' THEN '.Com' \t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'CA' THEN '.Ca'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'DE' THEN '.De'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'UK' THEN '.Co.uk'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'FR' THEN '.Fr'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'IT' THEN '.it'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'JP' THEN '.co.jp'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'ES' THEN '.Es'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'MX' THEN '.com.mx'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'NL' THEN '.Nl'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'IN' THEN '.in'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'AU' THEN '.com.au'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'AE' THEN '.ae'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'SE' THEN '.se'\t\t\n" +
            "\t\t\t\t\t\tWHEN ct.code = 'BR' THEN '.com.br'\t\t\n" +
            "\t\t\t\t\t\tEND AS zonename\n" +
            "\t\tFROM ams.t_keyword k \t\t\t\t\n" +
            "\t\tJOIN ams.t_business_unit b ON k.business_unit_id = b.id AND b.is_deleted = 'N'\n" +
            "\t\tJOIN ams.t_client_country cc ON b.client_country_id = cc.id\tAND cc.is_deleted = 'N'\n" +
            "\t\tJOIN ams.t_client c ON cc.client_id\t= c.id AND c.is_deleted = 'N'\n" +
            "\t\tJOIN ams.t_country ct ON cc.country_id = ct.id AND ct.is_deleted = 'N'\n" +
            "\t\tWHERE b.id = :businessUnitId\t\n" +
            "\t\tGROUP BY ct.code, keyword_x, zonename ) , CTE_SOV AS ( SELECT fwsov.keyword AS keyword , placement , cast(b.firstdayofweek as Date) AS date, hour, d.\"country\" , sum(share) as sum_share, fwsov.category_rank, fwsov.brand_rank  \t\t\t\t\n" +
            "\t\tFROM fw.agg_sov_daily fwsov \t\t\t\t\n" +
            "\t\tJOIN \t\t\t\t vc.dim_date b ON fwsov.basedate =  CAST(b.date as date) \n" +
            " \t\tJOIN cte_filter d ON d.keyword_x = fwsov.keyword\n" +
            "\t\tAND d.zonename = fwsov.zonename\n" +
            "\t\tWHERE fwsov.period_aggregation = 'Weekly'\t\t\t\t\n" +
            "\t\t  AND placement IN (:placements)  \t\t\t\t\n" +
            "\t\t  AND lower(brand_name) IN (:brands) \t\t\t\t\n" +
            "\t\tAND cast(b.firstdayofweek as DATE) BETWEEN :startDate\t\t\t\t\n" +
            "\t\t and :endDate\t\t\t\t\n" +
            "\t\t GROUP BY fwsov.keyword, fwsov.category_rank, fwsov.brand_rank, placement, b.firstdayofweek, hour, d.\"country\"  ), CTE_SearchTerm\n" +
            "\t\t AS ( \t\t\t\t\n" +
            "\t\t SELECT region , search_term AS search_term_x , start_date , search_frequency_rank\t\t\t\t\n" +
            "\t\t FROM vc.fact_search_terms_weekly\t\t\t\t\n" +
            "\t\t WHERE \"interval\" = 'Weekly'\t\t\t\t\n" +
            "\t\t AND department IN ( SELECT department FROM cte_dept )\t\t\t\t\n" +
            "\t\t AND start_date >= :startDate AND start_date <= :endDate)\t\t\t\t\n" +
            "\t\t SELECT  A.keyword , A.placement , A.sum_share , A.hour , A.DATE , C.search_frequency_rank, A.category_rank, A.brand_rank \t\t\t\t\n" +
            "\t\t FROM CTE_SOV A \t\t\t\t\n" +
            "\t\t LEFT JOIN CTE_SearchTerm C\t\t\t\t\n" +
            "\t\t ON A.keyword = search_term_x AND A.\"country\" = C.region AND A.DATE = C.start_date;\t\t\t\t\n";

    private final String EXPECTED_BRAND_FILTER_QUERY = " WITH CTE_FILTER \n" +
            " AS \n" +
            " ( SELECT lower(K.KEYWORD) AS KEYWORD \n" +
            " ,CASE \n" +
            " WHEN ct.code = 'US' THEN '.Com' \n" +
            " WHEN ct.code = 'CA'\tTHEN '.Ca' \n" +
            " WHEN ct.code = 'DE'\tTHEN '.De' \n" +
            " WHEN ct.code = 'UK'\tTHEN '.Co.uk' \n" +
            " WHEN ct.code = 'FR'\tTHEN '.Fr' \n" +
            " WHEN ct.code = 'IT'\tTHEN '.it' \n" +
            " WHEN ct.code = 'JP'\tTHEN '.co.jp' \n" +
            " WHEN ct.code = 'ES'\tTHEN '.Es' \n" +
            " WHEN ct.code = 'MX'\tTHEN '.com.mx' \n" +
            " WHEN ct.code = 'NL' THEN '.Nl' \n" +
            " WHEN ct.code = 'IN' THEN '.in' \n" +
            " WHEN ct.code = 'AU' THEN '.com.au' \n" +
            " WHEN ct.code = 'AE' THEN '.ae' \n" +
            " WHEN ct.code = 'SE' THEN '.se' \n" +
            " WHEN ct.code = 'BR' THEN '.com.br' \n" +
            " END AS zonename \n" +
            " FROM ams.t_keyword k \n" +
            " JOIN ams.t_business_unit b \n" +
            " ON k.business_unit_id = b.id \n" +
            " AND b.is_deleted = 'N' \n" +
            " JOIN ams.t_client_country cc\t\n" +
            " ON b.client_country_id = cc.id \n" +
            " AND cc.is_deleted = 'N' \n" +
            " JOIN ams.t_client c \n" +
            " ON cc.client_id = c.id \n" +
            " AND c.is_deleted = 'N' \n" +
            " JOIN ams.t_country ct\t\n" +
            " ON cc.country_id = ct.id \n" +
            " AND ct.is_deleted = 'N' \n" +
            " WHERE b.id = :businessUnitId ) \n" +
            " SELECT fwsov.brand_name \n" +
            " FROM fw.agg_sov_daily fwsov \n" +
            " INNER JOIN CTE_FILTER B ON B.KEYWORD = lower(fwsov.keyword) \n" +
            " AND fwsov.zonename = B.zonename \n" +
            " GROUP BY fwsov.brand_name \n" +
            " ; \n";

    private final String EXPECTED_SEGMENTED_BRAND_FILTER_QUERY = "select tasv.segmentation_value as brand_name \n" +
            "from ams.t_asin_segmentation_type tast \n" +
            "join ams.t_asin_segmentation_value tasv on tasv.asin_segmentation_type_id = tast.id \n" +
            "where tast.business_unit_id = :businessUnitId and tast.segmentation_name = 'DEFAULT BRAND SEGMENT' \n" +
            "and tast.is_active = 'Y' and tast.is_deleted = 'N' and tasv.is_active = 'Y' and tasv.is_deleted = 'N' \n" +
            "group by tasv.segmentation_value \n" +
            "; \n";

    public List<Map<String, Object>> queryOutput() {
        Map<String, Object> row1 = new HashMap<>();
        row1.put("keyword", "testKeyword1");
        row1.put("placement", "testPlacement1");
        row1.put("hour", 1);
        row1.put("sum_share", new BigDecimal("1.23"));
        row1.put("date", new java.sql.Date(new Date().getTime()));
        row1.put("search_frequency_rank", 1L);
        row1.put("category_rank", 1);
        row1.put("brand_rank", 1);

        Map<String, Object> row2 = new HashMap<>();
        row2.put("keyword", "testKeyword2");
        row2.put("placement", "testPlacement2");
        row2.put("hour", 2);
        row2.put("sum_share", new BigDecimal("2.34"));
        row2.put("date", new java.sql.Date(new Date().getTime()));
        row2.put("search_frequency_rank", 2L);
        row2.put("category_rank", 2);
        row2.put("brand_rank", 2);

        return Arrays.asList(row1, row2);
    }

    @Test
    public void testReverseSovDataByFilter() throws JsonProcessingException {

        final ReverseSovReportFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, ReverseSovReportFilter.class);

        List<Map<String, Object>> rows = queryOutput();

        List<ReverseSovDataModel> dataModels = new ArrayList<>();
        dataModels.add(new ReverseSovDataModel(rows.get(0)));
        dataModels.add(new ReverseSovDataModel(rows.get(1)));

        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.eq(EXPECTED_REVERSE_SOV_QUERY), Mockito.any(MapSqlParameterSource.class))).thenReturn(rows);

        String actualQuery = ReverseSovDBQuery.generateReverseSovQuery(filter);

        Assert.assertEquals(EXPECTED_REVERSE_SOV_QUERY, actualQuery);

        List<ReverseSovDataModel> actual = reverseSovRepository.getReverseSovDataByFilter(filter);

        for(int i = 0; i < dataModels.size(); i++) {
            assertThat(dataModels.get(i)).isEqualToComparingFieldByField(actual.get(i));
        }
    }

    @Test
    public void testBrandFilterData() {
        List<Map<String, Object>> rows = queryOutput();
        List<String> expectedBrands = Arrays.asList("Brand1", "Brand2", "Brand3");

        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(
                Mockito.eq(EXPECTED_BRAND_FILTER_QUERY),
                Mockito.any(MapSqlParameterSource.class),
                Mockito.eq(String.class))
        ).thenReturn(expectedBrands);

        String actualQuery = ReverseSovDBQuery.getBrandFilterQuery();

        Assert.assertEquals(EXPECTED_BRAND_FILTER_QUERY, actualQuery.replace("\r", ""));

        List<String> actual = reverseSovRepository.getBrandFilterData(1L);

        Assert.assertNotNull(actual);
    }

    @Test
    public void testSegmentedBrands() {
        List<Map<String, Object>> rows = queryOutput();
        List<String> expectedBrands = Arrays.asList("Brand1", "Brand2", "Brand3");

        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(
                Mockito.eq(EXPECTED_SEGMENTED_BRAND_FILTER_QUERY),
                Mockito.any(MapSqlParameterSource.class),
                Mockito.eq(String.class))
        ).thenReturn(expectedBrands);

        String actualQuery = ReverseSovDBQuery.getSegmentedBrandFilterQuery();

        Assert.assertEquals(EXPECTED_SEGMENTED_BRAND_FILTER_QUERY, actualQuery.replace("\r", ""));

        List<String> actual = reverseSovRepository.getSegmentedBrands(1L);

        Assert.assertNotNull(actual);
    }
}
