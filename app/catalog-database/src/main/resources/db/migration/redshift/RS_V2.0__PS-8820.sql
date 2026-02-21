UPDATE fw.agg_walmart_sov_daily
SET placement = 'SP Top'
WHERE placement = 'WPA TOP' AND zonename = 'Walmart.com';

UPDATE fw.agg_walmart_sov_daily
SET placement = 'SP Carousel'
WHERE placement = 'WPA Carousel' AND zonename = 'Walmart.com';

UPDATE fw.agg_walmart_sov_daily
SET placement = 'Organic'
WHERE placement = 'ORGANIC' AND zonename = 'Walmart.com';