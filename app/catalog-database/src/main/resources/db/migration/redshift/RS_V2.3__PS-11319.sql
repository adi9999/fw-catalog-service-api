alter table vc.fw_asin_forecast_monthly
rename combined_units to forecasted_units;

alter table vc.fw_asin_forecast_monthly
drop column units;

DROP VIEW

IF EXISTS vc.vw_fact_asin_forecast_monthly;
	CREATE VIEW vc.vw_fact_asin_forecast_monthly
	AS
	(
		WITH cSegmentation
		AS
		(
			SELECT tca.id AS clientaccount_bk
						,tca.name AS clientaccountname
						,pasd.country AS countryregion
						,pasd.business_unit_id AS businessunit_bk
						,pasd.business_unit AS businessunitname
						,ta.id AS asinid
						,pasd.asin AS asin_bk
						,ta.asin_title AS title
						,tad.vcl_product_group AS product_group
						,pasd.fwcustomasinmetadata1 AS filacategory
						,pasd.fwcustomasinmetadata2 AS filasubcategory
						,pasd.fwcustomasinmetadata3 AS filasegment
						,pasd.brand AS filabrand
						,pasd.manufacturer AS manufacturer_name
						,CASE WHEN UPPER(pasd.priorityasin) = 'Yes' then TRUE ELSE FALSE END as priority_asin
						,CASE WHEN UPPER(pasd.fwcustomasinmetadata7) = 'YES' then TRUE ELSE FALSE END as obsolete_asin
					FROM fw.populate_asin_segmentation_daily pasd
					JOIN ams.t_business_unit_client_account tbuc ON tbuc.business_unit_id = pasd.business_unit_id
						AND tbuc.client_account_id = pasd.client_account_id
					JOIN ams.t_client_account tca ON tca.id = tbuc.client_account_id
						AND tca.is_active = 'Y'
					JOIN ams.t_asin ta ON ta.id = pasd.asin_id
						AND ta.is_active = 'Y'
						AND ta.is_deleted = 'N'
					JOIN ams.t_asin_detail tad ON tad.asin_id = ta.id
		)
		
			SELECT dt.firstdayofmonth::DATE AS start_date
				,dt.lastdayofmonth::DATE AS end_date
				,cSegmentation.*
				,fm.shippedcogs
				,fm.rep_oos
				,fm.asp
				,fm.orig_units
				,fm.model_name
				,fm.percent_error
				,fm.data_type
				,fm.comment
				,fm.forecasted_units
			FROM vc.fw_asin_forecast_monthly fm
			JOIN cSegmentation ON  
				cSegmentation.businessunit_bk = fm.businessunit_bk
				AND cSegmentation.asin_bk = fm.asin_bk
			JOIN vc.dim_date dt ON fm.start_date = dt.date
	)
	WITH NO SCHEMA BINDING;

