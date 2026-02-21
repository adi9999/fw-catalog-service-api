delete from T_DAAS_DATA_TYPE_FIELD WHERE T_DAAS_DATATYPES_ID = 32 AND NAME = 'Units' AND DB_COLUMN_NAME = 'units' AND DESCRIPTION = 'Units';

update T_DAAS_DATA_TYPE_FIELD
set NAME = 'Forecasted Units', DB_COLUMN_NAME = 'forecasted_units', DESCRIPTION = 'Forecasted Units'
WHERE T_DAAS_DATATYPES_ID = 32 AND NAME = 'Combined Units' AND DB_COLUMN_NAME = 'combined_units' AND DESCRIPTION = 'Combined Units'
;