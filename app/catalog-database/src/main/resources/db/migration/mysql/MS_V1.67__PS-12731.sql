DELETE FROM T_DAAS_DATA_TYPE_FIELD
where T_DAAS_DATATYPES_ID = (SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly')
AND Name = 'Distributor View' AND DB_COLUMN_NAME = 'distributorview';

insert into T_DAAS_DATA_TYPE_FIELD(T_DAAS_DATATYPES_ID, Name, DB_COLUMN_NAME, DB_COLUMN_TYPE, PLATFORM, DESCRIPTION, FILTERABLE, REQUIRED, IS_ACTIVE)
VALUES((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Distributor View', 'distributorview', 'varchar(50)', 'Amazon', 'Distributor View', 1, 1, 1)
;
