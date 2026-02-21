DELETE FROM T_DAAS_DATA_TYPE_FIELD
where T_DAAS_DATATYPES_ID = (SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly');

insert into T_DAAS_DATA_TYPE_FIELD(T_DAAS_DATATYPES_ID, Name, DB_COLUMN_NAME, DB_COLUMN_TYPE, PLATFORM, DESCRIPTION, FILTERABLE, REQUIRED, IS_ACTIVE)
VALUES((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Include Obsolete ASINs', 'obsolete_asin', 'boolean', 'Amazon', 'TRUE if asin is obsolete (FALSE if not)', 1, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Priority ASINs Only', 'priority_asin', 'boolean', 'Amazon', 'TRUE if asin is priority (FALSE if not)', 1, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Manufacturer', 'manufacturer_name', 'varchar(10)', 'Amazon' ,'Manufacturer Name', 1, 1, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Category', 'filacategory', 'varchar(150)', 'Amazon', 'Category assigned from Flywheel ASIN Segementation', 1, 1, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Segment', 'filasegment', 'varchar(150)', 'Amazon', 'Segment assigned from Flywheel ASIN Segementation', 1, 1, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Brand', 'filabrand', 'varchar(150)', 'Amazon', 'Brand assigned from Flywheel ASIN Segementation', 1, 1, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Business Unit bk', 'businessunit_bk', 'integer', 'Amazon', '', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Business Unit Name', 'businessunitname', 'varchar(100)', 'Amazon', 'Business Unit ASIN is associated to', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'ASIN', 'asin_bk', 'varchar(10)', 'Amazon', 'ASIN as shown on site', 1, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Client Account bk', 'clientaccount_bk', 'integer', 'Amazon', 'Client Account Id', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Client Account name', 'clientaccountname', 'varchar(255)', 'Amazon', 'Client Account ASIN is associated to', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Country Region', 'countryregion', 'varchar(50)', 'Amazon', 'Country that ASIN is associated to within ASIN segmentation', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Start Date', 'start_date', 'timestamp', 'Amazon', 'Start date of interval associated with product sales', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'End Date', 'end_date', 'timestamp', 'Amazon', 'Last day associated with the interval of sales', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Title', 'title', 'varchar(100)', 'Amazon', 'Title of Product given from ARA Reporting', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Product Group', 'product_group', 'char(32)', 'Amazon', 'Product Group', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Units', 'units', 'numeric(18,5)', 'Amazon', 'Units', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Shipped COGS', 'shippedcogs', 'numeric(18,5)', 'Amazon', 'Amount of Shipped COGS associated with an ASIN', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Rep OOS', 'rep_oos', 'numeric(18,5)', 'Amazon', 'Percantage of the time period selected provided for that ASIN from Vendor Central ARAP Reporting in which the ASIN was Out of Stock', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'ASP', 'asp', 'numeric(18,5)', 'Amazon', 'Average Selling Price', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Original Units', 'orig_units', 'numeric(18,5)', 'Amazon', 'Original Units', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Model Name', 'model_name', 'varchar(50)', 'Amazon', 'Model Name', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Percentage Error', 'percent_error', 'varchar(25)', 'Amazon', 'Percentage Error', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Data Type', 'data_type', 'varchar(25)', 'Amazon', 'Data Type', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Comment', 'comment', 'varchar(1000)', 'Amazon', 'Comment', 0, 0, 1),
((SELECT ID FROM T_DAAS_DATA_TYPES WHERE Name = 'Asin Forecasting Monthly'), 'Combined Units', 'combined_units', 'integer', 'Amazon', 'Combined Units', 0, 0, 1)
;