CREATE OR REPLACE PROCEDURE "fw"."sp_retrieve_rr_data"("pBusinessUnitId" int8, "pClientAccountId" int8, "pStartDate" varchar, "pEndDate" varchar, "pQaCols" varchar, "pAsinObsoleteFilter" bool, "pAsinsFilter" varchar, "pSegmentationTypeIds" varchar, "pSegmentationValueIds" varchar, "pSegmentationCount" int4, "pIsExport" bool)
 AS $BODY$
	
	DECLARE v_query_bu_asin_sgmntd VARCHAR(5000);
	DECLARE v_query_bu_asin_sgmntd_unsgmntd VARCHAR(5000);
	DECLARE v_query_bu_asin_obsolete VARCHAR(5000);
	DECLARE v_query_asin_filter VARCHAR(5000);
	DECLARE v_query_rr_data VARCHAR(5000);
	DECLARE v_rr_cols VARCHAR(500);

BEGIN

/*
			Created BY		Mohsin Hameed
			Created	ON		2020-01-30
			Plartform 		Amazon
			Purpose 		Retrieves Ratings & Review data based on provided filter attributes

*/

	DROP TABLE IF EXISTS #bu_asin_seg; 
	v_query_bu_asin_sgmntd_unsgmntd:=	'
										CREATE TEMPORARY TABLE #bu_asin_seg AS
										SELECT vas.asin,
										vas.client_account_name,
										vas.country_code,
										vas.asin_title, 
										MAX(CASE WHEN segmentation_label = ''Category'' THEN segmentation_value END) AS Category,
										MAX(CASE WHEN segmentation_label = ''SubCategory'' THEN segmentation_value END) AS SubCategory,
										MAX(CASE WHEN segmentation_label = ''Segment'' THEN segmentation_value END) AS Segment
											
										FROM ams.vw_asin_segmentation_with_unsegmented_asins vas 
										
										WHERE business_unit_id = ' || pBusinessUnitId  || ' 
										--pAsinsFilter
										--pAsinObsoleteFilter
											
										GROUP BY asin,
										country_code,
										asin_title,
										vas.client_account_name 
											
										UNION ALL
											
										SELECT DISTINCT vas.asin,
										vas.country_code,
										vas.asin_title,
										vas.client_account_name,
										Null AS Category,
										Null AS SubCategory,
										Null AS Segment 
											
										FROM ams.vw_asin_segmentation_with_unsegmented_asins vas 
										
										WHERE client_account_id IN (' || pClientAccountId || ') 
										AND	vas.segmentation_type_id IS NULL 
										AND	vas.segmentation_value_id IS NULL 
										--pAsinsFilter
										--pAsinObsoleteFilter;
										';
	
	v_query_bu_asin_sgmntd:=	'
								CREATE TEMPORARY TABLE #bu_asin_seg AS
								SELECT vas.asin,
								vas.client_account_name,
								vas.country_code,
								vas.asin_title, 
								MAX(CASE WHEN segmentation_label = ''Category'' THEN segmentation_value END) AS Category,
								MAX(CASE WHEN segmentation_label = ''SubCategory'' THEN segmentation_value END) AS SubCategory,
								MAX(CASE WHEN segmentation_label = ''Segment'' THEN segmentation_value END) AS Segment
									
								FROM ams.vw_asin_segmentation_with_unsegmented_asins vas 
								JOIN ( SELECT asinid, business_unit_id, sum( case when segmentation_type_id IN (' || pSegmentationTypeIds  || ') THEN 1 else 0 end ) as Filter_001 , sum( case when segmentation_value_id IN (' || pSegmentationValueIds  || ') THEN 1 else 0 end ) as filter_002 FROM ams.vw_asin_segmentation_with_unsegmented_asins vas
								
								WHERE business_unit_id = ' || pBusinessUnitId  || ' AND
								segmentation_type_id IN (' || pSegmentationTypeIds  || ') AND segmentation_value_id IN  (' || pSegmentationValueIds  || ') 
																						
								--pAsinsFilter
								--pAsinObsoleteFilter
													
								group by asinid, business_unit_id
								HAVING Filter_001 = ' || pSegmentationCount  || ' and filter_002 >= 1 
									
								)cf on vas.asinid = cf.asinid and vas.business_unit_id = cf.business_unit_id
								GROUP BY asin , country_code, asin_title, vas.client_account_name;
								';

	IF (pAsinObsoleteFilter) THEN 
		RAISE INFO  'Obsolete ASIN included ...';
	ELSE	
		DROP TABLE IF EXISTS #bu_asin_obsolete;
		v_query_bu_asin_obsolete :=	'
									CREATE TABLE #bu_asin_obsolete AS 
									SELECT DISTINCT bu.id as business_unit_id,
									asin.id as asin_id 
										
									FROM ams.t_asin_segmentation_detail asinSegDetail 
									JOIN ams.t_asin_segmentation_value asinSegValue
										ON asinSegDetail.asin_segmentation_value_id = asinSegValue.id 
									JOIN ams.t_asin_segmentation_type asinSegType
										ON asinSegValue.asin_segmentation_type_id = asinSegType.id 
									JOIN ams.t_asin asin ON asinSegDetail.asin_id = asin.id 
									JOIN ams.t_business_unit bu on asinSegType.business_unit_id = bu.id 
											
									WHERE asinSegType.business_unit_id = ' || pBusinessUnitId || ' AND
									asinSegDetail.is_active = ''Y'' AND
									asinSegDetail.is_deleted = ''N'' AND
									asinSegType.is_active = ''Y'' AND
									asinSegType.is_deleted = ''N'' AND
									asinSegValue.is_active = ''Y'' AND
									asinSegValue.is_deleted = ''N'' AND
									asin.is_active = ''Y'' AND
									asin.is_deleted = ''N'' AND
									bu.is_deleted = ''N'' AND
									asinSegType.segmentation_name = ''DEFAULT OBSOLETE ASIN SEGMENT'';
									' ;
		execute v_query_bu_asin_obsolete;

		IF (pSegmentationCount > 0) THEN
			
			SELECT REPLACE(v_query_bu_asin_sgmntd,'--pAsinObsoleteFilter',
			' AND NOT EXISTS(
			SELECT 1 from #bu_asin_obsolete obs
			WHERE vas.asinid = obs.asin_id AND vas.business_unit_id = obs.business_unit_id) ')
			INTO v_query_bu_asin_sgmntd;
		
		ELSE
			
			SELECT REPLACE(v_query_bu_asin_sgmntd_unsgmntd,'--pAsinObsoleteFilter',
			' AND NOT EXISTS(
			SELECT 1 from #bu_asin_obsolete obs
			WHERE vas.asinid = obs.asin_id AND vas.business_unit_id = obs.business_unit_id) ')
			INTO v_query_bu_asin_sgmntd_unsgmntd;
		
		END IF;
	
	RAISE INFO  'Obsolete ASIN excluded ...';
	END IF;
	
	IF (pAsinObsoleteFilter) THEN
	
		RAISE INFO 'Obsolete ASINs excluded ...';
		IF (pSegmentationCount > 0) THEN
			
			SELECT REPLACE(v_query_bu_asin_sgmntd,'--pAsinObsoleteFilter',
			' AND NOT EXISTS(
			SELECT 1 from #bu_asin_obsolete obs
			WHERE vas.asinid = obs.asin_id AND vas.business_unit_id = obs.business_unit_id) ')
			INTO v_query_bu_asin_sgmntd;
		
		ELSE
			
			SELECT REPLACE(v_query_bu_asin_sgmntd_unsgmntd,'--pAsinObsoleteFilter',
			' AND NOT EXISTS(
			SELECT 1 from #bu_asin_obsolete obs
			WHERE vas.asinid = obs.asin_id AND vas.business_unit_id = obs.business_unit_id) ')
			INTO v_query_bu_asin_sgmntd_unsgmntd;
		
		END IF;
		
	ELSE
		RAISE INFO 'Obsolete ASINs included ...'; 
	
	END IF;
		
	IF (LEN(pAsinsFilter) > 0) THEN
	
		RAISE INFO 'ASIN filter included ...';
		v_query_asin_filter:= ' AND asinid IN ( ' || pAsinsFilter || ') ';
		
		IF (pSegmentationCount > 0) THEN
		
			SELECT REPLACE(v_query_bu_asin_sgmntd,'--pAsinsFilter', v_query_asin_filter)
			INTO v_query_bu_asin_sgmntd;
		
		ELSE

			SELECT REPLACE(v_query_bu_asin_sgmntd_unsgmntd,'--pAsinsFilter', v_query_asin_filter)
			INTO v_query_bu_asin_sgmntd_unsgmntd;

		END IF;
		
	ELSE
		RAISE INFO 'ASIN filter excluded ...'; 
	
	END IF;
	
	IF (pSegmentationCount > 0) THEN
		execute v_query_bu_asin_sgmntd;
	ELSE
		execute v_query_bu_asin_sgmntd_unsgmntd;
	END IF;

	v_rr_cols = pQaCols;
	IF (LEN(pQaCols) > 0) THEN
		v_rr_cols = ',' || v_rr_cols;
	END IF;

	v_query_rr_data := '
											CREATE TABLE #temp_data_r_and_r
											AS
											SELECT';
											
	IF (NOT pIsExport) THEN
		v_query_rr_data =	v_query_rr_data || ' TOP 100';
	END IF;
											
	v_query_rr_data =	v_query_rr_data || ' CAST(r_and_r.download_date AS VARCHAR) AS download_date,
											bus.* ' || v_rr_cols || '
											
											FROM #bu_asin_seg  bus
											LEFT JOIN fw.scrape_asin_ratings_reviews_daily r_and_r ON r_and_r.asin = bus.asin AND
											bus.country_code = ''US'' AND
											CAST(r_and_r.download_date as date) BETWEEN ''' || pStartDate || ''' AND ''' || pEndDate || '''
											ORDER BY r_and_r.download_date DESC nulls last';
	
	--RAISE INFO '%',v_query_rr_data;
	EXECUTE v_query_rr_data;
/*
EXCEPTION
  WHEN OTHERS THEN
    RAISE INFO 'Exception occurred on execution of fw.sp_retrieve_qa_data';
*/
end;
$BODY$
  LANGUAGE plpgsql