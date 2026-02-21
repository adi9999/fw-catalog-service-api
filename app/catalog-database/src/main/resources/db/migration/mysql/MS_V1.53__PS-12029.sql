DELETE FROM T_CASE_TYPE
WHERE ID in (83, 86);

UPDATE T_CASE_TYPE
SET LOCATION = 'Manage My Catalog > Variation - Twister'
WHERE ID = 85;

UPDATE T_CASE_TYPE
SET TYPE = 'ASIN in "Sourcing" Reporting that need to be in "Manufacturing" as well -- Brand Analytics',
LOCATION = 'Reports - Amazon Retail Analytics > Brand Analytics - Troubleshooting'
WHERE ID = 77;

UPDATE T_CASE_TYPE
SET LOCATION = 'Purchase Order Management > Item correction (title, UPC, model #, etc.)'
WHERE ID = 84;