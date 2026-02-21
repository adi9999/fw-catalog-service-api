CREATE TABLE `T_ASIN_DASHBOARD_COLUMN` (
  `ID` BIGINT NOT NULL AUTO_INCREMENT,
  `VALUE` VARCHAR(150) NULL,
  `LABEL` VARCHAR(150) NULL,
  `CREATED_ON` DATETIME NULL,
  `CREATED_BY` BIGINT NULL,
  `MODIFIED_ON` DATETIME NULL,
  `MODIFIED_BY` BIGINT NULL,
  PRIMARY KEY (`ID`));

  
INSERT INTO `T_ASIN_DASHBOARD_COLUMN` (ID, VALUE, LABEL, CREATED_ON, CREATED_BY, MODIFIED_ON, MODIFIED_BY)
VALUES
(0,'pcogs','Shipped COGS',NOW(),1111,NULL,NULL),
(0,'shippedunits','Shipped Units',NOW(),1111,NULL,NULL),
(0,'orderedrevenue','Ordered Revenue',NOW(),1111,NULL,NULL),
(0,'instock_percentage','In stock',NOW(),1111,NULL,NULL),
(0,'lbb','LBB',NOW(),1111,NULL,NULL),
(0,'buy_box_owner','Buy Box Owner',NOW(),1111,NULL,NULL),
(0,'rep_oos','Rep Code',NOW(),1111,NULL,NULL),
(0,'amazon_price','Amazon Price',NOW(),1111,NULL,NULL),
(0,'consumeravailability','Consumer Availability',NOW(),1111,NULL,NULL),
(0,'product_group','BSR Category',NOW(),1111,NULL,NULL),
(0,'product_group_rank','Rank',NOW(),1111,NULL,NULL),
(0,'prime_flag','Prime Flag',NOW(),1111,NULL,NULL),
(0,'unitsinstock','Units in Stock',NOW(),1111,NULL,NULL),
(0,'newer_version_asin','NEVA ASIN',NOW(),1111,NULL,NULL),
(0,'comment','Latest Comment',NOW(),1111,NULL,NULL)