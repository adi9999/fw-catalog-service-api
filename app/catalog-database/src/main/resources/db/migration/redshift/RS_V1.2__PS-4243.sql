alter table ams.t_asin_status
add column price_status INTEGER default -1;

alter table ams.t_asin_status
add column last_month_cogs_percentage decimal(18,6);

alter table ams.consumeravailability
add column availabilitygroup varchar(50);

update ams.consumeravailability
set availabilitygroup = 'OOS'
where consumeravailability = 'Out of Stock';

update ams.consumeravailability
set availabilitygroup = 'BB'
where consumeravailability IN('Lost Buy Box', 'No Buy Box Offers', '3P Seller Only');

update ams.consumeravailability
set availabilitygroup = 'PI'
where consumeravailability IN('Redirected ASIN', 'Andon Cord', '404');

update ams.consumeravailability
set availabilitygroup = 'RP'
where consumeravailability IN('In Stock - Prime Exclusive', 'In Stock - Add-On', 'Limited Stock - Add-On', 'Delayed Fullfillment - Add-On');

update ams.consumeravailability
set availabilitygroup = 'O'
where availabilitygroup is null;

select *
from ams.consumeravailability;

update ams.t_asin_status
set price_status = case when A.pricestatus > 0 then 1 when A.pricestatus < 0 then 0 when A.pricestatus = 0 then -1 end
from(
		select A.asinid, A.date, A.avgobservedprice, lag(A.avgobservedprice,1) over (order by A.date) as prev_price,
		A.avgobservedprice - prev_price "pricestatus", price_status
		from ams.t_asin_status A
		--where --A.avgobservedprice is not null and 
		--A.asinid = 3312
	)A
where A.asinid = ams.t_asin_status.asinid AND A.date = ams.t_asin_status.date;