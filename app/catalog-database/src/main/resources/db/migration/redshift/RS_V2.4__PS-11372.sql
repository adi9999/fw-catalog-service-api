drop view if exists ams.vw_asin_segmentation;
 CREATE VIEW ams.vw_asin_segmentation AS 
   SELECT i.id AS business_unit_id, i.name AS business_unit, a.segmentation_label, a.id AS segmentation_type_id, b.segmentation_value, b.id AS segmentation_value_id, d.asin, h.code AS country_code, c.asin_id AS asinId
   FROM ams.t_asin_segmentation_type a
   JOIN ams.t_asin_segmentation_value b ON b.asin_segmentation_type_id = a.id AND a.is_deleted::text = 'N'::character varying::text AND b.is_deleted::text = 'N'::character varying::text AND a.is_active::text = 'Y'::character varying::text AND b.is_active::text = 'Y'::character varying::text
   JOIN ams.t_asin_segmentation_detail c ON c.asin_segmentation_value_id = b.id AND c.is_deleted::text = 'N'::character varying::text AND c.is_active::text = 'Y'::character varying::text
   JOIN ams.t_asin d ON c.asin_id = d.id AND d.is_active = 'Y'::bpchar AND d.is_deleted = 'N'::bpchar
   JOIN ams.t_client_account e ON e.id = d.client_account_id AND e.is_active::text = 'Y'::character varying::text
   JOIN ams.t_client_country g ON g.id = e.client_country_id AND g.is_deleted::text = 'N'::character varying::text
   JOIN ams.t_country h ON h.id = g.country_id AND h.is_active::text = 'Y'::character varying::text AND h.is_deleted::text = 'N'::character varying::text
   JOIN ams.t_business_unit i ON i.id = a.business_unit_id AND i.is_deleted::text = 'N'::character varying::text
  with no schema binding;