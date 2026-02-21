drop view if exists ams.vw_asin_segmentation_with_unsegmented_asins;
CREATE VIEW ams.vw_asin_segmentation_with_unsegmented_asins AS 
SELECT distinct A.id asinid, C.business_unit_id, D.SEGMENTATION_LABEL, D.Segmentation_value, A.ASIN, CA.REGION AS country_code, A.ASIN_TITLE, D.Segmentation_Type_id, D.SEGMENTATION_VALUE_ID,
A.CLIENT_ACCOUNT_ID, CA.name client_account_name
FROM ams.T_ASIN A
JOIN ams.T_ASIN_DETAIL B ON B.ASIN_ID = A.ID
JOIN ams.T_BUSINESS_UNIT_CLIENT_ACCOUNT C ON C.client_account_id = A.client_account_id
join ams.T_CLIENT_ACCOUNT CA ON CA.ID=C.CLIENT_ACCOUNT_ID
JOIN (
	SELECT D.BUSINESS_UNIT_ID, F.asin_id, E.id "SEGMENTATION_VALUE_ID", D.segmentation_label, F.ASIN_SEGMENTATION_VALUE_ID,E.Segmentation_value,D.id as Segmentation_Type_id
	FROM ams.T_ASIN_SEGMENTATION_TYPE D
	JOIN ams.T_ASIN_SEGMENTATION_VALUE E ON E.ASIN_SEGMENTATION_TYPE_ID = D.ID		AND E.IS_ACTIVE='Y'	AND 	E.IS_DELETED='N'
	JOIN ams.T_ASIN_SEGMENTATION_DETAIL F ON F.ASIN_SEGMENTATION_VALUE_ID = E.ID  	AND F.IS_ACTIVE='Y'	AND 	F.IS_DELETED='N'
	)D ON D.asin_id = A.id AND D.BUSINESS_UNIT_ID = C.BUSINESS_UNIT_ID
WHERE 	A.IS_ACTIVE='Y'
AND 	A.IS_DELETED='N'
--AND C.business_unit_id = 16
UNION ALL
SELECT distinct A_1.id asinid, buca.business_unit_id, D_2.SEGMENTATION_LABEL, D_2.Segmentation_value, A_1.ASIN, CA.REGION AS country_code, A_1.ASIN_TITLE, D_2.Segmentation_Type_id, D_2.SEGMENTATION_VALUE_ID,
A_1.CLIENT_ACCOUNT_ID, CA.name client_account_name
		FROM 	ams.T_ASIN A_1
		JOIN	ams.T_ASIN_DETAIL B_1 ON B_1.ASIN_ID = A_1.ID
		JOIN	ams.T_CLIENT_ACCOUNT CA ON CA.ID=A_1.CLIENT_ACCOUNT_ID
		JOIN 	ams.T_BUSINESS_UNIT_CLIENT_ACCOUNT BUCA ON BUCA.client_account_id=A_1.CLIENT_ACCOUNT_ID
		LEFT JOIN (
					SELECT  DISTINCT F.asin_id,D.BUSINESS_UNIT_ID,E.id "SEGMENTATION_VALUE_ID",D.SEGMENTATION_LABEL,E.Segmentation_value,D.id as Segmentation_Type_id
					FROM ams.T_ASIN_SEGMENTATION_TYPE D
					JOIN ams.T_ASIN_SEGMENTATION_VALUE E ON E.ASIN_SEGMENTATION_TYPE_ID = D.ID		AND E.IS_ACTIVE='Y'	AND 	E.IS_DELETED='N'
					JOIN ams.T_ASIN_SEGMENTATION_DETAIL F ON F.ASIN_SEGMENTATION_VALUE_ID = E.ID    AND F.IS_ACTIVE='Y'	AND 	F.IS_DELETED='N'
		    ) AS D_2  ON D_2.ASIN_ID=A_1.ID 
		WHERE 	A_1.IS_ACTIVE='Y'
		AND 	A_1.IS_DELETED='N'
		AND 	D_2.ASIN_ID IS NULL
		--AND BUCA.business_unit_id = 16;
with no schema binding;

