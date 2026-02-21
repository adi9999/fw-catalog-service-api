CREATE TABLE vc.max_data_dates
(
  id                    INTEGER IDENTITY (1, 1) ENCODE DELTA,
  client_account_id     INTEGER ENCODE DELTA,
  business_unit_id      INTEGER ENCODE DELTA,
  aggregation_interval  VARCHAR ENCODE ZSTD,
  distributor_view      VARCHAR ENCODE ZSTD,
  latest_available_date DATE ENCODE DELTA,
  last_refresh_date     DATE ENCODE DELTA,
  is_deleted            BOOLEAN ENCODE ZSTD,
  modified_on           TIMESTAMP ENCODE DELTA,
  created_on            TIMESTAMP ENCODE DELTA
)
  DISTSTYLE AUTO
  COMPOUND SORTKEY
(
  business_unit_id,
  client_account_id,
  aggregation_interval,
  distributor_view
);

DROP TABLE IF EXISTS #tempMaxDates;
CREATE TABLE #tempMaxDates
(
  businessunit_sk            CHAR(32) ENCODE ZSTD,
  businessunit_bk            INTEGER ENCODE DELTA,
  clientaccount_bk           INTEGER ENCODE DELTA,
  link_clientaccount_asin_sk CHAR(32) ENCODE ZSTD
) DISTSTYLE ALL
  INTERLEAVED SORTKEY (link_clientaccount_asin_sk);
INSERT INTO #tempMaxDates
SELECT DISTINCT bu.businessunit_sk,
                bu.businessunit_bk,
                cl.clientaccount_bk,
                ca.link_clientaccount_asin_sk
FROM vc.link_businessunit_asin ba
       JOIN vc.dim_businessunit bu on ba.businessunit_sk = bu.businessunit_sk
       JOIN vc.link_clientaccount_asin ca on ba.asin_sk = ca.asin_sk
       JOIN vc.dim_clientaccount cl on ca.clientaccount_sk = cl.clientaccount_sk
       JOIN vc.dim_asin a on ba.asin_sk = a.asin_sk AND ca.asin_sk = a.asin_sk
       JOIN vc.dim_country AS dimCountry
            ON dimCountry.country_sk = bu.country_sk AND cl.country_sk = dimCountry.country_sk
       JOIN vc.dim_client AS dimClient
            ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND cl.client_sk = bu.client_sk AND
               cl.country_sk = bu.country_sk
       JOIN vc.link_businessunit_clientaccount buca
            ON bu.businessunit_sk = buca.businessunit_sk and buca.clientaccount_sk = cl.clientaccount_sk
WHERE ba.isactive = TRUE
  AND bu.isactive = TRUE
  AND ca.isactive = TRUE
  AND cl.isactive = TRUE
  AND a.isactive = TRUE;
ANALYZE #tempMaxDates;

INSERT INTO vc.max_data_dates (client_account_id, business_unit_id, aggregation_interval, distributor_view,
                               latest_available_date, last_refresh_date, is_deleted, created_on)
SELECT clientaccount_bk,
       businessunit_bk,
       rowKey,
       distributorView,
       CAST(MAX(maxDate) AS DATE)     maxDate,
       CAST(MAX(refreshDate) AS DATE) refreshDate,
       FALSE,
       GETDATE()
FROM (SELECT WEEKLY.rowKey,
             WEEKLY.clientaccount_bk,
             WEEKLY.businessunit_bk,
             WEEKLY.distributorView,
             CASE
               WHEN DATEDIFF(DAYS, CAST(WEEKLY.maxDate AS DATE), WEEKLY.refreshDate) < 7 THEN TO_CHAR(
                   DATEADD(WEEK, -1, CAST(WEEKLY.maxDate AS DATE)), 'yyyy-mm-dd')
               ELSE WEEKLY.maxDate END AS maxDate,
             WEEKLY.refreshDate
      FROM (SELECT 'WEEKLY'                                                   AS rowKey,
                   filter.clientaccount_bk,
                   filter.businessunit_bk,
                   B.distributor_view                                         AS distributorView,
                   TO_CHAR(TO_DATE(MAX(A.date_sk), 'yyyymmdd'), 'yyyy-mm-dd') AS maxDate,
                   CAST(MAX(A.arab_shippedcogs_weekly_sldts) AS DATE)         AS refreshDate
            FROM vc.fact_arab_salesdiagnostic_shippedcogs_weekly AS A
                   INNER JOIN #tempMaxDates AS filter
                              ON A.link_clientaccount_asin_sk = filter.link_clientaccount_asin_sk AND A.iscurrent = TRUE
                   INNER JOIN ams.t_distributor_view_lookup B ON B.distributor_view = A.distributorview
            GROUP BY filter.clientaccount_bk, filter.businessunit_bk, B.id, B.distributor_view) WEEKLY
      UNION ALL
      SELECT MONTHLY.rowKey,
             MONTHLY.clientaccount_bk,
             MONTHLY.businessunit_bk,
             MONTHLY.distributorView,
             CASE
               WHEN LAST_DAY(CAST(MONTHLY.maxDate AS DATE)) > MONTHLY.refreshDate THEN TO_CHAR(
                   DATEADD(MONTHS, -1, CAST(MONTHLY.maxDate AS DATE)), 'yyyy-mm-dd')
               ELSE MONTHLY.maxDate END AS maxDate,
             MONTHLY.refreshDate
      FROM (SELECT 'MONTHLY'                                                  AS rowKey,
                   filter.clientaccount_bk,
                   filter.businessunit_bk,
                   B.distributor_view                                         AS distributorView,
                   TO_CHAR(TO_DATE(MAX(A.date_sk), 'yyyymmdd'), 'yyyy-mm-dd') AS maxDate,
                   CAST(MAX(A.arab_shippedcogs_monthly_sldts) AS DATE)        AS refreshDate
            FROM vc.fact_arab_salesdiagnostic_shippedcogs_monthly AS A
                   INNER JOIN #tempMaxDates AS filter
                              ON A.link_clientaccount_asin_sk = filter.link_clientaccount_asin_sk AND A.iscurrent = TRUE
                   INNER JOIN ams.t_distributor_view_lookup B ON B.distributor_view = A.distributorview
            GROUP BY filter.clientaccount_bk, filter.businessunit_bk, B.id, B.distributor_view) MONTHLY
      UNION ALL
      SELECT DAILY.*
      FROM (SELECT 'DAILY'                                                                      AS rowKey,
                   filter.clientaccount_bk,
                   filter.businessunit_bk,
                   B.distributor_view                                                           AS distributorView,
                   TO_CHAR(DATEADD(DAY, -1, TO_DATE(MAX(A.date_sk), 'yyyymmdd')), 'yyyy-mm-dd') AS maxDate,
                   CAST(MAX(A.arab_shippedcogs_daily_sldts) AS DATE)                            AS refreshDate
            FROM vc.fact_arab_salesdiagnostic_shippedcogs_daily AS A
                   INNER JOIN #tempMaxDates AS filter
                              ON A.link_clientaccount_asin_sk = filter.link_clientaccount_asin_sk AND A.iscurrent = TRUE
                   INNER JOIN ams.t_distributor_view_lookup B ON B.distributor_view = A.distributorview
            GROUP BY filter.clientaccount_bk, filter.businessunit_bk, B.id, B.distributor_view) DAILY
      UNION ALL
      SELECT WEEKLY.rowKey,
             WEEKLY.clientaccount_bk,
             WEEKLY.businessunit_bk,
             WEEKLY.distributorView,
             CASE
               WHEN DATEDIFF(DAYS, CAST(WEEKLY.maxDate AS DATE), WEEKLY.refreshDate) < 7 THEN TO_CHAR(
                   DATEADD(WEEK, -1, CAST(WEEKLY.maxDate AS DATE)), 'yyyy-mm-dd')
               ELSE WEEKLY.maxDate END AS maxDate,
             WEEKLY.refreshDate
      FROM (SELECT 'WEEKLY'                                                   AS rowKey,
                   filter.clientaccount_bk,
                   filter.businessunit_bk,
                   B.distributor_view                                         AS distributorView,
                   TO_CHAR(TO_DATE(MAX(A.date_sk), 'yyyymmdd'), 'yyyy-mm-dd') AS maxDate,
                   CAST(MAX(A.arap_shippedcogs_weekly_sldts) AS DATE)         AS refreshDate
            FROM vc.fact_arap_salesdiagnostic_shippedcogs_weekly AS A
                   INNER JOIN #tempMaxDates AS filter
                              ON A.link_clientaccount_asin_sk = filter.link_clientaccount_asin_sk AND A.iscurrent = TRUE
                   INNER JOIN ams.t_distributor_view_lookup B ON B.distributor_view = A.distributorview
            GROUP BY filter.clientaccount_bk, filter.businessunit_bk, B.id, B.distributor_view) WEEKLY
      UNION ALL
      SELECT MONTHLY.rowKey,
             MONTHLY.clientaccount_bk,
             MONTHLY.businessunit_bk,
             MONTHLY.distributorView,
             CASE
               WHEN LAST_DAY(CAST(MONTHLY.maxDate AS DATE)) > MONTHLY.refreshDate THEN TO_CHAR(
                   DATEADD(MONTHS, -1, CAST(MONTHLY.maxDate AS DATE)), 'yyyy-mm-dd')
               ELSE MONTHLY.maxDate END AS maxDate,
             MONTHLY.refreshDate
      FROM (SELECT 'MONTHLY'                                                  AS rowKey,
                   filter.clientaccount_bk,
                   filter.businessunit_bk,
                   B.distributor_view                                         AS distributorView,
                   TO_CHAR(TO_DATE(MAX(A.date_sk), 'yyyymmdd'), 'yyyy-mm-dd') AS maxDate,
                   CAST(MAX(A.arap_shippedcogs_monthly_sldts) AS DATE)        AS refreshDate
            FROM vc.fact_arap_salesdiagnostic_shippedcogs_monthly AS A
                   INNER JOIN #tempMaxDates AS filter
                              ON A.link_clientaccount_asin_sk = filter.link_clientaccount_asin_sk AND A.iscurrent = TRUE
                   INNER JOIN ams.t_distributor_view_lookup B ON B.distributor_view = A.distributorview
            GROUP BY filter.clientaccount_bk, filter.businessunit_bk, B.id, B.distributor_view) MONTHLY
      UNION ALL
      SELECT DAILY.*
      FROM (SELECT 'DAILY'                                                                      AS rowKey,
                   filter.clientaccount_bk,
                   filter.businessunit_bk,
                   B.distributor_view                                                           AS distributorView,
                   TO_CHAR(DATEADD(DAY, -1, TO_DATE(MAX(A.date_sk), 'yyyymmdd')), 'yyyy-mm-dd') AS maxDate,
                   CAST(MAX(A.arap_shippedcogs_daily_sldts) AS DATE)                            AS refreshDate
            FROM vc.fact_arap_salesdiagnostic_shippedcogs_daily AS A
                   INNER JOIN #tempMaxDates AS filter
                              ON A.link_clientaccount_asin_sk = filter.link_clientaccount_asin_sk AND A.iscurrent = TRUE
                   INNER JOIN ams.t_distributor_view_lookup B ON B.distributor_view = A.distributorview
            GROUP BY filter.clientaccount_bk, filter.businessunit_bk, B.id, B.distributor_view) DAILY) A
GROUP BY A.rowKey, A.clientaccount_bk, A.businessunit_bk, A.distributorView
ORDER BY A.businessunit_bk, A.clientaccount_bk, A.distributorView, A.rowKey;

DROP TABLE IF EXISTS #tempMaxDates;