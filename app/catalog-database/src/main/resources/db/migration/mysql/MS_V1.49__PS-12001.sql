delimiter $$

insert into T_CASE_GROUP(`GROUP`, IS_ACTIVE)
VALUES('Automated Cases', 'Y');$$


INSERT INTO T_CASE_TYPE(CASE_GROUP_ID, `TYPE`, LOCATION, LANGUAGE, SINGLE_PRODUCT_ONLY, IS_ACTIVE)
VALUES((select ID from T_CASE_GROUP WHERE `GROUP` = 'Automated Cases'), 'Automatic Submission - Variation Violation', 'Manage My Catalog > Variation - Twister', 'Our Retail ASIN has been incorrectly variated with 3rd Party Seller ASINs and SHOULD NOT BE. These ASINs continue to latch onto our offerings and provide a poor customer experience. We have submitted SEVERAL RBS Cases in VC and the 3Ps seem to come back after an hour of RBS executing the fix. Please Re-instate the following Variation of ASINs [Product Details:Variated ASIN] + Product Details: Current selected ASIN]. Please see this case to completion and confirm that the changes will be maintained.Variation needed is by [Product Details: Variation Style] on the following ASINs [Product Details:Variated ASIN] + [Product Details:Current selected ASIN]', 'Yes', 'Y');$$


