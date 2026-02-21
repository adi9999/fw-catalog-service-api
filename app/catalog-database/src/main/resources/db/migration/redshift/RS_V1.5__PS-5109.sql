update ams.t_asin_status
set amazon_price = A.amazonPrice, 
buy_box_price = A.buy_box_price, 
buy_box_owner = A.buy_box_owner
, seller_url = A.seller_url
from (
		select distinct cast(A.download_date as date) download_date , A.asin, C.asin_id, replace(A.buy_box_price, ',', '') buy_box_price, 
		case when (lower(A.buy_box_owner) like '%amazon%' OR lower(A.buy_box_owner) = 'prime pantry') then replace(A.buy_box_price, ',', '') else replace(B.price, ',', '') end "amazonPrice", 
		A.buy_box_owner, A.seller_url
		from ams.pdp	A
		JOIN (
				select A.asin, A.country, max(A.download_date) download_date
				from ams.pdp	A
				--WHERE cast(A.download_date as date) between '2019-03-23' and '2019-03-23' and A.asin = 'B002NGMXR2'
				group by A.asin, A.country, cast(A.download_date as date)
		)D ON D.asin = A.asin AND D.country = A.country AND D.download_date = A.download_date
		JOIN ams.vw_asin_to_region_mapping C ON C.asin = A.asin AND C.region = A.country 
		LEFT JOIN ams.pdpsellerdata B ON B.asin = A.asin AND B.country = A.country AND cast(A.download_date as date) = cast(B.download_date as date)
		where --A.asin = 'B002NGMXR2' --and cast(A.download_date as date) between '2019-03-23' and '2019-03-23' AND 
		isnull(A.buy_box_price, '') not like '%-%'
		--AND A.buy_box_price not like '%-%'
)A
WHERE A.asin_id = t_asin_status.asinid AND t_asin_status.date = cast(A.download_date as date)
AND(isnull(ams.t_asin_status.amazon_price, 0) <> isnull(cast(A.amazonPrice as numeric(18,2)), 0) OR 
isnull(ams.t_asin_status.buy_box_price, 0) <> isnull(cast(A.buy_box_price as numeric(18,2)), 0) 
OR isnull(ams.t_asin_status.buy_box_owner, '') <> isnull(A.buy_box_owner, '')
OR isnull(ams.t_asin_status.seller_url, '') <> isnull(A.seller_url, '')
);