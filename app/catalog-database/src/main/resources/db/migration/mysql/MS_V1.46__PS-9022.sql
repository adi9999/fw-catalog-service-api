DROP TABLE IF EXISTS T_CASE_TYPE_INPUT_FIELDS_MAPPING;
CREATE TABLE `T_CASE_TYPE_INPUT_FIELDS_MAPPING` (
  `ID` bigint(20) NOT NULL AUTO_INCREMENT,
  `UNIQUE_IDENTIFIER` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `DEFAULT_VC_TEXT` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ELEMENT_TYPE` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `EXTRACT_BY` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`ID`),
  UNIQUE KEY `ID_UNIQUE` (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO T_CASE_TYPE_INPUT_FIELDS_MAPPING (DEFAULT_VC_TEXT,UNIQUE_IDENTIFIER,ELEMENT_TYPE,EXTRACT_BY)
VALUES ('Subject (required)','subject','input','id'),
       ('Describe your issue (required)','details','textarea','id'),
       ('Child ASIN (required)','child_ASIN_req','input','id'),
       ('Product title','title_opt','input','id'),
       ('UPC/GTIN/EAN (required)','UPC_GTIN_EAN_req','input','id'),
       ('ASIN (required)','ASIN_req','input','id'),
       ('ASIN','Enter one or more ASINs separated by commas','input','placeholder'),
       ('Duplicate ASIN (required)','Dupe_ASIN_req','input','id'),
       ('Duplicate product title (required)','Dupe_title_req','input','id'),
       ('Merge form (required)','merge_form_req','input','id'),
       ('Task ID (optional)','task_id_opt','input','id'),
       ('New model number (optional)','New_model_number_opt','input','id'),
       ('PO number (required)','po_number_req','input','id');
       