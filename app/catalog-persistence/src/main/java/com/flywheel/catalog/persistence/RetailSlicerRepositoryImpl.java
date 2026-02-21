package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.slicer.SlicerDataModel;
import com.flywheel.catalog.api.model.summarytable.SummaryTableModel;
import com.flywheel.catalog.api.repository.RetailSlicerRepository;
import com.flywheel.commons.datatype.*;
import com.flywheel.commons.dbquery.RetailScratchPadDBQuery;
import com.flywheel.commons.filter.RetailSlicerFilter;
import com.flywheel.commons.filter.RetailSummaryFilter;
import com.flywheel.commons.filter.TypeValueByNameFilter;
import com.flywheel.commons.filter.TypeValueFilter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author akhawar
 */

@Repository
public class RetailSlicerRepositoryImpl implements RetailSlicerRepository {

	@Autowired
	@Qualifier("redshiftJdbcTemplate")
	private JdbcTemplate redshiftTemplate;

	@Autowired
	@Qualifier("redshiftJdbcNamedTemplate")
	private NamedParameterJdbcTemplate redshiftNamedParameterJdbcTemplate;

	private final static String SELLER_MONTHLY_QUERY = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedrevenue,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion "
			+ "\n from("
			+ "\n select sum(B.total_order_items) totalorderitems, sum(B.total_sessions) totalsessions, sum(B.total_pageviews) totalpageviews, ROUND(avg(B.buy_box_percentage),2) buyboxpercentage, sum(B.shippedunits) s_shippedunits, sum(B.shippedrevenue) s_shippedrevenue,"
			+ "\n ROUND(s_shippedrevenue / isnull(nullif(s_shippedunits, 0), 1), 2) asp "
			+ "\n %s"
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_salesdiagnostic_sellercentral_monthly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s " // where
			// clause
			+ "\n group by %s " + "\n )vc" // group by clause
			+ "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d %s"
			+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_mtly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion %s"
			+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_mtly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String SELLER_MONTHLY_QUERY_AGG_BU = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedrevenue,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion "
			+ "\n from("
			+ "\n select sum(B.shippedunits) s_shippedunits, sum(B.shippedrevenue * cer.exchange_rate) s_shippedrevenue,"
			+ "\n ROUND(s_shippedrevenue / isnull(nullif(s_shippedunits, 0), 1), 2) asp "
			+ "\n %s"
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_salesdiagnostic_sellercentral_monthly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s " // currencyExchange Join
			+ "\n %s " // where clause
			+ "\n group by %s " + "\n )vc" // group by clause
			+ "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d %s"
			+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_mtly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend  * cer.exchange_rate) spend, sum(pm.spend  * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend  * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion %s"
			+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_mtly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String SELLER_WEEKLY_QUERY = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedrevenue,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select sum(B.total_order_items) totalorderitems, sum(B.total_sessions) totalsessions, sum(B.total_pageviews) totalpageviews, ROUND(avg(B.buy_box_percentage),2) buyboxpercentage,sum(B.shippedunits) s_shippedunits, sum(B.shippedrevenue) s_shippedrevenue,"
			+ "\n ROUND(s_shippedrevenue / isnull(nullif(s_shippedunits, 0), 1), 2) asp"
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_salesdiagnostic_sellercentral_weekly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s " // where
			// clause
			+ "\n group by %s" + "\n )vc"
			+ "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_wkly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_wkly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String SELLER_WEEKLY_QUERY_AGG_BU = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedrevenue,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select sum(B.shippedunits) s_shippedunits, sum(B.shippedrevenue * cer.exchange_rate) s_shippedrevenue,"
			+ "\n ROUND(s_shippedrevenue / isnull(nullif(s_shippedunits, 0), 1), 2) asp"
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_salesdiagnostic_sellercentral_weekly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s " // currencyExchange Join
			+ "\n %s " // where clause
			+ "\n group by %s " + "\n )vc"
			+ "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_wkly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_wkly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String SELLER_DAILY_QUERY = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedrevenue,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion "
			+ "\n from("
			+ "\n select sum(B.total_order_items) totalorderitems, sum(B.total_sessions) totalsessions, sum(B.total_pageviews) totalpageviews, ROUND(avg(B.buy_box_percentage),2) buyboxpercentage, sum(B.shippedunits) s_shippedunits, sum(B.shippedrevenue) s_shippedrevenue,"
			+ "\n ROUND(s_shippedrevenue / isnull(nullif(s_shippedunits, 0), 1), 2) asp"
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_salesdiagnostic_sellercentral_daily B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s " // where
			// clause
			+ "\n group by %s " + "\n ) vc"
			+ "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_dly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion %s"
			+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_dly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String SELLER_DAILY_QUERY_AGG_BU = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedrevenue,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion "
			+ "\n from("
			+ "\n select sum(B.shippedunits) s_shippedunits, sum(B.shippedrevenue * cer.exchange_rate) s_shippedrevenue,"
			+ "\n ROUND(s_shippedrevenue / isnull(nullif(s_shippedunits, 0), 1), 2) asp"
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_salesdiagnostic_sellercentral_daily B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s " // currencyExchange Join
			+ "\n %s " // where clause
			+ "\n group by %s " + "\n ) vc"
			+ "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_dly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion %s"
			+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_dly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String PREMIUM_MONTHLY_QUERY = "select vc.*,td.glanceViews, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_orderedrevenue,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion, ROUND(ISNULL(vc.s_orderedunits / NULLIF(td.glanceViews,0) ::numeric(18,2) * 100,0), 2) as conversionRate"
			+ "\n from("
			+ "\n select sum(D.orderedrevenue) s_orderedrevenue, sum(D.orderedunits) s_orderedunits, sum(B.shippedcogs) s_shippedcogs, sum(B.shippedunits) s_shippedunits, sum(C.shippedrevenue) s_shippedrevenue,"
			+ "\n null s_unitsinstock, ROUND(s_shippedrevenue / isnull(nullif(s_shippedunits, 0), 1), 2) asp"
			+ "\n %s"
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_monthly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_monthly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_monthly D ON D.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND D.date_sk = B.date_sk AND D.sellingprogramname = B.sellingprogramname AND D.iscurrent = true"
			+ "\n %s AND B.sellingprogramname = :sellingProgramName" // where
			// clause
			+ "\n group by %s " + "\n )vc"
			+ "\n LEFT JOIN ("
			+ "\n SELECT sum(mm.glanceViews) glanceViews "
			+ "\n %s"
			+ "\n FROM #tempScratchPad A "
			+ "\n JOIN vc.fact_arap_api_trafficdiagnostic_monthly mm ON mm.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk"
			+ "\n WHERE mm.date_sk BETWEEN :startDate and :endDate and mm.iscurrent = True AND mm.sellingprogramname = :sellingProgramName GROUP BY %s"
			+ "\n ) td ON td.%s"
			+ "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_mtly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion "
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_mtly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String PREMIUM_MONTHLY_QUERY_AGG_BU = "select vc.*,td.glanceViews, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_orderedrevenue,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion, ROUND(ISNULL(vc.s_orderedunits / NULLIF(td.glanceViews,0) ::numeric(18,2) * 100,0), 2) as conversionRate"
			+ "\n from("
			+ "\n select sum(D.orderedrevenue * cer.exchange_rate) s_orderedrevenue, sum(D.orderedunits) s_orderedunits, sum(B.shippedcogs * cer.exchange_rate) s_shippedcogs, sum(B.shippedunits) s_shippedunits, sum(C.shippedrevenue * cer.exchange_rate) s_shippedrevenue,"
			+ "\n null s_unitsinstock, ROUND(s_shippedrevenue / isnull(nullif(s_shippedunits, 0), 1), 2) asp"
			+ "\n %s"
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_monthly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s" //currency join
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_monthly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_monthly D ON D.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND D.date_sk = B.date_sk AND D.sellingprogramname = B.sellingprogramname AND D.iscurrent = true"
			+ "\n %s AND B.sellingprogramname = '%s'" // where clause
			+ "\n group by %s " + "\n )vc"
			+ "\n LEFT JOIN ("
			+ "\n SELECT sum(mm.glanceViews) glanceViews "
			+ "\n %s"
			+ "\n FROM #tempScratchPad A "
			+ "\n JOIN vc.fact_arap_api_trafficdiagnostic_monthly mm ON mm.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk"
			+ "\n %s WHERE mm.date_sk BETWEEN %s AND %s and mm.iscurrent = True AND mm.sellingprogramname = '%s' GROUP BY %s"
			+ "\n ) td ON td.%s"
			+ "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_mtly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion "
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_mtly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String PREMIUM_WEEKLY_QUERY = "select vc.*,\n" +
			"       td.glanceViews,\n" +
			"       F.s_attributedSales14d,\n" +
			"       F.attributedUnits14d,\n" +
			"       isnull((F.s_attributedSales14d / nullif(vc.s_orderedrevenue, 0)) * 100, 0)                   salesPercent,\n" +
			"       G.clicks,\n" +
			"       G.spend,\n" +
			"       G.cpc,\n" +
			"       G.cpa,\n" +
			"       G.attributedconversion,\n" +
			"       ROUND(ISNULL(vc.s_orderedunits / NULLIF(td.glanceViews, 0) ::numeric(18, 2) * 100, 0), 2) as conversionRate\n" +
			"from (\n" +
			"         select sum(D.orderedrevenue)                                                                s_orderedrevenue,\n" +
			"                sum(D.orderedunits)                                                                  s_orderedunits,\n" +
			"                sum(B.shippedcogs)                                                                   s_shippedcogs,\n" +
			"                sum(B.shippedunits)                                                                  s_shippedunits,\n" +
			"                sum(C.shippedrevenue)                                                                s_shippedrevenue,\n" +
			"                sum(E.availableinventory)                                                            s_unitsinstock,\n" +
			"                ROUND(s_shippedrevenue / isnull(nullif(s_shippedunits, 0), 1), 2)                    asp\n"
			+ "\n %s " // dynamic select statements
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_weekly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_weekly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_weekly D ON D.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND D.date_sk = B.date_sk AND D.sellingprogramname = B.sellingprogramname AND D.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_inventoryforecast E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.iscurrent = true"
			+ "\n LEFT JOIN vc.mvw_lost_opportunity F ON F.date_sk = B.date_sk AND F.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk"
			+ "\n %s AND B.sellingprogramname = :sellingProgramName" // where
			// clause
			+ "\n group by %s " + "\n )vc"
			+ "\n LEFT JOIN ("
			+ "\n SELECT sum(mm.glanceViews) glanceViews "
			+ "\n %s" // dynamic select statements
			+ "\n FROM #tempScratchPad A "
			+ "\n JOIN vc.fact_arap_api_trafficdiagnostic_weekly mm ON mm.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk"
			+ "\n WHERE mm.date_sk BETWEEN :startDate and :endDate and mm.iscurrent = True AND mm.sellingprogramname = :sellingProgramName GROUP BY %s"
			+ "\n ) td ON  td.%s"
			+ "\n LEFT JOIN ("
			+ "\n select  (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s " // dynamic select statements
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_wkly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s " + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select  sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa , sum(pm.attributedconversions1d)       attributedconversion %s"
			+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from  #tempScratchPad A )A"
			+ "\n join ams.productads_wkly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String PREMIUM_WEEKLY_QUERY_AGG_BU = "select vc.*,\n" +
			"       td.glanceViews,\n" +
			"       F.s_attributedSales14d,\n" +
			"       F.attributedUnits14d,\n" +
			"       isnull((F.s_attributedSales14d / nullif(vc.s_orderedrevenue, 0)) * 100, 0)                   salesPercent,\n" +
			"       G.clicks,\n" +
			"       G.spend,\n" +
			"       G.cpc,\n" +
			"       G.cpa,\n" +
			"       G.attributedconversion,\n" +
			"       ROUND(ISNULL(vc.s_orderedunits / NULLIF(td.glanceViews, 0) ::numeric(18, 2) * 100, 0), 2) as conversionRate\n" +
			"from (\n" +
			"         select sum(D.orderedrevenue * cer.exchange_rate)                                                                s_orderedrevenue,\n" +
			"                sum(D.orderedunits)                                                                  s_orderedunits,\n" +
			"                sum(B.shippedcogs * cer.exchange_rate)                                                                   s_shippedcogs,\n" +
			"                sum(B.shippedunits)                                                                  s_shippedunits,\n" +
			"                sum(C.shippedrevenue * cer.exchange_rate)                                                                s_shippedrevenue,\n" +
			"                sum(E.availableinventory)                                                            s_unitsinstock,\n" +
			"                ROUND(s_shippedrevenue / isnull(nullif(s_shippedunits, 0), 1), 2)                    asp\n"
			+ "\n %s " // dynamic select statements
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_weekly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_weekly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_weekly D ON D.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND D.date_sk = B.date_sk AND D.sellingprogramname = B.sellingprogramname AND D.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_inventoryforecast E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.iscurrent = true"
			+ "\n LEFT JOIN vc.mvw_lost_opportunity F ON F.date_sk = B.date_sk AND F.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk"
			+ "\n %s AND B.sellingprogramname = '%s'" // where
			// clause
			+ "\n group by %s " + "\n )vc"
			+ "\n LEFT JOIN ("
			+ "\n SELECT sum(mm.glanceViews) glanceViews "
			+ "\n %s" // dynamic select statements
			+ "\n FROM #tempScratchPad A "
			+ "\n JOIN vc.fact_arap_api_trafficdiagnostic_weekly mm ON mm.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk"
			+ "\n %s WHERE mm.date_sk BETWEEN %s AND %s and mm.iscurrent = True AND mm.sellingprogramname = '%s' GROUP BY %s"
			+ "\n ) td ON  td.%s"
			+ "\n LEFT JOIN ("
			+ "\n select  (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s " // dynamic select statements
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_wkly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s " + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select  sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa , sum(pm.attributedconversions1d)       attributedconversion %s"
			+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from  #tempScratchPad A )A"
			+ "\n join ams.productads_wkly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String PREMIUM_DAILY_QUERY = "select vc.*,td.glanceViews, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_orderedrevenue,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa,   G.attributedconversion, ROUND(ISNULL(vc.s_orderedunits / NULLIF(td.glanceViews,0) ::numeric(18,2) * 100,0), 2) as conversionRate"
			+ "\n from("
			+ "\n select sum(D.orderedrevenue) s_orderedrevenue, sum(D.orderedunits) s_orderedunits, sum(B.shippedcogs) s_shippedcogs, sum(B.shippedunits) s_shippedunits, sum(C.shippedrevenue) s_shippedrevenue,"
			+ "\n sum(E.availableinventory) s_unitsinstock, ROUND(s_shippedrevenue / isnull(nullif(s_shippedunits, 0), 1), 2) asp \n"
			+ "\n %s " // dynamic select statements
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_daily B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_daily C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_daily D ON D.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND D.date_sk = B.date_sk AND D.sellingprogramname = B.sellingprogramname AND D.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_inventoryforecast_daily E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_trafficdiagnostic_daily F  ON F.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND F.date_sk = B.date_sk AND F.sellingprogramname = B.sellingprogramname AND F.iscurrent = TRUE\n"
			+ "\n %s AND B.sellingprogramname = :sellingProgramName" // where
			// clause
			+ "\n group by %s " + "\n )vc"
			+ "\n LEFT JOIN ("
			+ "\n SELECT sum(mm.glanceViews) glanceViews "
			+ "\n %s " // dynamic select statements
			+ "\n FROM #tempScratchPad A "
			+ "\n JOIN vc.fact_arap_api_trafficdiagnostic_daily mm ON mm.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk"
			+ "\n WHERE mm.date_sk BETWEEN :startDate and :endDate and mm.iscurrent = True AND mm.sellingprogramname = :sellingProgramName GROUP BY %s"
			+ "\n ) td ON td.%s"
			+ "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s " // dynamic select statements
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_dly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa,\n" +
			"           sum(pm.attributedconversions14d) attributedconversion"
			+ "\n %s " // dynamic select statements
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_dly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String PREMIUM_DAILY_QUERY_AGG_BU = "select vc.*,td.glanceViews, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_orderedrevenue,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa,   G.attributedconversion, ROUND(ISNULL(vc.s_orderedunits / NULLIF(td.glanceViews,0) ::numeric(18,2) * 100,0), 2) as conversionRate"
			+ "\n from("
			+ "\n select sum(D.orderedrevenue * cer.exchange_rate) s_orderedrevenue, sum(D.orderedunits) s_orderedunits, sum(B.shippedcogs * cer.exchange_rate) s_shippedcogs, sum(B.shippedunits) s_shippedunits, sum(C.shippedrevenue * cer.exchange_rate) s_shippedrevenue,"
			+ "\n sum(E.availableinventory) s_unitsinstock, ROUND(s_shippedrevenue / isnull(nullif(s_shippedunits, 0), 1), 2) asp \n"
			+ "\n %s " // dynamic select statements
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_daily B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_daily C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_daily D ON D.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND D.date_sk = B.date_sk AND D.sellingprogramname = B.sellingprogramname AND D.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_inventoryforecast_daily E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_trafficdiagnostic_daily F  ON F.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND F.date_sk = B.date_sk AND F.sellingprogramname = B.sellingprogramname AND F.iscurrent = TRUE\n"
			+ "\n %s AND B.sellingprogramname = '%s'" // where
			// clause
			+ "\n group by %s " + "\n )vc"
			+ "\n LEFT JOIN ("
			+ "\n SELECT sum(mm.glanceViews) glanceViews "
			+ "\n %s " // dynamic select statements
			+ "\n FROM #tempScratchPad A "
			+ "\n JOIN vc.fact_arap_api_trafficdiagnostic_daily mm ON mm.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk"
			+ "\n %s WHERE mm.date_sk BETWEEN %s AND %s and mm.iscurrent = True AND mm.sellingprogramname = '%s' GROUP BY %s"
			+ "\n ) td ON td.%s"
			+ "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s " // dynamic select statements
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_dly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa,\n" +
			"           sum(pm.attributedconversions14d) attributedconversion"
			+ "\n %s " // dynamic select statements
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_dly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String SELLER_AND_VENDOR_BASIC_QUERY = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, G.clicks, G.spend, G.cpc, G.cpa ,G.attributedconversion"
			+ "\n from("
			+ "\n SELECT SUM(s_shippedunits) s_shippedunits "
			+ "\n %s " // dynamic select statements
			+ "\n FROM("
			+ "\n SELECT sum(B.shippedunits) s_shippedunits"
			+ "\n %s " // dynamic select statements
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s AND B.sellingprogramname = :sellingProgramName " // where
			// clause
			+ "\n group by %s "
			+ "\n union all"
			+ "\n SELECT sum(B.shippedunits) s_shippedunits"
			+ "\n %s " // dynamic select statements
			+ "\n FROM #tempScratchPad A"
			+ "\n JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s " // where
			// clause
			+ "\n GROUP BY %s"
			+ "\n )result"
			+ "\n GROUP BY result.%s"
			+ "\n )vc"
			+ "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s " // dynamic select statements
			+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_%s mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa"+
			"           ,sum(pm.attributedconversions14d) attributedconversion"
			+ "\n %s " // dynamic select statements
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_%s pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String SELLER_AND_VENDOR_BASIC_QUERY_AGG_BU = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, G.clicks, G.spend, G.cpc, G.cpa ,G.attributedconversion"
			+ "\n from("
			+ "\n SELECT SUM(s_shippedunits) s_shippedunits "
			+ "\n %s " // dynamic select statements
			+ "\n FROM("
			+ "\n SELECT sum(B.shippedunits) s_shippedunits"
			+ "\n %s " // dynamic select statements
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s "
			+ "\n %s AND B.sellingprogramname = '%s'" // where
			// clause
			+ "\n group by %s "
			+ "\n union all"
			+ "\n SELECT sum(B.shippedunits) s_shippedunits"
			+ "\n %s " // dynamic select statements
			+ "\n FROM #tempScratchPad A"
			+ "\n JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s "
			+ "\n %s " // where
			// clause
			+ "\n GROUP BY %s"
			+ "\n )result"
			+ "\n GROUP BY result.%s"
			+ "\n )vc"
			+ "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s " // dynamic select statements
			+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_%s mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa"+
			"           ,sum(pm.attributedconversions14d) attributedconversion"
			+ "\n %s " // dynamic select statements
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_%s pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String SELLER_AND_HYBRID_VENDOR_QUERY =
			"select vc.*, F.s_attributedSales14d, F.attributedUnits14d, G.clicks, G.spend, G.cpc, G.cpa ,G.attributedconversion"
					+ "\n from("
					+ "\n SELECT  SUM(s_shippedunits) s_shippedunits "
					+ "\n %s " // dynamic select statements
					+ "\n FROM("
					+ "\n SELECT sum(B.shippedunits) s_shippedunits %s "
					+ "\n from #tempScratchPad A"
					+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
					+ "\n %s AND B.sellingprogramname = :sellingProgramName " // where
					// clause
					+ "\n group by %s "
					+ "\n union all"
					+ "\n SELECT sum(B.shippedunits) s_shippedunits %s"
					+ "\n FROM #tempScratchPad A"
					+ "\n JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
					+ "\n %s " // where
					// clause
					+ "\n GROUP BY %s"
					+ "\n union all"
					+ "\n SELECT sum(B.shippedunits) s_shippedunits %s"
					+ "\n FROM #tempScratchPad A"
					+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
					+ "\n %s AND B.sellingprogramname = :sellingProgramName " // where
					// clause
					+ "\n GROUP BY %s"
					+ "\n )result"
					+ "\n GROUP BY result.%s"
					+ "\n )vc"
					+ "\n LEFT JOIN ("
					+ "\n select  (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
					+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
					+ "\n %s " // dynamic select statement
					+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
					+ "\n join ams.mediaasin_%s mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
					+ "\n where mm.datekey between :startDate and :endDate " + "\n group by %s " + "\n )F on F.%s"
					+ "\n LEFT JOIN ("
					+ "\n select  sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
					+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa"+
					"          , sum(pm.attributedconversions14d) attributedconversion"
					+ "\n %s " // dynamic select statement
					+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
					+ "\n join ams.productads_%s pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
					+ "\n where pm.datekey between :startDate and :endDate " + "\n group by %s" + "\n )G on G.%s"
					+ "\n order by %s";

	private final static String SELLER_AND_HYBRID_VENDOR_QUERY_AGG_BU =
			"select vc.*, F.s_attributedSales14d, F.attributedUnits14d, G.clicks, G.spend, G.cpc, G.cpa ,G.attributedconversion"
					+ "\n from("
					+ "\n SELECT  SUM(s_shippedunits) s_shippedunits "
					+ "\n %s " // dynamic select statements
					+ "\n FROM("
					+ "\n SELECT sum(B.shippedunits) s_shippedunits %s "
					+ "\n from #tempScratchPad A"
					+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
					+ "\n %s " // currencyExchange Join
					+ "\n %s AND B.sellingprogramname = '%s'" // where
					// clause
					+ "\n group by %s "
					+ "\n union all"
					+ "\n SELECT sum(B.shippedunits) s_shippedunits %s"
					+ "\n FROM #tempScratchPad A"
					+ "\n JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
					+ "\n %s " // currencyExchange Join
					+ "\n %s " // where
					// clause
					+ "\n GROUP BY %s"
					+ "\n union all"
					+ "\n SELECT sum(B.shippedunits) s_shippedunits %s"
					+ "\n FROM #tempScratchPad A"
					+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
					+ "\n %s " // currencyExchange Join
					+ "\n %s AND B.sellingprogramname = '%s'" // where
					// clause
					+ "\n GROUP BY %s"
					+ "\n )result"
					+ "\n GROUP BY result.%s"
					+ "\n )vc"
					+ "\n LEFT JOIN ("
					+ "\n select  (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
					+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
					+ "\n %s " // dynamic select statement
					+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
					+ "\n join ams.mediaasin_%s mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
					+ "\n %s where mm.datekey between %s and %s" + "\n group by %s " + "\n )F on F.%s"
					+ "\n LEFT JOIN ("
					+ "\n select  sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
					+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa"+
					"          , sum(pm.attributedconversions14d) attributedconversion"
					+ "\n %s " // dynamic select statement
					+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
					+ "\n join ams.productads_%s pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
					+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
					+ "\n order by %s";

	private final static String SELLER_AND_VENDOR_PREMIUM_QUERY = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.attributedUnits14d / nullif(vc.s_shippedrevenue,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa ,G.attributedconversion"
			+ "\n from("
			+ "\n SELECT SUM(s_shippedunits) s_shippedunits, SUM(s_shippedrevenue) s_shippedrevenue, ROUND(SUM(s_shippedrevenue) / isnull(nullif(SUM(s_shippedunits), 0), 1), 2) asp "
			+ "\n %s " // dynamic select statements
			+ "\n FROM("
			+ "\n SELECT sum(B.shippedunits) s_shippedunits,sum(C.shippedrevenue) s_shippedrevenue"
			+ "\n %s " // dynamic select statements
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n %s AND B.sellingprogramname = :sellingProgramName " // where
			// clause
			+ "\n group by %s "
			+ "\n union all"
			+ "\n SELECT sum(B.shippedunits) s_shippedunits,sum(B.shippedrevenue) s_shippedrevenue %s"
			+ "\n FROM #tempScratchPad A"
			+ "\n JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s " // where
			// clause
			+ "\n GROUP BY %s"
			+ "\n )result"
			+ "\n GROUP BY result.%s"
			+ "\n )vc"
			+ "\n LEFT JOIN ("
			+ "\n select  (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s " // dynamic select statements
			+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_%s mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate " + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa"+
			"        ,   sum(pm.attributedconversions14d) attributedconversion"
			+ "\n %s " // dynamic select statements
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_%s pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate " + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String SELLER_AND_VENDOR_PREMIUM_QUERY_AGG_BU = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.attributedUnits14d / nullif(vc.s_shippedrevenue,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa ,G.attributedconversion"
			+ "\n from("
			+ "\n SELECT SUM(s_shippedunits) s_shippedunits, SUM(s_shippedrevenue) s_shippedrevenue, ROUND(SUM(s_shippedrevenue) / isnull(nullif(SUM(s_shippedunits), 0), 1), 2) asp "
			+ "\n %s " // dynamic select statements
			+ "\n FROM("
			+ "\n SELECT sum(B.shippedunits) s_shippedunits,sum(C.shippedrevenue * cer.exchange_rate) s_shippedrevenue"
			+ "\n %s " // dynamic select statements
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n %s " // currencyExchange Join
			+ "\n %s AND B.sellingprogramname = '%s'" // where
			// clause
			+ "\n group by %s "
			+ "\n union all"
			+ "\n SELECT sum(B.shippedunits) s_shippedunits,sum(B.shippedrevenue * cer.exchange_rate) s_shippedrevenue %s"
			+ "\n FROM #tempScratchPad A"
			+ "\n JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s " // currencyExchange Join
			+ "\n %s " // where
			// clause
			+ "\n GROUP BY %s"
			+ "\n )result"
			+ "\n GROUP BY result.%s"
			+ "\n )vc"
			+ "\n LEFT JOIN ("
			+ "\n select  (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s " // dynamic select statements
			+ "\n from( select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_%s mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa"+
			"        ,   sum(pm.attributedconversions14d) attributedconversion"
			+ "\n %s " // dynamic select statements
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_%s pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n order by %s";

	private final static String BASIC_MONTHLY_QUERY = "select result.*, asp.one_time_price asp" + "\n from("
			+ "\n select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedcogs,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs) s_shippedcogs, sum(C.shippedunits) s_shippedunits, null s_shippedrevenue,"
			+ "\n 0 s_unitsinstock, 0 glanceViews"
			+ "\n %s" // dynamic select statement
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_monthly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n INNER JOIN vc.dim_date AS dimDate ON B.date_sk = dimDate.date_sk"
			+ "\n LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_monthly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.iscurrent = true AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname "
			+ "\n %s AND B.sellingprogramname = :sellingProgramName " + "\n group by %s " + "\n )vc" + "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s" //dynamic select statement
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_mtly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s " + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion "
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_mtly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n )result" + "\n LEFT JOIN #tempScratchPadPdp asp ON asp.%s"
			+ "\n order by result.%s";

	private final static String BASIC_MONTHLY_QUERY_AGG_BU = "select result.*, asp.one_time_price asp" + "\n from("
			+ "\n select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedcogs,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs * cer.exchange_rate) s_shippedcogs, sum(C.shippedunits) s_shippedunits, null s_shippedrevenue,"
			+ "\n 0 s_unitsinstock, 0 glanceViews"
			+ "\n %s" // dynamic select statement
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_monthly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n INNER JOIN vc.dim_date AS dimDate ON B.date_sk = dimDate.date_sk"
			+ "\n %s"
			+ "\n LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_monthly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.iscurrent = true AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname "
			+ "\n %s AND B.sellingprogramname = '%s' " + "\n group by %s " + "\n )vc" + "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s" //dynamic select statement
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_mtly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s " + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion "
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_mtly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n )result" + "\n LEFT JOIN #tempScratchPadPdp asp ON asp.%s"
			+ "\n order by result.%s";

	private final static String BASIC_WEEKLY_QUERY = "select result.*, asp.one_time_price asp" + "\n from("
			+ "\n select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedcogs,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs) s_shippedcogs, sum(C.shippedunits) s_shippedunits, null s_shippedrevenue,"
			+ "\n sum(E.availableinventory) s_unitsinstock, 0 glanceViews"
			+ "\n %s " //dynamic select
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_weekly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n INNER JOIN vc.dim_date AS dimDate ON B.date_sk = dimDate.date_sk"
			+ "\n LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_weekly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.iscurrent = true AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname "
			+ "\n LEFT JOIN vc.fact_arab_inventoryforecast E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.distributorview = B.distributorview AND E.iscurrent = true"
			+ "\n %s AND B.sellingprogramname = :sellingProgramName " + "\n group by %s " + "\n )vc" + "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s "
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_wkly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion"
			+ "\n %s "
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_wkly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n )result" + "\n LEFT JOIN #tempScratchPadPdp asp ON asp.%s"
			+ "\n order by result.%s";

	private final static String BASIC_WEEKLY_QUERY_AGG_BU = "select result.*, asp.one_time_price asp" + "\n from("
			+ "\n select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedcogs,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs * cer.exchange_rate) s_shippedcogs, sum(C.shippedunits) s_shippedunits, null s_shippedrevenue,"
			+ "\n sum(E.availableinventory) s_unitsinstock, 0 glanceViews"
			+ "\n %s " //dynamic select
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_weekly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n INNER JOIN vc.dim_date AS dimDate ON B.date_sk = dimDate.date_sk"
			+ "\n %s"
			+ "\n LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_weekly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.iscurrent = true AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname "
			+ "\n LEFT JOIN vc.fact_arab_inventoryforecast E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.distributorview = B.distributorview AND E.iscurrent = true"
			+ "\n %s AND B.sellingprogramname = '%s' " + "\n group by %s " + "\n )vc" + "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s "
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_wkly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s" + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion"
			+ "\n %s "
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_wkly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n )result" + "\n LEFT JOIN #tempScratchPadPdp asp ON asp.%s"
			+ "\n order by result.%s";

	private final static String BASIC_DAILY_QUERY = "select result.*, asp.one_time_price asp" + "\n from("
			+ "\n select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedcogs,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs) s_shippedcogs, sum(C.shippedunits) s_shippedunits, null s_shippedrevenue,"
			+ "\n sum(E.availableinventory) s_unitsinstock, 0 glanceViews"
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_daily B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n INNER JOIN vc.dim_date AS dimDate ON B.date_sk = dimDate.date_sk"
			+ "\n LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_daily C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.iscurrent = true AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname "
			+ "\n LEFT JOIN vc.fact_arab_inventoryforecast_daily E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.distributorview = B.distributorview AND E.iscurrent = true"
			+ "\n %s AND B.sellingprogramname = :sellingProgramName" + "\n group by %s " + "\n ) vc" + "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_dly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s " + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion "
			+ "\n %s "
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_dly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n )result" + "\n LEFT JOIN #tempScratchPadPdp asp ON asp.%s"
			+ "\n order by result.%s";

	private final static String BASIC_DAILY_QUERY_AGG_BU = "select result.*, asp.one_time_price asp" + "\n from("
			+ "\n select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedcogs,0)) * 100,0) salesPercent, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs * cer.exchange_rate) s_shippedcogs, sum(C.shippedunits) s_shippedunits, null s_shippedrevenue,"
			+ "\n sum(E.availableinventory) s_unitsinstock, 0 glanceViews"
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_daily B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n INNER JOIN vc.dim_date AS dimDate ON B.date_sk = dimDate.date_sk"
			+ "\n %s"
			+ "\n LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_daily C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.iscurrent = true AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname "
			+ "\n LEFT JOIN vc.fact_arab_inventoryforecast_daily E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.distributorview = B.distributorview AND E.iscurrent = true"
			+ "\n %s AND B.sellingprogramname = '%s'" + "\n group by %s " + "\n ) vc" + "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_dly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s " + "\n )F on F.%s"
			+ "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion "
			+ "\n %s "
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_dly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n )result" + "\n LEFT JOIN #tempScratchPadPdp asp ON asp.%s"
			+ "\n order by result.%s";

	private final static String HYBRID_PREMIUM_MONTHLY_QUERY = "select premium.*" + "\n from( "
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs) s_shippedcogs, sum(B.shippedunits) s_shippedunits, "
			+ "\n null s_shippedrevenue, 0 s_unitsinstock, sum(D.glanceviews) glanceViews "
			+ "\n %s"
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_monthly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_monthly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_trafficdiagnostic_monthly D  ON D.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND D.date_sk = B.date_sk AND D.sellingprogramname = B.sellingprogramname AND D.iscurrent = TRUE\n"
			+ "\n %s AND B.sellingprogramname = :sellingProgramName" // where
			// clause
			+ "\n group by %s " + "\n )premium";

	private final static String HYBRID_PREMIUM_MONTHLY_QUERY_AGG_BU = "select premium.*" + "\n from( "
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs * cer.exchange_rate) s_shippedcogs, sum(B.shippedunits) s_shippedunits, "
			+ "\n null s_shippedrevenue, 0 s_unitsinstock, sum(D.glanceviews) glanceViews "
			+ "\n %s"
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_monthly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_monthly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_trafficdiagnostic_monthly D  ON D.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND D.date_sk = B.date_sk AND D.sellingprogramname = B.sellingprogramname AND D.iscurrent = TRUE\n"
			+ "\n %s AND B.sellingprogramname = '%s'" // where
			// clause
			+ "\n group by %s " + "\n )premium";

	private final static String HYBRID_BASIC_MONTHLY_QUERY = "select basic.* " + "\n from( "
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs) s_shippedcogs, sum(C.shippedunits) s_shippedunits, null s_shippedrevenue, "
			+ "\n 0 s_unitsinstock, 0 glanceViews "
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_monthly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_monthly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.iscurrent = true AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname "
			+ "\n %s AND B.sellingprogramname = :sellingProgramName" // where
			// clause
			+ "\n group by %s " + "\n )basic";

	private final static String HYBRID_BASIC_MONTHLY_QUERY_AGG_BU = "select basic.* " + "\n from( "
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs * cer.exchange_rate) s_shippedcogs, sum(C.shippedunits) s_shippedunits, null s_shippedrevenue, "
			+ "\n 0 s_unitsinstock, 0 glanceViews "
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_monthly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s"
			+ "\n LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_monthly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.iscurrent = true AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname "
			+ "\n %s AND B.sellingprogramname = '%s'" // where
			// clause
			+ "\n group by %s " + "\n )basic";

	private final static String HYBRID_PREMIUM_WEEKLY_QUERY = "select premium.*" + "\n from( "
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs) s_shippedcogs, sum(B.shippedunits) s_shippedunits, "
			+ "\n null s_shippedrevenue, sum(E.availableinventory) s_unitsinstock, sum(F.glanceviews) glanceViews "
			+ "\n %s" //dynamic select
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_weekly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_weekly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_inventoryforecast E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_trafficdiagnostic_weekly F  ON F.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND F.date_sk = B.date_sk AND F.sellingprogramname = B.sellingprogramname AND F.iscurrent = TRUE\n"
			+ "\n %s AND B.sellingprogramname = :sellingProgramName" // where
			// clause
			+ "\n group by %s " + "\n )premium";

	private final static String HYBRID_PREMIUM_WEEKLY_QUERY_AGG_BU = "select premium.*" + "\n from( "
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs * cer.exchange_rate) s_shippedcogs, sum(B.shippedunits) s_shippedunits, "
			+ "\n null s_shippedrevenue, sum(E.availableinventory) s_unitsinstock, sum(F.glanceviews) glanceViews "
			+ "\n %s" //dynamic select
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_weekly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_weekly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_inventoryforecast E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_trafficdiagnostic_weekly F  ON F.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND F.date_sk = B.date_sk AND F.sellingprogramname = B.sellingprogramname AND F.iscurrent = TRUE\n"
			+ "\n %s AND B.sellingprogramname = '%s'" // where
			// clause
			+ "\n group by %s " + "\n )premium";

	private final static String HYBRID_BASIC_WEEKLY_QUERY = "select basic.* " + "\n from( "
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs) s_shippedcogs, sum(C.shippedunits) s_shippedunits, null s_shippedrevenue, "
			+ "\n sum(E.availableinventory) s_unitsinstock, 0 glanceViews "
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_weekly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_weekly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.iscurrent = true AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname"
			+ "\n LEFT JOIN vc.fact_arab_inventoryforecast E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.distributorview = B.distributorview AND E.iscurrent = true"
			+ "\n %s AND B.sellingprogramname = :sellingProgramName " // where
			// clause
			+ "\n group by %s " + "\n )basic";

	private final static String HYBRID_BASIC_WEEKLY_QUERY_AGG_BU = "select basic.* " + "\n from( "
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs * cer.exchange_rate) s_shippedcogs, sum(C.shippedunits) s_shippedunits, null s_shippedrevenue, "
			+ "\n sum(E.availableinventory) s_unitsinstock, 0 glanceViews "
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_weekly B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s"
			+ "\n LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_weekly C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.iscurrent = true AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname"
			+ "\n LEFT JOIN vc.fact_arab_inventoryforecast E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.distributorview = B.distributorview AND E.iscurrent = true"
			+ "\n %s AND B.sellingprogramname = '%s' " // where
			// clause
			+ "\n group by %s " + "\n )basic";

	private final static String HYBRID_PREMIUM_DAILY_QUERY = "select premium.*" + "\n from( "
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs) s_shippedcogs, sum(B.shippedunits) s_shippedunits, "
			+ "\n null s_shippedrevenue, sum(E.availableinventory) s_unitsinstock, sum(F.glanceviews) glanceViews "
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_daily B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_daily C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_inventoryforecast_daily E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_trafficdiagnostic_daily F  ON F.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND F.date_sk = B.date_sk AND F.sellingprogramname = B.sellingprogramname AND F.iscurrent = TRUE\n"
			+ "\n %s AND B.sellingprogramname = :sellingProgramName " // where
			// clause
			+ "\n group by %s " + "\n )premium";

	private final static String HYBRID_PREMIUM_DAILY_QUERY_AGG_BU = "select premium.*" + "\n from( "
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs * cer.exchange_rate) s_shippedcogs, sum(B.shippedunits) s_shippedunits, "
			+ "\n null s_shippedrevenue, sum(E.availableinventory) s_unitsinstock, sum(F.glanceviews) glanceViews "
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_daily B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s "
			+ "\n LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_daily C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_inventoryforecast_daily E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arap_api_trafficdiagnostic_daily F  ON F.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND F.date_sk = B.date_sk AND F.sellingprogramname = B.sellingprogramname AND F.iscurrent = TRUE\n"
			+ "\n %s AND B.sellingprogramname = '%s'" // where
			// clause
			+ "\n group by %s " + "\n )premium";

	private final static String HYBRID_BASIC_DAILY_QUERY = "select basic.* " + "\n from( "
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs) s_shippedcogs, sum(C.shippedunits) s_shippedunits, null s_shippedrevenue, "
			+ "\n sum(E.availableinventory) s_unitsinstock, 0 glanceViews "
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_daily B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_daily C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.iscurrent = true AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname "
			+ "\n LEFT JOIN vc.fact_arab_inventoryforecast_daily E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.distributorview = B.distributorview AND E.iscurrent = true"
			+ "\n %s AND B.sellingprogramname = :sellingProgramName " // where
			// clause
			+ "\n group by %s " + "\n )basic";

	private final static String HYBRID_BASIC_DAILY_QUERY_AGG_BU = "select basic.* " + "\n from( "
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(B.shippedcogs * cer.exchange_rate) s_shippedcogs, sum(C.shippedunits) s_shippedunits, null s_shippedrevenue, "
			+ "\n sum(E.availableinventory) s_unitsinstock, 0 glanceViews "
			+ "\n %s "
			+ "\n from #tempScratchPad A"
			+ "\n JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_daily B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true"
			+ "\n %s "
			+ "\n LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_daily C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.iscurrent = true AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname "
			+ "\n LEFT JOIN vc.fact_arab_inventoryforecast_daily E ON E.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND E.date_sk = B.date_sk AND E.distributorview = B.distributorview AND E.iscurrent = true"
			+ "\n %s AND B.sellingprogramname = '%s' " // where
			// clause
			+ "\n group by %s " + "\n )basic";

	private final static String HYBRID_MONTHLY_QUERY = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedcogs,0)) * 100,0) salesPercent, pdp.one_time_price asp, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(result.s_shippedcogs) s_shippedcogs, sum(result.s_shippedunits) s_shippedunits, null s_shippedrevenue "
			+ "\n %s "
			+ "\n from(" + "\n %s" // for premium query
			+ "\n union all" + "\n %s" // for basic query
			+ "\n )result" + "\n group by %s " + "\n )vc" + "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s "
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A ) A"
			+ "\n join ams.mediaasin_mtly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s"
			+ "\n )F on F.%s" + "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion"
			+ "\n %s "
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_mtly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n LEFT JOIN #tempScratchPadPdp pdp on pdp.%s"
			+ "\n order by %s";

	private final static String HYBRID_MONTHLY_QUERY_AGG_BU = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedcogs,0)) * 100,0) salesPercent, pdp.one_time_price asp, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(result.s_shippedcogs) s_shippedcogs, sum(result.s_shippedunits) s_shippedunits, null s_shippedrevenue "
			+ "\n %s "
			+ "\n from(" + "\n %s" // for premium query
			+ "\n union all" + "\n %s" // for basic query
			+ "\n )result" + "\n group by %s " + "\n )vc" + "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s "
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A ) A"
			+ "\n join ams.mediaasin_mtly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s"
			+ "\n )F on F.%s" + "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion"
			+ "\n %s "
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_mtly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n LEFT JOIN #tempScratchPadPdp pdp on pdp.%s"
			+ "\n order by %s";

	private final static String HYBRID_WEEKLY_QUERY = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedcogs,0)) * 100,0) salesPercent, pdp.one_time_price asp, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(result.s_shippedcogs) s_shippedcogs, sum(result.s_shippedunits) s_shippedunits, null s_shippedrevenue "
			+ "\n %s "
			+ "\n from(" + "\n %s" // for premium query
			+ "\n union all" + "\n %s" // for basic query
			+ "\n )result" + "\n group by result.%s " + "\n ) vc" + "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s "
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_wkly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s"
			+ "\n )F on F.%s" + "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion"
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_wkly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n LEFT JOIN #tempScratchPadPdp pdp on pdp.%s"
			+ "\n order by %s";

	private final static String HYBRID_WEEKLY_QUERY_AGG_BU = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedcogs,0)) * 100,0) salesPercent, pdp.one_time_price asp, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(result.s_shippedcogs) s_shippedcogs, sum(result.s_shippedunits) s_shippedunits, null s_shippedrevenue "
			+ "\n %s "
			+ "\n from(" + "\n %s" // for premium query
			+ "\n union all" + "\n %s" // for basic query
			+ "\n )result" + "\n group by result.%s " + "\n ) vc" + "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s "
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_wkly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s"
			+ "\n )F on F.%s" + "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion"
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_wkly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n LEFT JOIN #tempScratchPadPdp pdp on pdp.%s"
			+ "\n order by %s";

	private final static String HYBRID_DAILY_QUERY = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedcogs,0)) * 100,0) salesPercent, pdp.one_time_price asp, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(result.s_shippedcogs) s_shippedcogs, sum(result.s_shippedunits) s_shippedunits, null s_shippedrevenue "
			+ "\n %s"
			+ "\n from(" + "\n %s" // for premium query
			+ "\n union all" + "\n %s" // for basic query
			+ "\n )result" + "\n group by result.%s " + "\n ) vc" + "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku) + sum(mm.attributedsales14dothersku)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_dly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n where mm.datekey between :startDate and :endDate" + "\n group by %s"
			+ "\n )F on F.%s" + "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend) spend, sum(pm.spend)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion"
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_dly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n where pm.datekey between :startDate and :endDate" + "\n group by %s" + "\n )G on G.%s"
			+ "\n LEFT JOIN #tempScratchPadPdp pdp on pdp.%s"
			+ "\n order by %s";

	private final static String HYBRID_DAILY_QUERY_AGG_BU = "select vc.*, F.s_attributedSales14d, F.attributedUnits14d, isnull((F.s_attributedSales14d / nullif(vc.s_shippedcogs,0)) * 100,0) salesPercent, pdp.one_time_price asp, G.clicks, G.spend, G.cpc, G.cpa, G.attributedconversion"
			+ "\n from("
			+ "\n select null s_orderedrevenue, null s_orderedunits, sum(result.s_shippedcogs) s_shippedcogs, sum(result.s_shippedunits) s_shippedunits, null s_shippedrevenue "
			+ "\n %s"
			+ "\n from(" + "\n %s" // for premium query
			+ "\n union all" + "\n %s" // for basic query
			+ "\n )result" + "\n group by result.%s " + "\n ) vc" + "\n LEFT JOIN ("
			+ "\n select (sum(mm.attributedsales14dsamesku * cer.exchange_rate) + sum(mm.attributedsales14dothersku * cer.exchange_rate)) s_attributedSales14d,"
			+ "\n (sum(mm.attributedunitsordered14dsamesku) + sum(mm.attributedunitsordered14dothersku)) attributedUnits14d"
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.mediaasin_dly mm on mm.asin = A.asin_bk and mm.clientid = A.clientid and mm.countryid = A.countryid"
			+ "\n %s where mm.datekey between %s and %s" + "\n group by %s"
			+ "\n )F on F.%s" + "\n LEFT JOIN ("
			+ "\n select sum(pm.clicks) clicks, sum(pm.spend * cer.exchange_rate) spend, sum(pm.spend * cer.exchange_rate)/isnull(nullif(sum(pm.clicks), 0), 1) cpc,"
			+ "\n sum(pm.spend * cer.exchange_rate) / isnull(nullif(sum(pm.attributedconversions14d), 0), 1) cpa, sum(pm.attributedconversions1d) attributedconversion"
			+ "\n %s"
			+ "\n from( 	select distinct A.asin_bk, A.clientid, A.countryid %s from #tempScratchPad A )A"
			+ "\n join ams.productads_dly pm on pm.asin = A.asin_bk and pm.clientid = A.clientid and pm.countryid = A.countryid"
			+ "\n %s where pm.datekey between %s and %s" + "\n group by %s" + "\n )G on G.%s"
			+ "\n LEFT JOIN #tempScratchPadPdp pdp on pdp.%s"
			+ "\n order by %s";


	@Override
	public Pair<Long, List<SlicerDataModel>> getAggregatedAsinDataByFilter(RetailSlicerFilter filter) {

		final var nameQueryPair = getTempTableNameAndQuery(filter);
		final String TABLE_NAME = nameQueryPair.getLeft();
		final String TEMP_TABLE_QUERY = nameQueryPair.getRight();
		final Pair<String, MapSqlParameterSource> queryWithParams = getAsinAggregateQuery(filter, TABLE_NAME);

		redshiftTemplate.execute(TEMP_TABLE_QUERY);
		String query = queryWithParams.getLeft();

		if (query != null) {

			MapSqlParameterSource params = queryWithParams.getRight();
			List<Map<String, Object>> resultRows = redshiftNamedParameterJdbcTemplate.queryForList(query, params);
			List<SlicerDataModel> results = new ArrayList<>();
			long totalCount = 0L;
			if (resultRows.size() > 0) {
				Object rowObject = resultRows.get(0).get("totalrows");
				totalCount = rowObject == null ? null : (Long) rowObject;

				Map<Long, List<Map<String, Object>>> index = resultRows.stream()
						.collect(Collectors.groupingBy(x -> (Long) x.get("asinid"), LinkedHashMap::new, Collectors.toList()));

				for (Map.Entry<Long, List<Map<String, Object>>> entry : index.entrySet()) {
					Long asinId = entry.getValue().get(0).get("asinid") == null ? null
							: (Long) entry.getValue().get(0).get("asinid");
					String asin = entry.getValue().get(0).get("asin") == null ? null
							: (String) entry.getValue().get(0).get("asin");
					String asinTitle = entry.getValue().get(0).get("asinTitle") == null ? null
							: (String) entry.getValue().get(0).get("asinTitle");
					String clientAccountName = entry.getValue().get(0).get("clientAccountName") == null ? null
							: (String) entry.getValue().get(0).get("clientAccountName");

					Map<String, Double> dateValues = new LinkedHashMap<>();
					List<Map<String, Object>> rows = entry.getValue();
					rows.forEach(y -> {

						String date = ((Integer) y.get("date")).toString();
						String dateKey = LocalDate
								.parse(date, DateTimeFormatter.ofPattern("yyyyMMdd"))
								.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
						Double metric_value = y.get("metric_value")== null ? null : Double.parseDouble(y.get("metric_value").toString());
						dateValues.put(dateKey, metric_value);
					});

					results.add(SlicerDataModel.buildForAsinAggregate(asinId, asin, asinTitle, clientAccountName, dateValues));
				}
			}

			return Pair.of(totalCount, results);
		} else
			return Pair.of(0L, new ArrayList<>());
	}

	@Override
	public Pair<Long, List<SlicerDataModel>> getAggregatedAsinDataByFilterAggBU(RetailSlicerFilter filter, String aggBUIds) {

		final var nameQueryPair = getTempTableNameAndQueryAggBU(filter, aggBUIds);
		final String TABLE_NAME = nameQueryPair.getLeft();
		final String TEMP_TABLE_QUERY = nameQueryPair.getRight();
		final String query = getAsinAggregateQueryAggBU(filter, TABLE_NAME);

		redshiftTemplate.execute(TEMP_TABLE_QUERY);

		if (query != null) {

			List<Map<String, Object>> resultRows = redshiftTemplate.queryForList(query);
			List<SlicerDataModel> results = new ArrayList<>();
			long totalCount = 0L;
			if (resultRows.size() > 0) {
				Object rowObject = resultRows.get(0).get("totalrows");
				totalCount = rowObject == null ? null : (Long) rowObject;

				Map<Long, List<Map<String, Object>>> index = resultRows.stream()
						.collect(Collectors.groupingBy(x -> (Long) x.get("asinid")));

				for (Map.Entry<Long, List<Map<String, Object>>> entry : index.entrySet()) {
					Long asinId = entry.getValue().get(0).get("asinid") == null ? null
							: (Long) entry.getValue().get(0).get("asinid");
					String asin = entry.getValue().get(0).get("asin") == null ? null
							: (String) entry.getValue().get(0).get("asin");
					Integer businessUnitId = entry.getValue().get(0).get("businessunit_bk") == null ? null
							: (Integer) entry.getValue().get(0).get("businessunit_bk");
					String businessUnit = entry.getValue().get(0).get("businessunitname") == null ? null
							: (String) entry.getValue().get(0).get("businessunitname");
					String asinTitle = entry.getValue().get(0).get("asinTitle") == null ? null
							: (String) entry.getValue().get(0).get("asinTitle");
					String clientAccountName = entry.getValue().get(0).get("clientAccountName") == null ? null
							: (String) entry.getValue().get(0).get("clientAccountName");

					Map<String, Double> dateValues = new LinkedHashMap<>();
					List<Map<String, Object>> rows = entry.getValue();
					rows.forEach(y -> {

						String date = ((Integer) y.get("date")).toString();
						String dateKey = LocalDate
								.parse(date, DateTimeFormatter.ofPattern("yyyyMMdd"))
								.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
						Double metric_value = y.get("metric_value")== null ? null : Double.parseDouble(y.get("metric_value").toString());
						dateValues.put(dateKey, metric_value);
					});

					results.add(SlicerDataModel.buildForAsinAggregateAggBU(asinId, asin,businessUnitId.longValue() ,businessUnit, asinTitle, clientAccountName, dateValues));
				}
			}

			return Pair.of(totalCount, results);
		} else
			return Pair.of(0L, new ArrayList<>());
	}

	private void sortList(List<SlicerDataModel> slicerDataModelList, Boolean orderAscending, String orderAttribute) {
		if (orderAscending) {
			if (orderAttribute.equals("asin"))
				slicerDataModelList.sort(Comparator.comparing(SlicerDataModel::getAsin, Comparator.nullsLast(Comparator.naturalOrder())));
			else if (orderAttribute.equals("asinTitle"))
				slicerDataModelList.sort(Comparator.comparing(SlicerDataModel::getAsinTitle, Comparator.nullsLast(Comparator.naturalOrder())));
			else if (orderAttribute.equals("clientAccountName"))
				slicerDataModelList.sort(Comparator.comparing(SlicerDataModel::getClientAccountName, Comparator.nullsLast(Comparator.naturalOrder())));
		} else {
			if (orderAttribute.equals("asin"))
				slicerDataModelList.sort(Comparator.comparing(SlicerDataModel::getAsin, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
			else if (orderAttribute.equals("asinTitle"))
				slicerDataModelList.sort(Comparator.comparing(SlicerDataModel::getAsinTitle, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
			else if (orderAttribute.equals("clientAccountName"))
				slicerDataModelList.sort(Comparator.comparing(SlicerDataModel::getClientAccountName, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
		}
	}


	@Override
	public List<SlicerDataModel> getAggregatedMetricDataByFilter(RetailSlicerFilter filter) {

		final var nameQueryPair = getTempTableNameAndQuery(filter);
		final String TABLE_NAME = nameQueryPair.getLeft();
		final String TEMP_TABLE_QUERY = nameQueryPair.getRight();
		final Pair<String, MapSqlParameterSource> queryWithParams = getAggregateQuery(filter, TABLE_NAME);
		final String query = queryWithParams.getLeft();
		final MapSqlParameterSource params = queryWithParams.getRight();

		redshiftTemplate.execute(TEMP_TABLE_QUERY);

		if (query != null) {
			return redshiftNamedParameterJdbcTemplate.query(query, params, resultSet -> {
				List<SlicerDataModel> results = new ArrayList<>();
				while (resultSet.next()) {
					results.add(SlicerDataModel.buildForSegmentAggregate(resultSet, filter.getMetric()));
				}
				return results;
			});
		} else
			return new ArrayList<>();
	}

	@Override
	public List<SlicerDataModel> getAggregatedMetricDataByFilterAggBU(RetailSlicerFilter filter, String aggBUIds) {

		final var nameQueryPair = getTempTableNameAndQueryAggBU(filter, aggBUIds);
		final String TABLE_NAME = nameQueryPair.getLeft();
		final String TEMP_TABLE_QUERY = nameQueryPair.getRight();
		final String query = getAggregateQueryAggBU(filter, TABLE_NAME);

		redshiftTemplate.execute(TEMP_TABLE_QUERY);

		if (query != null) {
			return redshiftTemplate.query(query, resultSet -> {
				List<SlicerDataModel> results = new ArrayList<>();
				while (resultSet.next()) {
					results.add(SlicerDataModel.buildForSegmentAggregate(resultSet, filter.getMetric()));
				}
				return results;
			});
		} else
			return new ArrayList<>();
	}

	@Override
	public List<SummaryTableModel> getRetailSummaryTableData(RetailSummaryFilter filter) {

		List<SummaryTableModel> results = new ArrayList<>();
		String sql;
		LocalDate startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval());
		LocalDate endDate = getNormalizedEndDate(filter.getEndDate(), filter.getInterval());
		String tempTableName = String.format("#tempScratchPad_%s", UUID.randomUUID().toString().replace("-", StringUtils.EMPTY));

		Pair<String, MapSqlParameterSource> queryParamsPair = RetailScratchPadDBQuery.createTempTableQueryForSummary(filter);

		sql = queryParamsPair.getLeft();
		sql = sql.replace("#tempScratchPad_", tempTableName);

		var subQueries = sql.split(";");

		redshiftTemplate.execute(subQueries[0]+ " ; " + subQueries[1]+";");
		redshiftNamedParameterJdbcTemplate.update( subQueries[2], queryParamsPair.getRight());
		redshiftTemplate.execute(subQueries[3]);

		if (filter.getClientCategory() != ClientAccountCategory.PREMIUM &&
				filter.getClientAccountType() != ClientAccountType.BOTH) {
			Pair<String, MapSqlParameterSource> pdpQueryParamsPair  = RetailScratchPadDBQuery.createPdpTempTableForSummary(filter);

			sql = pdpQueryParamsPair.getLeft();
			subQueries = sql.split(";");

			redshiftTemplate.execute(subQueries[0]+ " ; " + subQueries[1]+";");
			redshiftNamedParameterJdbcTemplate.update( subQueries[2], pdpQueryParamsPair.getRight());
			redshiftTemplate.execute(subQueries[3]);
		}


		Pair<String, MapSqlParameterSource> summaryQueryParamsPair = summaryTableQuery(filter.getClientAccountType(), filter.getClientCategory(), filter.getInterval(), filter.getBusinessUnitId(),
				startDate, endDate, filter.getDistributorView(), filter.getGroupBy().toString(), filter.getRetailerPlatform());

		sql = summaryQueryParamsPair.getLeft();
		sql = sql.replace("#tempScratchPad_", tempTableName);

		redshiftNamedParameterJdbcTemplate.query(sql, summaryQueryParamsPair.getRight(),
				resultSet -> {
					do {
						results.add(SummaryTableModel.build(resultSet));
					}
					while 	(resultSet.next());
				});

		return results;

	}

	@Override
	@Transactional(transactionManager = "redshiftTransactionManager", propagation = Propagation.NOT_SUPPORTED)
	public List<SummaryTableModel> getRetailSummaryTableDataAggBU(RetailSummaryFilter filter, String agBUIds) {

		List<SummaryTableModel> results = new ArrayList<>();
		String sql;
		LocalDate startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval());
		LocalDate endDate = getNormalizedEndDate(filter.getEndDate(), filter.getInterval());

		final String tempTableName = String.format("#tempScratchPad_%s",
				UUID.randomUUID().toString().replace("-", StringUtils.EMPTY));

		final String TEMP_TABLE_QUERY = RetailScratchPadDBQuery.createTempTableQueryForSummaryAggBU(filter,agBUIds,tempTableName);

		redshiftTemplate.execute(TEMP_TABLE_QUERY);

		if (filter.getClientCategory() != ClientAccountCategory.PREMIUM &&
				filter.getClientAccountType() != ClientAccountType.BOTH) {
			sql = RetailScratchPadDBQuery.createPdpTempTableForSummaryAggBU(filter);
			sql = sql.replace("#tempScratchPad", tempTableName);
			redshiftTemplate.execute(sql);
		}


		sql = summaryTableQueryAggBU(filter.getClientAccountType(), filter.getClientCategory(), filter.getInterval(), agBUIds,filter.getCurrencyCode(),
				startDate, endDate, filter.getDistributorView(), filter.getGroupBy().toString(), filter.getRetailerPlatform(), tempTableName);

		redshiftTemplate.query(sql, resultSet -> {

			do {

				results.add(SummaryTableModel.build(resultSet));
			}
			while 	(resultSet.next());

		});

		return results;
	}

	public Pair<String, MapSqlParameterSource> getAsinAggregateQuery(RetailSlicerFilter filter, String tempTableName) {

		String query = null;
		if (filter.getPagingAttributes().getOrderAttribute() == null)
			filter.getPagingAttributes().setOrderAttribute("asinId");

		// Figure out if the sorting column is actually one of the date columns.
		// In that case we will have to manipulate the ordering attribute to correspond
		// to formatted column alias
		if (Stream.of("asinId", "asin", "asinTitle", "clientAccountName")
				.noneMatch(x -> x.equals(filter.getPagingAttributes().getOrderAttribute()))) {

			String[] splitDate = filter.getPagingAttributes().getOrderAttribute().split("/");

			// Splitting the date string on '/' should have a size of 3. Just adding a check
			// to ensure that is happening.
			if (splitDate.length == 3)
				filter.getPagingAttributes().setOrderAttribute(String.format("_%s%s%s", // Format MM/dd/yyyy as
						// _yyyyMMdd
						splitDate[2], splitDate[0], splitDate[1]));
		}

		if (filter.getPagingAttributes().getOrderAscending() == null)
			filter.getPagingAttributes().setOrderAscending(Boolean.FALSE);

		Integer limit = filter.getPagingAttributes().getPageSize();
		Integer offset = (filter.getPagingAttributes().getPage() - 1) * limit;

		String selectSql = "With slicerTemp as (%s) SELECT (Select count(distinct asinId) from slicerTemp) totalRows ,A.asinId ,A.asin_bk asin ,A.asin_title asinTitle ,A.client_account_name clientAccountName, SUM(A.%s) OVER (PARTITION BY A.asinId, A.date_sk) metric_value, A.date_sk date FROM slicerTemp A " +
				" Inner Join (Select distinct asinId from slicerTemp ORDER BY %s %s ASC, date_sk NULLS LAST LIMIT %d OFFSET %d) B On A.asinId=B.asinId " +
				" ORDER BY %3$s %4$s NULLS LAST;";
		final String startDate = filter.getStartDate().replace("-", StringUtils.EMPTY);
		final String endDate = filter.getEndDate().replace("-", StringUtils.EMPTY);

		final String CATEGORY_KEY = filter.getClientCategory() == ClientAccountCategory.PREMIUM ? "arap_api"
				: filter.getClientCategory() == ClientAccountCategory.BASIC ? "arab_api" : StringUtils.EMPTY;
		final String CATEGORY_KEY_NON_API = filter.getClientCategory() == ClientAccountCategory.PREMIUM ? "arap"
				: filter.getClientCategory() == ClientAccountCategory.BASIC ? "arab" : StringUtils.EMPTY;
		final String INTERVAL_KEY_MEDIA = filter.getInterval() == Interval.DAILY ? "dly"
				: filter.getInterval() == Interval.WEEKLY ? "wkly"
				: filter.getInterval() == Interval.MONTHLY ? "mtly" : StringUtils.EMPTY;

		String sellingProgramName= "AMAZON_RETAIL";

		if(filter.getRetailerPlatform()!=null)
			sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";

		String sellingProgramCheck = " AND salesTable.sellingprogramname = :sellingProgramName";
		String sellerMetricColumn = "";

		switch (filter.getMetric()) {


			case SHIPPED_COGS:
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM
						|| filter.getClientCategory() == ClientAccountCategory.BASIC)
					query = String.format(
							"SELECT tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk ,SUM(salesTable.shippedcogs) shippedCogs FROM %s tempTable JOIN vc.fact_%s_salesdiagnostic_shippedcogs_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk",
							tempTableName, CATEGORY_KEY, filter.getInterval().toString().toLowerCase(),
							sellingProgramCheck);
				else if (filter.getClientCategory() == ClientAccountCategory.HYBRID)
					query = String.format(
							"SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(salesTable.shippedcogs) shippedCogs FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk UNION ALL SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(salesTable.shippedcogs) shippedCogs FROM %s tempTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk",
							tempTableName, filter.getInterval().toString().toLowerCase(),
							sellingProgramCheck, tempTableName, filter.getInterval().toString().toLowerCase(),
							sellingProgramCheck);
				break;

			case SHIPPED_UNITS:
				switch (filter.getClientAccountType()) {
					case SELLER:
						query = String.format(
								"SELECT tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk ,SUM(salesTable.shippedunits) shippedUnits FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk",
								tempTableName, filter.getInterval().toString().toLowerCase());
						break;
					case VENDOR:
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							query = String.format(
									"SELECT tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk ,SUM(salesTable.shippedunits) shippedUnits FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk",
									tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck);
						else if (filter.getClientCategory() == ClientAccountCategory.BASIC)
							query = String.format(
									"SELECT tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk ,SUM(salesTable.shippedunits) shippedUnits FROM %s tempTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk",
									tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck);
						else if (filter.getClientCategory() == ClientAccountCategory.HYBRID)
							query = String.format(
									"SELECT tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk ,SUM(salesTable.shippedunits) shippedUnits FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk UNION ALL SELECT tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk ,SUM(salesTable.shippedunits) shippedUnits FROM %s tempTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk",
									tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck,
									tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck);
						break;
					case BOTH:
						if (filter.getClientCategory() == ClientAccountCategory.BASIC)
							query = String.format(
									"select result.asinId , result.asin_bk , result.asin_title , result.client_account_name , result.date_sk , SUM(result.shippedunits) OVER ( PARTITION BY result.asinId ,result.date_sk ) shippedUnits from ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(salesTable.shippedunits) shippedUnits FROM %s tempTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk UNION ALL SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(salesTable.shippedunits) shippedUnits FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk ) result",
									tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck,
									tempTableName, filter.getInterval().toString().toLowerCase());
						else if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							query = String.format(
									"SELECT result.asinId ,result.asin_bk ,result.asin_title ,result.client_account_name ,result.date_sk ,SUM(result.shippedunits) OVER ( PARTITION BY result.asinId ,result.date_sk ) shippedUnits FROM ( SELECT tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk ,SUM(salesTable.shippedunits) shippedUnits FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s salesTable ON salesTable.link_clientaccount_asin_sk = tempTable.link_clientaccount_asin_sk AND salesTable.iscurrent = true WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk UNION ALL SELECT tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk ,SUM(salesTable.shippedunits) shippedUnits FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk ) result",
									tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck,
									tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck);
						else if(filter.getClientCategory() == ClientAccountCategory.HYBRID)
							query = String.format(
									"select result.asinId , result.asin_bk , result.asin_title , result.client_account_name , result.date_sk , SUM(result.shippedunits) OVER ( PARTITION BY result.asinId ,result.date_sk ) shippedUnits from ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, SUM(salesTable.shippedunits) OVER ( PARTITION BY tempTable.asinId ,salesTable.date_sk ) shippedUnits FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s salesTable ON salesTable.link_clientaccount_asin_sk = tempTable.link_clientaccount_asin_sk AND salesTable.iscurrent = true WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk UNION ALL SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, SUM(salesTable.shippedunits) OVER ( PARTITION BY tempTable.asinId, salesTable.date_sk ) shippedUnits FROM %s tempTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk UNION ALL SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, SUM(salesTable.shippedunits) OVER ( PARTITION BY tempTable.asinId, salesTable.date_sk ) shippedUnits FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk ) result",
									tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck,
									tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck,
									tempTableName, filter.getInterval().toString().toLowerCase());
						break;
				}
				break;

			case SHIPPED_REVENUE:
				switch (filter.getClientAccountType()) {
					case SELLER:
						query = String.format(
								"SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, salesTable.date_sk, tempTable.client_account_name, SUM(salesTable.shippedrevenue) shippedRevenue FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk",
								tempTableName, filter.getInterval().toString().toLowerCase());
						break;
					case VENDOR:
						// SHIPPED_REVENUE is specific to ARAP only
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							query = String.format(
									"SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(salesTable.shippedrevenue) shippedRevenue FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk",
									tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck);
						break;
					case BOTH:
						query = String.format(
								"select result.asinId , result.asin_bk , result.asin_title , result.client_account_name , result.date_sk , SUM(result.shippedrevenue) OVER ( PARTITION BY result.asinId ,result.date_sk ) shippedRevenue from ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(salesTable.shippedrevenue) shippedrevenue FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s salesTable ON salesTable.link_clientaccount_asin_sk = tempTable.link_clientaccount_asin_sk AND salesTable.iscurrent = true WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk UNION ALL SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(salesTable.shippedrevenue) shippedrevenue FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk ) result",
								tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck,
								tempTableName, filter.getInterval().toString().toLowerCase());
						break;
				}
				break;

			case ORDERED_REVENUE:
				// ORDERED_REVENUE and ORDERED_UNITS are specific to ARAP only
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
					query = String.format(
							"SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(salesTable.orderedrevenue) orderedRevenue FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE%s GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk",
							tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck);
				break;

			case ORDERED_UNITS:
				// ORDERED_REVENUE and ORDERED_UNITS are specific to ARAP only
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
					query = String.format(
							"SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(salesTable.orderedunits) orderedUnits FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE%s GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk",
							tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck);
				break;

			case CONVERSION_RATE:
				// CONVERSION_RATE is specific to ARAP only
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
					query = String.format(
							"SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, ROUND(SUM(salesTable.orderedunits)/ NULLIF(SUM(traffic.glanceviews), 0) ::numeric(18,2) *100, 2) conversionRate FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk JOIN vc.fact_arap_api_trafficdiagnostic_%s traffic ON salesTable.link_clientaccount_asin_sk = traffic.link_clientaccount_asin_sk AND salesTable.date_sk = traffic.date_sk AND salesTable.sellingprogramname = traffic.sellingprogramname WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE AND traffic.iscurrent = TRUE%s GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk",
							tempTableName, filter.getInterval().toString().toLowerCase(),filter.getInterval().toString().toLowerCase(), sellingProgramCheck);
				break;

			case AVERAGE_SELLING_OR_OBSERVED_PRICE:
				switch (filter.getClientAccountType()) {
					case SELLER:
						query = String.format(
								"SELECT result.asinId , result.asin_bk , result.asin_title , result.client_account_name , result.date_sk , ROUND(SUM(result.shippedrevenue) OVER (PARTITION BY result.asinId, result.date_sk) / NULLIF(SUM(result.shippedunits) OVER (PARTITION BY result.asinId, result.date_sk), 0), 2) averageSellingOrObservedPrice FROM ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(salesTable.shippedrevenue) shippedrevenue, SUM(salesTable.shippedunits) shippedunits FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s salesTable ON salesTable.link_clientaccount_asin_sk = tempTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE AND salesTable.distributorview = :distributorView GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk ) result",
								tempTableName,
								filter.getInterval().toString().toLowerCase());
						break;
					case VENDOR:
						final String GROUPING_KEY = filter.getInterval() == Interval.MONTHLY ? "firstdayofmonth"
								: filter.getInterval() == Interval.WEEKLY ? "firstdayofweek"
								: filter.getInterval() == Interval.DAILY ? "date" : StringUtils.EMPTY;
						// ASP can only be computed for ARAP clients since it needs Shipped Revenue data
						// that is available for ARAP only.
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							query = String.format(
									"select result.asinId ,result.asin_bk ,result.asin_title ,result.client_account_name ,result.date_sk ,ROUND(SUM(result.shippedrevenue) OVER (PARTITION BY result.asinId, result.date_sk) / NULLIF(SUM(result.shippedunits) OVER (PARTITION BY result.asinId, result.date_sk), 0), 2) averageSellingOrObservedPrice FROM ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(revenueTable.shippedrevenue) shippedrevenue, SUM(salesTable.shippedunits) shippedunits FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s revenueTable ON revenueTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk AND salesTable.date_sk = revenueTable.date_sk AND salesTable.distributorview = revenueTable.distributorview AND salesTable.sellingprogramname = revenueTable.sellingprogramname WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE AND revenueTable.iscurrent = TRUE AND salesTable.distributorview = :distributorView%s GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk ) result",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									filter.getInterval().toString().toLowerCase(), sellingProgramCheck);
							// This case will execute for both BASIC and HYBRID selections to get AOP.
						else {
							// Adding a filter for timestamp within PDP table before filtering/joining dates
							// for DIM_DATE table significantly reduces the query cost.
							// These two variables are formatted to represent the start and end dates as
							// timestamps to include the entire 'time' between the dates as well.
							query = String.format(
									"SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, result.date_sk, AVG(result.one_time_price) OVER (PARTITION BY result.asin, result.country, result.%s) averageSellingOrObservedPrice FROM ( SELECT dimDate.%s, pdp.asin, pdp.country, dimDate.date_sk, AVG(TO_NUMBER(NULLIF(TRIM(one_time_price), ''), '999999999D999S')) AS one_time_price FROM ams.pdp pdp INNER JOIN vc.dim_date dimDate ON CAST(dimDate.date AS DATE) = CAST(pdp.download_date AS DATE) INNER JOIN %s tempTable ON tempTable.asin_bk = pdp.asin AND tempTable.countryregion = pdp.country WHERE pdp.download_date BETWEEN :startDateTime AND :endDateTime AND pdp.one_time_price IS NOT NULL AND dimDate.date_sk BETWEEN :startDate AND :endDate GROUP BY dimDate.%s, dimDate.date_sk, pdp.asin, pdp.country ) result INNER JOIN %s tempTable ON tempTable.asin_bk = result.asin AND tempTable.countryregion = result.country ",
									GROUPING_KEY, GROUPING_KEY, tempTableName,
									GROUPING_KEY, tempTableName);
							//return query;
						}
						break;
					case BOTH:
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
							query = String.format(
									"SELECT result.asinId, result.asin_bk, result.asin_title, result.client_account_name, result.date_sk, result.averageSellingOrObservedPrice FROM ( SELECT resultA.asinId , resultA.asin_bk , resultA.asin_title , resultA.client_account_name , resultA.date_sk , ROUND(SUM(resultA.shippedrevenue) OVER (PARTITION BY resultA.asinId, resultA.date_sk) / NULLIF(SUM(resultA.shippedunits) OVER (PARTITION BY resultA.asinId, resultA.date_sk), 0), 2) averageSellingOrObservedPrice FROM ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(salesTable.shippedrevenue) shippedrevenue, SUM(salesTable.shippedunits) shippedunits FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s salesTable ON salesTable.link_clientaccount_asin_sk = tempTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE AND salesTable.distributorview = :distributorView GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk ) resultA UNION ALL select resultB.asinId ,resultB.asin_bk ,resultB.asin_title ,resultB.client_account_name ,resultB.date_sk ,ROUND(SUM(resultB.shippedrevenue) OVER (PARTITION BY resultB.asinId, resultB.date_sk) / NULLIF(SUM(resultB.shippedunits) OVER (PARTITION BY resultB.asinId, resultB.date_sk), 0), 2) averageSellingOrObservedPrice FROM ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(revenueTable.shippedrevenue) shippedrevenue, SUM(salesTable.shippedunits) shippedunits FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s revenueTable ON revenueTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk AND salesTable.date_sk = revenueTable.date_sk AND salesTable.distributorview = revenueTable.distributorview AND salesTable.sellingprogramname = revenueTable.sellingprogramname WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE AND revenueTable.iscurrent = TRUE AND salesTable.distributorview = :distributorView%s GROUP BY tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk ) resultB ) result",
									tempTableName,
									filter.getInterval().toString().toLowerCase(),
									tempTableName,
									filter.getInterval().toString().toLowerCase(),
									filter.getInterval().toString().toLowerCase(),
									sellingProgramCheck);
						}
						break;
				}
				break;

			case UNITS_IN_STOCK:
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM
						|| filter.getClientCategory() == ClientAccountCategory.BASIC) {
					// UNITS_IN_STOCK is available only for WEEKLY and DAILY intervals for ARAB and
					// ARAP
					if (filter.getInterval() == Interval.WEEKLY)
						query = String.format(
								"SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, inventoryTable.date_sk, SUM(inventoryTable.availableinventory) unitsInStock FROM %s tempTable JOIN vc.fact_%s_inventoryforecast inventoryTable ON tempTable.link_clientaccount_asin_sk = inventoryTable.link_clientaccount_asin_sk WHERE inventoryTable.date_sk BETWEEN :startDate AND :endDate AND inventoryTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,inventoryTable.date_sk",
								tempTableName, CATEGORY_KEY_NON_API);
					else if (filter.getInterval() == Interval.DAILY)
						query = String.format(
								"SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, inventoryTable.date_sk, SUM(inventoryTable.availableinventory) unitsInStock FROM %s tempTable JOIN vc.fact_%s_inventoryforecast_daily inventoryTable ON tempTable.link_clientaccount_asin_sk = inventoryTable.link_clientaccount_asin_sk WHERE inventoryTable.date_sk BETWEEN :startDate AND :endDate AND inventoryTable.iscurrent = TRUE GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,inventoryTable.date_sk",
								tempTableName, CATEGORY_KEY_NON_API);
				} else if (filter.getClientCategory() == ClientAccountCategory.HYBRID) {
					if (filter.getInterval().equals(Interval.WEEKLY)
							|| filter.getInterval().equals(Interval.DAILY)) {
						query = String.format(
								"select result.asinId ,result.asin_bk ,result.asin_title ,result.client_account_name ,result.date_sk ,SUM(result.unitsInStock) OVER ( PARTITION BY result.asinId ,result.date_sk ) unitsInStock from ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, inventoryTable.date_sk, SUM(inventoryTable.availableinventory) unitsInStock FROM %s tempTable JOIN vc.fact_arap_inventoryforecast inventoryTable ON tempTable.link_clientaccount_asin_sk = inventoryTable.link_clientaccount_asin_sk WHERE inventoryTable.date_sk BETWEEN :startDate AND :endDate AND inventoryTable.iscurrent = TRUE GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , inventoryTable.date_sk UNION ALL SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, inventoryTable.date_sk, SUM(inventoryTable.availableinventory) unitsInStock FROM %s tempTable JOIN vc.fact_arab_inventoryforecast inventoryTable ON tempTable.link_clientaccount_asin_sk = inventoryTable.link_clientaccount_asin_sk WHERE inventoryTable.date_sk BETWEEN :startDate AND :endDate AND inventoryTable.iscurrent = TRUE GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , inventoryTable.date_sk ) result",
								tempTableName, tempTableName);
					}
				}
				break;

			case GLANCE_VIEWS:
				// Only ARAP for now
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
					query = String.format(
							"SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(salesTable.glanceViews) glanceViews FROM %s tempTable JOIN vc.fact_arap_api_trafficdiagnostic_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE%s GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,salesTable.date_sk",
							tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck);
				}
				break;

			case TOTAL_SP_ASIN_SALES_14D:
				query = String.format(
						"SELECT result.asinId ,result.asin_bk ,result.asin_title ,result.client_account_name ,result.date_sk ,SUM(result.attributedsales14dsamesku) OVER (PARTITION BY result.asinId, result.date_sk) + SUM(result.attributedsales14dothersku) OVER (PARTITION BY result.asinId, result.date_sk) totalSpAsinSales14d FROM ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, mediaAsinTable.datekey date_sk, SUM(mediaAsinTable.attributedsales14dsamesku) attributedsales14dsamesku, SUM(mediaAsinTable.attributedsales14dothersku) attributedsales14dothersku FROM ams.mediaasin_%s mediaAsinTable JOIN (SELECT DISTINCT asinId, asin_bk, asin_title, client_account_name, countryid, clientid FROM %s) tempTable ON mediaAsinTable.clientid = tempTable.clientid AND mediaAsinTable.countryid = tempTable.countryid AND mediaAsinTable.asin = tempTable.asin_bk WHERE mediaAsinTable.datekey BETWEEN :startDate AND :endDate GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,mediaAsinTable.datekey) result",
						INTERVAL_KEY_MEDIA, tempTableName);
				break;

			case TOTAL_SP_ASIN_UNITS_ORDERED_14D:
				query = String.format(
						"SELECT result.asinId ,result.asin_bk ,result.asin_title ,result.client_account_name ,result.date_sk ,SUM(result.attributedunitsordered14dsamesku) OVER (PARTITION BY result.asinId, result.date_sk) + SUM(result.attributedunitsordered14dothersku) OVER (PARTITION BY result.asinId, result.date_sk) totalSpAsinUnitsOrdered14d FROM ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, mediaAsinTable.datekey date_sk, SUM(mediaAsinTable.attributedunitsordered14dsamesku) attributedunitsordered14dsamesku, SUM(mediaAsinTable.attributedunitsordered14dothersku) attributedunitsordered14dothersku FROM ams.mediaasin_%s mediaAsinTable JOIN (SELECT DISTINCT asinId, asin_bk, asin_title, client_account_name, countryid, clientid FROM %s) tempTable ON mediaAsinTable.clientid = tempTable.clientid AND mediaAsinTable.countryid = tempTable.countryid AND mediaAsinTable.asin = tempTable.asin_bk WHERE mediaAsinTable.datekey BETWEEN :startDate AND :endDate GROUP BY tempTable.asinId ,tempTable.asin_bk ,tempTable.asin_title ,tempTable.client_account_name ,mediaAsinTable.datekey) result",
						INTERVAL_KEY_MEDIA, tempTableName);
				break;

			case ESTIMATED_SP_PERCENT_OF_RETAIL:
				switch (filter.getClientAccountType()) {
					case SELLER:
						query = String.format(
								"SELECT result.asinId , result.asin_bk , result.asin_title , result.client_account_name , result.date_sk , ((SUM(result.attributedsales14dsamesku) OVER (PARTITION BY result.asinId, result.date_sk) + SUM(result.attributedsales14dothersku) OVER (PARTITION BY result.asinId, result.date_sk)) / NULLIF(SUM(result.shippedrevenue) OVER (PARTITION BY result.asinId, result.date_sk), 0)) * 100 estSpPercentOfRetail FROM ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(mediaAsinTable.attributedsales14dsamesku) attributedsales14dsamesku, SUM(mediaAsinTable.attributedsales14dothersku) attributedsales14dothersku, SUM(salesTable.shippedrevenue) shippedrevenue FROM (SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, countryid, clientid, asinId, asin_title, client_account_name FROM %s) tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk LEFT JOIN ams.mediaasin_%s mediaAsinTable ON mediaAsinTable.clientid = tempTable.clientid AND mediaAsinTable.countryid = tempTable.countryid AND mediaAsinTable.asin = tempTable.asin_bk AND mediaAsinTable.datekey = salesTable.date_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk) result",
								tempTableName, filter.getInterval().toString().toLowerCase(), INTERVAL_KEY_MEDIA);
						break;
					case VENDOR:
						// For ARAP, we can get a reliable calculation based off of Ordered Revenue data
						// so the query will be based on that source
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							query = String.format(
									"SELECT result.asinId , result.asin_bk , result.asin_title , result.client_account_name , result.date_sk , ((SUM(result.attributedsales14dsamesku) OVER (PARTITION BY result.asinId, result.date_sk) + SUM(result.attributedsales14dothersku) OVER (PARTITION BY result.asinId, result.date_sk)) / NULLIF(SUM(result.orderedrevenue) OVER (PARTITION BY result.asinId, result.date_sk), 0)) * 100 estSpPercentOfRetail FROM ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(mediaAsinTable.attributedsales14dsamesku) attributedsales14dsamesku, SUM(mediaAsinTable.attributedsales14dothersku) attributedsales14dothersku, SUM(salesTable.orderedrevenue) orderedrevenue FROM (SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, countryid, clientid, asinId, asin_title, client_account_name FROM %s) tempTable JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk LEFT JOIN ams.mediaasin_%s mediaAsinTable ON mediaAsinTable.clientid = tempTable.clientid AND mediaAsinTable.countryid = tempTable.countryid AND mediaAsinTable.asin = tempTable.asin_bk AND mediaAsinTable.datekey = salesTable.date_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE%s GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk) result",
									tempTableName, filter.getInterval().toString().toLowerCase(), INTERVAL_KEY_MEDIA, sellingProgramCheck);
							// For ARAB, we don't have Ordered Revenue data and we will provide an estimate
							// based on COGS data as a work around
							// The same should happen in case of HYBRID selection
						else if (filter.getClientCategory() == ClientAccountCategory.BASIC)
							query = String.format(
									"SELECT result.asinId , result.asin_bk , result.asin_title , result.client_account_name , result.date_sk , ((SUM(result.attributedsales14dsamesku) OVER (PARTITION BY result.asinId, result.date_sk) + SUM(result.attributedsales14dothersku) OVER (PARTITION BY result.asinId, result.date_sk)) / NULLIF(SUM(result.shippedcogs) OVER (PARTITION BY result.asinId, result.date_sk), 0)) * 100 estSpPercentOfRetail FROM ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(mediaAsinTable.attributedsales14dsamesku) attributedsales14dsamesku, SUM(mediaAsinTable.attributedsales14dothersku) attributedsales14dothersku, SUM(salesTable.shippedcogs) shippedcogs FROM (SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, countryid, clientid, asinId, asin_title, client_account_name FROM %s) tempTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk LEFT JOIN ams.mediaasin_%s mediaAsinTable ON mediaAsinTable.clientid = tempTable.clientid AND mediaAsinTable.countryid = tempTable.countryid AND mediaAsinTable.asin = tempTable.asin_bk AND mediaAsinTable.datekey = salesTable.date_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk) result",
									tempTableName, filter.getInterval().toString().toLowerCase(), INTERVAL_KEY_MEDIA, sellingProgramCheck);
						else if (filter.getClientCategory() == ClientAccountCategory.HYBRID)
							query = String.format(
									"SELECT result.asinId , result.asin_bk , result.asin_title , result.client_account_name , result.date_sk , ((SUM(result.attributedsales14dsamesku) OVER (PARTITION BY result.asinId, result.date_sk) + SUM(result.attributedsales14dothersku) OVER (PARTITION BY result.asinId, result.date_sk)) / NULLIF(SUM(result.shippedcogs) OVER (PARTITION BY result.asinId, result.date_sk), 0)) * 100 estSpPercentOfRetail FROM ( SELECT tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, salesTable.date_sk, SUM(mediaAsinTable.attributedsales14dsamesku) attributedsales14dsamesku, SUM(mediaAsinTable.attributedsales14dothersku) attributedsales14dothersku, SUM(salesTable.shippedcogs) shippedcogs FROM (SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, countryid, clientid, asinId, asin_title, client_account_name FROM %s) tempTable JOIN (SELECT salesTable.date_sk, tempTable.link_clientaccount_asin_sk, salesTable.shippedcogs shippedCogs FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE UNION ALL SELECT salesTable.date_sk, tempTable.link_clientaccount_asin_sk, salesTable.shippedcogs shippedCogs FROM %s tempTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView%s AND salesTable.iscurrent = TRUE) salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk LEFT JOIN ams.mediaasin_%s mediaAsinTable ON mediaAsinTable.clientid = tempTable.clientid AND mediaAsinTable.countryid = tempTable.countryid AND mediaAsinTable.asin = tempTable.asin_bk AND mediaAsinTable.datekey = salesTable.date_sk GROUP BY tempTable.asinId , tempTable.asin_bk , tempTable.asin_title , tempTable.client_account_name , salesTable.date_sk) result",
									tempTableName, tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck,
									tempTableName, filter.getInterval().toString().toLowerCase(), sellingProgramCheck, INTERVAL_KEY_MEDIA);
						break;
				}
				break;

			// For SP_SPEND, CLICKS, CPC, and CPA we have the same SQL to execute as all for
			// metrics are derived from the same source.
			case SP_SPEND:
			case CLICKS:
			case CPC:
			case CPA:
				query = String.format(
						"SELECT result.asinId, result.asin_bk, result.asin_title, result.client_account_name, result.date_sk, SUM(result.clicks) OVER (PARTITION BY result.asinId, result.date_sk) clicks, SUM(result.spend) OVER (PARTITION BY result.asinId, result.date_sk) spend, SUM(result.spend) OVER (PARTITION BY result.asinId, result.date_sk) / NULLIF(SUM(result.clicks) OVER (PARTITION BY result.asinId, result.date_sk), 0) cpc, SUM(result.spend) OVER (PARTITION BY result.asinId, result.date_sk) / NULLIF(SUM(result.attributedconversions14d) OVER (PARTITION BY result.asinId, result.date_sk), 0) cpa FROM (SELECT productTable.datekey date_sk, tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name, SUM(productTable.clicks) clicks, SUM(productTable.spend) spend, SUM(productTable.attributedconversions14d) attributedconversions14d FROM ams.productads_%s productTable JOIN (SELECT DISTINCT asinId, asin_title, client_account_name, asin_bk, countryid, clientid FROM %s) tempTable ON productTable.clientid = tempTable.clientid AND productTable.countryid = tempTable.countryid AND productTable.asin = tempTable.asin_bk WHERE productTable.datekey BETWEEN :startDate AND :endDate GROUP BY productTable.datekey, tempTable.asinId, tempTable.asin_bk, tempTable.asin_title, tempTable.client_account_name) result",
						INTERVAL_KEY_MEDIA, tempTableName);
				break;
			case TOTAL_ORDER_ITEMS:
				sellerMetricColumn = "total_order_items";
				query = fetchSellerCentralMetric(filter, tempTableName, sellerMetricColumn);
				break;
			case TOTAL_SESSIONS:
				sellerMetricColumn = "total_sessions";
				query = fetchSellerCentralMetric(filter, tempTableName, sellerMetricColumn);
				break;
			case TOTAL_PAGE_VIEWS:
				sellerMetricColumn = "total_pageviews";
				query = fetchSellerCentralMetric(filter, tempTableName, sellerMetricColumn);
				break;
			case BUY_BOX_PERCENTAGE:
				sellerMetricColumn = "buy_box_percentage";
				query = fetchSellerCentralMetric(filter, tempTableName, sellerMetricColumn);
				break;
		}

		//This "order by" column renaming, is now needed due to the inclusion of CTE:
		String orderAttribute = filter.getPagingAttributes().getOrderAttribute();
		orderAttribute = 	orderAttribute.equals("clientAccountName") ? "client_account_name" :
							orderAttribute.equals("asinTitle") ? "asin_title" :
							orderAttribute.equals("asin") ? "asin_bk" : orderAttribute;

		if (query != null)
			query = String.format(selectSql, query, filter.getMetric().getAlias(),
					orderAttribute,
					filter.getPagingAttributes().getOrderAscending() ? "ASC, date_sk " : "DESC, date_sk ", limit, offset);

		final String startDateTime = String.format("%s 00:00:00.000000", filter.getStartDate());
		final String endDateTime = String.format("%s 23:59:59.000000", filter.getEndDate());

		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("startDate", startDate);
		parameters.addValue("endDate", endDate);
		parameters.addValue("distributorView", filter.getDistributorView());
		parameters.addValue("sellingProgramName", sellingProgramName);
		parameters.addValue("startDateTime", startDateTime);
		parameters.addValue("endDateTime", endDateTime);


		return Pair.of(query,parameters);
	}

	private String fetchSellerCentralMetric(RetailSlicerFilter filter, String tempTableName, String columnName) {
		String query = "";
		String alias = Pattern.compile("_([a-z])").matcher(columnName).replaceAll(m -> m.group(1).toUpperCase());
		if (filter.getClientAccountType() == ClientAccountType.SELLER) {
			query = String.format(
					"SELECT A.asinId, A.asin_bk, A.asin_title, B.date_sk, A.client_account_name, %s(B.%s) %s FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN :startDate AND :endDate AND B.distributorview = :distributorView AND B.iscurrent = TRUE GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk",
					columnName.equals("buy_box_percentage") ? "AVG" : "SUM", columnName, alias, tempTableName,
					filter.getInterval().toString().toLowerCase());
		}
		return query;
	}

	public String getAsinAggregateQueryAggBU(RetailSlicerFilter filter, String tempTableName)
	{

		String query = null;
		String aggBUFilter = "businessunit_bk,businessunitname";
		if (filter.getPagingAttributes().getOrderAttribute() == null)
			filter.getPagingAttributes().setOrderAttribute("asinId");

		// Figure out if the sorting column is actually one of the date columns.
		// In that case we will have to manipulate the ordering attribute to correspond
		// to formatted column alias
		if (Stream.of("asinId", "asin", "asinTitle", "clientAccountName")
				.noneMatch(x -> x.equals(filter.getPagingAttributes().getOrderAttribute()))) {

			String[] splitDate = filter.getPagingAttributes().getOrderAttribute().split("/");

			// Splitting the date string on '/' should have a size of 3. Just adding a check
			// to ensure that is happening.
			if (splitDate.length == 3)
				filter.getPagingAttributes().setOrderAttribute(String.format("_%s%s%s", // Format MM/dd/yyyy as
						// _yyyyMMdd
						splitDate[2], splitDate[0], splitDate[1]));
		}

		if (filter.getPagingAttributes().getOrderAscending() == null)
			filter.getPagingAttributes().setOrderAscending(Boolean.FALSE);

		Integer limit = filter.getPagingAttributes().getPageSize();
		Integer offset = (filter.getPagingAttributes().getPage() - 1) * limit;

		String selectSql = "SELECT COUNT(*) OVER (PARTITION BY 1) totalRows ,A.asinId ,A.asin_bk asin, %s ,A.asin_title asinTitle ,A.client_account_name clientAccountName, SUM(A.%s) OVER (PARTITION BY A.asinId, A.date_sk, %s) metric_value, A.date_sk date FROM (%s) A ORDER BY %s %s, %s NULLS LAST LIMIT %d OFFSET %d;";
		final String startDate = filter.getStartDate().replace("-", StringUtils.EMPTY);
		final String endDate = filter.getEndDate().replace("-", StringUtils.EMPTY);

		final String CATEGORY_KEY = filter.getClientCategory() == ClientAccountCategory.PREMIUM ? "arap_api"
				: filter.getClientCategory() == ClientAccountCategory.BASIC ? "arab" : StringUtils.EMPTY;
		final String CATEGORY_KEY_NON_API = filter.getClientCategory() == ClientAccountCategory.PREMIUM ? "arap"
				: filter.getClientCategory() == ClientAccountCategory.BASIC ? "arab" : StringUtils.EMPTY;
		final String INTERVAL_KEY_MEDIA = filter.getInterval() == Interval.DAILY ? "dly"
				: filter.getInterval() == Interval.WEEKLY ? "wkly"
				: filter.getInterval() == Interval.MONTHLY ? "mtly" : StringUtils.EMPTY;

		String sellingProgramName= "AMAZON_RETAIL";

		if(filter.getRetailerPlatform()!=null)
			sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";

		String sellingProgramCheck = " AND B.sellingprogramname = '%s'";
		sellingProgramCheck = String.format(sellingProgramCheck,sellingProgramName);


		switch (filter.getMetric()) {


			case SHIPPED_COGS:
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM
						|| filter.getClientCategory() == ClientAccountCategory.BASIC)
					query = String.format(
							"SELECT A.asinId ,A.asin_bk, %s ,A.asin_title ,A.client_account_name ,B.date_sk ,SUM(B.shippedcogs *  cer.exchange_rate) shippedCogs FROM %s A JOIN vc.fact_%s_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk, %s",
							aggBUFilter,tempTableName, CATEGORY_KEY, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
							filter.getDistributorView(),sellingProgramCheck,aggBUFilter);
				else if (filter.getClientCategory() == ClientAccountCategory.HYBRID)
					query = String.format(
							"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.shippedcogs *  cer.exchange_rate) shippedCogs FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s " +
							"UNION ALL " +
							"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.shippedcogs *  cer.exchange_rate) shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s",
							aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
							filter.getDistributorView(), sellingProgramCheck,aggBUFilter,
							aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
							filter.getDistributorView(),sellingProgramCheck,aggBUFilter);
				break;

			case SHIPPED_UNITS:
				switch (filter.getClientAccountType()) {
					case SELLER:
						query = String.format(
								"SELECT A.asinId ,A.asin_bk, %s ,A.asin_title ,A.client_account_name ,B.date_sk ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk, %s",
								aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
								filter.getDistributorView(),aggBUFilter);
						break;
					case VENDOR:
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							query = String.format(
									"SELECT A.asinId ,A.asin_bk,%s ,A.asin_title ,A.client_account_name ,B.date_sk ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s",
									aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									filter.getDistributorView(),sellingProgramCheck, aggBUFilter);
						else if (filter.getClientCategory() == ClientAccountCategory.BASIC)
							query = String.format(
									"SELECT A.asinId ,A.asin_bk,%s ,A.asin_title ,A.client_account_name ,B.date_sk ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s",
									aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									filter.getDistributorView(),sellingProgramCheck, aggBUFilter);
						else if (filter.getClientCategory() == ClientAccountCategory.HYBRID)
							query = String.format(
									"SELECT A.asinId ,A.asin_bk,%s ,A.asin_title ,A.client_account_name ,B.date_sk ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s " +
									"UNION ALL " +
									"SELECT A.asinId ,A.asin_bk,%s ,A.asin_title ,A.client_account_name ,B.date_sk ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s",
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									filter.getDistributorView(), sellingProgramCheck,aggBUFilter,
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate, filter.getDistributorView(),sellingProgramCheck,aggBUFilter);
						break;
					case BOTH:
						if (filter.getClientCategory() == ClientAccountCategory.BASIC)
							query = String.format(
									"select result.asinId , result.asin_bk ,%s, result.asin_title , result.client_account_name , result.date_sk , SUM(result.shippedunits) OVER ( PARTITION BY result.asinId ,result.date_sk,%s ) shippedUnits from ( " +
									 	"SELECT A.asinId, A.asin_bk, %s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s " +
										"UNION ALL " +
										"SELECT A.asinId, A.asin_bk, %s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s " +
									") result",
									aggBUFilter,aggBUFilter,
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
									filter.getDistributorView(), sellingProgramCheck, aggBUFilter,
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
									filter.getDistributorView(),aggBUFilter);
						else if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							query = String.format(
									"SELECT result.asinId ,result.asin_bk ,%s,result.asin_title ,result.client_account_name ,result.date_sk ,SUM(result.shippedunits) OVER ( PARTITION BY result.asinId ,result.date_sk,%s ) shippedUnits FROM ( " +
										"SELECT A.asinId ,A.asin_bk,%s ,A.asin_title ,A.client_account_name ,B.date_sk ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s " +
											"UNION ALL " +
										"SELECT A.asinId ,A.asin_bk,%s ,A.asin_title ,A.client_account_name ,B.date_sk ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s " +
									") result",
									aggBUFilter,aggBUFilter,
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
									filter.getDistributorView(), sellingProgramCheck, aggBUFilter,
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
									filter.getDistributorView(), sellingProgramCheck,aggBUFilter);
						else if(filter.getClientCategory() == ClientAccountCategory.HYBRID)
							query = String.format(
									"select result.asinId , result.asin_bk,%s , result.asin_title , result.client_account_name , result.date_sk , SUM(result.shippedunits) OVER ( PARTITION BY result.asinId ,result.date_sk,%s ) shippedUnits from ( " +
										"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, SUM(B.shippedunits) OVER ( PARTITION BY A.asinId ,B.date_sk ) shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s " +
										"UNION ALL " +
										"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, SUM(B.shippedunits) OVER ( PARTITION BY A.asinId, B.date_sk ) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s " +
										"UNION ALL " +
										"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, SUM(B.shippedunits) OVER ( PARTITION BY A.asinId, B.date_sk ) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s " +
									") result",
									aggBUFilter,aggBUFilter,
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
									filter.getDistributorView(), sellingProgramCheck,aggBUFilter,
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
									filter.getDistributorView(), sellingProgramCheck,aggBUFilter,
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
									filter.getDistributorView(),aggBUFilter);
						break;
				}
				break;

			case SHIPPED_REVENUE:
				switch (filter.getClientAccountType()) {
					case SELLER:
						query = String.format(
								"SELECT A.asinId, A.asin_bk,%s, A.asin_title, B.date_sk, A.client_account_name, SUM(B.shippedrevenue *  cer.exchange_rate) shippedRevenue FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s",
								aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
								filter.getDistributorView(),aggBUFilter);
						break;
					case VENDOR:
						// SHIPPED_REVENUE is specific to ARAP only
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							query = String.format(
									"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.shippedrevenue *  cer.exchange_rate) shippedRevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s",
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
									filter.getDistributorView(),sellingProgramCheck,aggBUFilter);
						break;
					case BOTH:
						query = String.format(
								"select result.asinId , result.asin_bk,%s , result.asin_title , result.client_account_name , result.date_sk , SUM(result.shippedrevenue) OVER ( PARTITION BY result.asinId ,result.date_sk,%s ) shippedRevenue from ( " +
									"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.shippedrevenue *  cer.exchange_rate) shippedrevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s " +
									"UNION ALL " +
									"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.shippedrevenue *  cer.exchange_rate) shippedrevenue FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s " +
								") result",
								aggBUFilter,aggBUFilter,
								aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
								filter.getDistributorView(), sellingProgramCheck, aggBUFilter,
								aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
								filter.getDistributorView(),aggBUFilter);
						break;
				}
				break;

			case ORDERED_REVENUE:
				// ORDERED_REVENUE and ORDERED_UNITS are specific to ARAP only
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
					query = String.format(
							"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.orderedrevenue *  cer.exchange_rate) orderedRevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE%s GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s",
							aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,sellingProgramCheck,aggBUFilter);
				break;

			case ORDERED_UNITS:
				// ORDERED_REVENUE and ORDERED_UNITS are specific to ARAP only
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
					query = String.format(
							"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.orderedunits) orderedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE%s GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s",
							aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,sellingProgramCheck,aggBUFilter);
				break;

			case CONVERSION_RATE:
				// CONVERSION_RATE is specific to ARAP only
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
					query = String.format(
							"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, ROUND(SUM(B.orderedunits)/ NULLIF(SUM(traffic.glanceviews), 0) ::numeric(18,2) *100, 2) conversionRate FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk JOIN vc.fact_arap_api_trafficdiagnostic_%s traffic ON B.link_clientaccount_asin_sk = traffic.link_clientaccount_asin_sk AND B.date_sk = traffic.date_sk AND B.sellingprogramname = traffic.sellingprogramname INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND traffic.iscurrent = TRUE%s GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s",
							aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,sellingProgramCheck,aggBUFilter);
				break;

			case AVERAGE_SELLING_OR_OBSERVED_PRICE:
				switch (filter.getClientAccountType()) {
					case SELLER:
						query = String.format(
								"SELECT result.asinId , result.asin_bk,%s , result.asin_title , result.client_account_name , result.date_sk , ROUND(SUM(result.shippedrevenue) OVER (PARTITION BY result.asinId, result.date_sk, %s) / NULLIF(SUM(result.shippedunits) OVER (PARTITION BY result.asinId, result.date_sk ,%s), 0), 2) averageSellingOrObservedPrice FROM ( " +
									"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, C.date_sk, SUM(C.shippedrevenue *  cer.exchange_rate) shippedrevenue, SUM(C.shippedunits) shippedunits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s C ON C.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE C.date_sk BETWEEN %s AND %s AND C.iscurrent = TRUE AND C.distributorview = '%s' GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , C.date_sk,%s " +
								") result",
								aggBUFilter,aggBUFilter,aggBUFilter,
								aggBUFilter,tempTableName,
								filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate, filter.getDistributorView(),aggBUFilter);
						break;
					case VENDOR:
						final String GROUPING_KEY = filter.getInterval() == Interval.MONTHLY ? "firstdayofmonth"
								: filter.getInterval() == Interval.WEEKLY ? "firstdayofweek"
								: filter.getInterval() == Interval.DAILY ? "date" : StringUtils.EMPTY;
						// ASP can only be computed for ARAP clients since it needs Shipped Revenue data
						// that is available for ARAP only.
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							query = String.format(
									"select result.asinId ,result.asin_bk ,%s,result.asin_title ,result.client_account_name ,result.date_sk ,ROUND(SUM(result.shippedrevenue) OVER (PARTITION BY result.asinId, result.date_sk,%s) / NULLIF(SUM(result.shippedunits) OVER (PARTITION BY result.asinId, result.date_sk,%s), 0), 2) averageSellingOrObservedPrice FROM ( " +
										"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(C.shippedrevenue *  cer.exchange_rate) shippedrevenue, SUM(B.shippedunits) shippedunits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND B.date_sk = C.date_sk AND B.distributorview = C.distributorview AND B.sellingprogramname = C.sellingprogramname INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND C.iscurrent = TRUE AND B.distributorview = '%s'%s GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s " +
									") result",
									aggBUFilter,aggBUFilter,aggBUFilter,
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),
									filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate, filter.getDistributorView(), sellingProgramCheck,aggBUFilter);
							// This case will execute for both BASIC and HYBRID selections to get AOP.
						else {
							// Adding a filter for timestamp within PDP table before filtering/joining dates
							// for DIM_DATE table significantly reduces the query cost.
							// These two variables are formatted to represent the start and end dates as
							// timestamps to include the entire 'time' between the dates as well.
							final String startDateTime = String.format("%s 00:00:00.000000", filter.getStartDate());
							final String endDateTime = String.format("%s 23:59:59.000000", filter.getEndDate());
							query = String.format(
									"SELECT B.asinId, B.asin_bk, %s , B.asin_title, B.client_account_name, A.date_sk, AVG(A.one_time_price) OVER (PARTITION BY A.asin, A.country, A.%s, %s) averageSellingOrObservedPrice FROM ( " +
										"SELECT dimDate.%s, pdp.asin, pdp.country, dimDate.date_sk, AVG(TO_NUMBER(NULLIF(TRIM(one_time_price *  cer.exchange_rate), ''), '999999999D999S')) AS one_time_price FROM ams.pdp pdp INNER JOIN vc.dim_date dimDate ON CAST(dimDate.date AS DATE) = CAST(pdp.download_date AS DATE) INNER JOIN %s B ON B.asin_bk = pdp.asin AND B.countryregion = pdp.country INNER JOIN ams.t_country country on country.id = B.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE pdp.download_date BETWEEN '%s' AND '%s' AND pdp.one_time_price IS NOT NULL AND dimDate.date_sk BETWEEN %s AND %s GROUP BY dimDate.%s, dimDate.date_sk, pdp.asin, pdp.country,%s " +
									") A INNER JOIN %s B ON B.asin_bk = A.asin AND B.countryregion = A.country ",
									aggBUFilter,aggBUFilter,GROUPING_KEY, GROUPING_KEY, tempTableName,filter.getCurrencyCode(), startDateTime, endDateTime, startDate, endDate,
									GROUPING_KEY,aggBUFilter, tempTableName);
							//return query;
						}
						break;
					case BOTH:
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
							query = String.format(
									"SELECT result.asinId, result.asin_bk,%s, result.asin_title, result.client_account_name, result.date_sk, result.averageSellingOrObservedPrice FROM ( " +
										"SELECT resultA.asinId , resultA.asin_bk,%s , resultA.asin_title , resultA.client_account_name , resultA.date_sk , ROUND(SUM(resultA.shippedrevenue) OVER (PARTITION BY resultA.asinId, resultA.date_sk, %s) / NULLIF(SUM(resultA.shippedunits) OVER (PARTITION BY resultA.asinId, resultA.date_sk , %s), 0), 2) averageSellingOrObservedPrice FROM ( " +
											"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, C.date_sk, SUM(C.shippedrevenue *  cer.exchange_rate) shippedrevenue, SUM(C.shippedunits) shippedunits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s C ON C.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE C.date_sk BETWEEN %s AND %s AND C.iscurrent = TRUE AND C.distributorview = '%s' GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , C.date_sk,%s " +
										") resultA " +
										"UNION ALL " +
										"select resultB.asinId ,resultB.asin_bk,%s ,resultB.asin_title ,resultB.client_account_name ,resultB.date_sk ,ROUND(SUM(resultB.shippedrevenue) OVER (PARTITION BY resultB.asinId, resultB.date_sk, %s) / NULLIF(SUM(resultB.shippedunits) OVER (PARTITION BY resultB.asinId, resultB.date_sk, %s), 0), 2) averageSellingOrObservedPrice FROM ( " +
											"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(C.shippedrevenue *  cer.exchange_rate) shippedrevenue, SUM(B.shippedunits) shippedunits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND B.date_sk = C.date_sk AND B.distributorview = C.distributorview AND B.sellingprogramname = C.sellingprogramname INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND C.iscurrent = TRUE AND B.distributorview = '%s'%s GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk, %s " +
										") resultB " +
									") result",
									aggBUFilter,
									aggBUFilter,aggBUFilter,aggBUFilter,
									aggBUFilter,tempTableName,
									filter.getInterval().toString().toLowerCase(),
									filter.getCurrencyCode(),startDate, endDate, filter.getDistributorView(),aggBUFilter,
									aggBUFilter,aggBUFilter,aggBUFilter,
									aggBUFilter,tempTableName,
									filter.getInterval().toString().toLowerCase(),
									filter.getInterval().toString().toLowerCase(),
									filter.getCurrencyCode(),startDate, endDate, filter.getDistributorView(), sellingProgramCheck,aggBUFilter);
						}
						break;
				}
				break;

			case UNITS_IN_STOCK:
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM
						|| filter.getClientCategory() == ClientAccountCategory.BASIC) {
					// UNITS_IN_STOCK is available only for WEEKLY and DAILY intervals for ARAB and
					// ARAP
					if (filter.getInterval() == Interval.WEEKLY)
						query = String.format(
								"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.availableinventory) unitsInStock FROM %s A JOIN vc.fact_%s_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s",
								aggBUFilter,tempTableName, CATEGORY_KEY_NON_API, filter.getCurrencyCode(),startDate, endDate,aggBUFilter);
					else if (filter.getInterval() == Interval.DAILY)
						query = String.format(
								"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.availableinventory) unitsInStock FROM %s A JOIN vc.fact_%s_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s",
								aggBUFilter,tempTableName, CATEGORY_KEY_NON_API, filter.getCurrencyCode(),startDate, endDate,aggBUFilter);
				} else if (filter.getClientCategory() == ClientAccountCategory.HYBRID) {
					if (filter.getInterval().equals(Interval.WEEKLY)
							|| filter.getInterval().equals(Interval.DAILY)) {
						query = String.format(
								"select result.asinId ,result.asin_bk ,%s,result.asin_title ,result.client_account_name ,result.date_sk ,SUM(result.unitsInStock) OVER ( PARTITION BY result.asinId ,result.date_sk,%s ) unitsInStock from ( " +
									"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.availableinventory) unitsInStock FROM %s A JOIN vc.fact_arap_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s " +
									"UNION ALL " +
									"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.availableinventory) unitsInStock FROM %s A JOIN vc.fact_arab_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s " +
								") result",
								aggBUFilter, aggBUFilter,
								aggBUFilter,tempTableName, filter.getCurrencyCode(),startDate, endDate,aggBUFilter,
								aggBUFilter,tempTableName, filter.getCurrencyCode(),startDate, endDate,aggBUFilter);
					}
				}
				break;

			case GLANCE_VIEWS:
				// Only ARAP for now
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
					query = String.format(
							"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(B.glanceViews) glanceViews FROM %s A JOIN vc.fact_arap_api_trafficdiagnostic_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE%s GROUP BY A.asinId ,A.asin_bk ,A.asin_title ,A.client_account_name ,B.date_sk,%s",
							aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,sellingProgramCheck,aggBUFilter);
				}
				break;

			case TOTAL_SP_ASIN_SALES_14D:
				query = String.format(
						"SELECT result.asinId ,result.asin_bk ,%s,result.asin_title ,result.client_account_name ,result.date_sk ,SUM(result.attributedsales14dsamesku) OVER (PARTITION BY result.asinId, result.date_sk, %s) + SUM(result.attributedsales14dothersku) OVER (PARTITION BY result.asinId, result.date_sk, %s) totalSpAsinSales14d FROM ( " +
							"SELECT B.asinId, B.asin_bk,%s, B.asin_title, B.client_account_name, A.datekey date_sk, SUM(A.attributedsales14dsamesku *  cer.exchange_rate) attributedsales14dsamesku, SUM(A.attributedsales14dothersku *  cer.exchange_rate) attributedsales14dothersku FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT asinId, asin_bk,%s, asin_title, client_account_name, countryid, clientid FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY B.asinId ,B.asin_bk ,B.asin_title ,B.client_account_name ,A.datekey,%s" +
						") result",
						aggBUFilter,aggBUFilter,aggBUFilter,
						aggBUFilter,INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(),startDate, endDate,aggBUFilter);
				break;

			case TOTAL_SP_ASIN_UNITS_ORDERED_14D:
				query = String.format(
						"SELECT result.asinId ,result.asin_bk ,%s,result.asin_title ,result.client_account_name ,result.date_sk ,SUM(result.attributedunitsordered14dsamesku) OVER (PARTITION BY result.asinId, result.date_sk, %s) + SUM(result.attributedunitsordered14dothersku) OVER (PARTITION BY result.asinId, result.date_sk, %s) totalSpAsinUnitsOrdered14d FROM ( " +
							"SELECT B.asinId, B.asin_bk,%s, B.asin_title, B.client_account_name, A.datekey date_sk, SUM(A.attributedunitsordered14dsamesku) attributedunitsordered14dsamesku, SUM(A.attributedunitsordered14dothersku) attributedunitsordered14dothersku FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT asinId, asin_bk,%s, asin_title, client_account_name, countryid, clientid FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY B.asinId ,B.asin_bk ,B.asin_title ,B.client_account_name ,A.datekey,%s " +
						") result",
						aggBUFilter,aggBUFilter,aggBUFilter,
						aggBUFilter,INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(),startDate, endDate,aggBUFilter);
				break;

			case ESTIMATED_SP_PERCENT_OF_RETAIL:
				switch (filter.getClientAccountType()) {
					case SELLER:
						query = String.format(
								"SELECT result.asinId , result.asin_bk,%s , result.asin_title , result.client_account_name , result.date_sk , ((SUM(result.attributedsales14dsamesku) OVER (PARTITION BY result.asinId, result.date_sk, %s) + SUM(result.attributedsales14dothersku) OVER (PARTITION BY result.asinId, result.date_sk, %s)) / NULLIF(SUM(result.shippedrevenue) OVER (PARTITION BY result.asinId, result.date_sk, %s), 0)) * 100 estSpPercentOfRetail FROM ( " +
									"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(C.attributedsales14dsamesku *  cer.exchange_rate) attributedsales14dsamesku, SUM(C.attributedsales14dothersku *  cer.exchange_rate) attributedsales14dothersku, SUM(B.shippedrevenue *  cer.exchange_rate) shippedrevenue FROM ( SELECT DISTINCT link_clientaccount_asin_sk, asin_bk,%s, countryid, clientid, asinId, asin_title, client_account_name FROM %s) A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk LEFT JOIN ams.mediaasin_%s C ON C.clientid = A.clientid AND C.countryid = A.countryid AND C.asin = A.asin_bk AND C.datekey = B.date_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s" +
								") result",
								aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,
								aggBUFilter,aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), INTERVAL_KEY_MEDIA, filter.getCurrencyCode(),startDate,
								endDate,aggBUFilter);
						break;
					case VENDOR:
						// For ARAP, we can get a reliable calculation based off of Ordered Revenue data
						// so the query will be based on that source
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							query = String.format(
									"SELECT result.asinId , result.asin_bk, %s , result.asin_title , result.client_account_name , result.date_sk , ((SUM(result.attributedsales14dsamesku) OVER (PARTITION BY result.asinId, result.date_sk, %s) + SUM(result.attributedsales14dothersku) OVER (PARTITION BY result.asinId, result.date_sk, %s)) / NULLIF(SUM(result.orderedrevenue) OVER (PARTITION BY result.asinId, result.date_sk, %s), 0)) * 100 estSpPercentOfRetail FROM ( " +
										"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(C.attributedsales14dsamesku *  cer.exchange_rate) attributedsales14dsamesku, SUM(C.attributedsales14dothersku *  cer.exchange_rate) attributedsales14dothersku, SUM(B.orderedrevenue *  cer.exchange_rate) orderedrevenue FROM (SELECT DISTINCT link_clientaccount_asin_sk, asin_bk,%s, countryid, clientid, asinId, asin_title, client_account_name FROM %s) A JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk LEFT JOIN ams.mediaasin_%s C ON C.clientid = A.clientid AND C.countryid = A.countryid AND C.asin = A.asin_bk AND C.datekey = B.date_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE%s GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s" +
									") result",
									aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,
									aggBUFilter,aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), INTERVAL_KEY_MEDIA, filter.getCurrencyCode(),startDate,
									endDate,sellingProgramCheck,aggBUFilter);
							// For ARAB, we don't have Ordered Revenue data and we will provide an estimate
							// based on COGS data as a work around
							// The same should happen in case of HYBRID selection
						else if (filter.getClientCategory() == ClientAccountCategory.BASIC)
							query = String.format(
									"SELECT result.asinId , result.asin_bk,%s , result.asin_title , result.client_account_name , result.date_sk , ((SUM(result.attributedsales14dsamesku) OVER (PARTITION BY result.asinId, result.date_sk, %s) + SUM(result.attributedsales14dothersku) OVER (PARTITION BY result.asinId, result.date_sk, %s)) / NULLIF(SUM(result.shippedcogs) OVER (PARTITION BY result.asinId, result.date_sk, %s), 0)) * 100 estSpPercentOfRetail FROM ( " +
										"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(C.attributedsales14dsamesku *  cer.exchange_rate) attributedsales14dsamesku, SUM(C.attributedsales14dothersku *  cer.exchange_rate) attributedsales14dothersku, SUM(B.shippedcogs *  cer.exchange_rate) shippedcogs FROM (SELECT DISTINCT link_clientaccount_asin_sk, asin_bk,%s, countryid, clientid, asinId, asin_title, client_account_name FROM %s) A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk LEFT JOIN ams.mediaasin_%s C ON C.clientid = A.clientid AND C.countryid = A.countryid AND C.asin = A.asin_bk AND C.datekey = B.date_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s" +
									") result",
									aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,
									aggBUFilter,aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), INTERVAL_KEY_MEDIA, filter.getCurrencyCode(),startDate,
									endDate, filter.getDistributorView(), sellingProgramCheck,aggBUFilter);
						else if (filter.getClientCategory() == ClientAccountCategory.HYBRID)
							query = String.format(
									"SELECT result.asinId , result.asin_bk,%s , result.asin_title , result.client_account_name , result.date_sk , ((SUM(result.attributedsales14dsamesku) OVER (PARTITION BY result.asinId, result.date_sk, %s) + SUM(result.attributedsales14dothersku) OVER (PARTITION BY result.asinId, result.date_sk, %s)) / NULLIF(SUM(result.shippedcogs) OVER (PARTITION BY result.asinId, result.date_sk, %s), 0)) * 100 estSpPercentOfRetail FROM ( " +
										"SELECT A.asinId, A.asin_bk,%s, A.asin_title, A.client_account_name, B.date_sk, SUM(C.attributedsales14dsamesku *  cer.exchange_rate) attributedsales14dsamesku, SUM(C.attributedsales14dothersku *  cer.exchange_rate) attributedsales14dothersku, SUM(B.shippedcogs *  cer.exchange_rate) shippedcogs FROM (SELECT DISTINCT link_clientaccount_asin_sk, asin_bk,%s, countryid, clientid, asinId, asin_title, client_account_name FROM %s) A JOIN (" +
											"SELECT B.date_sk,%s, A.link_clientaccount_asin_sk, B.shippedcogs shippedCogs FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE " +
											"UNION ALL " +
											"SELECT B.date_sk,%s, A.link_clientaccount_asin_sk, B.shippedcogs shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s'%s AND B.iscurrent = TRUE" +
										") B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk LEFT JOIN ams.mediaasin_%s C ON C.clientid = A.clientid AND C.countryid = A.countryid AND C.asin = A.asin_bk AND C.datekey = B.date_sk GROUP BY A.asinId , A.asin_bk , A.asin_title , A.client_account_name , B.date_sk,%s" +
									") result",
									aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,
									aggBUFilter,aggBUFilter,tempTableName,
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
									filter.getDistributorView(), sellingProgramCheck,
									aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
									filter.getDistributorView(), sellingProgramCheck,
									INTERVAL_KEY_MEDIA,aggBUFilter);
						break;
				}
				break;

			// For SP_SPEND, CLICKS, CPC, and CPA we have the same SQL to execute as all for
			// metrics are derived from the same source.
			case SP_SPEND:
			case CLICKS:
			case CPC:
			case CPA:
				query = String.format(
						"SELECT result.asinId, result.asin_bk,%s, result.asin_title, result.client_account_name, result.date_sk, SUM(result.clicks) OVER (PARTITION BY result.asinId, result.date_sk,%s) clicks, SUM(result.spend) OVER (PARTITION BY result.asinId, result.date_sk,%s) spend, SUM(result.spend) OVER (PARTITION BY result.asinId, result.date_sk,%s) / NULLIF(SUM(result.clicks) OVER (PARTITION BY result.asinId, result.date_sk,%s), 0) cpc, SUM(result.spend) OVER (PARTITION BY result.asinId, result.date_sk,%s) / NULLIF(SUM(result.attributedconversions14d) OVER (PARTITION BY result.asinId, result.date_sk,%s), 0) cpa FROM (" +
							"SELECT A.datekey date_sk, B.asinId, B.asin_bk,%s, B.asin_title, B.client_account_name, SUM(A.clicks) clicks, SUM(A.spend *  cer.exchange_rate) spend, SUM(A.attributedconversions14d) attributedconversions14d FROM ams.productads_%s A JOIN (SELECT DISTINCT asinId, asin_title, client_account_name, asin_bk,%s, countryid, clientid FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = B.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, B.asinId, B.asin_bk, B.asin_title, B.client_account_name,%s" +
						") result",
						aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,
						aggBUFilter,INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(),startDate, endDate,aggBUFilter);
				break;
		}

		if (query != null)
			query = String.format(selectSql,aggBUFilter, filter.getMetric().getAlias(),aggBUFilter, query,
					filter.getPagingAttributes().getOrderAttribute(),
					filter.getPagingAttributes().getOrderAscending() ? "ASC, date_sk " : "DESC, date_sk ",aggBUFilter, limit, offset);

		return query;
	}

	private List<String> getDateColumnKeys(String filterStartDate, String filterEndDate, Interval interval) {
		List<String> dateKeys = new ArrayList<>();
		LocalDate startDate = LocalDate.parse(filterStartDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		LocalDate endDate = LocalDate.parse(filterEndDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		int span;
		int minSpan = 0;
		switch (interval) {
			case DAILY:
				span = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
				while (minSpan < span) {
					dateKeys.add(String.format("_%s",
							startDate.plusDays(minSpan).format(DateTimeFormatter.ofPattern("yyyyMMdd"))));
					minSpan++;
				}
			case WEEKLY:
				span = (int) (ChronoUnit.DAYS.between(startDate, endDate) + 1) / 7;
				while (minSpan < span) {
					dateKeys.add(String.format("_%s",
							startDate.plusWeeks(minSpan).format(DateTimeFormatter.ofPattern("yyyyMMdd"))));
					minSpan++;
				}
			case MONTHLY:
				span = (int) ChronoUnit.MONTHS.between(startDate, endDate) + 1;
				while (minSpan < span) {
					dateKeys.add(String.format("_%s",
							startDate.plusMonths(minSpan).format(DateTimeFormatter.ofPattern("yyyyMMdd"))));
					minSpan++;
				}
		}
		return dateKeys;
	}

	public Pair<String, MapSqlParameterSource> getAggregateQuery(RetailSlicerFilter filter, String tempTableName) {

		String query = null;

		final String CATEGORY_KEY = filter.getClientCategory() == ClientAccountCategory.PREMIUM ? "arap"
				: filter.getClientCategory() == ClientAccountCategory.BASIC ? "arab" : StringUtils.EMPTY;
		final String INTERVAL_KEY_MEDIA = filter.getInterval() == Interval.DAILY ? "dly"
				: filter.getInterval() == Interval.WEEKLY ? "wkly"
				: filter.getInterval() == Interval.MONTHLY ? "mtly" : StringUtils.EMPTY;

		String sellingProgramName= "AMAZON_RETAIL";

		if(filter.getRetailerPlatform()!=null)
			sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";

		// These queries are reused in the following Switch block so declared and
		// initialized here just once for access throughout the method
		final String PREMIUM_COGS_AND_SHIPPED_UNITS = "SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedCogs) over(partition by segmentationValueId, segmentationValue) avgcogs, avg(shippedUnits) over(partition by segmentationValueId, segmentationValue) avgUnits from( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, segmentTable.segmentation_value_id segmentationValueId, segmentTable.segmentation_value segmentationValue, SUM(dateTable.shippedcogs) shippedCogs, SUM(dateTable.shippedunits) shippedUnits FROM %s segmentTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s dateTable ON segmentTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, segmentTable.segmentation_value_id, segmentTable.segmentation_value) %s;";
		final String PREMIUM_ORDERED_REVENUE_AND_UNITS = "SELECT *, (orderedRevenue / nullif(sum(orderedRevenue) over(partition by datekey), 0)) * 100 as orderedRevenuePercentage, (orderedUnits / nullif(sum(orderedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as orderedUnitsPercentage, avg(orderedRevenue) over(partition by segmentationValueId, segmentationValue) avgorderedRevenue, avg(orderedUnits) over(partition by segmentationValueId, segmentationValue) avgorderedUnits from( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, segmentTable.segmentation_value_id segmentationValueId, segmentTable.segmentation_value segmentationValue, SUM(dateTable.orderedrevenue) orderedRevenue, SUM(dateTable.orderedunits) orderedUnits FROM %s segmentTable JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s dateTable ON segmentTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.iscurrent = TRUE AND dateTable.sellingprogramname = :sellingProgramName GROUP BY dateTable.date_sk, segmentTable.segmentation_value_id, segmentTable.segmentation_value) %s;";
		final String MEDIA_SALES_AND_UNITS = "SELECT *, (totalSpAsinSales14d / nullif(sum(totalSpAsinSales14d) over(partition by datekey), 0)) * 100 as totalSpAsinSales14dPercentage, (totalSpAsinUnitsOrdered14d / nullif(sum(totalSpAsinUnitsOrdered14d) over(partition by datekey),0)::numeric(18,5)) * 100 as totalSpAsinUnitsOrdered14dPercentage, avg(totalSpAsinSales14d) over(partition by segmentationValueId, segmentationValue) avgTotalSpAsinSales14dPercentage, avg(totalSpAsinUnitsOrdered14d) over(partition by segmentationValueId, segmentationValue) avgTotalSpAsinUnitsOrdered14dPercentage  from( SELECT TRIM(TO_CHAR(mediaAsinTable.datekey, '9999-99-99')) dateKey, segmentTable.segmentation_value_id segmentationValueId, segmentTable.segmentation_value segmentationValue, SUM(mediaAsinTable.attributedsales14dsamesku) + SUM(mediaAsinTable.attributedsales14dothersku) totalSpAsinSales14d, SUM(mediaAsinTable.attributedunitsordered14dsamesku) + SUM(mediaAsinTable.attributedunitsordered14dothersku) totalSpAsinUnitsOrdered14d FROM ams.mediaasin_%s mediaAsinTable JOIN (SELECT DISTINCT asin_bk, countryid, clientid, segmentation_value_id, segmentation_value FROM %s) segmentTable ON mediaAsinTable.clientid = segmentTable.clientid AND mediaAsinTable.countryid = segmentTable.countryid AND mediaAsinTable.asin = segmentTable.asin_bk WHERE mediaAsinTable.datekey BETWEEN :startDate AND :endDate GROUP BY mediaAsinTable.datekey, segmentTable.segmentation_value_id, segmentTable.segmentation_value) %s;";
		final String MEDIA_PRODUCT_AD_METRICS = "select *, (clicks / nullif(sum(clicks) over(partition by datekey), 0)) * 100 as clicksPercentage, (spend / nullif(sum(spend) over(partition by datekey), 0)) * 100 as spendPercentage, avg(clicks) OVER (PARTITION BY segmentationValueId,segmentationValue) avgClicks, avg(spend) OVER (PARTITION BY segmentationValueId,segmentationValue) avgSpend,avg(cpc) OVER (PARTITION BY segmentationValueId,segmentationValue) cpcPercentage, avg(cpa) OVER (PARTITION BY segmentationValueId,segmentationValue) cpaPercentage from( SELECT TRIM(TO_CHAR(productAdsTable.datekey, '9999-99-99')) dateKey, segmentTable.segmentation_value_id segmentationValueId, segmentTable.segmentation_value segmentationValue, SUM(productAdsTable.clicks) clicks, SUM(productAdsTable.spend) spend, SUM(productAdsTable.spend) / NULLIF(SUM(productAdsTable.clicks), 0) cpc, SUM(productAdsTable.spend) / NULLIF(SUM(productAdsTable.attributedconversions14d), 0) cpa FROM ams.productads_%s productAdsTable JOIN (SELECT DISTINCT asin_bk, countryid, clientid, segmentation_value_id, segmentation_value FROM %s) segmentTable ON productAdsTable.clientid = segmentTable.clientid AND productAdsTable.countryid = segmentTable.countryid AND productAdsTable.asin = segmentTable.asin_bk WHERE productAdsTable.datekey BETWEEN :startDate AND :endDate GROUP BY productAdsTable.datekey, segmentTable.segmentation_value_id, segmentTable.segmentation_value) %s;";

		// Premium cogs and shipped units query group by only selected distributor view
		final String PREMIUM_COGS_AND_SHIPPED_UNITS_BY_DISTRIBUTOR_VIEW = "SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedCogs) over(partition by distributorView) avgcogs, avg(shippedUnits) over(partition by distributorView) avgUnits from( SELECT TRIM(TO_CHAR(shippedCogsTable.date_sk, '9999-99-99')) dateKey, shippedCogsTable.distributorview, SUM(shippedCogsTable.shippedcogs) shippedCogs, SUM(shippedCogsTable.shippedunits) shippedUnits FROM %s segmentTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s shippedCogsTable ON segmentTable.link_clientaccount_asin_sk = shippedCogsTable.link_clientaccount_asin_sk WHERE shippedCogsTable.date_sk BETWEEN :startDate AND :endDate AND shippedCogsTable.iscurrent = TRUE AND shippedCogsTable.sellingprogramname = :sellingProgramName GROUP BY shippedCogsTable.date_sk, shippedCogsTable.distributorview) %s;";

		// Premium cogs and shipped units query group by only selected ASINs
		final String PREMIUM_COGS_AND_SHIPPED_UNITS_BY_ASIN = "SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedCogs) over(partition by asin_bk) avgcogs, avg(shippedUnits) over(partition by asin_bk) avgUnits from( SELECT TRIM(TO_CHAR(shippedCogsTable.date_sk, '9999-99-99')) dateKey, segmentTable.asin_bk, SUM(shippedCogsTable.shippedcogs) shippedCogs, SUM(shippedCogsTable.shippedunits) shippedUnits FROM %s segmentTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s shippedCogsTable ON segmentTable.link_clientaccount_asin_sk = shippedCogsTable.link_clientaccount_asin_sk WHERE shippedCogsTable.date_sk BETWEEN :startDate AND :endDate AND shippedCogsTable.distributorview = :distributorView AND shippedCogsTable.sellingprogramname = :sellingProgramName AND shippedCogsTable.iscurrent = TRUE GROUP BY shippedCogsTable.date_sk, segmentTable.asin_bk) %s;";
		final String PREMIUM_ORDERED_REVENUE_AND_UNITS_BY_ASIN = "SELECT *, (orderedRevenue / nullif(sum(orderedRevenue) over(partition by datekey), 0)) * 100 as orderedRevenuePercentage, (orderedUnits / nullif(sum(orderedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as orderedUnitsPercentage, avg(orderedRevenue) over(partition by asin_bk) avgorderedRevenue, avg(orderedUnits) over(partition by asin_bk) avgorderedUnits from( SELECT TRIM(TO_CHAR(orderedRevenueTable.date_sk, '9999-99-99')) dateKey, segmentTable.asin_bk, SUM(orderedRevenueTable.orderedrevenue) orderedRevenue, SUM(orderedRevenueTable.orderedunits) orderedUnits FROM %s segmentTable JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s orderedRevenueTable ON segmentTable.link_clientaccount_asin_sk = orderedRevenueTable.link_clientaccount_asin_sk WHERE orderedRevenueTable.date_sk BETWEEN :startDate AND :endDate AND orderedRevenueTable.iscurrent = TRUE AND orderedRevenueTable.sellingprogramname = :sellingProgramName GROUP BY orderedRevenueTable.date_sk, segmentTable.asin_bk) %s;";
		final String MEDIA_SALES_AND_UNITS_BY_ASIN = "SELECT *, (totalSpAsinSales14d / nullif(sum(totalSpAsinSales14d) over(partition by datekey), 0)) * 100 as totalSpAsinSales14dPercentage, (totalSpAsinUnitsOrdered14d / nullif(sum(totalSpAsinUnitsOrdered14d) over(partition by datekey),0)::numeric(18,5)) * 100 as totalSpAsinUnitsOrdered14dPercentage, avg(totalSpAsinSales14d) over(partition by asin_bk) avgTotalSpAsinSales14dPercentage, avg(totalSpAsinUnitsOrdered14d) over(partition by asin_bk) avgTotalSpAsinUnitsOrdered14dPercentage  from( SELECT TRIM(TO_CHAR(mediaAsinTable.datekey, '9999-99-99')) dateKey, asinInfoTable.asin_bk, SUM(mediaAsinTable.attributedsales14dsamesku) + SUM(mediaAsinTable.attributedsales14dothersku) totalSpAsinSales14d, SUM(mediaAsinTable.attributedunitsordered14dsamesku) + SUM(mediaAsinTable.attributedunitsordered14dothersku) totalSpAsinUnitsOrdered14d FROM ams.mediaasin_%s mediaAsinTable JOIN (SELECT DISTINCT asin_bk, countryid, clientid FROM %s) asinInfoTable ON mediaAsinTable.clientid = asinInfoTable.clientid AND mediaAsinTable.countryid = asinInfoTable.countryid AND mediaAsinTable.asin = asinInfoTable.asin_bk WHERE mediaAsinTable.datekey BETWEEN :startDate AND :endDate GROUP BY mediaAsinTable.datekey, asinInfoTable.asin_bk) %s;";
		final String MEDIA_PRODUCT_AD_METRICS_BY_ASIN = "select *, (clicks / nullif(sum(clicks) over(partition by datekey), 0)) * 100 as clicksPercentage, (spend / nullif(sum(spend) over(partition by datekey), 0)) * 100 as spendPercentage, avg(clicks) OVER (PARTITION BY asin_bk) avgClicks, avg(spend) OVER (PARTITION BY asin_bk) avgSpend, avg(cpc) OVER (PARTITION BY asin_bk) cpcPercentage, avg(cpa) OVER (PARTITION BY asin_bk) cpaPercentage from( SELECT TRIM(TO_CHAR(productAdsTable.datekey, '9999-99-99')) dateKey, asinInfoTable.asin_bk, SUM(productAdsTable.clicks) clicks, SUM(productAdsTable.spend) spend, SUM(productAdsTable.spend) / NULLIF(SUM(productAdsTable.clicks), 0) cpc, SUM(productAdsTable.spend) / NULLIF(SUM(productAdsTable.attributedconversions14d), 0) cpa FROM ams.productads_%s productAdsTable JOIN (SELECT DISTINCT asin_bk, countryid, clientid FROM %s) asinInfoTable ON productAdsTable.clientid = asinInfoTable.clientid AND productAdsTable.countryid = asinInfoTable.countryid AND productAdsTable.asin = asinInfoTable.asin_bk WHERE productAdsTable.datekey BETWEEN :startDate AND :endDate GROUP BY productAdsTable.datekey, asinInfoTable.asin_bk) %s;";

		final String SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_SEGMENTATION = "SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedRevenuePercentage ,avg(shippedUnits) OVER ( PARTITION BY segmentationValueId ,segmentationValue ) avgshippedUnits ,avg(shippedRevenue) OVER ( PARTITION BY segmentationValueId ,segmentationValue ) avgshippedRevenue FROM ( SELECT result.dateKey ,result.segmentationValueId ,result.segmentationValue ,SUM(result.shippedunits) shippedUnits ,SUM(result.shippedrevenue) shippedRevenue FROM ( SELECT TRIM(TO_CHAR(shippedUnitsTable.date_sk, '9999-99-99')) dateKey ,segmentationTable.segmentation_value_id segmentationValueId ,segmentationTable.segmentation_value segmentationValue ,sum(shippedUnitsTable.shippedunits) shippedunits ,sum(shippedRevenueTable.shippedrevenue) shippedrevenue FROM %s segmentationTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s shippedUnitsTable ON shippedUnitsTable.link_clientaccount_asin_sk = segmentationTable.link_clientaccount_asin_sk AND shippedUnitsTable.iscurrent = true JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s shippedRevenueTable ON shippedRevenueTable.link_clientaccount_asin_sk = shippedUnitsTable.link_clientaccount_asin_sk AND shippedRevenueTable.date_sk = shippedUnitsTable.date_sk AND shippedRevenueTable.distributorview = shippedUnitsTable.distributorview AND shippedRevenueTable.sellingprogramname = shippedUnitsTable.sellingprogramname AND shippedRevenueTable.iscurrent = true WHERE shippedUnitsTable.date_sk BETWEEN :startDate AND :endDate AND shippedUnitsTable.distributorview = :distributorView AND shippedUnitsTable.sellingprogramname = :sellingProgramName AND shippedUnitsTable.iscurrent = TRUE GROUP BY shippedUnitsTable.date_sk ,segmentationTable.segmentation_value_id ,segmentationTable.segmentation_value UNION ALL SELECT TRIM(TO_CHAR(sellerCentralTable.date_sk, '9999-99-99')) dateKey ,segmentationTable.segmentation_value_id segmentationValueId ,segmentationTable.segmentation_value segmentationValue ,SUM(sellerCentralTable.shippedunits) shippedUnits ,sum(sellerCentralTable.shippedrevenue) shippedrevenue FROM %s segmentationTable JOIN vc.fact_salesdiagnostic_sellercentral_%s sellerCentralTable ON segmentationTable.link_clientaccount_asin_sk = sellerCentralTable.link_clientaccount_asin_sk WHERE sellerCentralTable.date_sk BETWEEN :startDate AND :endDate AND sellerCentralTable.distributorview = :distributorView AND sellerCentralTable.iscurrent = TRUE GROUP BY sellerCentralTable.date_sk ,segmentationTable.segmentation_value_id ,segmentationTable.segmentation_value ) result GROUP BY result.dateKey ,result.segmentationValueId ,result.segmentationValue ) %s;";
		final String SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_DISTRIBUTOR_VIEW = "SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedRevenuePercentage ,avg(shippedUnits) OVER (PARTITION BY distributorView) avgshippedUnits ,avg(shippedRevenue) OVER (PARTITION BY distributorView) avgshippedRevenue FROM ( SELECT result.dateKey, result.distributorview, SUM(result.shippedUnits) shippedUnits ,SUM(result.shippedrevenue) shippedRevenue FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorview, SUM(dateTable.shippedunits) shippedUnits ,sum(shippedRevenueTable.shippedrevenue) shippedrevenue FROM %s segmentationTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s dateTable ON dateTable.link_clientaccount_asin_sk = segmentationTable.link_clientaccount_asin_sk AND dateTable.iscurrent = true JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s shippedRevenueTable ON shippedRevenueTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk AND shippedRevenueTable.date_sk = dateTable.date_sk AND shippedRevenueTable.distributorview = dateTable.distributorview AND shippedRevenueTable.sellingprogramname = dateTable.sellingprogramname AND shippedRevenueTable.iscurrent = true WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.iscurrent = TRUE AND dateTable.sellingprogramname = :sellingProgramName GROUP BY dateTable.date_sk, dateTable.distributorview UNION ALL SELECT TRIM(TO_CHAR(sellerCentralTable.date_sk, '9999-99-99')) dateKey, sellerCentralTable.distributorview, SUM(sellerCentralTable.shippedunits) shippedUnits ,sum(sellerCentralTable.shippedrevenue) shippedrevenue FROM %s segmentationTable JOIN vc.fact_salesdiagnostic_sellercentral_%s sellerCentralTable ON segmentationTable.link_clientaccount_asin_sk = sellerCentralTable.link_clientaccount_asin_sk WHERE sellerCentralTable.date_sk BETWEEN :startDate AND :endDate AND sellerCentralTable.iscurrent = TRUE GROUP BY sellerCentralTable.date_sk, sellerCentralTable.distributorview ) result group by result.dateKey, result.distributorview ) %s;";
		final String SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_ASIN = "SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,(shippedrevenue / nullif(sum(shippedrevenue) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedrevenuePercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk) avgshippedUnits ,avg(shippedrevenue) OVER (PARTITION BY asin_bk) avgshippedrevenue FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,asinTable.asin_bk ,SUM(dateTable.shippedunits) shippedUnits ,sum(shippedRevenueTable.shippedrevenue) shippedrevenue FROM %s asinTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s dateTable ON dateTable.link_clientaccount_asin_sk = asinTable.link_clientaccount_asin_sk AND dateTable.iscurrent = true JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s shippedRevenueTable ON shippedRevenueTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk AND shippedRevenueTable.date_sk = dateTable.date_sk AND shippedRevenueTable.distributorview = dateTable.distributorview AND shippedRevenueTable.sellingprogramname = dateTable.sellingprogramname AND shippedRevenueTable.iscurrent = true WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,asinTable.asin_bk ) UNION ALL SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,(shippedrevenue / nullif(sum(shippedrevenue) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedrevenuePercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk) avgshippedUnits ,avg(shippedrevenue) OVER (PARTITION BY asin_bk) avgshippedrevenue FROM ( SELECT TRIM(TO_CHAR(sellerCentralTable.date_sk, '9999-99-99')) dateKey ,asinTable.asin_bk ,SUM(sellerCentralTable.shippedunits) shippedUnits ,sum(sellerCentralTable.shippedrevenue) shippedrevenue FROM %s asinTable JOIN vc.fact_salesdiagnostic_sellercentral_%s sellerCentralTable ON asinTable.link_clientaccount_asin_sk = sellerCentralTable.link_clientaccount_asin_sk WHERE sellerCentralTable.date_sk BETWEEN :startDate AND :endDate AND sellerCentralTable.distributorview = :distributorView AND sellerCentralTable.iscurrent = TRUE GROUP BY sellerCentralTable.date_sk ,asinTable.asin_bk ) %s;";

		final String startDate = filter.getStartDate().replace("-", StringUtils.EMPTY);
		final String endDate = filter.getEndDate().replace("-", StringUtils.EMPTY);

		switch (filter.getMetric()) {

			case SHIPPED_COGS:
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
					if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
						query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS, tempTableName,
								filter.getInterval().toString().toLowerCase(), "order by 8 desc");
					} else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view slicer
					{
						query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS_BY_DISTRIBUTOR_VIEW,
								tempTableName, filter.getInterval().toString().toLowerCase(), "order by 7 desc");
					} else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view slicer
					{
						query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS_BY_ASIN, tempTableName,
								filter.getInterval().toString().toLowerCase(),  "order by 7 desc");
					}

				} else if (filter.getClientCategory() == ClientAccountCategory.BASIC) {
					if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by segmentationValueId, segmentationValue) avgcogs from(SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, segTable.segmentation_value_id segmentationValueId, segTable.segmentation_value segmentationValue, SUM(dateTable.shippedcogs) shippedCogs FROM %s segTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, segTable.segmentation_value_id, segTable.segmentation_value) order by 6 desc;",
								tempTableName, filter.getInterval().toString().toLowerCase());
					} else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view slicer
					{
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by distributorView) avgcogs  from( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorview, SUM(dateTable.shippedcogs) shippedCogs FROM %s asinTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s dateTable ON asinTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, dateTable.distributorview) order by 5 desc;",
								tempTableName, filter.getInterval().toString().toLowerCase());
					} else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view slicer
					{
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by asin_bk) avgcogs from(SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, asinTable.asin_bk, SUM(dateTable.shippedcogs) shippedCogs FROM %s asinTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s dateTable ON asinTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, asinTable.asin_bk) order by 5 desc;",
								tempTableName, filter.getInterval().toString().toLowerCase());
					}
				} else if (filter.getClientCategory() == ClientAccountCategory.HYBRID) {
					if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by segmentationValueId, segmentationValue) avgcogs from(SELECT aggregatedData.dateKey, aggregatedData.segmentationValueId, aggregatedData.segmentationValue, SUM(shippedCogs) shippedCogs FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, segmentationTable.segmentation_value_id segmentationValueId, segmentationTable.segmentation_value segmentationValue, dateTable.shippedcogs shippedCogs FROM %s segmentationTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s dateTable ON segmentationTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, segmentationTable.segmentation_value_id segmentationValueId, segmentationTable.segmentation_value segmentationValue, dateTable.shippedcogs shippedCogs FROM %s segmentationTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s dateTable ON segmentationTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE ) aggregatedData GROUP BY aggregatedData.dateKey, aggregatedData.segmentationValueId, aggregatedData.segmentationValue) order by 6 desc;",
								tempTableName, filter.getInterval().toString().toLowerCase(),
								tempTableName, filter.getInterval().toString().toLowerCase());
					} else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view slicer
					{
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by distributorView) avgcogs from(SELECT aggregatedData.dateKey, aggregatedData.distributorview, SUM(shippedCogs) shippedCogs FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorview, dateTable.shippedcogs shippedCogs FROM %s segmentationTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s dateTable ON segmentationTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorview, dateTable.shippedcogs shippedCogs FROM %s segmentationTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s dateTable ON segmentationTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE ) aggregatedData GROUP BY aggregatedData.dateKey, aggregatedData.distributorview) order by 5 desc;",
								tempTableName, filter.getInterval().toString().toLowerCase(),
								tempTableName, filter.getInterval().toString().toLowerCase());

					} else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view slicer
					{
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by asin_bk) avgcogs from(SELECT aggregatedData.dateKey, aggregatedData.asin_bk, SUM(shippedCogs) shippedCogs FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, asinTable.asin_bk, dateTable.shippedcogs shippedCogs FROM %s asinTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s dateTable ON asinTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, asinTable.asin_bk, dateTable.shippedcogs shippedCogs FROM %s asinTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s dateTable ON asinTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE ) aggregatedData GROUP BY aggregatedData.dateKey, aggregatedData.asin_bk) order by 5 desc;",
								tempTableName, filter.getInterval().toString().toLowerCase(),
								tempTableName, filter.getInterval().toString().toLowerCase());
					}
				}
				break;

			case SHIPPED_UNITS:
				switch (filter.getClientAccountType()) {
					case SELLER:
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT *, (shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage, (shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage, avg(shippedRevenue) OVER (PARTITION BY segmentationValueId, segmentationValue) avgShippedRevenue, avg(shippedUnits) OVER (PARTITION BY segmentationValueId, segmentationValue) avgUnits FROM (SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, segTable.segmentation_value_id segmentationValueId, segTable.segmentation_value segmentationValue, SUM(dateTable.shippedrevenue) shippedRevenue, SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_salesdiagnostic_sellercentral_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, segTable.segmentation_value_id, segTable.segmentation_value) %s;",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									"order by 9 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
							query = String.format(
									"SELECT *, (shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage, (shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage, avg(shippedRevenue) OVER (PARTITION BY distributorView) avgShippedRevenue, avg(shippedUnits) OVER (PARTITION BY distributorView) avgUnits FROM (SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorview, SUM(dateTable.shippedrevenue) shippedrevenue, SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_salesdiagnostic_sellercentral_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, dateTable.distributorview) %s;",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									"order by 8 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
							query = String.format(
									"SELECT *, (shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage, (shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage, avg(shippedRevenue) OVER (PARTITION BY asin_bk) avgShippedRevenue, avg(shippedUnits) OVER (PARTITION BY asin_bk) avgUnits FROM (SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, asinTable.asin_bk, SUM(dateTable.shippedrevenue) shippedRevenue, SUM(dateTable.shippedunits) shippedUnits FROM %s asinTable JOIN vc.fact_salesdiagnostic_sellercentral_%s dateTable ON asinTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, asinTable.asin_bk) %s;",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									"order by 8 desc");
						break;
					case VENDOR:
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS, tempTableName,
										filter.getInterval().toString().toLowerCase(),
										"order by 9 desc");
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS_BY_DISTRIBUTOR_VIEW,
										tempTableName, filter.getInterval().toString().toLowerCase(),
										"order by 8 desc");

							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS_BY_ASIN, tempTableName,
										filter.getInterval().toString().toLowerCase(),
										"order by 8 desc");
						} else if (filter.getClientCategory() == ClientAccountCategory.BASIC) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by segmentationValueId, segmentationValue) avgshippedUnits from( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, segmentTable.segmentation_value_id segmentationValueId, segmentTable.segmentation_value segmentationValue, SUM(dateTable.shippedunits) shippedUnits FROM %s segmentTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s dateTable ON segmentTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, segmentTable.segmentation_value_id, segmentTable.segmentation_value) order by 6 desc;",
										tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by distributorView) avgshippedUnits from( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorview, SUM(dateTable.shippedunits) shippedUnits FROM %s asinTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s dateTable ON asinTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, dateTable.distributorview) order by 5 desc;",
										tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by asin_bk) avgshippedUnits from( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, asinTable.asin_bk, SUM(dateTable.shippedunits) shippedUnits FROM %s asinTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s dateTable ON asinTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, asinTable.asin_bk) order by 5 desc;",
										tempTableName, filter.getInterval().toString().toLowerCase());
						} else if (filter.getClientCategory() == ClientAccountCategory.HYBRID) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by segmentationValueId, segmentationValue) avgshippedUnits from( SELECT data.dateKey, data.segmentationValueId, data.segmentationValue, SUM(shippedUnits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, segTable.segmentation_value_id segmentationValueId, segTable.segmentation_value segmentationValue, dateTable.shippedunits shippedUnits FROM %s segTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, segTable.segmentation_value_id segmentationValueId, segTable.segmentation_value segmentationValue, dateTable.shippedunits shippedUnits FROM %s segTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE ) data GROUP BY data.dateKey, data.segmentationValueId, data.segmentationValue) order by 6 desc;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by distributorView) avgshippedUnits from( SELECT data.dateKey, data.distributorview, SUM(shippedUnits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorview, dateTable.shippedunits shippedUnits FROM %s segTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorview, dateTable.shippedunits shippedUnits FROM %s segTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE ) data GROUP BY data.dateKey, data.distributorview) order by 5 desc;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN group by
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by asin_bk) avgshippedUnits from( SELECT data.dateKey, data.asin_bk, SUM(shippedUnits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, asinTable.asin_bk, dateTable.shippedunits shippedUnits FROM %s asinTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s dateTable ON asinTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, asinTable.asin_bk, dateTable.shippedunits shippedUnits FROM %s asinTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s dateTable ON asinTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE ) data GROUP BY data.dateKey, data.asin_bk) order by 5 desc;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase());
						}
						break;
					case BOTH:
						if (filter.getClientCategory() == ClientAccountCategory.BASIC) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER ( PARTITION BY segmentationValueId ,segmentationValue ) avgshippedUnits FROM ( SELECT result.dateKey ,result.segmentationValueId ,result.segmentationValue ,SUM(result.shippedunits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,segTable.segmentation_value_id segmentationValueId ,segTable.segmentation_value segmentationValue ,SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,segTable.segmentation_value_id ,segTable.segmentation_value UNION ALL SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,segTable.segmentation_value_id segmentationValueId ,segTable.segmentation_value segmentationValue ,SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_salesdiagnostic_sellercentral_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,segTable.segmentation_value_id ,segTable.segmentation_value ) result GROUP BY result.dateKey ,result.segmentationValueId ,result.segmentationValue ) ORDER BY 6 DESC;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										"SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY distributorView) avgshippedUnits FROM ( SELECT result.dateKey, result.distributorview, sum(result.shippedUnits) shippedUnits FROM( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorview, SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, dateTable.distributorview UNION ALL SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorview, SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_salesdiagnostic_sellercentral_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, dateTable.distributorview )result group by result.dateKey, result.distributorview) ORDER BY 5 DESC;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(
										"SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk) avgshippedUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,segTable.asin_bk ,SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,segTable.asin_bk ) union all SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk) avgshippedUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,segTable.asin_bk ,SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_salesdiagnostic_sellercentral_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,segTable.asin_bk ) ORDER BY 5 DESC;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase());
						}
						else if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_SEGMENTATION,
										tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase(),
										"ORDER BY 8 DESC");
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_DISTRIBUTOR_VIEW,
										tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase(),
										"ORDER BY 7 DESC");
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_ASIN,
										tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase(),
										"ORDER BY 7 DESC");
						}
						else if (filter.getClientCategory() == ClientAccountCategory.HYBRID) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER ( PARTITION BY segmentationValueId ,segmentationValue ) avgshippedUnits FROM ( SELECT result.dateKey ,result.segmentationValueId ,result.segmentationValue ,SUM(result.shippedunits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,segTable.segmentation_value_id segmentationValueId ,segTable.segmentation_value segmentationValue ,sum(dateTable.shippedunits) shippedunits FROM %s segTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s dateTable ON dateTable.link_clientaccount_asin_sk = segTable.link_clientaccount_asin_sk AND dateTable.iscurrent = true WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,segTable.segmentation_value_id ,segTable.segmentation_value UNION ALL SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,segTable.segmentation_value_id segmentationValueId ,segTable.segmentation_value segmentationValue ,SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,segTable.segmentation_value_id ,segTable.segmentation_value UNION ALL SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,segTable.segmentation_value_id segmentationValueId ,segTable.segmentation_value segmentationValue ,SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_salesdiagnostic_sellercentral_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,segTable.segmentation_value_id ,segTable.segmentation_value ) result GROUP BY result.dateKey ,result.segmentationValueId ,result.segmentationValue ) ORDER BY 6 DESC;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										"SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY distributorView) avgshippedUnits FROM ( SELECT result.dateKey, result.distributorView, sum(result.shippedUnits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorView, SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s dateTable ON dateTable.link_clientaccount_asin_sk = segTable.link_clientaccount_asin_sk AND dateTable.iscurrent = true WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.iscurrent = TRUE AND dateTable.sellingprogramname = :sellingProgramName GROUP BY dateTable.date_sk, dateTable.distributorView UNION ALL SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorView, SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, dateTable.distributorView UNION ALL SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorView, SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_salesdiagnostic_sellercentral_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, dateTable.distributorView ) result GROUP BY result.dateKey, result.distributorView ) ORDER BY 5 DESC;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(
										"SELECT * FROM( SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk) avgshippedUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,segTable.asin_bk ,SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s dateTable ON dateTable.link_clientaccount_asin_sk = segTable.link_clientaccount_asin_sk AND dateTable.iscurrent = true WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,segTable.asin_bk ) UNION ALL SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk) avgshippedUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,segTable.asin_bk ,SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.sellingprogramname = :sellingProgramName AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,segTable.asin_bk ) UNION ALL SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk) avgshippedUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,segTable.asin_bk ,SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_salesdiagnostic_sellercentral_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,segTable.asin_bk ) ) ORDER BY 5 DESC;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase());
						}

						break;

				}
				break;

			case SHIPPED_REVENUE:
				switch (filter.getClientAccountType()) {
					case SELLER:

						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT * ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedRevenue) OVER ( PARTITION BY segmentationValueId ,segmentationValue ) avgShippedRevenue ,avg(shippedUnits) OVER ( PARTITION BY segmentationValueId ,segmentationValue ) avgUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,segTable.segmentation_value_id segmentationValueId ,segTable.segmentation_value segmentationValue ,SUM(dateTable.shippedrevenue) shippedRevenue ,SUM(dateTable.shippedunits) shippedUnits FROM %s segTable JOIN vc.fact_salesdiagnostic_sellercentral_%s dateTable ON segTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,segTable.segmentation_value_id ,segTable.segmentation_value ) %s;",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									"order by 6 desc");
						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
							query = String.format(
									"SELECT * ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedRevenue) OVER (PARTITION BY distributorView) avgShippedRevenue ,avg(shippedUnits) OVER (PARTITION BY distributorView) avgUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey, dateTable.distributorview, SUM(dateTable.shippedrevenue) shippedrevenue ,SUM(dateTable.shippedunits) shippedUnits FROM %s asinTable JOIN vc.fact_salesdiagnostic_sellercentral_%s dateTable ON asinTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk, dateTable.distributorview ) %s;",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									"order by 8 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
							query = String.format(
									"SELECT * ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedRevenue) OVER (PARTITION BY asin_bk) avgShippedRevenue ,avg(shippedUnits) OVER (PARTITION BY asin_bk) avgUnits FROM ( SELECT TRIM(TO_CHAR(dateTable.date_sk, '9999-99-99')) dateKey ,asinTable.asin_bk ,SUM(dateTable.shippedrevenue) shippedRevenue ,SUM(dateTable.shippedunits) shippedUnits FROM %s asinTable JOIN vc.fact_salesdiagnostic_sellercentral_%s dateTable ON asinTable.link_clientaccount_asin_sk = dateTable.link_clientaccount_asin_sk WHERE dateTable.date_sk BETWEEN :startDate AND :endDate AND dateTable.distributorview = :distributorView AND dateTable.iscurrent = TRUE GROUP BY dateTable.date_sk ,asinTable.asin_bk ) %s;",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									"order by 8 desc");
						break;
					case VENDOR:
						// SHIPPED_REVENUE is specific to ARAP only
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT *, (shippedRevenue / nullif(sum(shippedRevenue) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedRevenuePercentage, avg(shippedRevenue) over(partition by segmentationValueId, segmentationValue) avgShippedRevenue from( SELECT TRIM(TO_CHAR(shippedRevenueTable.date_sk, '9999-99-99')) dateKey, segTable.segmentation_value_id segmentationValueId, segTable.segmentation_value segmentationValue, SUM(shippedRevenueTable.shippedrevenue) shippedRevenue FROM %s segTable JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s shippedRevenueTable ON segTable.link_clientaccount_asin_sk = shippedRevenueTable.link_clientaccount_asin_sk WHERE shippedRevenueTable.date_sk BETWEEN :startDate AND :endDate AND shippedRevenueTable.iscurrent = TRUE AND shippedRevenueTable.distributorview = :distributorView AND shippedRevenueTable.sellingprogramname = :sellingProgramName GROUP BY shippedRevenueTable.date_sk, segTable.segmentation_value_id, segTable.segmentation_value) order by 6 desc;",
										tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										"SELECT *, (shippedRevenue / nullif(sum(shippedRevenue) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedRevenuePercentage, avg(shippedRevenue) over(partition by distributorView) avgShippedRevenue from( SELECT TRIM(TO_CHAR(shippedRevenueTable.date_sk, '9999-99-99')) dateKey, shippedRevenueTable.distributorview, SUM(shippedRevenueTable.shippedrevenue) shippedRevenue FROM %s linkTable JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s shippedRevenueTable ON linkTable.link_clientaccount_asin_sk = shippedRevenueTable.link_clientaccount_asin_sk WHERE shippedRevenueTable.date_sk BETWEEN :startDate AND :endDate AND shippedRevenueTable.iscurrent = TRUE AND shippedRevenueTable.sellingprogramname = :sellingProgramName GROUP BY shippedRevenueTable.date_sk, shippedRevenueTable.distributorview) order by 5 desc;",
										tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN group by
								query = String.format(
										"SELECT *, (shippedRevenue / nullif(sum(shippedRevenue) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedRevenuePercentage, avg(shippedRevenue) over(partition by asin_bk) avgShippedRevenue from( SELECT TRIM(TO_CHAR(revenueTable.date_sk, '9999-99-99')) dateKey, asinTable.asin_bk as asin_bk, SUM(revenueTable.shippedrevenue) shippedRevenue FROM %s asinTable JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s revenueTable ON asinTable.link_clientaccount_asin_sk = revenueTable.link_clientaccount_asin_sk WHERE revenueTable.date_sk BETWEEN :startDate AND :endDate AND revenueTable.iscurrent = TRUE AND revenueTable.distributorview = :distributorView AND revenueTable.sellingprogramname = :sellingProgramName GROUP BY revenueTable.date_sk, asinTable.asin_bk) order by 5 desc;",										tempTableName, filter.getInterval().toString().toLowerCase());
						break;
					case BOTH:
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_SEGMENTATION,
										tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase(),
										"ORDER BY 9 DESC");
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_DISTRIBUTOR_VIEW,
										tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase(),
										"ORDER BY 8 DESC");
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_ASIN,
										tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase(),
										"ORDER BY 8 DESC");
						break;
				}
				break;

			// Both ORDERED_REVENUE and ORDERED_UNITS share the same SQL as they share the
			// same source table
			case ORDERED_REVENUE:
			case ORDERED_UNITS:
				// ORDERED_REVENUE and ORDERED_UNITS are specific to ARAP only
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
					if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
						query = String.format(PREMIUM_ORDERED_REVENUE_AND_UNITS, tempTableName,
								filter.getInterval().toString().toLowerCase(),
								tempTableName.contains("revenue") ? "order by 8 desc" : "order by 9 desc");
					else if (filter.getSliceBy().equals(SliceType.BY_ASIN))
						query = String.format(PREMIUM_ORDERED_REVENUE_AND_UNITS_BY_ASIN, tempTableName,
								filter.getInterval().toString().toLowerCase(),
								tempTableName.contains("revenue") ? "order by 7 desc" : "order by 8 desc");

				break;

			case AVERAGE_SELLING_OR_OBSERVED_PRICE:
				switch (filter.getClientAccountType()) {
					case SELLER:
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT TRIM(TO_CHAR(revenueTable.date_sk, '9999-99-99')) dateKey, segTable.segmentation_value_id segmentationValueId, segTable.segmentation_value segmentationValue, ROUND(SUM(revenueTable.shippedrevenue) / NULLIF(SUM(revenueTable.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by segmentationValueId, segmentationValue) averageSellingOrObservedPricePercentage FROM %s segTable JOIN vc.fact_salesdiagnostic_sellercentral_%s revenueTable ON revenueTable.link_clientaccount_asin_sk = segTable.link_clientaccount_asin_sk WHERE revenueTable.date_sk BETWEEN :startDate AND :endDate AND revenueTable.iscurrent = TRUE AND revenueTable.distributorview = :distributorView GROUP BY revenueTable.date_sk, segTable.segmentation_value_id, segTable.segmentation_value order by 5 desc nulls last;",
									tempTableName, filter.getInterval().toString().toLowerCase());
						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
							query = String.format(
									"SELECT TRIM(TO_CHAR(revenueTable.date_sk, '9999-99-99')) dateKey, revenueTable.distributorview, ROUND(SUM(revenueTable.shippedrevenue) / NULLIF(SUM(revenueTable.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by revenueTable.distributorview) averageSellingOrObservedPricePercentage FROM %s asinTable JOIN vc.fact_salesdiagnostic_sellercentral_%s revenueTable ON revenueTable.link_clientaccount_asin_sk = asinTable.link_clientaccount_asin_sk WHERE revenueTable.date_sk BETWEEN :startDate AND :endDate AND revenueTable.iscurrent = TRUE GROUP BY revenueTable.date_sk, revenueTable.distributorview order by 4 desc nulls last;",									tempTableName, filter.getInterval().toString().toLowerCase());
						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
							query = String.format(
									"SELECT TRIM(TO_CHAR(revenueTable.date_sk, '9999-99-99')) dateKey, ROUND(SUM(revenueTable.shippedrevenue) / NULLIF(SUM(revenueTable.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by asin_bk) averageSellingOrObservedPricePercentage, asin_bk FROM %s asinTable JOIN vc.fact_salesdiagnostic_sellercentral_%s revenueTable ON revenueTable.link_clientaccount_asin_sk = asinTable.link_clientaccount_asin_sk WHERE revenueTable.date_sk BETWEEN :startDate AND :endDate AND revenueTable.iscurrent = TRUE AND revenueTable.distributorview = :distributorView GROUP BY revenueTable.date_sk, asinTable.asin_bk order by 3 desc nulls last;",
									tempTableName, filter.getInterval().toString().toLowerCase());
						break;
					case VENDOR:
						final String GROUPING_KEY = filter.getInterval() == Interval.MONTHLY ? "firstdayofmonth"
								: filter.getInterval() == Interval.WEEKLY ? "firstdayofweek"
								: filter.getInterval() == Interval.DAILY ? "date" : StringUtils.EMPTY;
						// ASP can only be computed for ARAP clients since it needs Shipped Revenue data
						// that is available for ARAP only.
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT TRIM(TO_CHAR(cogsTable.date_sk, '9999-99-99')) dateKey, segTable.segmentation_value_id segmentationValueId, segTable.segmentation_value segmentationValue, ROUND(SUM(revenueTable.shippedrevenue) / NULLIF(SUM(cogsTable.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by segmentationValueId, segmentationValue) averageSellingOrObservedPricePercentage FROM %s segTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s cogsTable ON segTable.link_clientaccount_asin_sk = cogsTable.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s revenueTable ON revenueTable.link_clientaccount_asin_sk = cogsTable.link_clientaccount_asin_sk AND cogsTable.date_sk = revenueTable.date_sk AND cogsTable.distributorview = revenueTable.distributorview AND cogsTable.sellingprogramname = revenueTable.sellingprogramname WHERE cogsTable.date_sk BETWEEN :startDate AND :endDate AND cogsTable.iscurrent = TRUE AND revenueTable.iscurrent = TRUE AND cogsTable.distributorview = :distributorView AND cogsTable.sellingprogramname = :sellingProgramName GROUP BY cogsTable.date_sk, segTable.segmentation_value_id, segTable.segmentation_value order by 5 desc nulls last;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
								query = String.format(
										"SELECT TRIM(TO_CHAR(cogsTable.date_sk, '9999-99-99')) dateKey, cogsTable.distributorview, ROUND(SUM(revenueTable.shippedrevenue) / NULLIF(SUM(cogsTable.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by cogsTable.distributorview) averageSellingOrObservedPricePercentage FROM %s asinTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s cogsTable ON asinTable.link_clientaccount_asin_sk = cogsTable.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s revenueTable ON revenueTable.link_clientaccount_asin_sk = cogsTable.link_clientaccount_asin_sk AND cogsTable.date_sk = revenueTable.date_sk AND cogsTable.distributorview = revenueTable.distributorview AND cogsTable.sellingprogramname = revenueTable.sellingprogramname WHERE cogsTable.date_sk BETWEEN :startDate AND :endDate AND cogsTable.iscurrent = TRUE AND revenueTable.iscurrent = TRUE AND cogsTable.sellingprogramname = :sellingProgramName GROUP BY cogsTable.date_sk, cogsTable.distributorview order by 4 desc nulls last;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
								query = String.format(
										"SELECT TRIM(TO_CHAR(cogsTable.date_sk, '9999-99-99')) dateKey, ROUND(SUM(revenueTable.shippedrevenue) / NULLIF(SUM(cogsTable.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by asin_bk) averageSellingOrObservedPricePercentage, asin_bk FROM %s asinTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s cogsTable ON asinTable.link_clientaccount_asin_sk = cogsTable.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s revenueTable ON revenueTable.link_clientaccount_asin_sk = cogsTable.link_clientaccount_asin_sk AND cogsTable.date_sk = revenueTable.date_sk AND cogsTable.distributorview = revenueTable.distributorview AND cogsTable.sellingprogramname = revenueTable.sellingprogramname WHERE cogsTable.date_sk BETWEEN :startDate AND :endDate AND cogsTable.iscurrent = TRUE AND revenueTable.iscurrent = TRUE AND cogsTable.distributorview = :distributorView AND cogsTable.sellingprogramname = :sellingProgramName GROUP BY cogsTable.date_sk, asinTable.asin_bk order by 3 desc nulls last;",										tempTableName, filter.getInterval().toString().toLowerCase(),
										filter.getInterval().toString().toLowerCase());
						}
						// This case will execute for both BASIC and HYBRID selections to get AOP.
						else {
							// Adding a filter for timestamp within PDP table before filtering/joining dates
							// for DIM_DATE table significantly reduces the query cost.
							// These two variables are formatted to represent the start and end dates as
							// timestamps to include the entire 'time' between the dates as well.
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT priceData.pdpDate dateKey, segTable.segmentation_value_id segmentationValueId, segTable.segmentation_value segmentationValue, AVG(one_time_price) averageSellingOrObservedPrice FROM ( SELECT pdp.asin, pdp.country, TO_CHAR(dimDate.%s, 'YYYY-MM-DD') AS pdpDate, AVG(TO_NUMBER(NULLIF(TRIM(one_time_price), ''), '999999999D999S')) AS one_time_price FROM ams.pdp pdp INNER JOIN vc.dim_date dimDate ON CAST(dimDate.date AS DATE) = CAST(pdp.download_date AS DATE) INNER JOIN %s segTable ON segTable.asin_bk = pdp.asin AND segTable.countryregion = pdp.country WHERE pdp.download_date BETWEEN :startDateTime AND :endDateTime AND pdp.one_time_price IS NOT NULL AND dimDate.date_sk BETWEEN :startDate AND :endDate GROUP BY pdp.asin, pdp.country, dimDate.%s ) priceData INNER JOIN (SELECT DISTINCT asin_bk, countryregion, segmentation_value_id, segmentation_value FROM %s) segTable ON segTable.asin_bk = priceData.asin AND segTable.countryregion = priceData.country GROUP BY priceData.pdpDate, segTable.segmentation_value_id, segTable.segmentation_value order by 4 desc;",
										GROUPING_KEY, tempTableName, GROUPING_KEY, tempTableName);
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
								query = String.format(
										"SELECT priceData.pdpDate dateKey, distTable.distributorview, AVG(one_time_price) averageSellingOrObservedPrice FROM ( SELECT pdp.asin, pdp.country, TO_CHAR(dimDate.%s, 'YYYY-MM-DD') AS pdpDate, AVG(TO_NUMBER(NULLIF(TRIM(one_time_price), ''), '999999999D999S')) AS one_time_price FROM ams.pdp pdp INNER JOIN vc.dim_date dimDate ON CAST(dimDate.date AS DATE) = CAST(pdp.download_date AS DATE) INNER JOIN %s segTable ON segTable.asin_bk = pdp.asin AND segTable.countryregion = pdp.country WHERE pdp.download_date BETWEEN :startDateTime AND :endDateTime AND pdp.one_time_price IS NOT NULL AND dimDate.date_sk BETWEEN :startDate AND :endDate GROUP BY pdp.asin, pdp.country, dimDate.%s ) priceData INNER JOIN (SELECT asin_bk, countryregion, cogs.distributorview FROM %s filter JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s cogs ON cogs.link_clientaccount_asin_sk = filter.link_clientaccount_asin_sk AND cogs.iscurrent = true WHERE cogs.date_sk BETWEEN :startDate AND :endDate AND cogs.sellingprogramname = :sellingProgramName GROUP BY asin_bk, countryregion, cogs.distributorview) distTable ON distTable.asin_bk = priceData.asin AND distTable.countryregion = priceData.country GROUP BY priceData.pdpDate, distTable.distributorview order by 3 desc;",
										GROUPING_KEY, tempTableName, GROUPING_KEY, tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
								query = String.format(
										"SELECT priceData.pdpDate dateKey, priceData.asin asin_bk, priceData.country, AVG(one_time_price) averageSellingOrObservedPrice FROM ( SELECT pdp.asin, pdp.country, TO_CHAR(dimDate.%s, 'YYYY-MM-DD') AS pdpDate, AVG(TO_NUMBER(NULLIF(TRIM(one_time_price), ''), '999999999D999S')) AS one_time_price FROM ams.pdp pdp INNER JOIN vc.dim_date dimDate ON CAST(dimDate.date AS DATE) = CAST(pdp.download_date AS DATE) INNER JOIN %s segTable ON segTable.asin_bk = pdp.asin AND segTable.countryregion = pdp.country WHERE pdp.download_date BETWEEN :startDateTime AND :endDateTime AND pdp.one_time_price IS NOT NULL AND dimDate.date_sk BETWEEN :startDate AND :endDate GROUP BY pdp.asin, pdp.country, dimDate.%s ) priceData GROUP BY priceData.pdpDate, priceData.asin, priceData.country order by 4 desc;",
										GROUPING_KEY, tempTableName, GROUPING_KEY);
						}
						break;
					case BOTH:
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT result.dateKey, result.segmentationValueId, result.segmentationValue ,ROUND(SUM(shippedrevenue) / NULLIF(SUM(shippedunits), 0), 2) averageSellingOrObservedPrice ,avg(averageSellingOrObservedPrice) OVER ( PARTITION BY segmentationValueId ,segmentationValue ) averageSellingOrObservedPricePercentage FROM( SELECT TRIM(TO_CHAR(shipCogsTable.date_sk, '9999-99-99')) dateKey ,segValueTable.segmentation_value_id segmentationValueId ,segValueTable.segmentation_value segmentationValue ,SUM(revenueTable.shippedrevenue) shippedrevenue ,SUM(shipCogsTable.shippedunits) shippedunits FROM %s segValueTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s shipCogsTable ON segValueTable.link_clientaccount_asin_sk = shipCogsTable.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s revenueTable ON revenueTable.link_clientaccount_asin_sk = shipCogsTable.link_clientaccount_asin_sk AND shipCogsTable.date_sk = revenueTable.date_sk AND shipCogsTable.distributorview = revenueTable.distributorview AND shipCogsTable.sellingprogramname = revenueTable.sellingprogramname WHERE shipCogsTable.date_sk BETWEEN :startDate AND :endDate AND shipCogsTable.iscurrent = TRUE AND revenueTable.iscurrent = TRUE AND shipCogsTable.distributorview = :distributorView AND shipCogsTable.sellingprogramname = :sellingProgramName GROUP BY shipCogsTable.date_sk ,segValueTable.segmentation_value_id ,segValueTable.segmentation_value UNION ALL SELECT TRIM(TO_CHAR(sellerCentralTable.date_sk, '9999-99-99')) dateKey ,segValueTable.segmentation_value_id segmentationValueId ,segValueTable.segmentation_value segmentationValue ,SUM(sellerCentralTable.shippedrevenue) shippedrevenue ,SUM(sellerCentralTable.shippedunits) shippedunits FROM %s segValueTable JOIN vc.fact_salesdiagnostic_sellercentral_%s sellerCentralTable ON sellerCentralTable.link_clientaccount_asin_sk = segValueTable.link_clientaccount_asin_sk WHERE sellerCentralTable.date_sk BETWEEN :startDate AND :endDate AND sellerCentralTable.iscurrent = TRUE AND sellerCentralTable.distributorview = :distributorView GROUP BY sellerCentralTable.date_sk ,segValueTable.segmentation_value_id ,segValueTable.segmentation_value )result group by result.dateKey, result.segmentationValueId, result.segmentationValue ORDER BY 5 DESC nulls last;",
										tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										"SELECT result.dateKey,ROUND(SUM(result.shippedrevenue) / NULLIF(SUM(result.shippedunits), 0), 2) averageSellingOrObservedPrice ,avg(averageSellingOrObservedPrice) OVER (PARTITION BY result.distributorview) averageSellingOrObservedPricePercentage ,result.distributorview from( SELECT TRIM(TO_CHAR(shipCogsTable.date_sk, '9999-99-99')) dateKey ,SUM(revenueTable.shippedrevenue) shippedrevenue, SUM(shipCogsTable.shippedunits) shippedunits ,shipCogsTable.distributorview FROM %s segValueTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s shipCogsTable ON segValueTable.link_clientaccount_asin_sk = shipCogsTable.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s revenueTable ON revenueTable.link_clientaccount_asin_sk = shipCogsTable.link_clientaccount_asin_sk AND shipCogsTable.date_sk = revenueTable.date_sk AND shipCogsTable.distributorview = revenueTable.distributorview AND shipCogsTable.sellingprogramname = revenueTable.sellingprogramname WHERE shipCogsTable.date_sk BETWEEN :startDate AND :endDate AND shipCogsTable.iscurrent = TRUE AND revenueTable.iscurrent = TRUE AND shipCogsTable.sellingprogramname = :sellingProgramName GROUP BY shipCogsTable.date_sk ,shipCogsTable.distributorview UNION ALL SELECT TRIM(TO_CHAR(sellerCentralTable.date_sk, '9999-99-99')) dateKey ,SUM(sellerCentralTable.shippedrevenue) shippedrevenue ,SUM(sellerCentralTable.shippedunits) shippedunits ,sellerCentralTable.distributorview FROM %s segValueTable JOIN vc.fact_salesdiagnostic_sellercentral_%s sellerCentralTable ON sellerCentralTable.link_clientaccount_asin_sk = segValueTable.link_clientaccount_asin_sk WHERE sellerCentralTable.date_sk BETWEEN :startDate AND :endDate AND sellerCentralTable.iscurrent = TRUE GROUP BY sellerCentralTable.date_sk, sellerCentralTable.distributorview )result group by result.dateKey, result.distributorview ORDER BY 3 DESC nulls last;",
										tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase());
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(
										"SELECT result.dateKey,ROUND(SUM(result.shippedrevenue) / NULLIF(SUM(result.shippedunits), 0), 2) averageSellingOrObservedPrice ,avg(averageSellingOrObservedPrice) OVER (PARTITION BY result.asin) averageSellingOrObservedPricePercentage ,result.asin from( SELECT TRIM(TO_CHAR(shipCogsTable.date_sk, '9999-99-99')) dateKey ,SUM(revenueTable.shippedrevenue) shippedrevenue, SUM(shipCogsTable.shippedunits) shippedunits ,segValueTable.asin_bk asin FROM %s segValueTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s shipCogsTable ON segValueTable.link_clientaccount_asin_sk = shipCogsTable.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s revenueTable ON revenueTable.link_clientaccount_asin_sk = shipCogsTable.link_clientaccount_asin_sk AND shipCogsTable.date_sk = revenueTable.date_sk AND shipCogsTable.distributorview = revenueTable.distributorview AND shipCogsTable.sellingprogramname = revenueTable.sellingprogramname WHERE shipCogsTable.date_sk BETWEEN :startDate AND :endDate AND shipCogsTable.iscurrent = TRUE AND revenueTable.iscurrent = TRUE AND shipCogsTable.distributorview = :distributorView AND shipCogsTable.sellingprogramname = :sellingProgramName GROUP BY shipCogsTable.date_sk ,segValueTable.asin_bk UNION ALL SELECT TRIM(TO_CHAR(sellerCentralTable.date_sk, '9999-99-99')) dateKey ,SUM(sellerCentralTable.shippedrevenue) shippedrevenue ,SUM(sellerCentralTable.shippedunits) shippedunits ,segValueTable.asin_bk asin FROM %s segValueTable JOIN vc.fact_salesdiagnostic_sellercentral_%s sellerCentralTable ON sellerCentralTable.link_clientaccount_asin_sk = segValueTable.link_clientaccount_asin_sk WHERE sellerCentralTable.date_sk BETWEEN :startDate AND :endDate AND sellerCentralTable.iscurrent = TRUE AND sellerCentralTable.distributorview = :distributorView GROUP BY sellerCentralTable.date_sk, segValueTable.asin_bk )result group by result.dateKey, result.asin ORDER BY 3 DESC nulls last;",
										tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase());
						break;
				}
				break;

			case UNITS_IN_STOCK:
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM
						|| filter.getClientCategory() == ClientAccountCategory.BASIC) {
					// UNITS_IN_STOCK is available only for WEEKLY and DAILY intervals for ARAB and
					// ARAP
					if (filter.getInterval() == Interval.WEEKLY) {
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by segmentationValueId, segmentationValue) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(inventoryTable.date_sk, '9999-99-99')) dateKey, segValueTable.segmentation_value_id segmentationValueId, segValueTable.segmentation_value segmentationValue, SUM(inventoryTable.availableinventory) unitsInStock FROM %s segValueTable JOIN vc.fact_%s_inventoryforecast inventoryTable ON segValueTable.link_clientaccount_asin_sk = inventoryTable.link_clientaccount_asin_sk WHERE inventoryTable.date_sk BETWEEN :startDate AND :endDate AND inventoryTable.iscurrent = TRUE GROUP BY inventoryTable.date_sk, segValueTable.segmentation_value_id, segValueTable.segmentation_value) order by 6 desc;",
									tempTableName, CATEGORY_KEY);
						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by distributorView) as avgUnitsInStockPercentage, distributorView from( SELECT TRIM(TO_CHAR(inventoryTable.date_sk, '9999-99-99')) dateKey, SUM(inventoryTable.availableinventory) unitsInStock, inventoryTable.distributorview FROM %s segValueTable JOIN vc.fact_%s_inventoryforecast inventoryTable ON segValueTable.link_clientaccount_asin_sk = inventoryTable.link_clientaccount_asin_sk WHERE inventoryTable.date_sk BETWEEN :startDate AND :endDate AND inventoryTable.iscurrent = TRUE GROUP BY inventoryTable.date_sk, distributorview) order by 5 desc;",
									tempTableName, CATEGORY_KEY);
						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by asin_bk) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(inventoryTable.date_sk, '9999-99-99')) dateKey, segValueTable.asin_bk, SUM(inventoryTable.availableinventory) unitsInStock FROM %s segValueTable JOIN vc.fact_%s_inventoryforecast inventoryTable ON segValueTable.link_clientaccount_asin_sk = inventoryTable.link_clientaccount_asin_sk WHERE inventoryTable.date_sk BETWEEN :startDate AND :endDate AND inventoryTable.iscurrent = TRUE GROUP BY inventoryTable.date_sk, segValueTable.asin_bk) order by 5 desc;",
									tempTableName, CATEGORY_KEY);
					} else if (filter.getInterval() == Interval.DAILY) {
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by segmentationValueId, segmentationValue) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(inventoryTable.date_sk, '9999-99-99')) dateKey, segValueTable.segmentation_value_id segmentationValueId, segValueTable.segmentation_value segmentationValue, SUM(inventoryTable.availableinventory) unitsInStock FROM %s segValueTable JOIN vc.fact_%s_inventoryforecast_daily inventoryTable ON segValueTable.link_clientaccount_asin_sk = inventoryTable.link_clientaccount_asin_sk WHERE inventoryTable.date_sk BETWEEN :startDate AND :endDate AND inventoryTable.iscurrent = TRUE GROUP BY inventoryTable.date_sk, segValueTable.segmentation_value_id, segValueTable.segmentation_value) order by 6 desc;",
									tempTableName, CATEGORY_KEY);
						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by distributorView) as avgUnitsInStockPercentage, distributorView from( SELECT TRIM(TO_CHAR(inventoryTable.date_sk, '9999-99-99')) dateKey, SUM(inventoryTable.availableinventory) unitsInStock, inventoryTable.distributorView FROM %s segValueTable JOIN vc.fact_%s_inventoryforecast_daily inventoryTable ON segValueTable.link_clientaccount_asin_sk = inventoryTable.link_clientaccount_asin_sk WHERE inventoryTable.date_sk BETWEEN :startDate AND :endDate AND inventoryTable.iscurrent = TRUE GROUP BY inventoryTable.date_sk, inventoryTable.distributorView ) order by 5 desc;",
									tempTableName, CATEGORY_KEY);
						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by asin_bk) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(inventory.date_sk, '9999-99-99')) dateKey, product.asin_bk, SUM(inventory.availableinventory) unitsInStock FROM %s product JOIN vc.fact_%s_inventoryforecast_daily inventory ON product.link_clientaccount_asin_sk = inventory.link_clientaccount_asin_sk WHERE inventory.date_sk BETWEEN :startDate AND :endDate AND inventory.iscurrent = TRUE GROUP BY inventory.date_sk, product.asin_bk ) order by 5 desc;",
									tempTableName, CATEGORY_KEY);
					}
				} else if (filter.getClientCategory() == ClientAccountCategory.HYBRID) {
					if (filter.getInterval() == Interval.WEEKLY) {
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by segmentationValueId, segmentationValue) as avgUnitsInStockPercentage from( SELECT inventoryData.dateKey, inventoryData.segmentationValueId, inventoryData.segmentationValue, SUM(inventoryData.unitsInStock) unitsInStock FROM ( SELECT TRIM(TO_CHAR(inventory.date_sk, '9999-99-99')) dateKey, product.segmentation_value_id segmentationValueId, product.segmentation_value segmentationValue, inventory.availableinventory unitsInStock FROM %s product JOIN vc.fact_arap_inventoryforecast inventory ON product.link_clientaccount_asin_sk = inventory.link_clientaccount_asin_sk WHERE inventory.date_sk BETWEEN :startDate AND :endDate AND inventory.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(inventory.date_sk, '9999-99-99')) dateKey, product.segmentation_value_id segmentationValueId, product.segmentation_value segmentationValue, inventory.availableinventory unitsInStock FROM %s product JOIN vc.fact_arab_inventoryforecast inventory ON product.link_clientaccount_asin_sk = inventory.link_clientaccount_asin_sk WHERE inventory.date_sk BETWEEN :startDate AND :endDate AND inventory.iscurrent = TRUE ) inventoryData GROUP BY inventoryData.dateKey, inventoryData.segmentationValueId, inventoryData.segmentationValue) order by 6 desc;",
									tempTableName, tempTableName);
						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by distributorView) as avgUnitsInStockPercentage, distributorView from( SELECT inventory.dateKey, SUM(inventory.unitsInStock) unitsInStock,inventory.distributorView FROM ( SELECT TRIM(TO_CHAR(arap.date_sk, '9999-99-99')) dateKey, arap.availableinventory unitsInStock,arap.distributorView FROM %s product JOIN vc.fact_arap_inventoryforecast arap ON product.link_clientaccount_asin_sk = arap.link_clientaccount_asin_sk WHERE arap.date_sk BETWEEN :startDate AND :endDate AND arap.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(arab.date_sk, '9999-99-99')) dateKey, arab.availableinventory unitsInStock,arab.distributorView FROM %s product JOIN vc.fact_arab_inventoryforecast arab ON product.link_clientaccount_asin_sk = arab.link_clientaccount_asin_sk WHERE arab.date_sk BETWEEN :startDate AND :endDate AND arab.iscurrent = TRUE ) inventory GROUP BY inventory.dateKey, inventory.distributorView) order by 5 desc;",
									tempTableName, tempTableName);
						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by asin_bk) as avgUnitsInStockPercentage from( SELECT inventoryPerDay.dateKey, inventoryPerDay.asin_bk, SUM(inventoryPerDay.unitsInStock) unitsInStock FROM ( SELECT TRIM(TO_CHAR(inventory.date_sk, '9999-99-99')) dateKey, product.asin_bk, inventory.availableinventory unitsInStock FROM %s product JOIN vc.fact_arap_inventoryforecast inventory ON product.link_clientaccount_asin_sk = inventory.link_clientaccount_asin_sk WHERE inventory.date_sk BETWEEN :startDate AND :endDate AND inventory.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(inventory.date_sk, '9999-99-99')) dateKey, product.asin_bk, inventory.availableinventory unitsInStock FROM %s product JOIN vc.fact_arab_inventoryforecast inventory ON product.link_clientaccount_asin_sk = inventory.link_clientaccount_asin_sk WHERE inventory.date_sk BETWEEN :startDate AND :endDate AND inventory.iscurrent = TRUE AND inventory.distributorView = :distributorView) inventoryPerDay GROUP BY inventoryPerDay.dateKey, inventoryPerDay.asin_bk) order by 5 desc;",
									tempTableName, tempTableName);
					} else if (filter.getInterval() == Interval.DAILY) {
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by segmentationValueId, segmentationValue) as avgUnitsInStockPercentage from( SELECT inventory.dateKey, inventory.segmentationValueId, inventory.segmentationValue, SUM(inventory.unitsInStock) unitsInStock FROM ( SELECT TRIM(TO_CHAR(inventory.date_sk, '9999-99-99')) dateKey, product.segmentation_value_id segmentationValueId, product.segmentation_value segmentationValue, inventory.availableinventory unitsInStock FROM %s product JOIN vc.fact_arap_inventoryforecast_daily inventory ON product.link_clientaccount_asin_sk = inventory.link_clientaccount_asin_sk WHERE inventory.date_sk BETWEEN :startDate AND :endDate AND inventory.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(inventory.date_sk, '9999-99-99')) dateKey, product.segmentation_value_id segmentationValueId, product.segmentation_value segmentationValue, inventory.availableinventory unitsInStock FROM %s product JOIN vc.fact_arab_inventoryforecast_daily inventory ON product.link_clientaccount_asin_sk = inventory.link_clientaccount_asin_sk WHERE inventory.date_sk BETWEEN :startDate AND :endDate AND inventory.iscurrent = TRUE ) inventory GROUP BY inventory.dateKey, inventory.segmentationValueId, inventory.segmentationValue) order by 6 desc;",
									tempTableName, tempTableName);
						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by distributorView) as avgUnitsInStockPercentage, distributorView,product.distributorView from( SELECT product.dateKey, SUM(unitsInStock) unitsInStock,product.distributorView FROM ( SELECT TRIM(TO_CHAR(inventory.date_sk, '9999-99-99')) dateKey, inventory.availableinventory unitsInStock, inventory.distributorView FROM %s product JOIN vc.fact_arap_inventoryforecast_daily inventory ON product.link_clientaccount_asin_sk = inventory.link_clientaccount_asin_sk WHERE inventory.date_sk BETWEEN :startDate AND :endDate AND inventory.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(inventory.date_sk, '9999-99-99')) dateKey, inventory.availableinventory unitsInStock, inventory.distributorView FROM %s product JOIN vc.fact_arab_inventoryforecast_daily inventory ON product.link_clientaccount_asin_sk = inventory.link_clientaccount_asin_sk WHERE inventory.date_sk BETWEEN :startDate AND :endDate AND inventory.iscurrent = TRUE ) product GROUP BY product.dateKey, product.distributorView) order by 5 desc;",
									tempTableName, tempTableName);
						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by asin_bk) as avgUnitsInStockPercentage from( SELECT product.dateKey, product.asin_bk, SUM(unitsInStock) unitsInStock FROM ( SELECT TRIM(TO_CHAR(inventory.date_sk, '9999-99-99')) dateKey, product.asin_bk, inventory.availableinventory unitsInStock FROM %s product JOIN vc.fact_arap_inventoryforecast_daily inventory ON product.link_clientaccount_asin_sk = inventory.link_clientaccount_asin_sk WHERE inventory.date_sk BETWEEN :startDate AND :endDate AND inventory.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(inventory.date_sk, '9999-99-99')) dateKey, product.asin_bk, inventory.availableinventory unitsInStock FROM %s product JOIN vc.fact_arab_inventoryforecast_daily inventory ON product.link_clientaccount_asin_sk = inventory.link_clientaccount_asin_sk WHERE inventory.date_sk BETWEEN :startDate AND :endDate AND inventory.iscurrent = TRUE AND inventory.distributorView = :distributorView ) product GROUP BY product.dateKey, product.asin_bk) order by 5 desc;",
									tempTableName, tempTableName);
					}
				}
				break;

			case CONVERSION_RATE:
				// Only ARAP for now
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
					if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
						query = String.format(
								"SELECT\n" +
										"        TRIM(TO_CHAR(traffic.date_sk, '9999-99-99')) dateKey,\n" +
										"        segment.segmentation_value_id segmentationValueId,\n" +
										"        segment.segmentation_value    segmentationValue  ,\n" +
										"        ROUND(SUM(orders.orderedunits)/ NULLIF(SUM(traffic.glanceviews), 0) ::numeric(18,2) *100, 2) conversionRate,\n" +
										"        AVG(ROUND(SUM(orders.orderedunits)/ NULLIF(SUM(traffic.glanceviews), 0) ::numeric(18,2) *100, 2))  over(PARTITION BY\n" +
										"                                       segmentationValueId, segmentationValue) AS conversionRatePercentage\n" +
										"FROM\n" +
										"        %s segment\n" +
										"JOIN\n" +
										"        vc.fact_arap_api_trafficdiagnostic_%s traffic\n" +
										"ON\n" +
										"        segment.link_clientaccount_asin_sk = traffic.link_clientaccount_asin_sk\n" +
										"JOIN\n" +
										"        vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s orders\n" +
										"ON\n" +
										"        traffic.link_clientaccount_asin_sk = orders.link_clientaccount_asin_sk\n" +
										"AND     traffic.date_sk                    = orders.date_sk\n" +
										"AND     traffic.sellingprogramname                    = orders.sellingprogramname\n" +
										"WHERE\n" +
										"        traffic.date_sk BETWEEN :startDate AND     :endDate\n" +
										"AND     traffic.iscurrent = TRUE\n" +
										"AND     orders.iscurrent = TRUE\n" +
										" AND traffic.sellingprogramname = :sellingProgramName\n" +
										"GROUP BY\n" +
										"        traffic.date_sk,\n" +
										"        segment.segmentation_value_id,\n" +
										"        segment.segmentation_value\n" +
										"ORDER BY\n" +
										"        4 DESC nulls last;",
								tempTableName, filter.getInterval().toString().toLowerCase(),filter.getInterval().toString().toLowerCase());
					else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
						query = String.format(
								"SELECT\n" +
										"        TRIM(TO_CHAR(traffic.date_sk, '9999-99-99')) dateKey                                                  ,\n" +
										"        product.asin_bk                                                                                       ,\n" +
										"        ROUND(SUM(sales.orderedunits)/ NULLIF(SUM(traffic.glanceviews), 0) ::numeric(18,2) *100, 2) conversionRate,\n" +
										"        AVG(ROUND(SUM(sales.orderedunits)/ NULLIF(SUM(traffic.glanceviews), 0) ::numeric(18,2) *100, 2)) over(PARTITION BY\n" +
										"                                                                                                    product.asin_bk) AS conversionRatePercentage\n" +
										"FROM\n" +
										"        %s product\n" +
										"JOIN\n" +
										"        vc.fact_arap_api_trafficdiagnostic_%s traffic\n" +
										"ON\n" +
										"        product.link_clientaccount_asin_sk = traffic.link_clientaccount_asin_sk\n" +
										"JOIN\n" +
										"        vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s sales\n" +
										"ON\n" +
										"        traffic.link_clientaccount_asin_sk = sales.link_clientaccount_asin_sk\n" +
										"AND     traffic.date_sk                    = sales.date_sk\n" +
										"AND     traffic.sellingprogramname                    = sales.sellingprogramname\n" +
										"WHERE\n" +
										"        traffic.date_sk BETWEEN :startDate AND     :endDate\n" +
										"AND     traffic.iscurrent = TRUE\n" +
										"AND     sales.iscurrent = TRUE\n" +
										"AND traffic.sellingprogramname = :sellingProgramName\n" +
										"GROUP BY\n" +
										"        traffic.date_sk,\n" +
										"        product.asin_bk\n" +
										"ORDER BY\n" +
										"        4 DESC nulls last;",
								tempTableName, filter.getInterval().toString().toLowerCase(),filter.getInterval().toString().toLowerCase());
				}
				break;
			case GLANCE_VIEWS:
				// Only ARAP for now
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
					if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
						query = String.format(
								"SELECT *, (glanceViews::numeric(18,6) / nullif(sum(glanceViews::numeric(18,6)) over(partition by datekey), 0)) * 100 as glanceViewsPercentage, avg(glanceViews) over(partition by segmentationValueId, segmentationValue) as avgGlanceViewsPercentage from( SELECT TRIM(TO_CHAR(trafficTable.date_sk, '9999-99-99')) dateKey, segValueTable.segmentation_value_id segmentationValueId, segValueTable.segmentation_value segmentationValue, SUM(trafficTable.glanceViews) glanceViews FROM %s segValueTable JOIN vc.fact_arap_api_trafficdiagnostic_%s trafficTable ON segValueTable.link_clientaccount_asin_sk = trafficTable.link_clientaccount_asin_sk WHERE trafficTable.date_sk BETWEEN :startDate AND :endDate AND trafficTable.iscurrent = TRUE AND trafficTable.sellingprogramname = :sellingProgramName GROUP BY trafficTable.date_sk, segValueTable.segmentation_value_id, segValueTable.segmentation_value) order by 6 desc;",
								tempTableName, filter.getInterval().toString().toLowerCase());
					else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
						query = String.format(
								"SELECT *, (glanceViews::numeric(18,6) / nullif(sum(glanceViews::numeric(18,6)) over(partition by datekey), 0)) * 100 as glanceViewsPercentage, avg(glanceViews) over(PARTITION BY datekey) as avgUnitsInStockPercentage, '%s' distributorView from( SELECT TRIM(TO_CHAR(trafficTable.date_sk, '9999-99-99')) dateKey, SUM(trafficTable.glanceViews) glanceViews FROM %s segValueTable JOIN vc.fact_arap_api_trafficdiagnostic_%s trafficTable ON segValueTable.link_clientaccount_asin_sk = trafficTable.link_clientaccount_asin_sk WHERE trafficTable.date_sk BETWEEN :startDate AND :endDate AND trafficTable.iscurrent = TRUE AND trafficTable.sellingprogramname = :sellingProgramName GROUP BY trafficTable.date_sk) order by 4 desc;",
								filter.getDistributorView(), tempTableName, filter.getInterval().toString().toLowerCase());
					else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
						query = String.format(
								"SELECT *, (glanceViews::numeric(18,6) / nullif(sum(glanceViews::numeric(18,6)) over(partition by datekey), 0)) * 100 as glanceViewsPercentage, avg(glanceViews) over(PARTITION BY asin_bk) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(trafficTable.date_sk, '9999-99-99')) dateKey, productTable.asin_bk, SUM(trafficTable.glanceViews) glanceViews FROM %s productTable JOIN vc.fact_arap_api_trafficdiagnostic_%s trafficTable ON productTable.link_clientaccount_asin_sk = trafficTable.link_clientaccount_asin_sk WHERE trafficTable.date_sk BETWEEN :startDate AND :endDate AND trafficTable.iscurrent = TRUE AND trafficTable.sellingprogramname = :sellingProgramName GROUP BY trafficTable.date_sk, productTable.asin_bk) order by 5 desc;",
								tempTableName, filter.getInterval().toString().toLowerCase());
				}
				break;

			// For TOTAL_SP_ASIN_SALES_14D, and TOTAL_SP_ASIN_UNITS_ORDERED_14D we have the
			// same SQL to execute as both for metrics are derived from the same source.
			case TOTAL_SP_ASIN_SALES_14D:
				if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
					query = String.format(MEDIA_SALES_AND_UNITS, INTERVAL_KEY_MEDIA, tempTableName,
							"order by 8 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
					query = String.format(MEDIA_SALES_AND_UNITS_BY_ASIN, INTERVAL_KEY_MEDIA, tempTableName,
							"order by 7 desc");
				break;
			case TOTAL_SP_ASIN_UNITS_ORDERED_14D:
				if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
					query = String.format(MEDIA_SALES_AND_UNITS, INTERVAL_KEY_MEDIA, tempTableName,
							"order by 9 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
					query = String.format(MEDIA_SALES_AND_UNITS_BY_ASIN, INTERVAL_KEY_MEDIA, tempTableName,
							"order by 8 desc");
				break;

			case ESTIMATED_SP_PERCENT_OF_RETAIL:
				// For ARAP, we can get a reliable calculation based off of Ordered Revenue data
				// so the query will be based on that source
				switch (filter.getClientAccountType()) {
					case SELLER:
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT TRIM(TO_CHAR(productTable.date_sk, '9999-99-99')) dateKey, productTable.segmentationValueId, productTable.segmentationValue, (mediaTable.totalSp / NULLIF(productTable.totalRevenue, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by productTable.segmentationValueId, productTable.segmentationValue) as estSpPercentOfRetailPercentage FROM ( SELECT salesTable.date_sk, segmentationTable.segmentation_value_id segmentationValueId, segmentationTable.segmentation_value segmentationValue, SUM(salesTable.shippedrevenue) totalRevenue FROM %s segmentationTable JOIN vc.fact_salesdiagnostic_sellercentral_%s salesTable ON segmentationTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE GROUP BY salesTable.date_sk, segmentationTable.segmentation_value_id, segmentationTable.segmentation_value ) productTable LEFT JOIN (SELECT mediaTable.datekey, segmentationTable.segmentation_value_id, SUM(mediaTable.attributedsales14dsamesku) + SUM(mediaTable.attributedsales14dothersku) totalSp FROM ams.mediaasin_%s mediaTable JOIN (SELECT DISTINCT clientid, countryid, asin_bk, segmentation_value_id FROM %s) segmentationTable ON mediaTable.clientid = segmentationTable.clientid AND mediaTable.countryid = segmentationTable.countryid AND mediaTable.asin = segmentationTable.asin_bk WHERE mediaTable.datekey BETWEEN :startDate AND :endDate GROUP BY mediaTable.datekey, segmentationTable.segmentation_value_id) mediaTable ON productTable.segmentationValueId = mediaTable.segmentation_value_id AND mediaTable.datekey = productTable.date_sk order by 5 desc;",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									INTERVAL_KEY_MEDIA, tempTableName);
						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
							query = String.format(
									"SELECT TRIM(TO_CHAR(productTable.date_sk, '9999-99-99')) dateKey, productTable.asin_bk, (mediaTable.totalSp / NULLIF(productTable.totalRevenue, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by productTable.asin_bk) as estSpPercentOfRetailPercentage FROM ( SELECT salesTable.date_sk, A.asin_bk, SUM(salesTable.shippedrevenue) totalRevenue FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s salesTable ON A.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE GROUP BY salesTable.date_sk, A.asin_bk ) productTable LEFT JOIN (SELECT mediaTable.datekey, B.asin_bk, SUM(mediaTable.attributedsales14dsamesku) + SUM(mediaTable.attributedsales14dothersku) totalSp FROM ams.mediaasin_%s mediaTable JOIN (SELECT DISTINCT clientid, countryid, asin_bk FROM %s) B ON mediaTable.clientid = B.clientid AND mediaTable.countryid = B.countryid AND mediaTable.asin = B.asin_bk WHERE mediaTable.datekey BETWEEN :startDate AND :endDate GROUP BY mediaTable.datekey, B.asin_bk) mediaTable ON productTable.asin_bk = mediaTable.asin_bk AND mediaTable.datekey = productTable.date_sk order by 4 desc;",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									INTERVAL_KEY_MEDIA, tempTableName);
						break;
					case VENDOR:
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT TRIM(TO_CHAR(productTable.date_sk, '9999-99-99')) dateKey, productTable.segmentationValueId, productTable.segmentationValue, (amsTable.totalSp / NULLIF(productTable.totalRevenue, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by segmentationValueId, segmentationValue) as estSpPercentOfRetailPercentage FROM ( SELECT salesTable.date_sk, segmentationTable.segmentation_value_id segmentationValueId, segmentationTable.segmentation_value segmentationValue, SUM(salesTable.orderedrevenue) totalRevenue FROM %s segmentationTable JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s salesTable ON segmentationTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE AND salesTable.sellingprogramname = :sellingProgramName GROUP BY salesTable.date_sk, segmentationTable.segmentation_value_id, segmentationTable.segmentation_value ) productTable LEFT JOIN (SELECT amsTable.datekey, segmentationTable.segmentation_value_id, SUM(amsTable.attributedsales14dsamesku) + SUM(amsTable.attributedsales14dothersku) totalSp FROM ams.mediaasin_%s amsTable JOIN (SELECT DISTINCT clientid, countryid, asin_bk, segmentation_value_id FROM %s) segmentationTable ON amsTable.clientid = segmentationTable.clientid AND amsTable.countryid = segmentationTable.countryid AND amsTable.asin = segmentationTable.asin_bk WHERE amsTable.datekey BETWEEN :startDate AND :endDate GROUP BY amsTable.datekey, segmentationTable.segmentation_value_id) amsTable ON productTable.segmentationValueId = amsTable.segmentation_value_id AND amsTable.datekey = productTable.date_sk order by 5 desc;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										INTERVAL_KEY_MEDIA, tempTableName);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
								query = String.format(
										"SELECT TRIM(TO_CHAR(productTable.date_sk, '9999-99-99')) dateKey, productTable.asin_bk, (mediaTable.totalSp / NULLIF(productTable.totalRevenue, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by productTable.asin_bk) as estSpPercentOfRetailPercentage FROM ( SELECT salesTable.date_sk, tempTable.asin_bk, SUM(salesTable.orderedrevenue) totalRevenue FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s salesTable ON tempTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.iscurrent = TRUE AND salesTable.sellingprogramname = :sellingProgramName GROUP BY salesTable.date_sk, tempTable.asin_bk ) productTable LEFT JOIN (SELECT trafficTable.datekey, tempTable.asin_bk, SUM(trafficTable.attributedsales14dsamesku) + SUM(trafficTable.attributedsales14dothersku) totalSp FROM ams.mediaasin_%s trafficTable JOIN (SELECT DISTINCT clientid, countryid, asin_bk FROM %s) tempTable ON trafficTable.clientid = tempTable.clientid AND trafficTable.countryid = tempTable.countryid AND trafficTable.asin = tempTable.asin_bk WHERE trafficTable.datekey BETWEEN :startDate AND :endDate GROUP BY trafficTable.datekey, tempTable.asin_bk) mediaTable ON productTable.asin_bk = mediaTable.asin_bk AND mediaTable.datekey = productTable.date_sk order by 4 desc;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										INTERVAL_KEY_MEDIA, tempTableName);
							// For ARAB, we don't have Ordered Revenue data and we will provide an estimate
							// based on COGS data as a work around
							// The same should happen in case of HYBRID selection
						}	else if (filter.getClientCategory() == ClientAccountCategory.BASIC) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT TRIM(TO_CHAR(salesTable.date_sk, '9999-99-99')) dateKey, salesTable.segmentationValueId, salesTable.segmentationValue, (trafficTable.totalSp / NULLIF(salesTable.totalCogs, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by segmentationValueId, segmentationValue) as estSpPercentOfRetailPercentage FROM ( SELECT salesTable.date_sk, segValueTable.segmentation_value_id segmentationValueId, segValueTable.segmentation_value segmentationValue, SUM(salesTable.shippedcogs) totalCogs FROM %s segValueTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s salesTable ON segValueTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk WHERE salesTable.date_sk BETWEEN :startDate AND :endDate AND salesTable.distributorview = :distributorView AND salesTable.sellingprogramname = :sellingProgramName AND salesTable.iscurrent = TRUE GROUP BY salesTable.date_sk, segValueTable.segmentation_value_id, segValueTable.segmentation_value ) salesTable LEFT JOIN (SELECT mediaTable.datekey, segValueTable.segmentation_value_id, SUM(mediaTable.attributedsales14dsamesku) + SUM(mediaTable.attributedsales14dothersku) totalSp FROM ams.mediaasin_%s mediaTable JOIN (SELECT DISTINCT clientid, countryid, asin_bk, segmentation_value_id FROM %s) segValueTable ON mediaTable.clientid = segValueTable.clientid AND mediaTable.countryid = segValueTable.countryid AND mediaTable.asin = segValueTable.asin_bk WHERE mediaTable.datekey BETWEEN :startDate AND :endDate GROUP BY mediaTable.datekey, segValueTable.segmentation_value_id) trafficTable ON salesTable.segmentationValueId = trafficTable.segmentation_value_id AND trafficTable.datekey = salesTable.date_sk order by 5 desc;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										INTERVAL_KEY_MEDIA, tempTableName);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
								query = String.format(
										"SELECT TRIM(TO_CHAR(cogsTable.date_sk, '9999-99-99')) dateKey, cogsTable.asin_bk, (salesTable.totalSp / NULLIF(cogsTable.totalCogs, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by cogsTable.asin_bk) as estSpPercentOfRetailPercentage FROM ( SELECT cogsTable.date_sk, tempTable.asin_bk, SUM(cogsTable.shippedcogs) totalCogs FROM %s tempTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s cogsTable ON tempTable.link_clientaccount_asin_sk = cogsTable.link_clientaccount_asin_sk WHERE cogsTable.date_sk BETWEEN :startDate AND :endDate AND cogsTable.distributorview = :distributorView AND cogsTable.sellingprogramname = :sellingProgramName AND cogsTable.iscurrent = TRUE GROUP BY cogsTable.date_sk, tempTable.asin_bk ) cogsTable LEFT JOIN (SELECT mediaTable.datekey, tempTableFilter.asin_bk, SUM(mediaTable.attributedsales14dsamesku) + SUM(mediaTable.attributedsales14dothersku) totalSp FROM ams.mediaasin_%s mediaTable JOIN (SELECT DISTINCT clientid, countryid, asin_bk FROM %s) tempTableFilter ON mediaTable.clientid = tempTableFilter.clientid AND mediaTable.countryid = tempTableFilter.countryid AND mediaTable.asin = tempTableFilter.asin_bk WHERE mediaTable.datekey BETWEEN :startDate AND :endDate GROUP BY mediaTable.datekey, tempTableFilter.asin_bk) salesTable ON cogsTable.asin_bk = salesTable.asin_bk AND salesTable.datekey = cogsTable.date_sk order by 4 desc;",
										tempTableName, filter.getInterval().toString().toLowerCase(),
										INTERVAL_KEY_MEDIA, tempTableName);
						}
						else if (filter.getClientCategory() == ClientAccountCategory.HYBRID){
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT TRIM(TO_CHAR(segmentationTable.date_sk, '9999-99-99')) dateKey, segmentationTable.segmentationValueId, segmentationTable.segmentationValue, (salesTable.totalSp / NULLIF(segmentationTable.totalCogs, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by segmentationValueId, segmentationValue) as estSpPercentOfRetailPercentage FROM ( SELECT salesTable.date_sk, segValueTable.segmentation_value_id segmentationValueId, segValueTable.segmentation_value segmentationValue, SUM(salesTable.shippedcogs) totalCogs FROM (SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, countryid, clientid, segmentation_value_id, segmentation_value FROM %s) segValueTable JOIN (SELECT shippedCogsTable.date_sk, tempTable.link_clientaccount_asin_sk, shippedCogsTable.shippedcogs shippedCogs FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s shippedCogsTable ON tempTable.link_clientaccount_asin_sk = shippedCogsTable.link_clientaccount_asin_sk WHERE shippedCogsTable.date_sk BETWEEN :startDate AND :endDate AND shippedCogsTable.distributorview = :distributorView AND shippedCogsTable.sellingprogramname = :sellingProgramName AND shippedCogsTable.iscurrent = TRUE UNION ALL SELECT shippedCogsTable.date_sk, tempTable.link_clientaccount_asin_sk, shippedCogsTable.shippedcogs shippedCogs FROM %s tempTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s shippedCogsTable ON tempTable.link_clientaccount_asin_sk = shippedCogsTable.link_clientaccount_asin_sk WHERE shippedCogsTable.date_sk BETWEEN :startDate AND :endDate AND shippedCogsTable.distributorview = :distributorView AND shippedCogsTable.sellingprogramname = :sellingProgramName AND shippedCogsTable.iscurrent = TRUE) salesTable ON segValueTable.link_clientaccount_asin_sk = salesTable.link_clientaccount_asin_sk GROUP BY salesTable.date_sk, segValueTable.segmentation_value_id, segValueTable.segmentation_value ) segmentationTable LEFT JOIN (SELECT mediaTable.datekey, segValueTable.segmentation_value_id, SUM(mediaTable.attributedsales14dsamesku) + SUM(mediaTable.attributedsales14dothersku) totalSp FROM ams.mediaasin_%s mediaTable JOIN (SELECT DISTINCT clientid, countryid, asin_bk, segmentation_value_id FROM %s) segValueTable ON mediaTable.clientid = segValueTable.clientid AND mediaTable.countryid = segValueTable.countryid AND mediaTable.asin = segValueTable.asin_bk WHERE mediaTable.datekey BETWEEN :startDate AND :endDate GROUP BY mediaTable.datekey, segValueTable.segmentation_value_id) salesTable ON segmentationTable.segmentationValueId = salesTable.segmentation_value_id AND salesTable.datekey = segmentationTable.date_sk order by 5 desc;",
										tempTableName, tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase(),
										INTERVAL_KEY_MEDIA, tempTableName);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
								query = String.format(
										"SELECT TRIM(TO_CHAR(salesTable.date_sk, '9999-99-99')) dateKey, salesTable.asin_bk, (trafficTable.totalSp / NULLIF(salesTable.totalCogs, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by salesTable.asin_bk) as estSpPercentOfRetailPercentage FROM ( SELECT salesDiagTable.date_sk, asinTable.asin_bk, SUM(salesDiagTable.shippedcogs) totalCogs FROM (SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, countryid, clientid FROM %s) asinTable JOIN (SELECT diagTable.date_sk, tempTable.link_clientaccount_asin_sk, diagTable.shippedcogs shippedCogs FROM %s tempTable JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s diagTable ON tempTable.link_clientaccount_asin_sk = diagTable.link_clientaccount_asin_sk WHERE diagTable.date_sk BETWEEN :startDate AND :endDate AND diagTable.distributorview = :distributorView AND diagTable.sellingprogramname = :sellingProgramName AND diagTable.iscurrent = TRUE UNION ALL SELECT diagTable.date_sk, tempTable.link_clientaccount_asin_sk, diagTable.shippedcogs shippedCogs FROM %s tempTable JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s diagTable ON tempTable.link_clientaccount_asin_sk = diagTable.link_clientaccount_asin_sk WHERE diagTable.date_sk BETWEEN :startDate AND :endDate AND diagTable.distributorview = :distributorView AND diagTable.sellingprogramname = :sellingProgramName AND diagTable.iscurrent = TRUE) salesDiagTable ON asinTable.link_clientaccount_asin_sk = salesDiagTable.link_clientaccount_asin_sk GROUP BY salesDiagTable.date_sk, asinTable.asin_bk ) salesTable LEFT JOIN (SELECT mediaTable.datekey, asinTable.asin_bk, SUM(mediaTable.attributedsales14dsamesku) + SUM(mediaTable.attributedsales14dothersku) totalSp FROM ams.mediaasin_%s mediaTable JOIN (SELECT DISTINCT clientid, countryid, asin_bk FROM %s) asinTable ON mediaTable.clientid = asinTable.clientid AND mediaTable.countryid = asinTable.countryid AND mediaTable.asin = asinTable.asin_bk WHERE mediaTable.datekey BETWEEN :startDate AND :endDate GROUP BY mediaTable.datekey, asinTable.asin_bk) trafficTable ON salesTable.asin_bk = trafficTable.asin_bk AND trafficTable.datekey = salesTable.date_sk order by 4 desc;",
										tempTableName, tempTableName, filter.getInterval().toString().toLowerCase(),
										tempTableName, filter.getInterval().toString().toLowerCase(),
										INTERVAL_KEY_MEDIA, tempTableName);
						}
						break;
				}
				break;

			// For SP_SPEND, CLICKS, CPC, and CPA we have the same SQL to execute as all for
			// metrics are derived from the same source.
			case SP_SPEND:
				if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
					query = String.format(MEDIA_PRODUCT_AD_METRICS, INTERVAL_KEY_MEDIA, tempTableName,
							"order by 11 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
					query = String.format(MEDIA_PRODUCT_AD_METRICS_BY_ASIN, INTERVAL_KEY_MEDIA, tempTableName,
							"order by 10 desc");
				break;
			case CLICKS:
				if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
					query = String.format(MEDIA_PRODUCT_AD_METRICS, INTERVAL_KEY_MEDIA, tempTableName,
							"order by 10 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
					query = String.format(MEDIA_PRODUCT_AD_METRICS_BY_ASIN, INTERVAL_KEY_MEDIA, tempTableName,
							"order by 9 desc");
				break;
			case CPC:
				if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
					query = String.format(MEDIA_PRODUCT_AD_METRICS, INTERVAL_KEY_MEDIA, tempTableName,
							"order by 12 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
					query = String.format(MEDIA_PRODUCT_AD_METRICS_BY_ASIN, INTERVAL_KEY_MEDIA, tempTableName,
							"order by 11 desc");
				break;
			case CPA:
				if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
					query = String.format(MEDIA_PRODUCT_AD_METRICS, INTERVAL_KEY_MEDIA, tempTableName,
							"order by 13 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
					query = String.format(MEDIA_PRODUCT_AD_METRICS_BY_ASIN, INTERVAL_KEY_MEDIA, tempTableName,
							"order by 12 desc");
				break;

			case TOTAL_ORDER_ITEMS:
				switch (filter.getClientAccountType()) {
					case SELLER:
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format("SELECT *, (totalOrderItems / nullif(sum(totalOrderItems) OVER (PARTITION BY datekey), 0) ::NUMERIC(18, 5)) * 100 AS totalOrderItemsPercentage FROM ( SELECT TRIM(TO_CHAR(orderTable.date_sk, '9999-99-99')) dateKey ,tempTable.segmentation_value_id segmentationValueId ,tempTable.segmentation_value segmentationValue ,SUM(orderTable.total_order_items) totalOrderItems FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s orderTable ON tempTable.link_clientaccount_asin_sk = orderTable.link_clientaccount_asin_sk WHERE orderTable.date_sk BETWEEN :startDate AND :endDate AND orderTable.distributorview = :distributorView AND orderTable.iscurrent = TRUE GROUP BY orderTable.date_sk ,tempTable.segmentation_value_id ,tempTable.segmentation_value ) %s;", tempTableName,
									filter.getInterval().toString().toLowerCase(),
									"order by 4 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
							query = String.format("SELECT *, (totalOrderItems / nullif(sum(totalOrderItems) OVER (PARTITION BY datekey), 0) ::NUMERIC(18, 5)) * 100 AS totalOrderItemsPercentage FROM ( SELECT TRIM(TO_CHAR(orderTable.date_sk, '9999-99-99')) dateKey ,orderTable.distributorview ,SUM(orderTable.total_order_items) totalOrderItems FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s orderTable ON tempTable.link_clientaccount_asin_sk = orderTable.link_clientaccount_asin_sk WHERE orderTable.date_sk BETWEEN :startDate AND :endDate AND orderTable.iscurrent = TRUE GROUP BY orderTable.date_sk ,orderTable.distributorview ) %s",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									"order by 3 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
							query = String.format("SELECT *, (totalOrderItems / nullif(sum(totalOrderItems) OVER (PARTITION BY datekey), 0) ::NUMERIC(18, 5)) * 100 AS totalOrderItemsPercentage FROM ( SELECT TRIM(TO_CHAR(orderTable.date_sk, '9999-99-99')) dateKey ,tempTable.asin_bk ,SUM(orderTable.total_order_items) totalOrderItems FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s orderTable ON tempTable.link_clientaccount_asin_sk = orderTable.link_clientaccount_asin_sk WHERE orderTable.date_sk BETWEEN :startDate AND :endDate AND orderTable.distributorview = :distributorView AND orderTable.iscurrent = TRUE GROUP BY orderTable.date_sk ,tempTable.asin_bk ) %s;", tempTableName,
									filter.getInterval().toString().toLowerCase(),
									"order by 3 desc");
						break;
				}
				break;
			case TOTAL_SESSIONS:
				switch (filter.getClientAccountType()) {
					case SELLER:
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format("SELECT *, (totalSessions / nullif(sum(totalSessions) OVER (PARTITION BY datekey), 0) ::NUMERIC(18, 5)) * 100 AS totalSessionsPercentage FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,tempTable.segmentation_value_id segmentationValueId ,tempTable.segmentation_value segmentationValue ,SUM(B.total_sessions) totalSessions FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON tempTable.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN :startDate AND :endDate AND B.distributorview = :distributorView AND B.iscurrent = TRUE GROUP BY B.date_sk ,tempTable.segmentation_value_id ,tempTable.segmentation_value ) %s;", tempTableName,
									filter.getInterval().toString().toLowerCase(),
									"order by 4 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
							query = String.format("SELECT *, (totalSessions / nullif(sum(totalSessions) OVER (PARTITION BY datekey), 0) ::NUMERIC(18, 5)) * 100 AS totalSessionsPercentage FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,B.distributorview ,SUM(B.total_sessions) totalSessions FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON tempTable.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN :startDate AND :endDate AND B.iscurrent = TRUE GROUP BY B.date_sk ,B.distributorview ) %s",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									"order by 3 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
							query = String.format("SELECT *, (totalSessions / nullif(sum(totalSessions) OVER (PARTITION BY datekey), 0) ::NUMERIC(18, 5)) * 100 AS totalSessionsPercentage FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,tempTable.asin_bk ,SUM(B.total_sessions) totalSessions FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON tempTable.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN :startDate AND :endDate AND B.distributorview = :distributorView AND B.iscurrent = TRUE GROUP BY B.date_sk ,tempTable.asin_bk ) %s;", tempTableName,
									filter.getInterval().toString().toLowerCase(),
									"order by 3 desc");
						break;
				}
				break;
			case TOTAL_PAGE_VIEWS:
				switch (filter.getClientAccountType()) {
					case SELLER:
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format("SELECT *, (totalPageviews / nullif(sum(totalPageviews) OVER (PARTITION BY datekey), 0) ::NUMERIC(18, 5)) * 100 AS totalPageviewsPercentage FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,tempTable.segmentation_value_id segmentationValueId ,tempTable.segmentation_value segmentationValue ,SUM(B.total_pageviews) totalPageviews FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON tempTable.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN :startDate AND :endDate AND B.distributorview = :distributorView AND B.iscurrent = TRUE GROUP BY B.date_sk ,tempTable.segmentation_value_id ,tempTable.segmentation_value ) %s;", tempTableName,
									filter.getInterval().toString().toLowerCase(),
									"order by 4 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
							query = String.format("SELECT *, (totalPageviews / nullif(sum(totalPageviews) OVER (PARTITION BY datekey), 0) ::NUMERIC(18, 5)) * 100 AS totalPageviewsPercentage FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,B.distributorview ,SUM(B.total_pageviews) totalPageviews FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON tempTable.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN :startDate AND :endDate AND B.iscurrent = TRUE GROUP BY B.date_sk ,B.distributorview ) %s",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									"order by 3 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
							query = String.format("SELECT *, (totalPageviews / nullif(sum(totalPageviews) OVER (PARTITION BY datekey), 0) ::NUMERIC(18, 5)) * 100 AS totalPageviewsPercentage FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,tempTable.asin_bk ,SUM(B.total_pageviews) totalPageviews FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON tempTable.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN :startDate AND :endDate AND B.distributorview = :distributorView AND B.iscurrent = TRUE GROUP BY B.date_sk ,tempTable.asin_bk ) %s;", tempTableName,
									filter.getInterval().toString().toLowerCase(),
									"order by 3 desc");
						break;
				}
				break;
			case BUY_BOX_PERCENTAGE:
				switch (filter.getClientAccountType()) {
					case SELLER:
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format("SELECT *, (buyBoxPercentage / nullif(sum(buyBoxPercentage) OVER (PARTITION BY datekey), 0) ::NUMERIC(18, 5)) * 100 AS buyBoxPercentagePercentage FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,tempTable.segmentation_value_id segmentationValueId ,tempTable.segmentation_value segmentationValue ,AVG(B.buy_box_percentage) buyBoxPercentage FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON tempTable.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN :startDate AND :endDate AND B.distributorview = :distributorView AND B.iscurrent = TRUE GROUP BY B.date_sk ,tempTable.segmentation_value_id ,tempTable.segmentation_value ) %s;", tempTableName,
									filter.getInterval().toString().toLowerCase(),
									"order by 4 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
							query = String.format("SELECT *, (buyBoxPercentage / nullif(sum(buyBoxPercentage) OVER (PARTITION BY datekey), 0) ::NUMERIC(18, 5)) * 100 AS buyBoxPercentagePercentage FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,B.distributorview ,AVG(B.buy_box_percentage) buyBoxPercentage FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON tempTable.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN :startDate AND :endDate AND B.iscurrent = TRUE GROUP BY B.date_sk ,B.distributorview ) %s",
									tempTableName, filter.getInterval().toString().toLowerCase(),
									"order by 3 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
							query = String.format("SELECT *, (buyBoxPercentage / nullif(sum(buyBoxPercentage) OVER (PARTITION BY datekey), 0) ::NUMERIC(18, 5)) * 100 AS buyBoxPercentagePercentage FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,tempTable.asin_bk ,AVG(B.buy_box_percentage) buyBoxPercentage FROM %s tempTable JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON tempTable.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN :startDate AND :endDate AND B.distributorview = :distributorView AND B.iscurrent = TRUE GROUP BY B.date_sk ,tempTable.asin_bk ) %s;", tempTableName,
									filter.getInterval().toString().toLowerCase(),
									"order by 3 desc");
						break;
				}
				break;
		}

		final String startDateTime = String.format("%s 00:00:00.000000", filter.getStartDate());
		final String endDateTime = String.format("%s 23:59:59.000000", filter.getEndDate());

		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("startDate", startDate);
		parameters.addValue("endDate", endDate);
		parameters.addValue("distributorView", filter.getDistributorView());
		parameters.addValue("sellingProgramName", sellingProgramName);
		parameters.addValue("startDateTime", startDateTime);
		parameters.addValue("endDateTime", endDateTime);


		return Pair.of(query,parameters);

	}

	public String getAggregateQueryAggBU(RetailSlicerFilter filter, String tempTableName) {

		String query = null;

		final String CATEGORY_KEY = filter.getClientCategory() == ClientAccountCategory.PREMIUM ? "arap"
				: filter.getClientCategory() == ClientAccountCategory.BASIC ? "arab" : StringUtils.EMPTY;
		final String INTERVAL_KEY_MEDIA = filter.getInterval() == Interval.DAILY ? "dly"
				: filter.getInterval() == Interval.WEEKLY ? "wkly"
				: filter.getInterval() == Interval.MONTHLY ? "mtly" : StringUtils.EMPTY;

		String sellingProgramName= "AMAZON_RETAIL";

		if(filter.getRetailerPlatform()!=null)
			sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";

		// These queries are reused in the following Switch block so declared and
		// initialized here just once for access throughout the method
		String aggBUFilter = "businessunit_bk,businessunitname";

		final String PREMIUM_COGS_AND_SHIPPED_UNITS = "SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedCogs) over(partition by segmentationValueId, segmentationValue, %s) avgcogs, avg(shippedUnits) over(partition by segmentationValueId, segmentationValue, %s) avgUnits from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,segmentation_value_id segmentationValueId, segmentation_value segmentationValue, %s, SUM(B.shippedcogs *  cer.exchange_rate) shippedCogs, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk,segmentationValueId, segmentationValue, %s) %s;";
		final String PREMIUM_COGS_AND_SHIPPED_UNITS_BY_BU = "SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedCogs) over(partition by %s) avgcogs, avg(shippedUnits) over(partition by %s) avgUnits from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey , %s , SUM(B.shippedcogs *  cer.exchange_rate) shippedCogs, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, %s) %s;";

		final String PREMIUM_ORDERED_REVENUE_AND_UNITS = "SELECT *, (orderedRevenue / nullif(sum(orderedRevenue) over(partition by datekey), 0)) * 100 as orderedRevenuePercentage, (orderedUnits / nullif(sum(orderedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as orderedUnitsPercentage, avg(orderedRevenue) over(partition by segmentationValueId, segmentationValue, %s) avgorderedRevenue, avg(orderedUnits) over(partition by segmentationValueId, segmentationValue, %s) avgorderedUnits from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,segmentation_value_id segmentationValueId, segmentation_value segmentationValue, %s, SUM(B.orderedrevenue *  cer.exchange_rate) orderedRevenue, SUM(B.orderedunits) orderedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk ,segmentationValueId, segmentationValue, %s) %s;";
		final String PREMIUM_ORDERED_REVENUE_AND_UNITS_BY_BU = "SELECT *, (orderedRevenue / nullif(sum(orderedRevenue) over(partition by datekey), 0)) * 100 as orderedRevenuePercentage, (orderedUnits / nullif(sum(orderedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as orderedUnitsPercentage, avg(orderedRevenue) over(partition by %s) avgorderedRevenue, avg(orderedUnits) over(partition by %s) avgorderedUnits from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey , %s, SUM(B.orderedrevenue *  cer.exchange_rate) orderedRevenue, SUM(B.orderedunits) orderedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk , %s) %s;";

		final String MEDIA_SALES_AND_UNITS = "SELECT *, (totalSpAsinSales14d / nullif(sum(totalSpAsinSales14d) over(partition by datekey), 0)) * 100 as totalSpAsinSales14dPercentage, (totalSpAsinUnitsOrdered14d / nullif(sum(totalSpAsinUnitsOrdered14d) over(partition by datekey),0)::numeric(18,5)) * 100 as totalSpAsinUnitsOrdered14dPercentage, avg(totalSpAsinSales14d) over(partition by segmentationValueId, segmentationValue, %s) avgTotalSpAsinSales14dPercentage, avg(totalSpAsinUnitsOrdered14d) over(partition by segmentationValueId, segmentationValue, %s) avgTotalSpAsinUnitsOrdered14dPercentage  from( SELECT TRIM(TO_CHAR(A.datekey, '9999-99-99')) dateKey, B.segmentation_value_id segmentationValueId, B.segmentation_value segmentationValue, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSpAsinSales14d, SUM(A.attributedunitsordered14dsamesku) + SUM(A.attributedunitsordered14dothersku) totalSpAsinUnitsOrdered14d FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT asin_bk, countryid, clientid, segmentation_value_id, segmentation_value, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey ,segmentationValueId, segmentationValue, %s) %s;";
		final String MEDIA_SALES_AND_UNITS_BY_BU = "SELECT *, (totalSpAsinSales14d / nullif(sum(totalSpAsinSales14d) over(partition by datekey), 0)) * 100 as totalSpAsinSales14dPercentage, (totalSpAsinUnitsOrdered14d / nullif(sum(totalSpAsinUnitsOrdered14d) over(partition by datekey),0)::numeric(18,5)) * 100 as totalSpAsinUnitsOrdered14dPercentage, avg(totalSpAsinSales14d) over(partition by %s) avgTotalSpAsinSales14dPercentage, avg(totalSpAsinUnitsOrdered14d) over(partition by %s) avgTotalSpAsinUnitsOrdered14dPercentage  from( SELECT TRIM(TO_CHAR(A.datekey, '9999-99-99')) dateKey, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSpAsinSales14d, SUM(A.attributedunitsordered14dsamesku) + SUM(A.attributedunitsordered14dothersku) totalSpAsinUnitsOrdered14d FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT asin_bk, countryid, clientid, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey , %s) %s;";

		final String MEDIA_PRODUCT_AD_METRICS = "select *, (clicks / nullif(sum(clicks) over(partition by datekey), 0)) * 100 as clicksPercentage, (spend / nullif(sum(spend) over(partition by datekey), 0)) * 100 as spendPercentage, avg(clicks) OVER (PARTITION BY segmentationValueId,segmentationValue, %s) avgClicks, avg(spend) OVER (PARTITION BY segmentationValueId,segmentationValue, %s) avgSpend,avg(cpc) OVER (PARTITION BY segmentationValueId,segmentationValue,%s) cpcPercentage, avg(cpa) OVER (PARTITION BY segmentationValueId,segmentationValue, %s) cpaPercentage from( SELECT TRIM(TO_CHAR(A.datekey, '9999-99-99')) dateKey, B.segmentation_value_id segmentationValueId, B.segmentation_value segmentationValue, %s, SUM(A.clicks) clicks, SUM(A.spend *  cer.exchange_rate) spend, SUM(A.spend *  cer.exchange_rate) / NULLIF(SUM(A.clicks), 0) cpc, SUM(A.spend *  cer.exchange_rate) / NULLIF(SUM(A.attributedconversions14d), 0) cpa FROM ams.productads_%s A JOIN (SELECT DISTINCT asin_bk, countryid, clientid, segmentation_value_id, segmentation_value, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey,segmentationValueId, segmentationValue, %s) %s;";
		final String MEDIA_PRODUCT_AD_METRICS_BY_BU = "select *, (clicks / nullif(sum(clicks) over(partition by datekey), 0)) * 100 as clicksPercentage, (spend / nullif(sum(spend) over(partition by datekey), 0)) * 100 as spendPercentage, avg(clicks) OVER (PARTITION BY %s) avgClicks, avg(spend) OVER (PARTITION BY %s) avgSpend,avg(cpc) OVER (PARTITION BY %s) cpcPercentage, avg(cpa) OVER (PARTITION BY %s) cpaPercentage from( SELECT TRIM(TO_CHAR(A.datekey, '9999-99-99')) dateKey, %s, SUM(A.clicks) clicks, SUM(A.spend *  cer.exchange_rate) spend, SUM(A.spend *  cer.exchange_rate) / NULLIF(SUM(A.clicks), 0) cpc, SUM(A.spend *  cer.exchange_rate) / NULLIF(SUM(A.attributedconversions14d), 0) cpa FROM ams.productads_%s A JOIN (SELECT DISTINCT asin_bk, countryid, clientid, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, %s) %s;";

		// Premium cogs and shipped units query group by only selected distributor view
		final String PREMIUM_COGS_AND_SHIPPED_UNITS_BY_DISTRIBUTOR_VIEW = "SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedCogs) over(partition by distributorView,%s) avgcogs, avg(shippedUnits) over(partition by distributorView, %s) avgUnits from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey , B.distributorview,%s, SUM(B.shippedcogs * cer.exchange_rate) shippedCogs, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, B.distributorview, %s) %s;";

		// Premium cogs and shipped units query group by only selected ASINs
		final String PREMIUM_COGS_AND_SHIPPED_UNITS_BY_ASIN = "SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedCogs) over(partition by asin_bk, %s) avgcogs, avg(shippedUnits) over(partition by asin_bk, %s) avgUnits from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s , SUM(B.shippedcogs * cer.exchange_rate) shippedCogs, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, A.asin_bk, %s) %s;";
		final String PREMIUM_ORDERED_REVENUE_AND_UNITS_BY_ASIN = "SELECT *, (orderedRevenue / nullif(sum(orderedRevenue) over(partition by datekey), 0)) * 100 as orderedRevenuePercentage, (orderedUnits / nullif(sum(orderedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as orderedUnitsPercentage, avg(orderedRevenue) over(partition by asin_bk, %s) avgorderedRevenue, avg(orderedUnits) over(partition by asin_bk, %s) avgorderedUnits from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk,%s, SUM(B.orderedrevenue * cer.exchange_rate) orderedRevenue, SUM(B.orderedunits) orderedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, A.asin_bk, %s) %s;";
		final String MEDIA_SALES_AND_UNITS_BY_ASIN = "SELECT *, (totalSpAsinSales14d / nullif(sum(totalSpAsinSales14d) over(partition by datekey), 0)) * 100 as totalSpAsinSales14dPercentage, (totalSpAsinUnitsOrdered14d / nullif(sum(totalSpAsinUnitsOrdered14d) over(partition by datekey),0)::numeric(18,5)) * 100 as totalSpAsinUnitsOrdered14dPercentage, avg(totalSpAsinSales14d) over(partition by asin_bk, %s) avgTotalSpAsinSales14dPercentage, avg(totalSpAsinUnitsOrdered14d) over(partition by asin_bk, %s) avgTotalSpAsinUnitsOrdered14dPercentage  from( SELECT TRIM(TO_CHAR(A.datekey, '9999-99-99')) dateKey, B.asin_bk, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSpAsinSales14d, SUM(A.attributedunitsordered14dsamesku) + SUM(A.attributedunitsordered14dothersku) totalSpAsinUnitsOrdered14d FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT asin_bk, %s, countryid, clientid FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey,B.asin_bk, %s) %s;";
		final String MEDIA_PRODUCT_AD_METRICS_BY_ASIN = "select *, (clicks / nullif(sum(clicks) over(partition by datekey), 0)) * 100 as clicksPercentage, (spend / nullif(sum(spend) over(partition by datekey), 0)) * 100 as spendPercentage, avg(clicks) OVER (PARTITION BY asin_bk, %s) avgClicks, avg(spend) OVER (PARTITION BY asin_bk, %s) avgSpend,avg(cpc) OVER (PARTITION BY asin_bk, %s) cpcPercentage, avg(cpa) OVER (PARTITION BY asin_bk, %s) cpaPercentage from( SELECT TRIM(TO_CHAR(A.datekey, '9999-99-99')) dateKey, B.asin_bk,%s, SUM(A.clicks) clicks, SUM(A.spend * cer.exchange_rate) spend, SUM(A.spend * cer.exchange_rate) / NULLIF(SUM(A.clicks), 0) cpc, SUM(A.spend * cer.exchange_rate) / NULLIF(SUM(A.attributedconversions14d), 0) cpa FROM ams.productads_%s A JOIN (SELECT DISTINCT asin_bk, %s, countryid, clientid FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, B.asin_bk, %s) %s;";

		final String SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_SEGMENTATION = "SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedRevenuePercentage ,avg(shippedUnits) OVER ( PARTITION BY segmentationValueId ,segmentationValue, %s) avgshippedUnits ,avg(shippedRevenue) OVER ( PARTITION BY segmentationValueId ,segmentationValue, %s) avgshippedRevenue FROM ( SELECT result.dateKey ,result.segmentationValueId ,result.segmentationValue, %s ,SUM(result.shippedunits) shippedUnits ,SUM(result.shippedrevenue) shippedRevenue FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId ,A.segmentation_value segmentationValue, %s ,sum(B.shippedunits) shippedunits ,sum(C.shippedrevenue * cer.exchange_rate) shippedrevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.segmentation_value_id ,A.segmentation_value, %s UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.segmentation_value_id segmentationValueId ,A.segmentation_value segmentationValue, %s,SUM(B.shippedunits) shippedUnits ,sum(B.shippedrevenue * cer.exchange_rate) shippedrevenue FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.segmentation_value_id ,A.segmentation_value, %s ) result GROUP BY result.dateKey ,result.segmentationValueId ,result.segmentationValue, %s) %s;";
		final String SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_BU = "SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedRevenuePercentage ,avg(shippedUnits) OVER ( PARTITION BY %s) avgshippedUnits ,avg(shippedRevenue) OVER ( PARTITION BY %s) avgshippedRevenue FROM ( SELECT result.dateKey , %s ,SUM(result.shippedunits) shippedUnits ,SUM(result.shippedrevenue) shippedRevenue FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey , %s ,sum(B.shippedunits) shippedunits ,sum(C.shippedrevenue * cer.exchange_rate) shippedrevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk , %s UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey , %s,SUM(B.shippedunits) shippedUnits ,sum(B.shippedrevenue * cer.exchange_rate) shippedrevenue FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk , %s ) result GROUP BY result.dateKey , %s) %s;";
		final String SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_DISTRIBUTOR_VIEW = "SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedRevenuePercentage ,avg(shippedUnits) OVER (PARTITION BY distributorView, %s) avgshippedUnits ,avg(shippedRevenue) OVER (PARTITION BY distributorView, %s) avgshippedRevenue FROM ( SELECT result.dateKey, result.distributorview, %s,  SUM(result.shippedUnits) shippedUnits ,SUM(result.shippedrevenue) shippedRevenue FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview, %s, SUM(B.shippedunits) shippedUnits ,sum(C.shippedrevenue  * cer.exchange_rate) shippedrevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, B.distributorview, %s UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey,B.distributorview, %s, SUM(B.shippedunits) shippedUnits ,sum(B.shippedrevenue * cer.exchange_rate) shippedrevenue FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk,B.distributorview, %s) result group by result.dateKey, result.distributorview, %s) %s;";
		final String SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_ASIN = "SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,(shippedrevenue / nullif(sum(shippedrevenue) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedrevenuePercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk, %s) avgshippedUnits ,avg(shippedrevenue) OVER (PARTITION BY asin_bk, %s) avgshippedrevenue FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.asin_bk, %s ,SUM(B.shippedunits) shippedUnits ,sum(C.shippedrevenue * cer.exchange_rate) shippedrevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND C.date_sk = B.date_sk AND C.distributorview = B.distributorview AND C.sellingprogramname = B.sellingprogramname AND C.iscurrent = true INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.asin_bk, %s ) UNION ALL SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,(shippedrevenue / nullif(sum(shippedrevenue) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedrevenuePercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk, %s) avgshippedUnits ,avg(shippedrevenue * cer.exchange_rate) OVER (PARTITION BY asin_bk, %s) avgshippedrevenue FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.asin_bk, %s ,SUM(B.shippedunits) shippedUnits ,sum(B.shippedrevenue * cer.exchange_rate) shippedrevenue FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.asin_bk, %s) %s;";

		final String startDate = filter.getStartDate().replace("-", StringUtils.EMPTY);
		final String endDate = filter.getEndDate().replace("-", StringUtils.EMPTY);

		switch (filter.getMetric()) {

			case SHIPPED_COGS:
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
					if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
						query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS,aggBUFilter,aggBUFilter,aggBUFilter
								, tempTableName,
								filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
								filter.getDistributorView(), sellingProgramName,aggBUFilter, "order by 10 desc");
					} else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view slicer
					{
						query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS_BY_DISTRIBUTOR_VIEW,aggBUFilter,aggBUFilter,aggBUFilter,
								tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
								startDate, endDate, sellingProgramName,aggBUFilter, "order by 9 desc");
					} else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view slicer
					{
						query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS_BY_ASIN, aggBUFilter,aggBUFilter,aggBUFilter,
								tempTableName,filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
								filter.getDistributorView(), sellingProgramName,aggBUFilter,  "order by 9 desc");
					} else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT)) // for ASIN view slicer
					{
						query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS_BY_BU, aggBUFilter,aggBUFilter,aggBUFilter,
								tempTableName,filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
								filter.getDistributorView(), sellingProgramName,aggBUFilter,  "order by 7 desc");
					}

				} else if (filter.getClientCategory() == ClientAccountCategory.BASIC) {
					if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by segmentationValueId, segmentationValue, %s) avgcogs from(SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, SUM(B.shippedcogs * cer.exchange_rate) shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, A.segmentation_value_id, A.segmentation_value, %s) order by 8 desc;",
								aggBUFilter,aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
								filter.getDistributorView(),sellingProgramName,aggBUFilter);
					} else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view slicer
					{
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by distributorView, %s) avgcogs  from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview, %s, SUM(B.shippedcogs * cer.exchange_rate) shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, B.distributorview, %s) order by 7 desc;",
								aggBUFilter,aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
								startDate, endDate,sellingProgramName,aggBUFilter);
					} else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view slicer
					{
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by asin_bk, %s) avgcogs from(SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, SUM(B.shippedcogs * cer.exchange_rate) shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, A.asin_bk, %s) order by 7 desc;",
								aggBUFilter,aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
								filter.getDistributorView(),sellingProgramName,aggBUFilter);
					} else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT)) {
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by %s) avgcogs from(SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, SUM(B.shippedcogs * cer.exchange_rate) shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, %s) order by 6 desc;",
								aggBUFilter,aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
								filter.getDistributorView(),sellingProgramName,aggBUFilter);
					}
				} else if (filter.getClientCategory() == ClientAccountCategory.HYBRID) {
					if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by segmentationValueId, segmentationValue, %s) avgcogs from(SELECT A.dateKey, A.segmentationValueId, A.segmentationValue, %s, SUM(shippedCogs) shippedCogs FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE ) A GROUP BY A.dateKey, A.segmentationValueId, A.segmentationValue, %s) order by 8 desc;",
								aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
								filter.getDistributorView(), sellingProgramName,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
								startDate, endDate, filter.getDistributorView(),sellingProgramName,aggBUFilter);
					} else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view slicer
					{
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by distributorView, %s) avgcogs  from(SELECT A.dateKey, A.distributorview, %s, SUM(shippedCogs) shippedCogs FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview, %s, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview, %s, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE ) A GROUP BY A.dateKey, A.distributorview, %s) order by 7 desc;",
								aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
								startDate, endDate, sellingProgramName,aggBUFilter, tempTableName,
								filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate, sellingProgramName,aggBUFilter);

					} else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view slicer
					{
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by asin_bk, %s) avgcogs from(SELECT A.dateKey, A.asin_bk, %s, SUM(shippedCogs) shippedCogs FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey,A.asin_bk, %s, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE ) A GROUP BY A.dateKey,A.asin_bk, %s) order by 7 desc;",
								aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
								filter.getDistributorView(), sellingProgramName,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
								startDate, endDate, filter.getDistributorView(), sellingProgramName,aggBUFilter);
					}else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT)) {
						query = String.format(
								"SELECT *, (shippedCogs / nullif(sum(shippedCogs) over(partition by datekey), 0)) * 100 as shippedCogsPercentage, avg(shippedCogs) over(partition by %s) avgcogs from(SELECT A.dateKey, %s, SUM(shippedCogs) shippedCogs FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE ) A GROUP BY A.dateKey, %s) order by 6 desc;",
								aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
								filter.getDistributorView(), sellingProgramName,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
								startDate, endDate, filter.getDistributorView(),sellingProgramName,aggBUFilter);
					}
				}
				break;

			case SHIPPED_UNITS:
				switch (filter.getClientAccountType()) {
					case SELLER:
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format("SELECT * ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedRevenue) OVER ( PARTITION BY segmentationValueId ,segmentationValue, %s) avgShippedRevenue ,avg(shippedUnits) OVER ( PARTITION BY segmentationValueId ,segmentationValue, %s) avgUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.segmentation_value_id segmentationValueId ,A.segmentation_value segmentationValue, %s ,SUM(B.shippedrevenue * cer.exchange_rate) shippedRevenue ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.segmentation_value_id ,A.segmentation_value, %s) %s;",
									aggBUFilter,aggBUFilter,aggBUFilter,tempTableName,
									filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									filter.getDistributorView(),aggBUFilter, "order by 11 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
							query = String.format("SELECT * ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedRevenue) OVER (PARTITION BY distributorView, %s) avgShippedRevenue ,avg(shippedUnits) OVER (PARTITION BY distributorView, %s) avgUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview, %s, SUM(B.shippedrevenue * cer.exchange_rate) shippedrevenue ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, B.distributorview, %s) %s;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
									startDate, endDate,aggBUFilter, "order by 10 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
							query = String.format("SELECT * ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedRevenue) OVER (PARTITION BY asin_bk, %s) avgShippedRevenue ,avg(shippedUnits) OVER (PARTITION BY asin_bk, %s) avgUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.asin_bk, %s ,SUM(B.shippedrevenue * cer.exchange_rate) shippedRevenue ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.asin_bk, %s) %s;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName,
									filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									filter.getDistributorView(), aggBUFilter,"order by 10 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
							query = String.format("SELECT * ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedRevenue) OVER ( PARTITION BY %s) avgShippedRevenue ,avg(shippedUnits) OVER ( PARTITION BY %s) avgUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey , %s ,SUM(B.shippedrevenue * cer.exchange_rate) shippedRevenue ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk , %s) %s;",
									aggBUFilter,aggBUFilter,aggBUFilter,tempTableName,
									filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									filter.getDistributorView(),aggBUFilter, "order by 9 desc");
						break;
					case VENDOR:
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName,
										filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter, "order by 11 desc");
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS_BY_DISTRIBUTOR_VIEW,aggBUFilter,aggBUFilter,aggBUFilter,
										tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
										startDate, endDate, sellingProgramName,aggBUFilter, "order by 10 desc");

							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS_BY_ASIN,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName,
										filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter, "order by 10 desc");
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(PREMIUM_COGS_AND_SHIPPED_UNITS_BY_BU,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName,
										filter.getInterval().toString().toLowerCase(), filter.getCurrencyCode(),startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter, "order by 9 desc");


						} else if (filter.getClientCategory() == ClientAccountCategory.BASIC) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by segmentationValueId, segmentationValue %s) avgshippedUnits from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue,%s, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, A.segmentation_value_id, A.segmentation_value , %s) order by 8 desc;",
										aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by distributorView %s) avgshippedUnits from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview %s, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, B.distributorview %s) order by 7 desc;",
										aggBUFilter,aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),
										startDate, endDate, sellingProgramName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by asin_bk %s) avgshippedUnits from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk %s, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk,A.asin_bk %s) order by 7 desc;",
										aggBUFilter,aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by %s) avgshippedUnits from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, %s) order by 6 desc;",
										aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter);
						} else if (filter.getClientCategory() == ClientAccountCategory.HYBRID) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by segmentationValueId, segmentationValue, %s) avgshippedUnits from( SELECT A.dateKey, A.segmentationValueId, A.segmentationValue, %s, SUM(shippedUnits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, B.shippedunits shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, B.shippedunits shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE ) A GROUP BY A.dateKey, A.segmentationValueId, A.segmentationValue, %s) order by 8 desc;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
										startDate, endDate, filter.getDistributorView(), sellingProgramName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by distributorView ,%s) avgshippedUnits from( SELECT A.dateKey, A.distributorview, %s, SUM(shippedUnits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview, %s, B.shippedunits shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview, %s, B.shippedunits shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE ) A GROUP BY A.dateKey, A.distributorview, %s) order by 7 desc;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
										startDate, endDate, sellingProgramName,aggBUFilter, tempTableName,
										filter.getInterval().toString().toLowerCase(), startDate, endDate, sellingProgramName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN group by
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by asin_bk, %s) avgshippedUnits from( SELECT A.dateKey, A.asin_bk, %s, SUM(shippedUnits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, B.shippedunits shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, B.shippedunits shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE ) A GROUP BY A.dateKey, A.asin_bk, %s) order by 7 desc;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,
										tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(),sellingProgramName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										"SELECT *, (shippedUnits / nullif(sum(shippedUnits) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedUnitsPercentage, avg(shippedUnits) over(partition by A.businessunit_bk,A.businessunitname) avgshippedUnits from( SELECT A.dateKey, A.businessunit_bk,A.businessunitname, %s, SUM(shippedUnits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, B.shippedunits shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey,%s, B.shippedunits shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE ) A GROUP BY A.dateKey,  A.businessunit_bk,A.businessunitname) order by 6 desc;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
										startDate, endDate, filter.getDistributorView(), sellingProgramName,aggBUFilter);
						}
						break;
					case BOTH:
						if (filter.getClientCategory() == ClientAccountCategory.BASIC) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER ( PARTITION BY segmentationValueId ,segmentationValue, %s) avgshippedUnits FROM ( SELECT result.dateKey ,result.segmentationValueId ,result.segmentationValue, %s ,SUM(result.shippedunits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.segmentation_value_id segmentationValueId ,A.segmentation_value segmentationValue, %s ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.segmentation_value_id ,A.segmentation_value, %s UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.segmentation_value_id segmentationValueId ,A.segmentation_value segmentationValue, %s ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.segmentation_value_id ,A.segmentation_value,%s ) result GROUP BY result.dateKey ,result.segmentationValueId ,result.segmentationValue, %s) ORDER BY 8 DESC;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(),sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										"SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY distributorView, %s) avgshippedUnits FROM ( SELECT result.dateKey, result.distributorview, %s, sum(result.shippedUnits) shippedUnits FROM( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview, %s, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, B.distributorview, %s UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview, %s, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, B.distributorview,%s )result group by result.dateKey, result.distributorview, %s) ORDER BY 7 DESC;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
										startDate, endDate, sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
										startDate, endDate,aggBUFilter,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(
										"SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk, %s) avgshippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.asin_bk, %s,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.asin_bk, %s) union all SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk, %s) avgshippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.asin_bk, %s ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.asin_bk, %s) ORDER BY 7 DESC;",
										aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										"SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER ( PARTITION BY %s) avgshippedUnits FROM ( SELECT result.dateKey , %s ,SUM(result.shippedunits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey , %s ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk , %s UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,%s ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,%s ) result GROUP BY result.dateKey , %s) ORDER BY 6 DESC;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(),sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter,aggBUFilter);
						}
						else if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_SEGMENTATION,
										aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter,aggBUFilter, "ORDER BY 10 DESC");
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_DISTRIBUTOR_VIEW,
										aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
										startDate, endDate, sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
										startDate, endDate,aggBUFilter,aggBUFilter, "ORDER BY 9 DESC");
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_ASIN,
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter, "ORDER BY 9 DESC");
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_BU,
										aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter,aggBUFilter, "ORDER BY 8 DESC");
						}
						else if (filter.getClientCategory() == ClientAccountCategory.HYBRID) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER ( PARTITION BY segmentationValueId ,segmentationValue, %s) avgshippedUnits FROM ( SELECT result.dateKey ,result.segmentationValueId ,result.segmentationValue, %s ,SUM(result.shippedunits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.segmentation_value_id segmentationValueId ,A.segmentation_value segmentationValue, %s,sum(B.shippedunits) shippedunits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.segmentation_value_id ,A.segmentation_value, %s UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.segmentation_value_id segmentationValueId ,A.segmentation_value segmentationValue, %s,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.segmentation_value_id ,A.segmentation_value, %s UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.segmentation_value_id segmentationValueId ,A.segmentation_value segmentationValue, %s,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.segmentation_value_id ,A.segmentation_value, %s) result GROUP BY result.dateKey ,result.segmentationValueId ,result.segmentationValue, %s) ORDER BY 8 DESC;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate, filter.getDistributorView(), sellingProgramName,aggBUFilter,
										aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										"SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY distributorView, %s) avgshippedUnits FROM ( SELECT result.dateKey, result.distributorView, %s, sum(result.shippedUnits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorView, %s, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, B.distributorView, %s UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorView, %s, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, B.distributorView, %s UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorView, %s, SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, B.distributorView, %s) result GROUP BY result.dateKey, result.distributorView, %s) ORDER BY 7 DESC;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
										startDate, endDate, sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
										startDate, endDate, sellingProgramName, aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
										startDate, endDate,aggBUFilter,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(
										"SELECT * FROM( SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk, %s) avgshippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.asin_bk, %s ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.asin_bk, %s ) UNION ALL SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk, %s) avgshippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.asin_bk, %s,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.asin_bk, %s) UNION ALL SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER (PARTITION BY asin_bk, %s) avgshippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.asin_bk, %s ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.asin_bk, %s) ) ORDER BY 7 DESC;",
										aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(),sellingProgramName, aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										"SELECT * ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedUnits) OVER ( PARTITION BY %s) avgshippedUnits FROM ( SELECT result.dateKey %s ,SUM(result.shippedunits) shippedUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey , %s,sum(B.shippedunits) shippedunits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON B.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk AND B.iscurrent = true WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk , %s UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,%s,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk , %s UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey , %s,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk , %s) result GROUP BY result.dateKey , %s) ORDER BY 6 DESC;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate, filter.getDistributorView(), sellingProgramName,aggBUFilter,
										aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter,aggBUFilter);
						}

						break;
				}
				break;

			case SHIPPED_REVENUE:
				switch (filter.getClientAccountType()) {
					case SELLER:
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format("SELECT * ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedRevenue) OVER ( PARTITION BY segmentationValueId ,segmentationValue, %s) avgShippedRevenue ,avg(shippedUnits) OVER ( PARTITION BY segmentationValueId ,segmentationValue, %s) avgUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.segmentation_value_id segmentationValueId ,A.segmentation_value segmentationValue, %s ,SUM(B.shippedrevenue * cer.exchange_rate) shippedRevenue ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.segmentation_value_id ,A.segmentation_value, %s) %s;",
									aggBUFilter,aggBUFilter,aggBUFilter,tempTableName,
									filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									filter.getDistributorView(),aggBUFilter, "order by 11 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
							query = String.format("SELECT * ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedRevenue) OVER (PARTITION BY distributorView, %s) avgShippedRevenue ,avg(shippedUnits) OVER (PARTITION BY distributorView, %s) avgUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview, %s, SUM(B.shippedrevenue * cer.exchange_rate) shippedrevenue ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, B.distributorview, %s) %s;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
									startDate, endDate,aggBUFilter, "order by 10 desc");

						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
							query = String.format("SELECT * ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedRevenue) OVER (PARTITION BY asin_bk, %s) avgShippedRevenue ,avg(shippedUnits) OVER (PARTITION BY asin_bk, %s) avgUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.asin_bk, %s ,SUM(B.shippedrevenue * cer.exchange_rate) shippedRevenue ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk ,A.asin_bk, %s) %s;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName,
									filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									filter.getDistributorView(), aggBUFilter,"order by 10 desc");
						else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
							query = String.format("SELECT * ,(shippedRevenue / nullif(sum(shippedRevenue) OVER (PARTITION BY datekey), 0)) * 100 AS shippedRevenuePercentage ,(shippedUnits / nullif(sum(shippedUnits) OVER (PARTITION BY datekey), 0)::NUMERIC(18, 5)) * 100 AS shippedUnitsPercentage ,avg(shippedRevenue) OVER ( PARTITION BY %s) avgShippedRevenue ,avg(shippedUnits) OVER ( PARTITION BY %s) avgUnits FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey , %s ,SUM(B.shippedrevenue * cer.exchange_rate) shippedRevenue ,SUM(B.shippedunits) shippedUnits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk , %s) %s;",
									aggBUFilter,aggBUFilter,aggBUFilter,tempTableName,
									filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									filter.getDistributorView(),aggBUFilter, "order by 9 desc");
						break;
					case VENDOR:
						// SHIPPED_REVENUE is specific to ARAP only
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT *, (shippedRevenue / nullif(sum(shippedRevenue) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedRevenuePercentage, avg(shippedRevenue) over(partition by segmentationValueId, segmentationValue, %s) avgShippedRevenue from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, SUM(B.shippedrevenue * cer.exchange_rate) shippedRevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.distributorview = '%s' AND B.sellingprogramname = '%s' GROUP BY B.date_sk, A.segmentation_value_id, A.segmentation_value, %s) order by 8 desc;",
										aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),sellingProgramName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										"SELECT *, (shippedRevenue / nullif(sum(shippedRevenue) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedRevenuePercentage, avg(shippedRevenue) over(partition by distributorView, %s) avgShippedRevenue from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview, %s, SUM(B.shippedrevenue * cer.exchange_rate) shippedRevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, B.distributorview, %s) order by 7 desc;",
										aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
										startDate, endDate,sellingProgramName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN group by
								query = String.format(
										"SELECT *, (shippedRevenue / nullif(sum(shippedRevenue) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedRevenuePercentage, avg(shippedRevenue) over(partition by asin_bk, %s) avgShippedRevenue from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, SUM(B.shippedrevenue * cer.exchange_rate) shippedRevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.distributorview = '%s' AND B.sellingprogramname = '%s' GROUP BY B.date_sk,A.asin_bk, %s) order by 7 desc;",
										aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),sellingProgramName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										"SELECT *, (shippedRevenue / nullif(sum(shippedRevenue) over(partition by datekey),0)::numeric(18,5)) * 100 as shippedRevenuePercentage, avg(shippedRevenue) over(partition by %s) avgShippedRevenue from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, SUM(B.shippedrevenue * cer.exchange_rate) shippedRevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.distributorview = '%s' AND B.sellingprogramname = '%s' GROUP BY B.date_sk, %s) order by 6 desc;",
										aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),sellingProgramName,aggBUFilter);
						break;
					case BOTH:
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_SEGMENTATION,
										aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter,aggBUFilter, "ORDER BY 10 DESC");
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_DISTRIBUTOR_VIEW,
										aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
										startDate, endDate, sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
										startDate, endDate,aggBUFilter,aggBUFilter, "ORDER BY 9 DESC");
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_ASIN,
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter, "ORDER BY 9 DESC");
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										SELLER_PREMIUM_SHIPPED_UNITS_AND_SHIPPED_REVENUE_BY_BU,
										aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter,aggBUFilter, "ORDER BY 8 DESC");

						break;
				}
				break;

			// Both ORDERED_REVENUE and ORDERED_UNITS share the same SQL as they share the
			// same source table
			case ORDERED_REVENUE:
			case ORDERED_UNITS:
				// ORDERED_REVENUE and ORDERED_UNITS are specific to ARAP only
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
					if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
						query = String.format(PREMIUM_ORDERED_REVENUE_AND_UNITS,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName,
								filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate, sellingProgramName,
								aggBUFilter, tempTableName.contains("revenue") ? "order by 10 desc" : "order by 11 desc");
					else if (filter.getSliceBy().equals(SliceType.BY_ASIN))
						query = String.format(PREMIUM_ORDERED_REVENUE_AND_UNITS_BY_ASIN,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName,
								filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate, sellingProgramName,
								aggBUFilter, tempTableName.contains("revenue") ? "order by 9 desc" : "order by 10 desc");
				if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
					query = String.format(PREMIUM_ORDERED_REVENUE_AND_UNITS_BY_BU,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName,
							filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate, sellingProgramName,
							aggBUFilter, tempTableName.contains("revenue") ? "order by 8 desc" : "order by 9 desc");

				break;

			case AVERAGE_SELLING_OR_OBSERVED_PRICE:
				switch (filter.getClientAccountType()) {
					case SELLER:
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT TRIM(TO_CHAR(C.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, ROUND(SUM(C.shippedrevenue * cer.exchange_rate) / NULLIF(SUM(C.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by segmentationValueId, segmentationValue, %s) averageSellingOrObservedPricePercentage FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s C ON C.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE C.date_sk BETWEEN %s AND %s AND C.iscurrent = TRUE AND C.distributorview = '%s' GROUP BY C.date_sk, A.segmentation_value_id, A.segmentation_value, %s order by 7 desc nulls last;",
									aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
									startDate, endDate,
									filter.getDistributorView(),aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
							query = String.format(
									"SELECT TRIM(TO_CHAR(C.date_sk, '9999-99-99')) dateKey, C.distributorview, %s, ROUND(SUM(C.shippedrevenue * cer.exchange_rate) / NULLIF(SUM(C.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by C.distributorview, %s) averageSellingOrObservedPricePercentage FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s C ON C.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE C.date_sk BETWEEN %s AND %s AND C.iscurrent = TRUE GROUP BY C.date_sk, C.distributorview, %s order by 6 desc nulls last;",
									aggBUFilter,aggBUFilter, tempTableName,
									filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
							query = String.format(
									"SELECT TRIM(TO_CHAR(C.date_sk, '9999-99-99')) dateKey ,asin_bk,%s, ROUND(SUM(C.shippedrevenue * cer.exchange_rate) / NULLIF(SUM(C.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by asin_bk, %s) averageSellingOrObservedPricePercentage FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s C ON C.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE C.date_sk BETWEEN %s AND %s AND C.iscurrent = TRUE AND C.distributorview = '%s' GROUP BY C.date_sk, A.asin_bk, %s order by 5 desc nulls last;",
									aggBUFilter,aggBUFilter, tempTableName,
									filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									filter.getDistributorView(),aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
							query = String.format(
									"SELECT TRIM(TO_CHAR(C.date_sk, '9999-99-99')) dateKey, %s, ROUND(SUM(C.shippedrevenue * cer.exchange_rate) / NULLIF(SUM(C.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by %s) averageSellingOrObservedPricePercentage FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s C ON C.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE C.date_sk BETWEEN %s AND %s AND C.iscurrent = TRUE AND C.distributorview = '%s' GROUP BY C.date_sk, %s order by 5 desc nulls last;",
									aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
									startDate, endDate,
									filter.getDistributorView(),aggBUFilter);
						break;
					case VENDOR:
						final String GROUPING_KEY = filter.getInterval() == Interval.MONTHLY ? "firstdayofmonth"
								: filter.getInterval() == Interval.WEEKLY ? "firstdayofweek"
								: filter.getInterval() == Interval.DAILY ? "date" : StringUtils.EMPTY;
						// ASP can only be computed for ARAP clients since it needs Shipped Revenue data
						// that is available for ARAP only.
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, ROUND(SUM(C.shippedrevenue * cer.exchange_rate) / NULLIF(SUM(B.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by segmentationValueId, segmentationValue, %s) averageSellingOrObservedPricePercentage FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND B.date_sk = C.date_sk AND B.distributorview = C.distributorview AND B.sellingprogramname = C.sellingprogramname INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND C.iscurrent = TRUE AND B.distributorview = '%s' AND B.sellingprogramname = '%s' GROUP BY B.date_sk, A.segmentation_value_id, A.segmentation_value, %s order by 7 desc nulls last;",
										aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
										filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
								query = String.format(
										"SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.distributorview, %s, ROUND(SUM(C.shippedrevenue * cer.exchange_rate) / NULLIF(SUM(B.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by B.distributorview, %s) averageSellingOrObservedPricePercentage FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND B.date_sk = C.date_sk AND B.distributorview = C.distributorview AND B.sellingprogramname = C.sellingprogramname INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND C.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, B.distributorview, %s order by 6 desc nulls last;",
										aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
										filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate, sellingProgramName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
								query = String.format(
										"SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, ROUND(SUM(C.shippedrevenue * cer.exchange_rate) / NULLIF(SUM(B.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by asin_bk, %s) averageSellingOrObservedPricePercentage, asin_bk FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND B.date_sk = C.date_sk AND B.distributorview = C.distributorview AND B.sellingprogramname = C.sellingprogramname INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND C.iscurrent = TRUE AND B.distributorview = '%s' AND B.sellingprogramname = '%s' GROUP BY B.date_sk, A.asin_bk, %s order by 5 desc nulls last;",
										aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
										filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),sellingProgramName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										"SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey,%s, ROUND(SUM(C.shippedrevenue * cer.exchange_rate) / NULLIF(SUM(B.shippedunits), 0), 2) averageSellingOrObservedPrice, avg(averageSellingOrObservedPrice) over(partition by %s) averageSellingOrObservedPricePercentage FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND B.date_sk = C.date_sk AND B.distributorview = C.distributorview AND B.sellingprogramname = C.sellingprogramname INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND C.iscurrent = TRUE AND B.distributorview = '%s' AND B.sellingprogramname = '%s' GROUP BY B.date_sk, %s order by 5 desc nulls last;",
										aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
										filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter);
						}
						// This case will execute for both BASIC and HYBRID selections to get AOP.
						else {
							// Adding a filter for timestamp within PDP table before filtering/joining dates
							// for DIM_DATE table significantly reduces the query cost.
							// These two variables are formatted to represent the start and end dates as
							// timestamps to include the entire 'time' between the dates as well.
							final String startDateTime = String.format("%s 00:00:00.000000", filter.getStartDate());
							final String endDateTime = String.format("%s 23:59:59.000000", filter.getEndDate());
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT A.pdpDate dateKey, B.segmentation_value_id segmentationValueId, B.segmentation_value segmentationValue, %s, AVG(one_time_price) averageSellingOrObservedPrice FROM ( SELECT pdp.asin, pdp.country, TO_CHAR(dimDate.%s, 'YYYY-MM-DD') AS pdpDate, AVG(TO_NUMBER(NULLIF(TRIM(one_time_price * cer.exchange_rate), ''), '999999999D999S')) AS one_time_price FROM ams.pdp pdp INNER JOIN vc.dim_date dimDate ON CAST(dimDate.date AS DATE) = CAST(pdp.download_date AS DATE) INNER JOIN %s B ON B.asin_bk = pdp.asin AND B.countryregion = pdp.country INNER JOIN ams.t_country country on country.id = B.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE pdp.download_date BETWEEN '%s' AND '%s' AND pdp.one_time_price IS NOT NULL AND dimDate.date_sk BETWEEN %s AND %s GROUP BY pdp.asin, pdp.country, dimDate.%s ) A INNER JOIN (SELECT DISTINCT asin_bk, countryregion, segmentation_value_id, segmentation_value, %s FROM %s) B ON B.asin_bk = A.asin AND B.countryregion = A.country GROUP BY A.pdpDate, B.segmentation_value_id, B.segmentation_value, %s order by 6 desc;",
										aggBUFilter, GROUPING_KEY, tempTableName,filter.getCurrencyCode(), startDateTime, endDateTime, startDate, endDate, GROUPING_KEY,aggBUFilter, tempTableName,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
								query = String.format(
										"SELECT A.pdpDate dateKey , B.distributorview, %s, AVG(one_time_price) averageSellingOrObservedPrice FROM ( SELECT pdp.asin, pdp.country, TO_CHAR(dimDate.%s, 'YYYY-MM-DD') AS pdpDate, AVG(TO_NUMBER(NULLIF(TRIM(one_time_price * cer.exchange_rate), ''), '999999999D999S')) AS one_time_price FROM ams.pdp pdp INNER JOIN vc.dim_date dimDate ON CAST(dimDate.date AS DATE) = CAST(pdp.download_date AS DATE) INNER JOIN %s B ON B.asin_bk = pdp.asin AND B.countryregion = pdp.country INNER JOIN ams.t_country country on country.id = B.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE pdp.download_date BETWEEN '%s' AND '%s' AND pdp.one_time_price IS NOT NULL AND dimDate.date_sk BETWEEN %s AND %s GROUP BY pdp.asin, pdp.country, dimDate.%s ) A INNER JOIN (SELECT asin_bk, countryregion,cogs.distributorview,%s FROM %s filter join vc.fact_arab_api_salesdiagnostic_shippedcogs_%s cogs on cogs.link_clientaccount_asin_sk = filter.link_clientaccount_asin_sk and cogs.iscurrent = true where cogs.date_sk BETWEEN %s AND %s AND cogs.sellingprogramname = '%s' group by asin_bk, countryregion, cogs.distributorview,%s) B ON B.asin_bk = A.asin AND B.countryregion = A.country GROUP BY A.pdpDate, B.distributorview, %s order by 5 desc;",
										aggBUFilter, GROUPING_KEY, tempTableName,filter.getCurrencyCode(), startDateTime, endDateTime, startDate, endDate, GROUPING_KEY,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), startDate, endDate, sellingProgramName,aggBUFilter,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
								query = String.format(
										"SELECT A.pdpDate dateKey, A.asin asin_bk, %s, A.country, AVG(one_time_price) averageSellingOrObservedPrice FROM ( SELECT pdp.asin,%s, pdp.country, TO_CHAR(dimDate.%s, 'YYYY-MM-DD') AS pdpDate, AVG(TO_NUMBER(NULLIF(TRIM(one_time_price * cer.exchange_rate), ''), '999999999D999S')) AS one_time_price FROM ams.pdp pdp INNER JOIN vc.dim_date dimDate ON CAST(dimDate.date AS DATE) = CAST(pdp.download_date AS DATE) INNER JOIN %s B ON B.asin_bk = pdp.asin AND B.countryregion = pdp.country INNER JOIN ams.t_country country on country.id = B.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE pdp.download_date BETWEEN '%s' AND '%s' AND pdp.one_time_price IS NOT NULL AND dimDate.date_sk BETWEEN %s AND %s GROUP BY pdp.asin, pdp.country, dimDate.%s, %s ) A GROUP BY A.pdpDate, A.asin, A.country, %s order by 6 desc;",
										aggBUFilter,aggBUFilter, GROUPING_KEY, tempTableName,filter.getCurrencyCode(), startDateTime, endDateTime, startDate, endDate, GROUPING_KEY,tempTableName,aggBUFilter,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										"SELECT A.pdpDate dateKey, %s, AVG(one_time_price) averageSellingOrObservedPrice FROM ( SELECT pdp.asin, pdp.country, TO_CHAR(dimDate.%s, 'YYYY-MM-DD') AS pdpDate, AVG(TO_NUMBER(NULLIF(TRIM(one_time_price * cer.exchange_rate), ''), '999999999D999S')) AS one_time_price FROM ams.pdp pdp INNER JOIN vc.dim_date dimDate ON CAST(dimDate.date AS DATE) = CAST(pdp.download_date AS DATE) INNER JOIN %s B ON B.asin_bk = pdp.asin AND B.countryregion = pdp.country INNER JOIN ams.t_country country on country.id = B.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE pdp.download_date BETWEEN '%s' AND '%s' AND pdp.one_time_price IS NOT NULL AND dimDate.date_sk BETWEEN %s AND %s GROUP BY pdp.asin, pdp.country, dimDate.%s ) A INNER JOIN (SELECT DISTINCT asin_bk, countryregion, %s FROM %s) B ON B.asin_bk = A.asin AND B.countryregion = A.country GROUP BY A.pdpDate, %s order by 4 desc;",
										aggBUFilter, GROUPING_KEY, tempTableName,filter.getCurrencyCode(), startDateTime, endDateTime, startDate, endDate, GROUPING_KEY,aggBUFilter, tempTableName,aggBUFilter);
						}
						break;
					case BOTH:
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM)
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT result.dateKey, result.segmentationValueId, result.segmentationValue, %s ,ROUND(SUM(shippedrevenue) / NULLIF(SUM(shippedunits), 0), 2) averageSellingOrObservedPrice ,avg(averageSellingOrObservedPrice) OVER ( PARTITION BY segmentationValueId ,segmentationValue, %s) averageSellingOrObservedPricePercentage FROM( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,A.segmentation_value_id segmentationValueId ,A.segmentation_value segmentationValue, %s,SUM(C.shippedrevenue * cer.exchange_rate) shippedrevenue ,SUM(B.shippedunits) shippedunits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND B.date_sk = C.date_sk AND B.distributorview = C.distributorview AND B.sellingprogramname = C.sellingprogramname INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND C.iscurrent = TRUE AND B.distributorview = '%s' AND B.sellingprogramname = '%s' GROUP BY B.date_sk ,A.segmentation_value_id ,A.segmentation_value, %s UNION ALL SELECT TRIM(TO_CHAR(C.date_sk, '9999-99-99')) dateKey ,A.segmentation_value_id segmentationValueId ,A.segmentation_value segmentationValue, %s,SUM(C.shippedrevenue * cer.exchange_rate) shippedrevenue ,SUM(C.shippedunits) shippedunits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s C ON C.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE C.date_sk BETWEEN %s AND %s AND C.iscurrent = TRUE AND C.distributorview = '%s' GROUP BY C.date_sk ,A.segmentation_value_id ,A.segmentation_value, %s )result group by result.dateKey, result.segmentationValueId, result.segmentationValue, %s ORDER BY 7 DESC nulls last;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distirbutor view group by
								query = String.format(
										"SELECT result.dateKey,result.distributorview, %s,ROUND(SUM(result.shippedrevenue) / NULLIF(SUM(result.shippedunits), 0), 2) averageSellingOrObservedPrice ,avg(averageSellingOrObservedPrice) OVER (PARTITION BY result.distributorview, %s) averageSellingOrObservedPricePercentage from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,SUM(C.shippedrevenue * cer.exchange_rate) shippedrevenue, SUM(B.shippedunits) shippedunits ,B.distributorview, %s FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND B.date_sk = C.date_sk AND B.distributorview = C.distributorview AND B.sellingprogramname = C.sellingprogramname INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND C.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk ,B.distributorview, %s UNION ALL SELECT TRIM(TO_CHAR(C.date_sk, '9999-99-99')) dateKey ,SUM(C.shippedrevenue * cer.exchange_rate) shippedrevenue ,SUM(C.shippedunits) shippedunits ,C.distributorview, %s FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s C ON C.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE C.date_sk BETWEEN %s AND %s AND C.iscurrent = TRUE GROUP BY C.date_sk, C.distributorview, %s)result group by result.dateKey, result.distributorview %s ORDER BY 5 DESC nulls last;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
										startDate, endDate, sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
										startDate, endDate,aggBUFilter,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN view group by
								query = String.format(
										"SELECT result.dateKey,result.asin, %s,ROUND(SUM(result.shippedrevenue) / NULLIF(SUM(result.shippedunits), 0), 2) averageSellingOrObservedPrice ,avg(averageSellingOrObservedPrice) OVER (PARTITION BY result.asin, %s) averageSellingOrObservedPricePercentage  from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey ,SUM(C.shippedrevenue * cer.exchange_rate) shippedrevenue, SUM(B.shippedunits) shippedunits ,A.asin_bk asin, %s FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND B.date_sk = C.date_sk AND B.distributorview = C.distributorview AND B.sellingprogramname = C.sellingprogramname INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND C.iscurrent = TRUE AND B.distributorview = '%s' AND B.sellingprogramname = '%s' GROUP BY B.date_sk ,A.asin_bk, %s UNION ALL SELECT TRIM(TO_CHAR(C.date_sk, '9999-99-99')) dateKey ,SUM(C.shippedrevenue * cer.exchange_rate) shippedrevenue ,SUM(C.shippedunits) shippedunits ,A.asin_bk asin, %s FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s C ON C.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE C.date_sk BETWEEN %s AND %s AND C.iscurrent = TRUE AND C.distributorview = '%s' GROUP BY C.date_sk, A.asin_bk, %s)result group by result.dateKey, result.asin %s ORDER BY 5 DESC nulls last;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										"SELECT result.dateKey, %s ,ROUND(SUM(shippedrevenue) / NULLIF(SUM(shippedunits), 0), 2) averageSellingOrObservedPrice ,avg(averageSellingOrObservedPrice) OVER ( PARTITION BY %s) averageSellingOrObservedPricePercentage FROM( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey , %s,SUM(C.shippedrevenue * cer.exchange_rate) shippedrevenue ,SUM(B.shippedunits) shippedunits FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s C ON C.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk AND B.date_sk = C.date_sk AND B.distributorview = C.distributorview AND B.sellingprogramname = C.sellingprogramname INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND C.iscurrent = TRUE AND B.distributorview = '%s' AND B.sellingprogramname = '%s' GROUP BY B.date_sk ,A.segmentation_value_id ,A.segmentation_value %s UNION ALL SELECT TRIM(TO_CHAR(C.date_sk, '9999-99-99')) dateKey , %s,SUM(C.shippedrevenue * cer.exchange_rate) shippedrevenue ,SUM(C.shippedunits) shippedunits FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s C ON C.link_clientaccount_asin_sk = A.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE C.date_sk BETWEEN %s AND %s AND C.iscurrent = TRUE AND C.distributorview = '%s' GROUP BY C.date_sk ,A.segmentation_value_id ,A.segmentation_value %s )result group by result.dateKey, %s ORDER BY 5 DESC nulls last;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(), filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(),aggBUFilter,aggBUFilter);
						break;
				}
				break;

			case UNITS_IN_STOCK:
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM
						|| filter.getClientCategory() == ClientAccountCategory.BASIC) {
					// UNITS_IN_STOCK is available only for WEEKLY and DAILY intervals for ARAB and
					// ARAP
					if (filter.getInterval() == Interval.WEEKLY) {
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by segmentationValueId, segmentationValue, %s) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, SUM(B.availableinventory) unitsInStock FROM %s A JOIN vc.fact_%s_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, A.segmentation_value_id, A.segmentation_value, %s) order by 8 desc;",
									aggBUFilter,aggBUFilter, tempTableName, CATEGORY_KEY, startDate, endDate,aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by distributorView, %s) as avgUnitsInStockPercentage, distributorView from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, SUM(B.availableinventory) unitsInStock, B.distributorview, %s FROM %s A JOIN vc.fact_%s_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, distributorview, %s) order by 7 desc;",
									aggBUFilter,aggBUFilter, tempTableName, CATEGORY_KEY, startDate, endDate,aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by asin_bk, %s) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, SUM(B.availableinventory) unitsInStock FROM %s A JOIN vc.fact_%s_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, A.asin_bk, %s) order by 7 desc;",
									aggBUFilter,aggBUFilter, tempTableName, CATEGORY_KEY, startDate, endDate,aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by %s) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, SUM(B.availableinventory) unitsInStock FROM %s A JOIN vc.fact_%s_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, %s) order by 6 desc;",
									aggBUFilter,aggBUFilter, tempTableName, CATEGORY_KEY, startDate, endDate,aggBUFilter);
					} else if (filter.getInterval() == Interval.DAILY) {
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by segmentationValueId, segmentationValue, %s) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, SUM(B.availableinventory) unitsInStock FROM %s A JOIN vc.fact_%s_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, A.segmentation_value_id, A.segmentation_value, %s) order by 8 desc;",
									aggBUFilter,aggBUFilter, tempTableName, CATEGORY_KEY, startDate, endDate,aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by distributorView, %s) as avgUnitsInStockPercentage, distributorView from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, SUM(B.availableinventory) unitsInStock, B.distributorView, %s FROM %s A JOIN vc.fact_%s_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, distributorView, %s) order by 7 desc;",
									aggBUFilter,aggBUFilter, tempTableName, CATEGORY_KEY, startDate, endDate,aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by asin_bk, %s) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, SUM(B.availableinventory) unitsInStock, A.asin_bk, %s FROM %s A JOIN vc.fact_%s_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, A.asin_bk, %s) order by 7 desc;",
									aggBUFilter,aggBUFilter, tempTableName, CATEGORY_KEY, startDate, endDate, aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by %s) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, SUM(B.availableinventory) unitsInStock FROM %s A JOIN vc.fact_%s_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, %s) order by 6 desc;",
									aggBUFilter,aggBUFilter, tempTableName, CATEGORY_KEY, startDate, endDate,aggBUFilter);
					}
				} else if (filter.getClientCategory() == ClientAccountCategory.HYBRID) {
					if (filter.getInterval() == Interval.WEEKLY) {
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by segmentationValueId, segmentationValue, %s) as avgUnitsInStockPercentage from( SELECT A.dateKey, A.segmentationValueId, A.segmentationValue, %s, SUM(unitsInStock) unitsInStock FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, B.availableinventory unitsInStock FROM %s A JOIN vc.fact_arap_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, B.availableinventory unitsInStock FROM %s A JOIN vc.fact_arab_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE ) A GROUP BY A.dateKey, A.segmentationValueId, A.segmentationValue, %s) order by 8 desc;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, startDate, endDate, aggBUFilter, tempTableName, startDate, endDate,aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by distributorView, %s) as avgUnitsInStockPercentage, distributorView from( SELECT A.dateKey, SUM(unitsInStock) unitsInStock,A.distributorView, %s FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.availableinventory unitsInStock,B.distributorView, %s FROM %s A JOIN vc.fact_arap_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.availableinventory unitsInStock,B.distributorView, %s FROM %s A JOIN vc.fact_arab_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE ) A GROUP BY A.dateKey, A.distributorView %s) order by 7 desc;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, startDate, endDate,aggBUFilter, tempTableName, startDate, endDate,aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by asin_bk, %s) as avgUnitsInStockPercentage from( SELECT A.dateKey, A.asin_bk, %s, SUM(unitsInStock) unitsInStock FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, B.availableinventory unitsInStock FROM %s A JOIN vc.fact_arap_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.distributorView = '%s' UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, B.availableinventory unitsInStock FROM %s A JOIN vc.fact_arab_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.distributorView = '%s') A GROUP BY A.dateKey, A.asin_bk %s) order by 7 desc;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, startDate, endDate, filter.getDistributorView(),aggBUFilter, tempTableName, startDate, endDate, filter.getDistributorView(),aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by %s) as avgUnitsInStockPercentage from( SELECT A.dateKey, %s, SUM(unitsInStock) unitsInStock FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, B.availableinventory unitsInStock FROM %s A JOIN vc.fact_arap_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, B.availableinventory unitsInStock FROM %s A JOIN vc.fact_arab_inventoryforecast B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE ) A GROUP BY A.dateKey, %s) order by 6 desc;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, startDate, endDate, aggBUFilter, tempTableName, startDate, endDate,aggBUFilter);
					} else if (filter.getInterval() == Interval.DAILY) {
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by segmentationValueId, segmentationValue, %s) as avgUnitsInStockPercentage from( SELECT A.dateKey, A.segmentationValueId, A.segmentationValue, %s, SUM(unitsInStock) unitsInStock FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, %s, A.segmentation_value segmentationValue, B.availableinventory unitsInStock FROM %s A JOIN vc.fact_arap_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, B.availableinventory unitsInStock FROM %s A JOIN vc.fact_arab_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE ) A GROUP BY A.dateKey, A.segmentationValueId, A.segmentationValue, %s) order by 8 desc;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, startDate, endDate, aggBUFilter, tempTableName, startDate, endDate,aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by distributorView, %s) as avgUnitsInStockPercentage, distributorView,A.distributorView from( SELECT A.dateKey, SUM(unitsInStock) unitsInStock,A.distributorView, %s FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.availableinventory unitsInStock, B.distributorView, %s FROM %s A JOIN vc.fact_arap_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, B.availableinventory unitsInStock,B.distributorView, %s FROM %s A JOIN vc.fact_arab_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE ) A GROUP BY A.dateKey, A.distributorView, %s) order by 7 desc;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, startDate, endDate,aggBUFilter, tempTableName, startDate, endDate,aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by asin_bk, %s) as avgUnitsInStockPercentage from( SELECT A.dateKey, A.asin_bk, %s, SUM(unitsInStock) unitsInStock FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, B.availableinventory unitsInStock FROM %s A JOIN vc.fact_arap_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.distributorView = '%s' UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, B.availableinventory unitsInStock FROM %s A JOIN vc.fact_arab_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.distributorView = '%s' ) A GROUP BY A.dateKey, A.asin_bk, %s) order by 7 desc;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, startDate, endDate, filter.getDistributorView(),aggBUFilter, tempTableName, startDate, endDate, filter.getDistributorView(),aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
							query = String.format(
									"SELECT *, (unitsInStock / nullif(sum(unitsInStock) over(partition by datekey), 0)::numeric(18,5)) * 100 as unitsInStockPercentage, avg(unitsInStock) over(partition by %s) as avgUnitsInStockPercentage from( SELECT A.dateKey, %s, SUM(unitsInStock) unitsInStock FROM ( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, B.availableinventory unitsInStock FROM %s A JOIN vc.fact_arap_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE UNION ALL SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, B.availableinventory unitsInStock FROM %s A JOIN vc.fact_arab_inventoryforecast_daily B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE ) A GROUP BY A.dateKey, %s) order by 6 desc;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, startDate, endDate, aggBUFilter, tempTableName, startDate, endDate,aggBUFilter);
					}
				}
				break;

			case CONVERSION_RATE:
				// Only ARAP for now
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
					if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
						query = String.format(
								"SELECT\n" +
										"        TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey,\n" +
										"        A.segmentation_value_id segmentationValueId,\n" +
										"        A.segmentation_value    segmentationValue, %s ,\n" +
										"        ROUND(SUM(C.orderedunits)/ NULLIF(SUM(B.glanceviews), 0) ::numeric(18,2) *100, 2) conversionRate,\n" +
										"        AVG(ROUND(SUM(C.orderedunits)/ NULLIF(SUM(B.glanceviews), 0) ::numeric(18,2) *100, 2))  over(PARTITION BY\n" +
										"                                       segmentationValueId, segmentationValue, %s) AS conversionRatePercentage\n" +
										"FROM\n" +
										"        %s A\n" +
										"JOIN\n" +
										"        vc.fact_arap_api_trafficdiagnostic_%s B\n" +
										"ON\n" +
										"        A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk\n" +
										"JOIN\n" +
										"        vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s C\n" +
										"ON\n" +
										"        B.link_clientaccount_asin_sk = C.link_clientaccount_asin_sk\n" +
										"AND     B.date_sk                    = C.date_sk\n" +
										"AND     B.sellingprogramname                    = C.sellingprogramname\n" +
										"WHERE\n" +
										"        B.date_sk BETWEEN %s AND     %s\n" +
										"AND     B.iscurrent = TRUE\n" +
										"AND     C.iscurrent = TRUE\n" +
										" AND B.sellingprogramname = '%s'\n" +
										"GROUP BY\n" +
										"        B.date_sk,\n" +
										"        A.segmentation_value_id,\n" +
										"        A.segmentation_value, %s\n" +
										"ORDER BY\n" +
										"        6 DESC nulls last;",
								aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getInterval().toString().toLowerCase(), startDate, endDate, sellingProgramName, aggBUFilter);
					else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
						query = String.format(
								"SELECT\n" +
										"        TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey                                                  ,\n" +
										"        A.asin_bk, %s                                                                                      ,\n" +
										"        ROUND(SUM(C.orderedunits)/ NULLIF(SUM(B.glanceviews), 0) ::numeric(18,2) *100, 2) conversionRate,\n" +
										"        AVG(ROUND(SUM(C.orderedunits)/ NULLIF(SUM(B.glanceviews), 0) ::numeric(18,2) *100, 2)) over(PARTITION BY\n" +
										"                                                                                                    A.asin_bk, %s) AS conversionRatePercentage\n" +
										"FROM\n" +
										"        %s A\n" +
										"JOIN\n" +
										"        vc.fact_arap_api_trafficdiagnostic_%s B\n" +
										"ON\n" +
										"        A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk\n" +
										"JOIN\n" +
										"        vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s C\n" +
										"ON\n" +
										"        B.link_clientaccount_asin_sk = C.link_clientaccount_asin_sk\n" +
										"AND     B.date_sk                    = C.date_sk\n" +
										"AND     B.sellingprogramname                    = C.sellingprogramname\n" +
										"WHERE\n" +
										"        B.date_sk BETWEEN %s AND     %s\n" +
										"AND     B.iscurrent = TRUE\n" +
										"AND     C.iscurrent = TRUE\n" +
										"AND B.sellingprogramname = '%s'\n" +
										"GROUP BY\n" +
										"        B.date_sk,\n" +
										"        A.asin_bk, %s\n" +
										"ORDER BY\n" +
										"        6 DESC nulls last;",
								aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getInterval().toString().toLowerCase(), startDate, endDate,sellingProgramName, aggBUFilter);
					else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
						query = String.format(
								"SELECT\n" +
										"        TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey,\n" +
										" %s ,\n" +
										"        ROUND(SUM(C.orderedunits)/ NULLIF(SUM(B.glanceviews), 0) ::numeric(18,2) *100, 2) conversionRate,\n" +
										"        AVG(ROUND(SUM(C.orderedunits)/ NULLIF(SUM(B.glanceviews), 0) ::numeric(18,2) *100, 2))  over(PARTITION BY\n" +
										"  %s) AS conversionRatePercentage\n" +
										"FROM\n" +
										"        %s A\n" +
										"JOIN\n" +
										"        vc.fact_arap_api_trafficdiagnostic_%s B\n" +
										"ON\n" +
										"        A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk\n" +
										"JOIN\n" +
										"        vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s C\n" +
										"ON\n" +
										"        B.link_clientaccount_asin_sk = C.link_clientaccount_asin_sk\n" +
										"AND     B.date_sk                    = C.date_sk\n" +
										"AND     B.sellingprogramname                    = C.sellingprogramname\n" +
										"WHERE\n" +
										"        B.date_sk BETWEEN %s AND     %s\n" +
										"AND     B.iscurrent = TRUE\n" +
										"AND     C.iscurrent = TRUE\n" +
										" AND B.sellingprogramname = '%s'\n" +
										"GROUP BY\n" +
										"        B.date_sk,%s\n" +
										"ORDER BY\n" +
										"        4 DESC nulls last;",
								aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getInterval().toString().toLowerCase(), startDate, endDate, sellingProgramName, aggBUFilter);
				}
				break;
			case GLANCE_VIEWS:
				// Only ARAP for now
				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
					if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
						query = String.format(
								"SELECT *, (glanceViews::numeric(18,6) / nullif(sum(glanceViews::numeric(18,6)) over(partition by datekey), 0)) * 100 as glanceViewsPercentage, avg(glanceViews) over(partition by segmentationValueId, segmentationValue, %s) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, SUM(B.glanceViews) glanceViews FROM %s A JOIN vc.fact_arap_api_trafficdiagnostic_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, A.segmentation_value_id, A.segmentation_value, %s) order by 8 desc;",
								aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
								startDate, endDate, sellingProgramName,aggBUFilter);
					else if (filter.getSliceBy().equals(SliceType.BY_DISTRIBUTOR_VIEW)) // for distributor view
						query = String.format(
								"SELECT *, (glanceViews::numeric(18,6) / nullif(sum(glanceViews::numeric(18,6)) over(partition by datekey), 0)) * 100 as glanceViewsPercentage, avg(glanceViews) over(PARTITION BY datekey, %s) as avgUnitsInStockPercentage, '%s' distributorView from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, SUM(B.glanceViews) glanceViews FROM %s A JOIN vc.fact_arap_api_trafficdiagnostic_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, %s) order by 6 desc;",
								aggBUFilter, filter.getDistributorView(),aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
								startDate, endDate,sellingProgramName, aggBUFilter);
					else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
						query = String.format(
								"SELECT *, (glanceViews::numeric(18,6) / nullif(sum(glanceViews::numeric(18,6)) over(partition by datekey), 0)) * 100 as glanceViewsPercentage, avg(glanceViews) over(PARTITION BY asin_bk, %s) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, SUM(B.glanceViews) glanceViews FROM %s A JOIN vc.fact_arap_api_trafficdiagnostic_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, A.asin_bk, %s) order by 7 desc;",
								aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
								startDate, endDate,sellingProgramName, aggBUFilter);
					else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
						query = String.format(
								"SELECT *, (glanceViews::numeric(18,6) / nullif(sum(glanceViews::numeric(18,6)) over(partition by datekey), 0)) * 100 as glanceViewsPercentage, avg(glanceViews) over(partition by %s) as avgUnitsInStockPercentage from( SELECT TRIM(TO_CHAR(B.date_sk, '9999-99-99')) dateKey, %s, SUM(B.glanceViews) glanceViews FROM %s A JOIN vc.fact_arap_api_trafficdiagnostic_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, %s) order by 6 desc;",
								aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),
								startDate, endDate, sellingProgramName,aggBUFilter);
				}
				break;

			// For TOTAL_SP_ASIN_SALES_14D, and TOTAL_SP_ASIN_UNITS_ORDERED_14D we have the
			// same SQL to execute as both for metrics are derived from the same source.
			case TOTAL_SP_ASIN_SALES_14D:
				if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
					query = String.format(MEDIA_SALES_AND_UNITS,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate, endDate,
							aggBUFilter,"order by 10 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
					query = String.format(MEDIA_SALES_AND_UNITS_BY_ASIN,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate,
							endDate,aggBUFilter, "order by 9 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
					query = String.format(MEDIA_SALES_AND_UNITS_BY_BU,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate, endDate,
							aggBUFilter,"order by 8 desc");
				break;
			case TOTAL_SP_ASIN_UNITS_ORDERED_14D:
				if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
					query = String.format(MEDIA_SALES_AND_UNITS,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate, endDate,
							aggBUFilter,"order by 11 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
					query = String.format(MEDIA_SALES_AND_UNITS_BY_ASIN,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate,
							endDate,aggBUFilter, "order by 10 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
					query = String.format(MEDIA_SALES_AND_UNITS_BY_BU,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate, endDate,
							aggBUFilter,"order by 9 desc");
				break;

			case ESTIMATED_SP_PERCENT_OF_RETAIL:
				// For ARAP, we can get a reliable calculation based off of Ordered Revenue data
				// so the query will be based on that source
				switch (filter.getClientAccountType()) {
					case SELLER:
						if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
							query = String.format(
									"SELECT TRIM(TO_CHAR(A.date_sk, '9999-99-99')) dateKey, A.segmentationValueId, A.segmentationValue, %s, (B.totalSp / NULLIF(A.totalRevenue, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by segmentationValueId, segmentationValue, %s) as estSpPercentOfRetailPercentagel FROM ( SELECT B.date_sk, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, SUM(B.shippedrevenue * cer.exchange_rate) totalRevenue FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, A.segmentation_value_id, A.segmentation_value, %s) A LEFT JOIN (SELECT A.datekey, B.segmentation_value_id, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSp FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT clientid, countryid, asin_bk, segmentation_value_id, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, B.segmentation_value_id, %s) B ON A.segmentationValueId = B.segmentation_value_id AND B.datekey = A.date_sk and A.businessunit_bk=B.businessunit_bk order by 7 desc;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName,filter.getCurrencyCode(), startDate, endDate,aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
							query = String.format(
									"SELECT TRIM(TO_CHAR(A.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, (B.totalSp / NULLIF(A.totalRevenue, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by A.asin_bk, %s) as estSpPercentOfRetailPercentagel FROM ( SELECT B.date_sk, A.asin_bk, %s, SUM(B.shippedrevenue * cer.exchange_rate) totalRevenue FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, A.asin_bk, %s) A LEFT JOIN (SELECT A.datekey, B.asin_bk, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSp FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT clientid, countryid, asin_bk, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, B.asin_bk, %s) B ON A.asin_bk = B.asin_bk AND B.datekey = A.date_sk and A.businessunit_bk=B.businessunit_bk order by 6 desc;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									aggBUFilter,aggBUFilter,INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName,filter.getCurrencyCode(), startDate, endDate, aggBUFilter);
						else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
							query = String.format(
									"SELECT TRIM(TO_CHAR(A.date_sk, '9999-99-99')) dateKey, %s, (B.totalSp / NULLIF(A.totalRevenue, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by %s) as estSpPercentOfRetailPercentagel FROM ( SELECT B.date_sk, %s, SUM(B.shippedrevenue * cer.exchange_rate) totalRevenue FROM %s A JOIN vc.fact_salesdiagnostic_sellercentral_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE GROUP BY B.date_sk, %s) A LEFT JOIN (SELECT A.datekey, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSp FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT clientid, countryid, asin_bk, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, %s) B ON B.datekey = A.date_sk and A.businessunit_bk=B.businessunit_bk order by 5 desc;",
									aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
									aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName,filter.getCurrencyCode(), startDate, endDate,aggBUFilter);
						break;
					case VENDOR:
						if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT TRIM(TO_CHAR(A.date_sk, '9999-99-99')) dateKey, A.segmentationValueId, A.segmentationValue, A.businessunit_bk,A.businessunitname, (B.totalSp / NULLIF(A.totalRevenue, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by segmentationValueId, segmentationValue, A.businessunit_bk,A.businessunitname) as estSpPercentOfRetailPercentagel FROM ( SELECT B.date_sk, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, SUM(B.orderedrevenue * cer.exchange_rate) totalRevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, A.segmentation_value_id, A.segmentation_value, %s) A " +
												"LEFT JOIN (SELECT A.datekey, B.segmentation_value_id,%s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSp FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT clientid, countryid, asin_bk, segmentation_value_id, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, B.segmentation_value_id, %s) B ON A.segmentationValueId = B.segmentation_value_id AND B.datekey = A.date_sk and A.businessunit_bk=B.businessunit_bk order by 7 desc;",
										aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate, sellingProgramName,
										aggBUFilter, aggBUFilter , INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName,filter.getCurrencyCode(), startDate, endDate,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
								query = String.format(
										"SELECT TRIM(TO_CHAR(A.date_sk, '9999-99-99')) dateKey, A.asin_bk, A.businessunit_bk,A.businessunitname, (B.totalSp / NULLIF(A.totalRevenue, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by A.asin_bk, A.businessunit_bk,A.businessunitname) as estSpPercentOfRetailPercentagel FROM ( SELECT B.date_sk, A.asin_bk, %s, SUM(B.orderedrevenue * cer.exchange_rate) totalRevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, A.asin_bk, %s) A LEFT JOIN (SELECT A.datekey, B.asin_bk, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSp FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT clientid, countryid, asin_bk, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, B.asin_bk, %s) B ON A.asin_bk = B.asin_bk AND B.datekey = A.date_sk and A.businessunit_bk=B.businessunit_bk order by 6 desc;",
										aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate, sellingProgramName,
										aggBUFilter, aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName,filter.getCurrencyCode(), startDate, endDate, aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										"SELECT TRIM(TO_CHAR(A.date_sk, '9999-99-99')) dateKey, A.businessunit_bk,A.businessunitname, (B.totalSp / NULLIF(A.totalRevenue, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by A.businessunit_bk,A.businessunitname) as estSpPercentOfRetailPercentagel FROM ( SELECT B.date_sk, %s, SUM(B.orderedrevenue * cer.exchange_rate) totalRevenue FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.iscurrent = TRUE AND B.sellingprogramname = '%s' GROUP BY B.date_sk, %s) A LEFT JOIN (SELECT A.datekey,%s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSp FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT clientid, countryid, asin_bk, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, %s) B ON B.datekey = A.date_sk and A.businessunit_bk=B.businessunit_bk order by 5 desc;",
										aggBUFilter,tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate, sellingProgramName,
										aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName,filter.getCurrencyCode(), startDate, endDate,aggBUFilter);
							// For ARAB, we don't have Ordered Revenue data and we will provide an estimate
							// based on COGS data as a work around
							// The same should happen in case of HYBRID selection
						}	else if (filter.getClientCategory() == ClientAccountCategory.BASIC) {
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT TRIM(TO_CHAR(A.date_sk, '9999-99-99')) dateKey, A.segmentationValueId, A.segmentationValue, %s, (B.totalSp / NULLIF(A.totalCogs, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by segmentationValueId, segmentationValue, %s) as estSpPercentOfRetailPercentagel FROM ( SELECT B.date_sk, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, SUM(B.shippedcogs * cer.exchange_rate) totalCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, A.segmentation_value_id, A.segmentation_value, %s) A LEFT JOIN (SELECT A.datekey, B.segmentation_value_id, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSp FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT clientid, countryid, asin_bk, segmentation_value_id, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, B.segmentation_value_id, %s) B ON A.segmentationValueId = B.segmentation_value_id AND B.datekey = A.date_sk and A.businessunit_bk=B.businessunit_bk order by 7 desc;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName,filter.getCurrencyCode(), startDate, endDate,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
								query = String.format(
										"SELECT TRIM(TO_CHAR(A.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, (B.totalSp / NULLIF(A.totalCogs, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by A.asin_bk, %s) as estSpPercentOfRetailPercentagel FROM ( SELECT B.date_sk, A.asin_bk, %s, SUM(B.shippedcogs * cer.exchange_rate) totalCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, A.asin_bk, %s) A LEFT JOIN (SELECT A.datekey, B.asin_bk, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSp FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT clientid, countryid, asin_bk,%s, segmentation_value_id  FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, B.asin_bk, %s) B ON A.asin_bk = B.asin_bk AND B.datekey = A.date_sk and A.businessunit_bk=B.businessunit_bk order by 6 desc;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName,filter.getCurrencyCode(), startDate, endDate,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										"SELECT TRIM(TO_CHAR(A.date_sk, '9999-99-99')) dateKey, %s, (B.totalSp / NULLIF(A.totalCogs, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by %s) as estSpPercentOfRetailPercentagel FROM ( SELECT B.date_sk, %s, SUM(B.shippedcogs * cer.exchange_rate) totalCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE GROUP BY B.date_sk, %s) A LEFT JOIN (SELECT A.datekey, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSp FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT clientid, countryid, asin_bk, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, %s) B ON B.datekey = A.date_sk and A.businessunit_bk=B.businessunit_bk order by 5 desc;",
										aggBUFilter,aggBUFilter,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName,filter.getCurrencyCode(), startDate, endDate,aggBUFilter);
						}
						else if (filter.getClientCategory() == ClientAccountCategory.HYBRID){
							if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
								query = String.format(
										"SELECT TRIM(TO_CHAR(A.date_sk, '9999-99-99')) dateKey, A.segmentationValueId, A.segmentationValue, %s, (B.totalSp / NULLIF(A.totalCogs, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by segmentationValueId, segmentationValue, %s) as estSpPercentOfRetailPercentagel FROM ( SELECT B.date_sk, A.segmentation_value_id segmentationValueId, A.segmentation_value segmentationValue, %s, SUM(B.shippedcogs * cer.exchange_rate) totalCogs FROM (SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, countryid, clientid, segmentation_value_id, segmentation_value, %s FROM %s) A JOIN (SELECT B.date_sk %s, A.link_clientaccount_asin_sk, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE UNION ALL SELECT B.date_sk %s, A.link_clientaccount_asin_sk, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE) B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk GROUP BY B.date_sk, A.segmentation_value_id, A.segmentation_value, %s) A LEFT JOIN (SELECT A.datekey, B.segmentation_value_id, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSp FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT clientid, countryid, asin_bk, segmentation_value_id, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, B.segmentation_value_id, %s) B ON A.segmentationValueId = B.segmentation_value_id AND B.datekey = A.date_sk and A.businessunit_bk=B.businessunit_bk order by 7 desc;",
										aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,tempTableName,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
										startDate, endDate, filter.getDistributorView(), sellingProgramName,aggBUFilter, tempTableName,
										filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName,filter.getCurrencyCode(), startDate, endDate,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
								query = String.format(
										"SELECT TRIM(TO_CHAR(A.date_sk, '9999-99-99')) dateKey, A.asin_bk, %s, (B.totalSp / NULLIF(A.totalCogs, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by A.asin_bk, %s) as estSpPercentOfRetailPercentagel FROM ( SELECT B.date_sk, A.asin_bk,%s, SUM(B.shippedcogs * cer.exchange_rate) totalCogs FROM (SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, %s, countryid, clientid FROM %s) A JOIN (SELECT B.date_sk, %s, A.link_clientaccount_asin_sk, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE UNION ALL SELECT B.date_sk %s, A.link_clientaccount_asin_sk, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE) B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk GROUP BY B.date_sk, A.asin_bk %s) A LEFT JOIN (SELECT A.datekey, B.asin_bk, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSp FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT clientid, countryid, asin_bk, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey, B.asin_bk, %s) B ON A.asin_bk = B.asin_bk AND B.datekey = A.date_sk and A.businessunit_bk=B.businessunit_bk order by 6 desc;",
										aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, tempTableName,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
										startDate, endDate, filter.getDistributorView(), sellingProgramName,aggBUFilter, tempTableName,
										filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName,filter.getCurrencyCode(), startDate, endDate,aggBUFilter);
							else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
								query = String.format(
										"SELECT TRIM(TO_CHAR(A.date_sk, '9999-99-99')) dateKey, %s, (B.totalSp / NULLIF(A.totalCogs, 0)) * 100 estSpPercentOfRetail, avg(estSpPercentOfRetail) over(partition by %s) as estSpPercentOfRetailPercentagel FROM ( SELECT B.date_sk, %s, SUM(B.shippedcogs * cer.exchange_rate) totalCogs FROM (SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, countryid, clientid, %s FROM %s) A JOIN (SELECT B.date_sk %s, A.link_clientaccount_asin_sk, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE UNION ALL SELECT B.date_sk %s, A.link_clientaccount_asin_sk, B.shippedcogs * cer.exchange_rate shippedCogs FROM %s A JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE B.date_sk BETWEEN %s AND %s AND B.distributorview = '%s' AND B.sellingprogramname = '%s' AND B.iscurrent = TRUE) B ON A.link_clientaccount_asin_sk = B.link_clientaccount_asin_sk GROUP BY B.date_sk, %s) A LEFT JOIN (SELECT A.datekey, %s, SUM(A.attributedsales14dsamesku * cer.exchange_rate) + SUM(A.attributedsales14dothersku * cer.exchange_rate) totalSp FROM ams.mediaasin_%s A JOIN (SELECT DISTINCT clientid, countryid, asin_bk, %s FROM %s) B ON A.clientid = B.clientid AND A.countryid = B.countryid AND A.asin = B.asin_bk INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s' WHERE A.datekey BETWEEN %s AND %s GROUP BY A.datekey %s) B ON B.datekey = A.date_sk and A.businessunit_bk=B.businessunit_bk order by 5 desc;",
										aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,tempTableName,aggBUFilter, tempTableName, filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(),
										startDate, endDate, filter.getDistributorView(), sellingProgramName,aggBUFilter, tempTableName,
										filter.getInterval().toString().toLowerCase(),filter.getCurrencyCode(), startDate, endDate,
										filter.getDistributorView(), sellingProgramName,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName,filter.getCurrencyCode(), startDate, endDate,aggBUFilter);
						}
						break;
				}
				break;

			// For SP_SPEND, CLICKS, CPC, and CPA we have the same SQL to execute as all for
			// metrics are derived from the same source.
			case SP_SPEND:
				if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
					query = String.format(MEDIA_PRODUCT_AD_METRICS,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate, endDate,
							aggBUFilter,"order by 13 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
					query = String.format(MEDIA_PRODUCT_AD_METRICS_BY_ASIN,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate,
							endDate,aggBUFilter, "order by 12 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
					query = String.format(MEDIA_PRODUCT_AD_METRICS_BY_BU,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate, endDate,
							aggBUFilter,"order by 11 desc");
				break;
			case CLICKS:
				if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
					query = String.format(MEDIA_PRODUCT_AD_METRICS,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate, endDate,
							aggBUFilter,"order by 12 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
					query = String.format(MEDIA_PRODUCT_AD_METRICS_BY_ASIN,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate,
							endDate,aggBUFilter, "order by 11 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
					query = String.format(MEDIA_PRODUCT_AD_METRICS_BY_BU,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate, endDate,
							aggBUFilter,"order by 10 desc");
				break;
			case CPC:
				if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
					query = String.format(MEDIA_PRODUCT_AD_METRICS,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate, endDate,
							aggBUFilter,"order by 14 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
					query = String.format(MEDIA_PRODUCT_AD_METRICS_BY_ASIN,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate,
							endDate,aggBUFilter, "order by 13 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
					query = String.format(MEDIA_PRODUCT_AD_METRICS_BY_BU,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate, endDate,
							aggBUFilter,"order by 12 desc");
				break;
			case CPA:
				if (filter.getSliceBy().equals(SliceType.BY_SEGMENTATION))
					query = String.format(MEDIA_PRODUCT_AD_METRICS,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate, endDate,
							aggBUFilter,"order by 15 desc");
				else if (filter.getSliceBy().equals(SliceType.BY_ASIN)) // for ASIN
					query = String.format(MEDIA_PRODUCT_AD_METRICS_BY_ASIN,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate,
							endDate,aggBUFilter, "order by 14 desc");
				if (filter.getSliceBy().equals(SliceType.BY_BUSINESS_UNIT))
					query = String.format(MEDIA_PRODUCT_AD_METRICS_BY_BU,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter,aggBUFilter, INTERVAL_KEY_MEDIA,aggBUFilter, tempTableName, filter.getCurrencyCode(), startDate, endDate,
							aggBUFilter,"order by 13 desc");
				break;

		}

		return query;

	}

	public Pair<String, String> getTempTableNameAndQuery(RetailSlicerFilter filter) {

		String tempTableQuery = "";

		final String tempTableName = String.format("#tempSlicer_%s",
				UUID.randomUUID().toString().replace("-", StringUtils.EMPTY));

		tempTableQuery = getTempTableQuery(filter, tempTableName);

		return Pair.of(tempTableName, tempTableQuery);
	}

	public Pair<String, String> getTempTableNameAndQueryAggBU(RetailSlicerFilter filter, String aggBUIds) {

		String tempTableQuery = "";

		final String tempTableName = String.format("#tempSlicer_%s",
				UUID.randomUUID().toString().replace("-", StringUtils.EMPTY));

		tempTableQuery = getTempTableQueryAggBU(filter, tempTableName, aggBUIds);

		return Pair.of(tempTableName, tempTableQuery);
	}


	public String getTempTableQuery(RetailSlicerFilter filter, String tempTableName){
		String tempTableQuery = "";

		boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null
				&& !filter.getSegmentationFilters().isEmpty();
		boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
		boolean shouldOmitObsoleteAsins = filter.getObsoleteAsinTypeId() != null
				? requiresSegmentationFilters && filter.getSegmentationFilters().stream()
				.anyMatch(x -> x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())) ? Boolean.FALSE
				: Boolean.TRUE
				: Boolean.FALSE;
		boolean requiresClientAccountFilter = filter.getClientAccountIds() != null;

		if (requiresSegmentationFilters && filter.getObsoleteAsinTypeId() != null) {

			filter.setSegmentationFilters(filter.getSegmentationFilters().stream()
					.filter(x -> !x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId()))
					.collect(Collectors.toList()));

			requiresSegmentationFilters = filter.getSegmentationFilters() != null
					&& !filter.getSegmentationFilters().isEmpty();
		}

		final String OBSOLETE_OMISSION_SQL = shouldOmitObsoleteAsins ? String.format(
				"AND NOT EXISTS(SELECT 1 FROM ams.t_asin_segmentation_detail asinSegDetail JOIN ams.t_asin_segmentation_value asinSegValue ON asinSegDetail.asin_segmentation_value_id = asinSegValue.id JOIN ams.t_asin_segmentation_type asinSegType ON asinSegValue.asin_segmentation_type_id = asinSegType.id JOIN ams.t_asin asin ON asinSegDetail.asin_id = asin.id WHERE asinSegDetail.is_active = 'Y' AND asinSegDetail.is_deleted = 'N' AND asinSegType.is_active = 'Y' AND asinSegType.is_deleted = 'N' AND asinSegValue.is_active = 'Y' AND asinSegValue.is_deleted = 'N' AND asin.is_active = 'Y' AND asin.is_deleted = 'N' AND asinSegType.id = %d AND asin.id = amsAsin.id)",
				filter.getObsoleteAsinTypeId()) : StringUtils.EMPTY;

		String whereFilters = StringUtils.EMPTY;

		whereFilters += requiresAsinFilter
				? String.format(" AND amsAsin.id IN (%s) ",
				filter.getAsinIds().stream().map(Object::toString).collect(Collectors.joining(",")))
				: StringUtils.EMPTY;
		whereFilters += requiresClientAccountFilter
				? String.format(" AND cl.clientaccount_bk IN (%s) ",
				StringUtils.join(filter.getClientAccountIds(), ","))
				: StringUtils.EMPTY;

		final String SEGMENTATION_FILTERS = requiresSegmentationFilters
				? generateSegmentationFiltersQuery(filter.getBusinessUnitId(), filter.getSegmentationFilters())
				: StringUtils.EMPTY;

		String profitabilityJoin = filter.getRequiresProfitability() ? "\n JOIN ams.T_PRODUCT_DETAILS AS TPD ON amsAsin.id = TPD.asin_id" : StringUtils.EMPTY;

		String profitability = filter.getRequiresProfitability() ? filter.getProfitability().stream().map(x -> String.format("'%s'", x)).
				collect(Collectors.joining(",")) : StringUtils.EMPTY;

		String profitabilityFilter = filter.getRequiresProfitability() ? String.format("AND TPD.profitability in (%s)",profitability) : StringUtils.EMPTY;

		String sellingProgramName = "AMAZON_RETAIL";

		if(filter.getRetailerPlatform()!=null) {
			sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";
		}

		switch (filter.getClientAccountType()) {

			case VENDOR:
				switch (filter.getClientCategory()) {

					case BASIC:
						if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedCogs) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(SUM(cogs.shippedcogs),2) as shippedCogs FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s AS cogs ON cogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND cogs.date_sk BETWEEN %s AND %s AND cogs.iscurrent = TRUE AND cogs.distributorview = '%s' AND cogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
									tempTableName);

						} else {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedCogs) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(SUM(cogs.shippedcogs),2) as shippedCogs FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s AS cogs ON cogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND cogs.date_sk BETWEEN %s AND %s AND cogs.iscurrent = TRUE AND cogs.distributorview = '%s' AND cogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = %d AND segValue.id = segDetail.asin_segmentation_value_id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";
							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									filter.getViewById(), SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters,
									OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
						}
						break;

					case PREMIUM:
						if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedCogs) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(SUM(cogs.shippedcogs),2) as shippedCogs FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s AS cogs ON cogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND cogs.date_sk BETWEEN %s AND %s AND cogs.iscurrent = TRUE AND cogs.distributorview = '%s' AND cogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
									tempTableName);

						} else {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedCogs) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(SUM(cogs.shippedcogs),2) as shippedCogs FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s AS cogs ON cogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND cogs.date_sk BETWEEN %s AND %s AND cogs.iscurrent = TRUE AND cogs.distributorview = '%s' AND cogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = %d AND segValue.id = segDetail.asin_segmentation_value_id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";
							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									filter.getViewById(), SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters,
									OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
						}
						break;

					case HYBRID:
						if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedCogs) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(isnull(SUM(bcogs.shippedcogs),0),2) + ROUND(isnull(SUM(pcogs.shippedcogs),0),2) as shippedCogs FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s AS bcogs ON bcogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND bcogs.date_sk BETWEEN %s AND %s AND bcogs.iscurrent = TRUE AND bcogs.distributorview = '%s' AND bcogs.sellingprogramname = '%s' LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s AS pcogs ON pcogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND pcogs.date_sk BETWEEN %s AND %s AND pcogs.iscurrent = TRUE AND pcogs.distributorview = '%s' AND pcogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName,profitabilityJoin,
									SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
									tempTableName);

						} else {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedCogs) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(isnull(SUM(bcogs.shippedcogs),0),2) + ROUND(isnull(SUM(pcogs.shippedcogs),0),2) as shippedCogs FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s AS bcogs ON bcogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND bcogs.date_sk BETWEEN %s AND %s AND bcogs.iscurrent = TRUE AND bcogs.distributorview = '%s' AND bcogs.sellingprogramname = '%s' LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s AS pcogs ON pcogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND pcogs.date_sk BETWEEN %s AND %s AND pcogs.iscurrent = TRUE AND pcogs.distributorview = '%s' AND pcogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = %d AND segValue.id = segDetail.asin_segmentation_value_id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";
							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									filter.getViewById(), SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters,
									OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
						}
						break;
				}
				break;

			case BOTH:

				switch (filter.getClientCategory()) {

					case BASIC:
						if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedUnits) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(isnull(SUM(units.shippedunits),0),2) + ROUND(isnull(SUM(seller.shippedunits),0),2) as shippedUnits FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s AS units ON units.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND units.date_sk BETWEEN %s AND %s AND units.iscurrent = TRUE AND units.distributorview = '%s' AND units.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
									tempTableName);

						} else {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedUnits) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(isnull(SUM(units.shippedunits),0),2) + ROUND(isnull(SUM(seller.shippedunits),0),2) as shippedUnits FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s AS units ON units.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND units.date_sk BETWEEN %s AND %s AND units.iscurrent = TRUE AND units.distributorview = '%s' AND units.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = %d AND segValue.id = segDetail.asin_segmentation_value_id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";
							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									filter.getViewById(), SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters,
									OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
						}
						break;

					case PREMIUM:
						if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedRevenue) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(isnull(SUM(revenue.shippedrevenue),0),2) + ROUND(isnull(SUM(seller.shippedrevenue),0),2) as shippedRevenue FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s AS revenue ON revenue.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND revenue.date_sk BETWEEN %s AND %s AND revenue.iscurrent = TRUE AND revenue.distributorview = '%s' AND revenue.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
									tempTableName);

						} else {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedRevenue) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(isnull(SUM(revenue.shippedrevenue),0),2) + ROUND(isnull(SUM(seller.shippedrevenue),0),2) as shippedRevenue FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s AS revenue ON revenue.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND revenue.date_sk BETWEEN %s AND %s AND revenue.iscurrent = TRUE AND revenue.distributorview = '%s' AND revenue.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = %d AND segValue.id = segDetail.asin_segmentation_value_id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";
							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									filter.getViewById(), SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters,
									OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
						}
						break;

					case HYBRID:

						if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedUnits) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(isnull(SUM(cogs.shippedunits),0),2) + ROUND(isnull(SUM(units.shippedunits),0),2) + ROUND(isnull(SUM(seller.shippedunits),0),2) as shippedUnits FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s AS units ON units.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND units.date_sk BETWEEN %s AND %s AND units.iscurrent = TRUE AND units.distributorview = '%s' AND units.sellingprogramname = '%s' LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s AS cogs ON cogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND cogs.date_sk BETWEEN %s AND %s AND cogs.iscurrent = TRUE AND cogs.distributorview = '%s' AND cogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
									tempTableName);

						} else {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedUnits) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(isnull(SUM(cogs.shippedunits),0),2) + ROUND(isnull(SUM(units.shippedunits),0),2) + ROUND(isnull(SUM(seller.shippedunits),0),2) as shippedUnits FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s AS units ON units.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND units.date_sk BETWEEN %s AND %s AND units.iscurrent = TRUE AND units.distributorview = '%s' AND units.sellingprogramname = '%s' LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s AS cogs ON cogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND cogs.date_sk BETWEEN %s AND %s AND cogs.iscurrent = TRUE AND cogs.distributorview = '%s' AND cogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = %d AND segValue.id = segDetail.asin_segmentation_value_id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";
							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									filter.getViewById(), SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters,
									OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
						}
						break;
				}
				break;

			case SELLER:
				if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
					tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedRevenue) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(SUM(seller.shippedrevenue),2) as shippedRevenue FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10))where duprownumber = 1; ANALYZE %s;";

					tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
							filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
							filter.getDistributorView(), profitabilityJoin,
							SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
							tempTableName);

				} else {
					tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s ( link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedRevenue) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_bk, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(SUM(seller.shippedrevenue),2) as shippedRevenue FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = %d AND segValue.id = segDetail.asin_segmentation_value_id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' %s WHERE bu.businessunit_bk = %d %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";
					tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
							filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
							filter.getDistributorView(), profitabilityJoin,
							filter.getViewById(), SEGMENTATION_FILTERS, filter.getBusinessUnitId(), whereFilters,
							OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
				}
				break;

		}

		return tempTableQuery;
	}

	public String getTempTableQueryAggBU(RetailSlicerFilter filter, String tempTableName, String aggBUIds){
		String tempTableQuery = "";

		boolean requiresSegmentationFilters = filter.getSegmentationByNameFilters() != null
				&& !filter.getSegmentationByNameFilters().isEmpty();
		boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
		boolean shouldOmitObsoleteAsins = filter.getObsoleteAsinType() != null
				? requiresSegmentationFilters && filter.getSegmentationByNameFilters().stream()
				.anyMatch(x -> x.getSegmentationType().equalsIgnoreCase(filter.getObsoleteAsinType())) ? Boolean.FALSE
				: Boolean.TRUE
				: Boolean.FALSE;
		boolean requiresClientAccountFilter = filter.getClientAccountIds() != null;

		if (requiresSegmentationFilters && filter.getObsoleteAsinType() != null) {

			filter.setSegmentationByNameFilters(filter.getSegmentationByNameFilters().stream()
					.filter(x -> !x.getSegmentationType().equalsIgnoreCase(filter.getObsoleteAsinType()))
					.collect(Collectors.toList()));

			requiresSegmentationFilters = filter.getSegmentationByNameFilters() != null
					&& !filter.getSegmentationByNameFilters().isEmpty();
		}

		final String OBSOLETE_OMISSION_SQL = shouldOmitObsoleteAsins ? String.format(
				"AND NOT EXISTS(SELECT 1 FROM " +
						"ams.t_asin_segmentation_type asinSegType\n" +
						"    JOIN ams.t_asin_segmentation_value asinSegValue\n" +
						"          ON asinSegValue.asin_segmentation_type_id = asinSegType.id\n" +
						"    JOIN ams.t_asin_segmentation_detail asinSegDetail\n" +
						"          ON asinSegDetail.asin_segmentation_value_id = asinSegValue.id\n " +
						"WHERE asinSegDetail.is_active = 'Y' AND asinSegDetail.is_deleted = 'N' AND asinSegType.is_active = 'Y' AND asinSegType.is_deleted = 'N' AND asinSegValue.is_active = 'Y' AND asinSegValue.is_deleted = 'N' \n" +
						"AND asinSegType.business_unit_id in (%s) AND asinSegType.segmentation_name = '%s' AND asinSegDetail.asin_id = amsAsin.id)"
, aggBUIds, filter.getObsoleteAsinType()) : StringUtils.EMPTY;

		String whereFilters = StringUtils.EMPTY;

		whereFilters += requiresAsinFilter
				? String.format(" AND amsAsin.id IN (%s) ",
				filter.getAsinIds().stream().map(Object::toString).collect(Collectors.joining(",")))
				: StringUtils.EMPTY;
		whereFilters += requiresClientAccountFilter
				? String.format(" AND cl.clientaccount_bk IN (%s) ",
				StringUtils.join(filter.getClientAccountIds(), ","))
				: StringUtils.EMPTY;

		final String SEGMENTATION_FILTERS = requiresSegmentationFilters
				? generateSegmentationFiltersQueryAggBU(aggBUIds, filter.getSegmentationByNameFilters())
				: StringUtils.EMPTY;

		String profitabilityJoin = filter.getRequiresProfitability() ? "\n JOIN ams.T_PRODUCT_DETAILS AS TPD ON amsAsin.id = TPD.asin_id" : StringUtils.EMPTY;

		String profitability = filter.getRequiresProfitability() ? filter.getProfitability().stream().map(x -> String.format("'%s'", x)).
				collect(Collectors.joining(",")) : StringUtils.EMPTY;

		String profitabilityFilter = filter.getRequiresProfitability() ? String.format("AND TPD.profitability in (%s)",profitability) : StringUtils.EMPTY;

		String sellingProgramName = "AMAZON_RETAIL";

		if(filter.getRetailerPlatform()!=null) {
			sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";
		}

		switch (filter.getClientAccountType()) {

			case VENDOR:
				switch (filter.getClientCategory()) {

					case BASIC:
						if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedCogs) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(SUM(cogs.shippedcogs),2) as shippedCogs FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s AS cogs ON cogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND cogs.date_sk BETWEEN %s AND %s AND cogs.iscurrent = TRUE AND cogs.distributorview = '%s' AND cogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk in (%s) %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, aggBUIds, whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
									tempTableName);

						} else {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedCogs) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(SUM(cogs.shippedcogs),2) as shippedCogs FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s AS cogs ON cogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND cogs.date_sk BETWEEN %s AND %s AND cogs.iscurrent = TRUE AND cogs.distributorview = '%s' AND cogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_type SegType ON bu.businessunit_bk = SegType.business_unit_id AND SegType.is_active = 'Y' AND SegType.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = SegType.id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_segmentation_value_id = segValue.id AND segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' %s WHERE ba.isactive = TRUE AND bu.isactive = TRUE AND SegType.id in (select id from ams.t_asin_segmentation_type where business_unit_id in (%s) and segmentation_name='%s') %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12,13,14))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, aggBUIds, filter.getViewByName(), whereFilters,
									OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
						}
						break;

					case PREMIUM:
						if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedCogs) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(SUM(cogs.shippedcogs),2) as shippedCogs FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s AS cogs ON cogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND cogs.date_sk BETWEEN %s AND %s AND cogs.iscurrent = TRUE AND cogs.distributorview = '%s' AND cogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk in (%s) %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, aggBUIds, whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
									tempTableName);

						} else {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedCogs) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(SUM(cogs.shippedcogs),2) as shippedCogs FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s AS cogs ON cogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND cogs.date_sk BETWEEN %s AND %s AND cogs.iscurrent = TRUE AND cogs.distributorview = '%s' AND cogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_type SegType ON bu.businessunit_bk = SegType.business_unit_id AND SegType.is_active = 'Y' AND SegType.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = SegType.id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_segmentation_value_id = segValue.id AND segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' %s WHERE ba.isactive = TRUE AND bu.isactive = TRUE AND SegType.id in (select id from ams.t_asin_segmentation_type where business_unit_id in (%s) and segmentation_name='%s') %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12,13,14))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, aggBUIds, filter.getViewByName(), whereFilters,
									OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
						}
						break;

					case HYBRID:
						if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedCogs) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(SUM(bcogs.shippedcogs),2) + ROUND(SUM(pcogs.shippedcogs),2) as shippedCogs FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s AS bcogs ON bcogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND bcogs.date_sk BETWEEN %s AND %s AND bcogs.iscurrent = TRUE AND bcogs.distributorview = '%s' AND bcogs.sellingprogramname = '%s' LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s AS pcogs ON pcogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND pcogs.date_sk BETWEEN %s AND %s AND pcogs.iscurrent = TRUE AND pcogs.distributorview = '%s' AND pcogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk in (%s) %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName,profitabilityJoin,
									SEGMENTATION_FILTERS, aggBUIds, whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
									tempTableName);

						} else {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedCogs) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(SUM(bcogs.shippedcogs),2) + ROUND(SUM(pcogs.shippedcogs),2) as shippedCogs FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedcogs_%s AS bcogs ON bcogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND bcogs.date_sk BETWEEN %s AND %s AND bcogs.iscurrent = TRUE AND bcogs.distributorview = '%s' AND bcogs.sellingprogramname = '%s' LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s AS pcogs ON pcogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND pcogs.date_sk BETWEEN %s AND %s AND pcogs.iscurrent = TRUE AND pcogs.distributorview = '%s' AND pcogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_type SegType ON bu.businessunit_bk = SegType.business_unit_id AND SegType.is_active = 'Y' AND SegType.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = SegType.id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_segmentation_value_id = segValue.id AND segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' %s WHERE ba.isactive = TRUE AND bu.isactive = TRUE AND SegType.id in (select id from ams.t_asin_segmentation_type where business_unit_id in (%s) and segmentation_name='%s') %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12,13,14))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, aggBUIds, filter.getViewByName(), whereFilters,
									OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
						}
						break;
				}
				break;

			case BOTH:

				switch (filter.getClientCategory()) {

					case BASIC:
						if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedUnits) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(SUM(units.shippedunits),2) + ROUND(SUM(seller.shippedunits),2) as shippedUnits FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s AS units ON units.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND units.date_sk BETWEEN %s AND %s AND units.iscurrent = TRUE AND units.distributorview = '%s' AND units.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk in (%s) %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, aggBUIds, whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
									tempTableName);

						} else {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedUnits) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(SUM(units.shippedunits),2) + ROUND(SUM(seller.shippedunits),2) as shippedUnits FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s AS units ON units.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND units.date_sk BETWEEN %s AND %s AND units.iscurrent = TRUE AND units.distributorview = '%s' AND units.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_type SegType ON bu.businessunit_bk = SegType.business_unit_id AND SegType.is_active = 'Y' AND SegType.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = SegType.id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_segmentation_value_id = segValue.id AND segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' %s WHERE ba.isactive = TRUE AND bu.isactive = TRUE AND SegType.id in (select id from ams.t_asin_segmentation_type where business_unit_id in (%s) and segmentation_name='%s') %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12,13,14))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, aggBUIds, filter.getViewByName(), whereFilters,
									OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
						}
						break;

					case PREMIUM:
						if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedRevenue) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(SUM(revenue.shippedrevenue),2) + ROUND(SUM(seller.shippedrevenue),2) as shippedRevenue FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s AS revenue ON revenue.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND revenue.date_sk BETWEEN %s AND %s AND revenue.iscurrent = TRUE AND revenue.distributorview = '%s' AND revenue.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk in (%s) %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, aggBUIds, whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
									tempTableName);

						} else {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedRevenue) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(SUM(revenue.shippedrevenue),2) + ROUND(SUM(seller.shippedrevenue),2) as shippedRevenue FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedrevenue_%s AS revenue ON revenue.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND revenue.date_sk BETWEEN %s AND %s AND revenue.iscurrent = TRUE AND revenue.distributorview = '%s' AND revenue.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_type SegType ON bu.businessunit_bk = SegType.business_unit_id AND SegType.is_active = 'Y' AND SegType.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = SegType.id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_segmentation_value_id = segValue.id AND segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' %s WHERE ba.isactive = TRUE AND bu.isactive = TRUE AND SegType.id in (select id from ams.t_asin_segmentation_type where business_unit_id in (%s) and segmentation_name='%s') %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12,13,14))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, aggBUIds, filter.getViewByName(), whereFilters,
									OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
						}
						break;

					case HYBRID:

						if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedUnits) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(SUM(cogs.shippedunits),2) + ROUND(SUM(units.shippedunits),2) + ROUND(SUM(seller.shippedunits),2) as shippedUnits FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s AS units ON units.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND units.date_sk BETWEEN %s AND %s AND units.iscurrent = TRUE AND units.distributorview = '%s' AND units.sellingprogramname = '%s' LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s AS cogs ON cogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND cogs.date_sk BETWEEN %s AND %s AND cogs.iscurrent = TRUE AND cogs.distributorview = '%s' AND cogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk in (%s) %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, aggBUIds, whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
									tempTableName);

						} else {
							tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedUnits) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(SUM(cogs.shippedunits),2) + ROUND(SUM(units.shippedunits),2) + ROUND(SUM(seller.shippedunits),2) as shippedUnits FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk LEFT JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' LEFT JOIN vc.fact_arab_api_salesdiagnostic_shippedunits_%s AS units ON units.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND units.date_sk BETWEEN %s AND %s AND units.iscurrent = TRUE AND units.distributorview = '%s' AND units.sellingprogramname = '%s' LEFT JOIN vc.fact_arap_api_salesdiagnostic_shippedcogs_%s AS cogs ON cogs.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND cogs.date_sk BETWEEN %s AND %s AND cogs.iscurrent = TRUE AND cogs.distributorview = '%s' AND cogs.sellingprogramname = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_type SegType ON bu.businessunit_bk = SegType.business_unit_id AND SegType.is_active = 'Y' AND SegType.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = SegType.id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_segmentation_value_id = segValue.id AND segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' %s WHERE ba.isactive = TRUE AND bu.isactive = TRUE AND SegType.id in (select id from ams.t_asin_segmentation_type where business_unit_id in (%s) and segmentation_name='%s') %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12,13,14))where duprownumber = 1; ANALYZE %s;";

							tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
									filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
									filter.getDistributorView(), sellingProgramName, profitabilityJoin,
									SEGMENTATION_FILTERS, aggBUIds, filter.getViewByName(), whereFilters,
									OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
						}
						break;
				}
				break;

			case SELLER:
				if (!filter.getSliceBy().equals(SliceType.BY_SEGMENTATION)) {
					tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedRevenue) duprownumber, * FROM( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, tca.name, ROUND(SUM(seller.shippedrevenue),2) as shippedRevenue FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s %s WHERE bu.businessunit_bk in (%s) %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12))where duprownumber = 1; ANALYZE %s;";

					tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
							filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
							filter.getDistributorView(), profitabilityJoin,
							SEGMENTATION_FILTERS, aggBUIds, whereFilters, OBSOLETE_OMISSION_SQL, profitabilityFilter,
							tempTableName);

				} else {
					tempTableQuery = "DROP TABLE IF EXISTS %s; CREATE TABLE %s (businessunit_sk CHAR(32) ENCODE ZSTD, businessunit_bk INTEGER ENCODE DELTA, businessunitname VARCHAR(1000) ENCODE ZSTD, link_clientaccount_asin_sk CHAR(32) ENCODE RAW, asin_bk CHAR(32) ENCODE ZSTD, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA, countryregion CHAR(32) ENCODE ZSTD, asinId BIGINT ENCODE DELTA, asin_title VARCHAR(1000) ENCODE ZSTD, segmentation_value_id INTEGER ENCODE DELTA, segmentation_value VARCHAR(150) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL SORTKEY (link_clientaccount_asin_sk, segmentation_value_id, segmentation_value, clientid, countryid, countryregion, asin_bk, asinId); INSERT INTO %s SELECT DISTINCT businessunit_sk, businessunit_bk, businessunitname, link_clientaccount_asin_sk, asin_bk, clientId, country_id, countryregion, asinId, asin_title, segId, segmentation_value, name FROM ( SELECT ROW_NUMBER() over (partition by asin_bk,account_type,businessunit_bk, shippedRevenue) duprownumber, * FROM ( SELECT tca.account_type, bu.businessunit_sk, bu.businessunit_bk, bu.businessunitname, ca.link_clientaccount_asin_sk, a.asin_bk, client.id as clientId, cc.country_id, dimCountry.countryregion, amsAsin.id asinId, amsAsin.asin_title, segValue.id as segId, segValue.segmentation_value, tca.name, ROUND(SUM(seller.shippedrevenue),2) as shippedRevenue FROM vc.link_businessunit_asin ba JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk JOIN vc.link_clientaccount_asin ca on ba.link_clientaccount_asin_sk = ca.link_clientaccount_asin_sk JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND cl.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = cl.clientaccount_bk AND cl.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' JOIN vc.link_businessunit_clientaccount buca ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk JOIN vc.fact_salesdiagnostic_sellercentral_%s AS seller ON seller.link_clientaccount_asin_sk = ba.link_clientaccount_asin_sk AND seller.date_sk BETWEEN %s AND %s AND seller.iscurrent = TRUE AND seller.distributorview = '%s' JOIN ams.t_asin AS amsAsin ON amsAsin.asin = a.asin_bk AND amsAsin.client_account_id = cl.clientaccount_bk AND amsAsin.is_active = 'Y' AND amsAsin.is_deleted = 'N' %s JOIN ams.t_asin_segmentation_type SegType ON bu.businessunit_bk = SegType.business_unit_id AND SegType.is_active = 'Y' AND SegType.is_deleted = 'N' JOIN ams.t_asin_segmentation_value segValue ON segValue.asin_segmentation_type_id = SegType.id AND segValue.is_active = 'Y' AND segValue.is_deleted = 'N' JOIN ams.t_asin_segmentation_detail segDetail ON segDetail.asin_segmentation_value_id = segValue.id AND segDetail.asin_id = amsAsin.id AND segDetail.is_active = 'Y' AND segDetail.is_deleted = 'N' %s WHERE ba.isactive = TRUE AND bu.isactive = TRUE AND SegType.id in (select id from ams.t_asin_segmentation_type where business_unit_id in (%s) and segmentation_name='%s') %s AND ba.isactive = TRUE AND bu.isactive = TRUE AND ca.isactive = TRUE AND cl.isactive = TRUE AND a.isactive = TRUE %s %s group by 1,2,3,4,5,6,7,8,9,10,11,12,13,14))where duprownumber = 1; ANALYZE %s;";

					tempTableQuery = String.format(tempTableQuery, tempTableName, tempTableName, tempTableName,
							filter.getInterval().toString().toLowerCase(), filter.getStartDate().replaceAll("-", ""), filter.getEndDate().replaceAll("-", ""),
							filter.getDistributorView(), profitabilityJoin,
							SEGMENTATION_FILTERS, aggBUIds, filter.getViewByName(), whereFilters,
							OBSOLETE_OMISSION_SQL, profitabilityFilter, tempTableName);
				}
				break;

		}

		return tempTableQuery;
	}

	private String generateSegmentationFiltersQuery(Long businessUnitId, List<TypeValueFilter> segmentationFilters) {

		final String SEGMENTATION_FILTER_QUERY = "\nSELECT A_%d.asin_id FROM ams.t_asin_segmentation_detail A_%d INNER JOIN ams.t_asin_segmentation_value B ON A_%d.ASIN_SEGMENTATION_VALUE_ID = B.ID AND A_%d.IS_DELETED = 'N' AND A_%d.IS_ACTIVE = 'Y' AND B.IS_DELETED = 'N' AND B.IS_ACTIVE = 'Y' AND B.ID IN (%s) INNER JOIN ams.t_asin_segmentation_type C ON B.ASIN_SEGMENTATION_TYPE_ID = C.ID AND C.IS_DELETED = 'N' AND C.IS_ACTIVE = 'Y' AND C.ID = %d AND C.BUSINESS_UNIT_ID = %d\n";

		AtomicInteger aliasCtr = new AtomicInteger(0);

		StringBuilder stringBuilder = new StringBuilder();

		stringBuilder.append(String.format(
				"\nSELECT DISTINCT D.id asinId FROM ams.t_asin_segmentation_detail A_%d INNER JOIN ams.t_asin_segmentation_value B ON A_%d.ASIN_SEGMENTATION_VALUE_ID = B.ID AND A_%d.IS_DELETED = 'N' AND A_%d.IS_ACTIVE = 'Y' AND B.IS_DELETED = 'N' AND B.IS_ACTIVE = 'Y' AND B.ID IN (%s) INNER JOIN ams.t_asin_segmentation_type C ON B.ASIN_SEGMENTATION_TYPE_ID = C.ID AND C.IS_DELETED = 'N' AND C.IS_ACTIVE = 'Y' AND C.ID = %d AND C.BUSINESS_UNIT_ID = %d INNER JOIN ams.t_asin D ON A_%d.asin_id = D.ID AND D.is_active = 'Y' and D.is_deleted = 'N'\n",
				aliasCtr.get(), aliasCtr.get(), aliasCtr.get(), aliasCtr.get(),
				StringUtils.join(segmentationFilters.get(0).getSegmentationValues(), ","),
				segmentationFilters.get(0).getSegmentationTypeId(), businessUnitId, aliasCtr.get()));

		segmentationFilters.subList(1, segmentationFilters.size()).forEach(filter -> {

			aliasCtr.getAndIncrement();

			stringBuilder.append("\n INNER JOIN ( \n");

			stringBuilder
					.append(String.format(SEGMENTATION_FILTER_QUERY, aliasCtr.get(), aliasCtr.get(), aliasCtr.get(),
							aliasCtr.get(), aliasCtr.get(), StringUtils.join(filter.getSegmentationValues(), ","),
							filter.getSegmentationTypeId(), businessUnitId));

			if (aliasCtr.get() == 1)
				stringBuilder.append(String.format(") AS A_%d ON A_%d.ASIN_ID = D.Id", aliasCtr.get(), aliasCtr.get()));
			else
				stringBuilder.append(String.format(") AS A_%d ON A_%d.ASIN_ID = A_%d.ASIN_ID", aliasCtr.get(),
						aliasCtr.get(), aliasCtr.get() - 1));
		});

		return String.format("\n JOIN ( \n%s\n ) AS SEGMENTATION_FILTERS ON SEGMENTATION_FILTERS.asinId = amsAsin.id\n",
				stringBuilder.toString());
	}

	private static String generateSegmentationFiltersQueryAggBU(String aggBUIds,
																List<TypeValueByNameFilter> segmentationFilters) {

		final String SEGMENTATION_FILTER_QUERY =  "SELECT asinId FROM ams.vw_asin_segmentation A_0 "
				+ "WHERE business_unit_id IN (%s) AND segmentation_name = '%s' AND segmentation_value IN (%s) ";

		if (segmentationFilters != null && !segmentationFilters.isEmpty()) {

			final StringBuilder stringBuilder = new StringBuilder();

			stringBuilder.append(String.format(SEGMENTATION_FILTER_QUERY, aggBUIds,
					segmentationFilters.get(0).getSegmentationType(),
					"'" + StringUtils.join(segmentationFilters.get(0).getSegmentationValues()
							.stream().map(x -> x.replace("'", "''")).collect(Collectors.toList()), "','") + "'"));

			segmentationFilters.subList(1, segmentationFilters.size()).forEach(filter -> {
				stringBuilder.append(" INTERSECT ");
				stringBuilder.append(String.format(SEGMENTATION_FILTER_QUERY, aggBUIds,
						filter.getSegmentationType(),
						"'" + StringUtils.join(filter.getSegmentationValues()
								.stream().map(x -> x.replace("'", "''")).collect(Collectors.toList()), "','") + "'"));

			});

			return String.format(
					"\nINNER JOIN (SELECT asinId FROM (\n%s\n) GROUP BY asinId  ) AS SEGMENTATION_FILTERS ON SEGMENTATION_FILTERS.asinId = amsAsin.id\n",
					stringBuilder.toString());

		} else {
			return StringUtils.EMPTY;
		}

	}

	public static Pair<String,MapSqlParameterSource> summaryTableQuery(ClientAccountType clientAccountType, ClientAccountCategory clientCategory, Interval interval,
										   Long businessUnitId, LocalDate sDate, LocalDate eDate, String distributorView,
										   String groupBy, String retailerPlatform) {

		String query = null;
		String groupByColumns= "";
		String hybridGroupByColumns= "";
		String selectColumns= "";
		String joinColumns = "";
		String vendorBasicAspJoinColumns = "";
		String vendorBasicOrderByColumns = "";
		String orderByColumns = "";
		String bothJoinColumn = "";
		String bothSelectColumn = "";
		if(groupBy.equalsIgnoreCase("segmentation")) {
			groupByColumns = " A.segmentation_value, A.segmentation_value_id";
			selectColumns = " , A.segmentation_value , A.segmentation_value_id ";
			joinColumns = "segmentation_value_id = vc.segmentation_value_id";
			vendorBasicAspJoinColumns = "segmentation_value_id = result.segmentation_value_id";
			orderByColumns = "vc.segmentation_value";
			bothJoinColumn = "segmentation_value,result.segmentation_value_id";
			bothSelectColumn = ",segmentation_value , segmentation_value_id";
			vendorBasicOrderByColumns = "segmentation_value";
			hybridGroupByColumns = "segmentation_value , segmentation_value_id";

		} else if (groupBy.equalsIgnoreCase("profitability")) {
			groupByColumns = "A.profitability ";
			selectColumns = ", A.profitability";
			joinColumns = "profitability = vc.profitability";
			orderByColumns = "vc.profitability";
			bothJoinColumn = "profitability";
			bothSelectColumn = ", profitability";
			vendorBasicAspJoinColumns = "profitability = result.profitability";
			vendorBasicOrderByColumns = "profitability";
			hybridGroupByColumns = "profitability";

		}  else if (groupBy.equalsIgnoreCase("asin")) {
			groupByColumns = "A.asin_bk";
			selectColumns = ", A.asin_bk";
			joinColumns = "asin_bk = vc.asin_bk";
			orderByColumns = "vc.asin_bk";
			bothJoinColumn = "asin_bk";
			bothSelectColumn = ", asin_bk";
			vendorBasicAspJoinColumns = "asin_bk = result.asin_bk";
			vendorBasicOrderByColumns = "asin_bk";
			hybridGroupByColumns = "asin_bk";

		}

		String startDate = sDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		String endDate = eDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

		String sellingProgramName = "AMAZON_RETAIL";

		if(retailerPlatform!=null)
			sellingProgramName = retailerPlatform.equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";

		switch (clientAccountType) {

			case SELLER:
				if (interval == Interval.MONTHLY) {

					query = String.format(SELLER_MONTHLY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
							BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns,
							selectColumns, groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
							groupByColumns, joinColumns, selectColumns,
							groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
							groupByColumns, joinColumns, orderByColumns );

				} else if (interval == Interval.WEEKLY) {

					query = String.format(SELLER_WEEKLY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
							BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns,
							selectColumns, groupBy.equalsIgnoreCase("asin") ? "":selectColumns
							,groupByColumns, joinColumns, selectColumns,
							groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
							groupByColumns, joinColumns, orderByColumns);

				} else if (interval == Interval.DAILY) {

					query = String.format(SELLER_DAILY_QUERY,groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
							BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns,
							selectColumns, groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
							groupByColumns, joinColumns, selectColumns,
							groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
							groupByColumns, joinColumns, orderByColumns);
				}
				break;

			case VENDOR:

				if (clientCategory == ClientAccountCategory.PREMIUM) {

					if (interval == Interval.MONTHLY) {

						query = String.format(PREMIUM_MONTHLY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
								BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns,
								selectColumns, groupByColumns, joinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? "" : selectColumns, groupByColumns,
								joinColumns, selectColumns, groupBy.equalsIgnoreCase("asin") ? "" : selectColumns,
								groupByColumns, joinColumns, orderByColumns
						);

					} else if (interval == Interval.WEEKLY) {

						query = String.format(PREMIUM_WEEKLY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
								BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns,
								selectColumns, groupByColumns, joinColumns,
								selectColumns, groupBy.equalsIgnoreCase("asin") ? "" : selectColumns,
								groupByColumns,
								joinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? "" : selectColumns,
								groupByColumns, joinColumns, orderByColumns
						);
					} else if (interval == Interval.DAILY) {

						query = String.format(PREMIUM_DAILY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
								BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns,
								selectColumns, groupByColumns, joinColumns,
								selectColumns, groupBy.equalsIgnoreCase("asin") ? "" : selectColumns, groupByColumns,
								joinColumns,
								selectColumns, groupBy.equalsIgnoreCase("asin") ? "" : selectColumns,
								groupByColumns, joinColumns, orderByColumns
						);
					}

				} else if (clientCategory == ClientAccountCategory.BASIC) {
					if (interval == Interval.MONTHLY) {

						query = String.format(BASIC_MONTHLY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
								BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns,
								selectColumns,groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
								groupByColumns, joinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
								groupByColumns, joinColumns, vendorBasicAspJoinColumns, vendorBasicOrderByColumns );

					} else if (interval == Interval.WEEKLY) {

						query = String.format(BASIC_WEEKLY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
								BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns,
								selectColumns,groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
								groupByColumns, joinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
								groupByColumns, joinColumns, vendorBasicAspJoinColumns, vendorBasicOrderByColumns );

					} else if (interval == Interval.DAILY) {

						query = String.format(BASIC_DAILY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
								BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns,
								selectColumns,groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
								groupByColumns, joinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
								groupByColumns, joinColumns, vendorBasicAspJoinColumns, vendorBasicOrderByColumns );
					}

				}

				else if (clientCategory == ClientAccountCategory.HYBRID) {

					if (interval == Interval.MONTHLY) {

						query = String.format(HYBRID_MONTHLY_QUERY, groupBy.equalsIgnoreCase("asin") ? bothSelectColumn+ ", MAX(result.asin_title) asin_title": bothSelectColumn,
								String.format(HYBRID_PREMIUM_MONTHLY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
										BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns),
								String.format(HYBRID_BASIC_MONTHLY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
										BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns),
								hybridGroupByColumns, selectColumns,groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
								groupByColumns, joinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? "":selectColumns, groupByColumns,
								joinColumns, joinColumns, orderByColumns);

					} else if (interval == Interval.WEEKLY) {

						query = String.format(HYBRID_WEEKLY_QUERY, groupBy.equalsIgnoreCase("asin") ? bothSelectColumn+ ", MAX(result.asin_title) asin_title": bothSelectColumn,
								String.format(HYBRID_PREMIUM_WEEKLY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
										BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns),
								String.format(HYBRID_BASIC_WEEKLY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
										BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns),
								hybridGroupByColumns, selectColumns,groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
								groupByColumns, joinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? "":selectColumns, groupByColumns,
								joinColumns, joinColumns, orderByColumns);

					} else if (interval == Interval.DAILY) {
						query = String.format(HYBRID_DAILY_QUERY,groupBy.equalsIgnoreCase("asin") ? bothSelectColumn+ ", MAX(result.asin_title) asin_title": bothSelectColumn,
								String.format(HYBRID_PREMIUM_DAILY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
										BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns),
								String.format(HYBRID_BASIC_DAILY_QUERY, groupBy.equalsIgnoreCase("asin") ? selectColumns+ ", MAX(A.asin_title) asin_title": selectColumns,
										BuildWhereClause(businessUnitId, startDate, endDate, distributorView), groupByColumns),
								hybridGroupByColumns, selectColumns,groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
								groupByColumns, joinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? "":selectColumns,groupByColumns,
								joinColumns, joinColumns, orderByColumns);

					}

				}

				break;

			case BOTH:

				Map<Interval,String> shortInterval = new HashMap<>();
				shortInterval.put(Interval.MONTHLY,"mtly");
				shortInterval.put(Interval.WEEKLY,"wkly");
				shortInterval.put(Interval.DAILY,"dly");


				if(clientCategory == ClientAccountCategory.BASIC) {
					query = String.format(SELLER_AND_VENDOR_BASIC_QUERY,groupBy.equalsIgnoreCase("asin") ? bothSelectColumn + ", MAX(asin_title) asin_title": bothSelectColumn,
							groupBy.equalsIgnoreCase("asin") ? selectColumns + ", MAX(asin_title) asin_title": selectColumns,
							interval.toString().toLowerCase(), BuildWhereClause(businessUnitId, startDate, endDate, distributorView),
							groupByColumns, groupBy.equalsIgnoreCase("asin") ? selectColumns + ", MAX(asin_title) asin_title": selectColumns,
							interval.toString().toLowerCase(), BuildWhereClause(businessUnitId, startDate, endDate, distributorView)
							, groupByColumns,bothJoinColumn,
							selectColumns,groupBy.equalsIgnoreCase("asin") ? "":selectColumns,shortInterval.get(interval),
							groupByColumns,joinColumns,
							selectColumns,groupBy.equalsIgnoreCase("asin") ? "":selectColumns,shortInterval.get(interval),
							groupByColumns, joinColumns, orderByColumns
					);

				} else if(clientCategory ==  ClientAccountCategory.PREMIUM) {
					query = String.format(SELLER_AND_VENDOR_PREMIUM_QUERY,groupBy.equalsIgnoreCase("asin") ? bothSelectColumn + ",MAX(asin_title) asin_title": bothSelectColumn,
							groupBy.equalsIgnoreCase("asin") ? selectColumns + ", MAX(asin_title) asin_title": selectColumns,
							interval.toString().toLowerCase(), interval.toString().toLowerCase(),
							BuildWhereClause(businessUnitId, startDate, endDate, distributorView),
							groupByColumns, groupBy.equalsIgnoreCase("asin") ? selectColumns + ", MAX(asin_title) asin_title": selectColumns, interval.toString().toLowerCase(),
							BuildWhereClause(businessUnitId, startDate, endDate, distributorView),
							groupByColumns,bothJoinColumn,selectColumns,groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
							shortInterval.get(interval),
							groupByColumns,joinColumns,selectColumns,groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
							shortInterval.get(interval),groupByColumns,joinColumns,orderByColumns
					);

				}
				else if(clientCategory == ClientAccountCategory.HYBRID)
				{
					query = String.format(SELLER_AND_HYBRID_VENDOR_QUERY, groupBy.equalsIgnoreCase("asin") ? bothSelectColumn + ", MAX(asin_title) asin_title": bothSelectColumn,
							groupBy.equalsIgnoreCase("asin") ? selectColumns + ", MAX(asin_title) asin_title": selectColumns,
							interval.toString().toLowerCase(),
							BuildWhereClause(businessUnitId, startDate, endDate, distributorView),
							groupByColumns, groupBy.equalsIgnoreCase("asin") ? selectColumns + ", MAX(asin_title) asin_title": selectColumns,
							interval.toString().toLowerCase(),
							BuildWhereClause(businessUnitId, startDate, endDate, distributorView),
							groupByColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns + ", MAX(asin_title) asin_title": selectColumns,
							interval.toString().toLowerCase(),
							BuildWhereClause(businessUnitId, startDate, endDate, distributorView),
							groupByColumns,bothJoinColumn,selectColumns,
							groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
							shortInterval.get(interval),
							groupByColumns,joinColumns,
							selectColumns,groupBy.equalsIgnoreCase("asin") ? "":selectColumns,
							shortInterval.get(interval),
							groupByColumns,joinColumns,orderByColumns);
				}

				break;

		}

		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("startDate", startDate);
		parameters.addValue("endDate", endDate);
		parameters.addValue("distributorView", distributorView);
		parameters.addValue("sellingProgramName", sellingProgramName);
		parameters.addValue("businessUnitId", businessUnitId);


		return Pair.of(query,parameters);
	}

	public static String summaryTableQueryAggBU(ClientAccountType clientAccountType, ClientAccountCategory clientCategory, Interval interval,
												String aggBUIds,String currencyCode, LocalDate sDate, LocalDate eDate, String distributorView,
												String groupBy, String retailerPlatform, String tempTableName) {

		String query = null;
		String groupByColumns= "";
		String hybridGroupByColumns= "";
		String selectColumns= "";
		String trafficDiagnosticJoinColumns = "";
		String mediaAsinJoinColumns = "";
		String productadsJoinColumns = "";
		String pdpJoinColumns = "";
		String vendorBasicAspJoinColumns = "";
		String vendorBasicOrderByColumns = "";
		String orderByColumns = "";
		String bothJoinColumn = "";
		String bothSelectColumn = "";
		String currencyExchangeQry = "INNER JOIN ams.t_country country on country.id = A.countryid INNER JOIN (SELECT base_currency, MAX(day) AS max_date FROM fw.currency_exchange_rates GROUP BY base_currency) AS latest_currency_exch_rate ON latest_currency_exch_rate.base_currency = country.currency_code INNER JOIN fw.currency_exchange_rates cer on cer.base_currency = country.currency_code AND cer.day = latest_currency_exch_rate.max_date AND cer.target_currency = '%s'";
		currencyExchangeQry = String.format(currencyExchangeQry,currencyCode);

		if(groupBy.equalsIgnoreCase("segmentation")) {
			groupByColumns = " A.segmentation_value, A.segmentation_value_id,A.businessunit_bk, A.businessunitname";
			selectColumns = " , A.segmentation_value , A.segmentation_value_id,A.businessunit_bk, A.businessunitname ";
			trafficDiagnosticJoinColumns = "segmentation_value_id = vc.segmentation_value_id and td.businessunit_bk = vc.businessunit_bk and td.businessunitname = vc.businessunitname ";
			mediaAsinJoinColumns = "segmentation_value_id = vc.segmentation_value_id and F.businessunit_bk = vc.businessunit_bk and F.businessunitname = vc.businessunitname ";
			productadsJoinColumns = "segmentation_value_id = vc.segmentation_value_id and G.businessunit_bk = vc.businessunit_bk and G.businessunitname = vc.businessunitname ";
			pdpJoinColumns = "segmentation_value_id = vc.segmentation_value_id and pdp.businessunit_bk = vc.businessunit_bk and pdp.businessunitname = vc.businessunitname ";
			vendorBasicAspJoinColumns = "segmentation_value_id = result.segmentation_value_id";
			orderByColumns = "vc.businessunit_bk,vc.segmentation_value";
			bothJoinColumn = "segmentation_value,result.segmentation_value_id,result.businessunit_bk, result.businessunitname";
			bothSelectColumn = ",segmentation_value , segmentation_value_id,businessunit_bk, businessunitname";
			vendorBasicOrderByColumns = "segmentation_value,businessunitname";
			hybridGroupByColumns = "segmentation_value , segmentation_value_id,businessunit_bk, businessunitname";

		} else if (groupBy.equalsIgnoreCase("profitability")) {
			groupByColumns = "A.profitability,A.businessunit_bk, A.businessunitname ";
			selectColumns = ", A.profitability,A.businessunit_bk, A.businessunitname";
			trafficDiagnosticJoinColumns = "profitability = vc.profitability and td.businessunit_bk = vc.businessunit_bk and td.businessunitname = vc.businessunitname ";
			mediaAsinJoinColumns = "profitability = vc.profitability and F.businessunit_bk = vc.businessunit_bk and F.businessunitname = vc.businessunitname ";
			productadsJoinColumns = "profitability = vc.profitability and G.businessunit_bk = vc.businessunit_bk and G.businessunitname = vc.businessunitname ";
			pdpJoinColumns = "profitability = vc.profitability and pdp.businessunit_bk = vc.businessunit_bk and pdp.businessunitname = vc.businessunitname ";
			orderByColumns = "vc.businessunit_bk,vc.profitability";
			bothJoinColumn = "profitability,result.businessunit_bk, result.businessunitname";
			bothSelectColumn = ", profitability,businessunit_bk, businessunitname";
			vendorBasicAspJoinColumns = "profitability = result.profitability";
			vendorBasicOrderByColumns = "profitability,businessunitname";
			hybridGroupByColumns = "profitability,businessunit_bk, businessunitname";

		}  else if (groupBy.equalsIgnoreCase("asin")) {
			groupByColumns = "A.asin_bk,A.businessunit_bk, A.businessunitname";
			selectColumns = ",A.asin_bk,A.businessunit_bk, A.businessunitname";
			trafficDiagnosticJoinColumns = "asin_bk = vc.asin_bk and td.businessunit_bk = vc.businessunit_bk and td.businessunitname = vc.businessunitname ";
			mediaAsinJoinColumns = "asin_bk = vc.asin_bk and F.businessunit_bk = vc.businessunit_bk and F.businessunitname = vc.businessunitname ";
			productadsJoinColumns = "asin_bk = vc.asin_bk and G.businessunit_bk = vc.businessunit_bk and G.businessunitname = vc.businessunitname ";
			pdpJoinColumns = "asin_bk = vc.asin_bk and pdp.businessunit_bk = vc.businessunit_bk and pdp.businessunitname = vc.businessunitname ";
			orderByColumns = "vc.businessunit_bk,vc.asin_bk";
			bothJoinColumn = "asin_bk,result.businessunit_bk, result.businessunitname";
			bothSelectColumn = ", asin_bk,businessunit_bk, businessunitname";
			vendorBasicAspJoinColumns = "asin_bk = result.asin_bk";
			vendorBasicOrderByColumns = "asin_bk,businessunit_bk";
			hybridGroupByColumns = "asin_bk,businessunit_bk, businessunitname";

		} else if (groupBy.equalsIgnoreCase("business_unit")) {
			groupByColumns = "A.businessunit_bk, A.businessunitname";
			selectColumns = ",A.businessunit_bk, A.businessunitname";
			trafficDiagnosticJoinColumns = "businessunit_bk = vc.businessunit_bk and td.businessunitname = vc.businessunitname ";
			mediaAsinJoinColumns = "businessunit_bk = vc.businessunit_bk and F.businessunitname = vc.businessunitname ";
			productadsJoinColumns = "businessunit_bk = vc.businessunit_bk and G.businessunitname = vc.businessunitname ";
			pdpJoinColumns = "businessunit_bk = vc.businessunit_bk and pdp.businessunitname = vc.businessunitname ";
			orderByColumns = "vc.businessunit_bk";
			bothJoinColumn = "businessunit_bk,result.businessunitname";
			bothSelectColumn = ", businessunit_bk, businessunitname";
			vendorBasicAspJoinColumns = "businessunit_bk = result.businessunit_bk";
			vendorBasicOrderByColumns = "businessunit_bk";
			hybridGroupByColumns = "businessunit_bk, businessunitname";

		}

		String startDate = sDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		String endDate = eDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

		String sellingProgramName = "AMAZON_RETAIL";

		if(retailerPlatform!=null)
			sellingProgramName = retailerPlatform.equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";

		switch (clientAccountType) {

			case SELLER:
				if (interval == Interval.MONTHLY) {

					query = String.format(SELLER_MONTHLY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
							BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), groupByColumns,
							selectColumns, groupBy.equalsIgnoreCase("asin") ?   selectColumns.replace(",A.asin_bk","") :selectColumns,
							currencyExchangeQry,startDate, endDate, groupByColumns, mediaAsinJoinColumns, selectColumns,
							groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
							currencyExchangeQry,startDate, endDate, groupByColumns, productadsJoinColumns, orderByColumns );

				} else if (interval == Interval.WEEKLY) {

					query = String.format(SELLER_WEEKLY_QUERY_AGG_BU,groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
							BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), groupByColumns,
							selectColumns, groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
							currencyExchangeQry,startDate, endDate, groupByColumns, mediaAsinJoinColumns, selectColumns,
							groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
							currencyExchangeQry, startDate, endDate, groupByColumns, productadsJoinColumns, orderByColumns);

				} else if (interval == Interval.DAILY) {

					query = String.format(SELLER_DAILY_QUERY_AGG_BU,groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
							BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), groupByColumns,
							selectColumns, groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
							currencyExchangeQry, startDate, endDate, groupByColumns, mediaAsinJoinColumns, selectColumns,
							groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
							currencyExchangeQry, startDate, endDate, groupByColumns, productadsJoinColumns, orderByColumns);
				}
				break;

			case VENDOR:

				if (clientCategory == ClientAccountCategory.PREMIUM) {

					if (interval == Interval.MONTHLY) {

						query = String.format(PREMIUM_MONTHLY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
								BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), sellingProgramName, groupByColumns,
								selectColumns,
								currencyExchangeQry, startDate, endDate, sellingProgramName, groupByColumns, trafficDiagnosticJoinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk","") : selectColumns,
								currencyExchangeQry, startDate, endDate, groupByColumns, mediaAsinJoinColumns, selectColumns, groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk","") : selectColumns,
								currencyExchangeQry, startDate, endDate, groupByColumns, productadsJoinColumns, orderByColumns
						);

					} else if (interval == Interval.WEEKLY) {

						query = String.format(PREMIUM_WEEKLY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
								BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), sellingProgramName, groupByColumns,
								selectColumns,
								currencyExchangeQry, startDate, endDate, sellingProgramName, groupByColumns, trafficDiagnosticJoinColumns,
								selectColumns, groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk","") : selectColumns,
								currencyExchangeQry, startDate, endDate, groupByColumns,
								mediaAsinJoinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk","") : selectColumns,
								currencyExchangeQry, startDate, endDate, groupByColumns, productadsJoinColumns, orderByColumns
						);
					} else if (interval == Interval.DAILY) {

						query = String.format(PREMIUM_DAILY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
								BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), sellingProgramName, groupByColumns,
								selectColumns,
								currencyExchangeQry, startDate, endDate, sellingProgramName, groupByColumns, trafficDiagnosticJoinColumns,
								selectColumns, groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk","") : selectColumns,
								currencyExchangeQry, startDate, endDate, groupByColumns,
								mediaAsinJoinColumns,
								selectColumns, groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk","") : selectColumns,
								currencyExchangeQry, startDate, endDate, groupByColumns, productadsJoinColumns, orderByColumns
						);
					}

				} else if (clientCategory == ClientAccountCategory.BASIC) {
					if (interval == Interval.MONTHLY) {

						query = String.format(BASIC_MONTHLY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
								BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView),sellingProgramName, groupByColumns,
								selectColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
								currencyExchangeQry, startDate, endDate, groupByColumns, mediaAsinJoinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
								currencyExchangeQry, startDate, endDate,
								groupByColumns, productadsJoinColumns, vendorBasicAspJoinColumns, vendorBasicOrderByColumns );

					} else if (interval == Interval.WEEKLY) {

						query = String.format(BASIC_WEEKLY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
								BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), sellingProgramName, groupByColumns,
								selectColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
								currencyExchangeQry, startDate, endDate, groupByColumns, mediaAsinJoinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
								currencyExchangeQry, startDate, endDate, groupByColumns, productadsJoinColumns, vendorBasicAspJoinColumns, vendorBasicOrderByColumns );

					} else if (interval == Interval.DAILY) {

						query = String.format(BASIC_DAILY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
								BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), sellingProgramName, groupByColumns,
								selectColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
								currencyExchangeQry, startDate, endDate, groupByColumns, mediaAsinJoinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
								currencyExchangeQry, startDate, endDate, groupByColumns, productadsJoinColumns, vendorBasicAspJoinColumns, vendorBasicOrderByColumns );
					}

				}

				else if (clientCategory == ClientAccountCategory.HYBRID) {

					if (interval == Interval.MONTHLY) {

						query = String.format(HYBRID_MONTHLY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? bothSelectColumn + ",MAX(asin_title) asin_title" : bothSelectColumn,
								String.format(HYBRID_PREMIUM_MONTHLY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
										BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), sellingProgramName, groupByColumns),
								String.format(HYBRID_BASIC_MONTHLY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
										BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), sellingProgramName, groupByColumns),
								hybridGroupByColumns, selectColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
								currencyExchangeQry, startDate, endDate,groupByColumns, mediaAsinJoinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
								currencyExchangeQry, startDate, endDate,groupByColumns,
								productadsJoinColumns, pdpJoinColumns, orderByColumns);

					} else if (interval == Interval.WEEKLY) {

						query = String.format(HYBRID_WEEKLY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? bothSelectColumn + ",MAX(asin_title) asin_title" : bothSelectColumn,
								String.format(HYBRID_PREMIUM_WEEKLY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
										BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), sellingProgramName, groupByColumns),
								String.format(HYBRID_BASIC_WEEKLY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
										BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), sellingProgramName, groupByColumns),
								hybridGroupByColumns, selectColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
								currencyExchangeQry, startDate, endDate,groupByColumns, mediaAsinJoinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
								currencyExchangeQry, startDate, endDate,groupByColumns,
								productadsJoinColumns, pdpJoinColumns, orderByColumns);

					} else if (interval == Interval.DAILY) {
						query = String.format(HYBRID_DAILY_QUERY_AGG_BU,groupBy.equalsIgnoreCase("asin") ? bothSelectColumn + ",MAX(asin_title) asin_title" : bothSelectColumn,
								String.format(HYBRID_PREMIUM_DAILY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
										BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), sellingProgramName, groupByColumns),
								String.format(HYBRID_BASIC_DAILY_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, currencyExchangeQry,
										BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView), sellingProgramName, groupByColumns),
								hybridGroupByColumns, selectColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
								currencyExchangeQry, startDate, endDate,groupByColumns, mediaAsinJoinColumns, selectColumns,
								groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
								currencyExchangeQry, startDate, endDate,groupByColumns,
								productadsJoinColumns, pdpJoinColumns, orderByColumns);

					}

				}

				break;

			case BOTH:

				Map<Interval,String> shortInterval = new HashMap<>();
				shortInterval.put(Interval.MONTHLY,"mtly");
				shortInterval.put(Interval.WEEKLY,"wkly");
				shortInterval.put(Interval.DAILY,"dly");


				if(clientCategory == ClientAccountCategory.BASIC) {
					query = String.format(SELLER_AND_VENDOR_BASIC_QUERY_AGG_BU,groupBy.equalsIgnoreCase("asin") ? bothSelectColumn + ",MAX(asin_title) asin_title" : bothSelectColumn,
							groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns,
							interval.toString().toLowerCase(),currencyExchangeQry, BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView),
							sellingProgramName,
							groupByColumns, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, interval.toString().toLowerCase(),currencyExchangeQry,
							BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView),
							groupByColumns,bothJoinColumn,
							selectColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,shortInterval.get(interval),
							currencyExchangeQry, startDate, endDate,
							groupByColumns,mediaAsinJoinColumns,
							selectColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,shortInterval.get(interval),
							currencyExchangeQry,startDate, endDate,
							groupByColumns, productadsJoinColumns, orderByColumns
					);

				} else if(clientCategory ==  ClientAccountCategory.PREMIUM) {
					query = String.format(SELLER_AND_VENDOR_PREMIUM_QUERY_AGG_BU,groupBy.equalsIgnoreCase("asin") ? bothSelectColumn + ",MAX(asin_title) asin_title" : bothSelectColumn,
							groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns,
							interval.toString().toLowerCase(), interval.toString().toLowerCase(),currencyExchangeQry,
							BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView),
							sellingProgramName,
							groupByColumns, groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns, interval.toString().toLowerCase(),currencyExchangeQry,
							BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView),
							groupByColumns,bothJoinColumn,selectColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
							shortInterval.get(interval),
							currencyExchangeQry, startDate, endDate, groupByColumns,mediaAsinJoinColumns,selectColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
							shortInterval.get(interval),
							currencyExchangeQry, startDate, endDate,groupByColumns,productadsJoinColumns,orderByColumns
					);

				}
				else if(clientCategory == ClientAccountCategory.HYBRID)
				{
					query = String.format(SELLER_AND_HYBRID_VENDOR_QUERY_AGG_BU, groupBy.equalsIgnoreCase("asin") ? bothSelectColumn + ",MAX(asin_title) asin_title" : bothSelectColumn,
							groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns,
							interval.toString().toLowerCase(),currencyExchangeQry,
							BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView),
							sellingProgramName,groupByColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns,
							interval.toString().toLowerCase(),currencyExchangeQry,
							BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView),
							groupByColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns + ",MAX(A.asin_title) asin_title" : selectColumns,
							interval.toString().toLowerCase(),currencyExchangeQry,
							BuildWhereClauseAggBU(aggBUIds, startDate, endDate, distributorView),
							sellingProgramName,
							groupByColumns,bothJoinColumn,selectColumns,
							groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
							shortInterval.get(interval),
							currencyExchangeQry, startDate, endDate, groupByColumns,mediaAsinJoinColumns,
							selectColumns,groupBy.equalsIgnoreCase("asin") ? selectColumns.replace(",A.asin_bk",""):selectColumns,
							shortInterval.get(interval),
							currencyExchangeQry, startDate, endDate,groupByColumns,productadsJoinColumns,orderByColumns);
				}

				break;
		}
		query = query.replace("#tempScratchPad", tempTableName);
		return query;
	}

	private static String BuildWhereClause(Long businessUnitId, String startDate, String endDate, String distributorView) {

		String whereClause;
		String dateClause;

		whereClause = " WHERE A.businessunit_bk = " + businessUnitId + " AND B.distributorview = '" + distributorView + "'";

		if (StringUtils.isNotBlank(startDate) && StringUtils.isNotBlank(endDate)) {
			dateClause = String.format("BETWEEN %s AND %s", startDate, endDate);
			whereClause = String.format(" %s AND B.date_sk  %s ", whereClause, dateClause);
		}

		return whereClause;
	}

	private static String BuildWhereClauseAggBU(String aggBUIds, String startDate, String endDate, String distributorView) {

		String whereClause;
		String dateClause;

		whereClause = " WHERE A.businessunit_bk in (" + aggBUIds + ") AND B.distributorview = '" + distributorView + "'";

		if (StringUtils.isNotBlank(startDate) && StringUtils.isNotBlank(endDate)) {
			dateClause = String.format("BETWEEN %s AND %s", startDate, endDate);
			whereClause = String.format(" %s AND B.date_sk  %s ", whereClause, dateClause);
		}

		return whereClause;
	}

	private LocalDate getNormalizedStartDate(String startDate, Interval interval) {
		LocalDate date = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		return interval == Interval.WEEKLY ? date.with(WeekFields.SUNDAY_START.dayOfWeek(), 1L) :
				interval == Interval.MONTHLY ? date.withDayOfMonth(1) :
						interval == Interval.DAILY ? date : LocalDate.now();
	}

	private LocalDate getNormalizedEndDate(String endDate, Interval interval) {
		LocalDate date = LocalDate.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		return interval == Interval.WEEKLY ? date.with(WeekFields.SUNDAY_START.dayOfWeek(), 7L) :
				interval == Interval.MONTHLY ? date.withDayOfMonth(date.lengthOfMonth()) :
						interval == Interval.DAILY ? date : LocalDate.now();
	}
}