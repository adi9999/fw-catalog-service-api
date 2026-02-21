alter table T_PRODUCT_DETAILS
add PREPARATION_TYPE varchar(50) default 'None';

alter table T_PRODUCT_DETAILS
drop column SIOC_APPROVED;


alter table T_PRODUCT_DETAILS_ASIN_LOGS
add PREPARATION_TYPE varchar(50) default 'None';

alter table T_PRODUCT_DETAILS_ASIN_LOGS
drop column SIOC_APPROVED;