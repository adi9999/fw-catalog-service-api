alter table ams.t_asin_status
add column orderedRevenue decimal(18,6);

alter table ams.t_asin_status
add column orderedUnits decimal(18,6);

alter table ams.t_asin_status
add column shippedUnits decimal(18,6);

alter table ams.t_asin_status
add column pcogs_sourcing decimal(18,6);

alter table ams.t_asin_status
add column orderedRevenue_Sourcing decimal(18,6);

alter table ams.t_asin_status
add column orderedUnits_Sourcing decimal(18,6);

alter table ams.t_asin_status
add column shippedUnits_Sourcing decimal(18,6);

alter table ams.t_asin_status
add column asp decimal(18,6);

alter table ams.t_asin_status
add column asp_Sourcing decimal(18,6);

alter table ams.t_asin_status
add column gv_change_pp decimal(18,6);

alter table ams.t_asin_status
add column gv_change_pp_Sourcing decimal(18,6);

alter table ams.t_asin_status
add column rep_oos decimal(18,6);

alter table ams.t_asin_status
add column rep_oos_Sourcing decimal(18,6);

alter table ams.t_asin_status
add column lbb decimal(18,6);

alter table ams.t_asin_status
add column lbb_Sourcing decimal(18,6);

alter table ams.t_asin_status
add column change_conversion_prior_period decimal(18,6);

-- update t_asin_status with manufacturing weekly pcogs, orderedRevenue, orderedUnits, shippedUnits for premium clients
Update ams.t_asin_status
Set 
pcogs = e.shipped_cogs,
orderedRevenue = e.ordered_Revenue,
orderedUnits = e.ordered_Units,
shippedUnits = e.shipped_Units,
asp = e.asp,
gv_change_pp = e.gv_change_pp,
rep_oos = e.rep_oos,
lbb = e.lbb
From
ams.t_asin t
join ams.t_asin_status s on s.asinid = t.id
join vc.vw_arap_weekly_sales_data_everything e on e.asin_bk = t.asin  and t.client_account_id = e.clientaccount_bk
JOIN ams.dimdate dd ON dd.weekofmonthstr = e.start_date
where e.distributorview = 'Manufacturing' and cast(s.date as date) = cast(dd.fulldate as date)  --asin_bk = 'B004EG7B4O'
;

-- update t_asin_status with sourcing weekly pcogs, orderedRevenue, orderedUnits, shippedUnits for premium clients
Update ams.t_asin_status
Set 
pcogs_sourcing = e.shipped_cogs,
orderedRevenue_Sourcing = e.ordered_Revenue,
orderedUnits_Sourcing = e.ordered_Units,
shippedUnits_Sourcing = e.shipped_Units,
asp_sourcing = e.asp,
gv_change_pp_sourcing = e.gv_change_pp,
rep_oos_sourcing = e.rep_oos,
lbb_sourcing = e.lbb
From
ams.t_asin t
join ams.t_asin_status s on s.asinid = t.id
join vc.vw_arap_weekly_sales_data_everything e on e.asin_bk = t.asin  and t.client_account_id = e.clientaccount_bk
JOIN ams.dimdate dd ON dd.weekofmonthstr = e.start_date
where e.distributorview = 'Sourcing' and cast(s.date as date) = cast(dd.fulldate as date) --asin_bk = 'B004EG7B4O'
;

-- update t_asin_status with weekly pcogs, shippedUnits for basic clients
update ams.t_asin_status
set pcogs = e.shipped_cogs,
shippedUnits = e.shipped_Units
from(
		select t.id, e.start_date, e.shipped_cogs, e.shipped_Units
		from ams.t_asin t
		JOIN vc.vw_arab_weekly_data_everything e on e.asin_bk = t.asin and t.client_account_id = e.clientaccount_bk
		where e.distributorview = 'Manufacturing'
	)e
	JOIN ams.dimdate dd ON dd.weekofmonthstr = e.start_date
WHERE ams.t_asin_status.asinid = e.id AND cast(ams.t_asin_status.date as date) = cast(dd.fulldate as date);


-- update t_asin_status with weekly pcogs, shippedUnits for basic clients
update ams.t_asin_status
set pcogs_sourcing = e.shipped_cogs,
shippedUnits_Sourcing = e.shipped_Units
from(
		select t.id, e.start_date, e.shipped_cogs, e.shipped_Units
		from ams.t_asin t
		JOIN vc.vw_arab_weekly_data_everything e on e.asin_bk = t.asin and t.client_account_id = e.clientaccount_bk
		where e.distributorview = 'Sourcing'
	)e
	JOIN ams.dimdate dd ON dd.weekofmonthstr = e.start_date
WHERE ams.t_asin_status.asinid = e.id AND cast(ams.t_asin_status.date as date) = cast(dd.fulldate as date);

-- update t_asin_status with manufacturing daily pcogs, orderedRevenue, orderedUnits, shippedUnits for premium clients
Update ams.t_asin_status
Set 
pcogs = e.shipped_cogs,
orderedRevenue = e.ordered_Revenue,
orderedUnits = e.ordered_Units,
shippedUnits = e.shipped_Units,
asp = e.asp,
gv_change_pp = e.gv_change_pp,
rep_oos= e.rep_oos,
lbb = e.lbb
From
ams.t_asin t 
join ams.t_asin_status s on s.asinid = t.id
join vc.vw_arap_daily_sales_data_everything e on e.asin_bk = t.asin and cast(s.date as date) = cast(e.start_date as date) and t.client_account_id = e.clientaccount_bk	
where e.distributorview = 'Manufacturing' --asin_bk = 'B004EG7B4O'
;

-- update t_asin_status with sourcing daily pcogs, orderedRevenue, orderedUnits, shippedUnits for premium clients
Update ams.t_asin_status
Set 
pcogs_sourcing = e.shipped_cogs,
orderedRevenue_Sourcing = e.ordered_Revenue,
orderedUnits_Sourcing = e.ordered_Units,
shippedUnits_Sourcing = e.shipped_Units,
asp_sourcing = e.asp,
gv_change_pp_sourcing = e.gv_change_pp,
rep_oos_sourcing = e.rep_oos,
lbb_sourcing = e.lbb
From
ams.t_asin t 
join ams.t_asin_status s on s.asinid = t.id
join vc.vw_arap_daily_sales_data_everything e on e.asin_bk = t.asin and cast(s.date as date) = cast(e.start_date as date) and t.client_account_id = e.clientaccount_bk	
where e.distributorview = 'Sourcing' --asin_bk = 'B004EG7B4O'
;

-- update t_asin_status with daily pcogs, shippedUnits for basic clients
update ams.t_asin_status
set pcogs = e.shipped_cogs,
shippedUnits = e.shipped_Units
from(
		select t.id, e.start_date, e.shipped_cogs, e.shipped_Units
		from ams.t_asin t
		JOIN vc.vw_arab_daily_data_everything e on e.asin_bk = t.asin and t.client_account_id = e.clientaccount_bk
	)e
WHERE ams.t_asin_status.asinid = e.id AND cast(ams.t_asin_status.date as date) = cast(e.start_date as date);


-- update t_asin_status with daily pcogs, shippedUnits for basic clients
update ams.t_asin_status
set pcogs_sourcing = e.shipped_cogs,
shippedUnits_Sourcing = e.shipped_Units
from(
		select t.id, e.start_date, e.shipped_cogs, e.shipped_Units
		from ams.t_asin t
		JOIN vc.vw_arab_daily_data_everything e on e.asin_bk = t.asin and t.client_account_id = e.clientaccount_bk
	)e
WHERE ams.t_asin_status.asinid = e.id AND cast(ams.t_asin_status.date as date) = cast(e.start_date as date);

-- update t_asin_status with weekly change conversion prior period
Update ams.t_asin_status
Set 
change_conversion_prior_period = A.changeconversionpriorperiod
--select top 1000 DD.datekey, t.asin, t.id, A.changeconversionpriorperiod
from vc.fact_arap_trafficdiagnostic_weekly A
INNER JOIN vc.dim_asin B ON A.asin_sk = B.asin_sk
INNER JOIN ams.dimdate DD on A.date_sk = DD.weekofmonth
INNER JOIN vc.dim_clientaccount cl ON A.clientaccount_sk = cl.clientaccount_sk
INNER JOIN vc.dim_country co ON cl.country_sk = co.country_sk
INNER Join ams.t_asin t on t.asin = B.asin_bk and cl.clientaccount_bk = t.client_account_id AND t.is_active = 'Y' AND t.is_deleted = 'N'
where ams.t_asin_status.asinid = t.id AND cast(ams.t_asin_status.date as date) = cast(dd.fulldate as date)
AND A.clientaccount_sk NOT IN (select distinct clientaccount_sk from vc.fact_arap_salesdiagnostic_shippedcogs_daily where iscurrent = true)
;

-- update t_asin_status with daily change conversion prior period

Update ams.t_asin_status
Set 
change_conversion_prior_period = A.changeconversionpriorperiod
--select top 1000 DD.datekey, t.asin, t.id, A.changeconversionpriorperiod
from vc.fact_arap_trafficdiagnostic_daily A
INNER JOIN vc.dim_asin B ON A.asin_sk = B.asin_sk
INNER JOIN ams.dimdate DD on A.date_sk = DD.datekey
INNER JOIN vc.dim_clientaccount cl ON A.clientaccount_sk = cl.clientaccount_sk
INNER JOIN vc.dim_country co ON cl.country_sk = co.country_sk
INNER Join ams.t_asin t on t.asin = B.asin_bk and cl.clientaccount_bk = t.client_account_id AND t.is_active = 'Y' AND t.is_deleted = 'N'
where ams.t_asin_status.asinid = t.id AND cast(ams.t_asin_status.date as date) = cast(dd.fulldate as date)
;