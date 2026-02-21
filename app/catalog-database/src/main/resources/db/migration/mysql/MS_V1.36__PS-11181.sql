DELETE FROM T_DAAS_DATA_TYPE_FIELD
where T_DAAS_DATATYPES_ID = (SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly' AND Name = 'Subcategory' AND DB_COLUMN_NAME = 'filasubcategory')
AND Name = 'Subcategory' AND DB_COLUMN_NAME = 'filasubcategory';

insert into T_DAAS_DATA_TYPE_FIELD(T_DAAS_DATATYPES_ID, Name, DB_COLUMN_NAME, DB_COLUMN_TYPE, PLATFORM, DESCRIPTION, FILTERABLE, REQUIRED, IS_ACTIVE)
VALUES((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Subcategory', 'filasubcategory', 'varchar(150)', 'Amazon', 'Subcategory assigned from Flywheel ASIN Segementation', 1, 1, 1)
;
