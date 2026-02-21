
drop view if exists vc.vw_fact_asin_forecast_monthly;

drop table if exists vc.fw_asin_forecast_monthly;
create table vc.fw_asin_forecast_monthly
(
	id BIGINT IDENTITY NOT NULL,	
	asin_forecast_monthly_sldts TIMESTAMP DEFAULT sysdate ENCODE zstd,
	start_date TIMESTAMP NOT NULL,
	clientaccount_bk INTEGER NOT NULL,
	businessunit_bk INTEGER NOT NULL,
	asin_bk VARCHAR(10) NOT NULL,
	units NUMERIC(18, 5) ENCODE zstd,
	rep_oos NUMERIC(18, 5) ENCODE zstd,
	shippedcogs NUMERIC(18, 5) ENCODE zstd,
	asp NUMERIC(18, 5) ENCODE zstd,
	orig_units INTEGER ENCODE zstd,
	model_name VARCHAR(50) ENCODE zstd,
	percent_error VARCHAR(25) ENCODE zstd,
	data_type VARCHAR(25) ENCODE zstd,
	forecast_pass_date TIMESTAMP,
	comment VARCHAR(1000) ENCODE zstd,
	combined_units INTEGER ENCODE zstd,
	asin_forecast_monthly_eldts TIMESTAMP DEFAULT TO_TIMESTAMP('9999-12-31','YYYY-MM-DD') ENCODE zstd,
	asin_forecast_monthly_rsrc VARCHAR(50) ENCODE zstd
)
SORTKEY
(
	clientaccount_bk,
	businessunit_bk,
	start_date,
	asin_bk	
	
);

ALTER TABLE vc.fw_asin_forecast_monthly
ADD CONSTRAINT fw_asin_forecast_monthly_placeholder_pkey
PRIMARY KEY (id);