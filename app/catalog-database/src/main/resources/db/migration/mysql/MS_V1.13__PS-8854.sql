INSERT INTO T_MODULE (NAME, MODULE_TYPE_ID, IS_ACTIVE, IS_DELETED) VALUES
    ('Create Case', (SELECT ID FROM T_MODULE_TYPE WHERE NAME = 'Retail'), 'Y', 'N');


DROP TABLE IF EXISTS `T_CASE_TYPE_INPUT_FIELDS`;
DROP TABLE IF EXISTS `T_CASE_TYPE`;
DROP TABLE IF EXISTS `T_CASE_GROUP`;

CREATE TABLE `T_CASE_GROUP` (
  `ID` BIGINT NOT NULL AUTO_INCREMENT,
  `GROUP` VARCHAR(255) NULL,
  `IS_ACTIVE` CHAR(1) NULL,
  `CREATED_ON` DATETIME NULL,
  `CREATED_BY` BIGINT NULL,
  `MODIFIED_ON` DATETIME NULL,
  `MODIFIED_BY` BIGINT NULL,
  PRIMARY KEY (`ID`));
  
  
CREATE TABLE `T_CASE_TYPE` (
  `ID` BIGINT NOT NULL AUTO_INCREMENT,
  `CASE_GROUP_ID` BIGINT NULL,
  `TYPE` VARCHAR(450) NULL,
  `LOCATION` VARCHAR(450) NULL,
  `LANGUAGE` VARCHAR(2000) NULL,
  `SINGLE_PRODUCT_ONLY` VARCHAR(30) NULL,
  `IS_ACTIVE` CHAR(1) NULL,
  `CREATED_ON` DATETIME NULL,
  `CREATED_BY` BIGINT NULL,
  `MODIFIED_ON` DATETIME NULL,
  `MODIFIED_BY` BIGINT NULL,
  PRIMARY KEY (`ID`),
  INDEX `FK_CASE_TYPE_TO_CASE_GROUP_idx` (`CASE_GROUP_ID` ASC),
  CONSTRAINT `FK_CASE_TYPE_TO_CASE_GROUP`
    FOREIGN KEY (`CASE_GROUP_ID`)
    REFERENCES `T_CASE_GROUP` (`ID`)
    ON DELETE CASCADE
    ON UPDATE CASCADE);
	
CREATE TABLE `T_CASE_TYPE_INPUT_FIELDS` (
  `ID` BIGINT NOT NULL AUTO_INCREMENT,
  `CASE_TYPE_ID` BIGINT NULL,
  `LABEL` VARCHAR(255) NULL,
  `IS_ACTIVE` CHAR(1) NULL,
  `CREATED_ON` DATETIME NULL,
  `CREATED_BY` BIGINT NULL,
  `MODIFIED_ON` DATETIME NULL,
  `MODIFIED_BY` BIGINT NULL,
  PRIMARY KEY (`ID`),
  INDEX `FK_CASE_TYPE_INPUT_FIELDS_TO_CASE_TYPE_idx` (`CASE_TYPE_ID` ASC),
  CONSTRAINT `FK_CASE_TYPE_INPUT_FIELDS_TO_CASE_TYPE`
    FOREIGN KEY (`CASE_TYPE_ID`)
    REFERENCES `T_CASE_TYPE` (`ID`)
    ON DELETE CASCADE
    ON UPDATE CASCADE);

INSERT INTO `T_CASE_GROUP`
(`ID`,`GROUP`, `IS_ACTIVE`, `CREATED_ON`, `CREATED_BY`, `MODIFIED_ON`, `MODIFIED_BY`)
VALUES
(1, 'Availability', 'Y', NOW(), 0, NULL, NULL),
(2, 'Content', 'Y', NOW(), 0, NULL, NULL),
(3, 'Placement', 'Y', NOW(), 0, NULL, NULL),
(4, 'Price', 'Y', NOW(), 0, NULL, NULL),
(5, 'Promotion', 'Y', NOW(), 0, NULL, NULL),
(6, 'Export', 'Y', NOW(), 0, NULL, NULL),
(7, 'New Item Setup', 'Y', NOW(), 0, NULL, NULL),
(8, 'Other', 'Y', NOW(), 0, NULL, NULL);


INSERT INTO `T_CASE_TYPE`
(`ID`, `CASE_GROUP_ID`, `TYPE`, `LOCATION`, `LANGUAGE`, `SINGLE_PRODUCT_ONLY`, `IS_ACTIVE`, `CREATED_ON`, `CREATED_BY`, `MODIFIED_ON`, `MODIFIED_BY`)
VALUES
(1, 1, 'ASIN has an Andon Cord', 'Manage My Catalog > Availability Change', 'The ASIN(s) below currently have an Andon Cord making them unavailable on site. Could you please let us know why an Andon Cord has been pulled and what we need to do to immediately resolve the issue? We kindly appreciate you expediting this URGENT request. \n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(2, 1, 'ASIN has Lost the Buy Box (LBB)', 'Manage My Catalog > Buy Box', 'Could you reinstate the buy box for the ASIN(s) listed below? We should own the buy box for this ASIN and currently we do not. Thank you, kindly.\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(3, 1, 'ASIN has NO Buy Box Offers at all', 'Manage My Catalog > Buy Box', 'Could you reinstate the buy box for the ASIN(s) listed below? We should own the buy box for this ASIN and currently we do not. Thank you, kindly.\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(4, 1, 'ASIN Inventory is displaying \'Limited Stock\' in BB', 'Manage My Catalog > Buy Box', 'The ASIN(s) below are currently displaying \'Limited Stock\'. Could you please let us know why it is displaying \'Limited Stock\' and explain what we need to do in order to IMMEDIATELY resolve this issue?\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(5, 1, 'ASIN is currently displaying \'Add-On\' Status in BB', 'Manage My Catalog > Buy Box', 'The ASIN(s) below are currently displaying as \'Add-On\'. Could you please let us know WHY it is \'Add-On\' AND immediately REMOVE that restriction?\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(6, 1, 'ASIN is currently displaying \'Delayed Fulfillment\' AND \'Add-On\' Status in BB', 'Manage My Catalog > Buy Box', 'The ASIN(s) below are currently displaying as an \'Add-On\' with \'Delayed Fulfillment\'. Could you please let us know why it is considered \'Add-On\', immediately REMOVE that restriction, and explain what we need to do to resolve the \'Delayed Fulfillment\' issue?\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(7, 1, 'ASIN is currently displaying \'Delayed Fulfillment\' in BB', 'Manage My Catalog > Buy Box', 'The ASIN(s) below are currently displaying \'Delayed Fulfillment\'. Could you please let us know why it is displaying \'Delayed Fulfillment\' and explain what we need to do to IMMEDIATELY resolve this issue?\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(8, 1, 'ASIN is currently displaying \'Limited Availability\' AND \'Add-On\' Status in BB', 'Manage My Catalog > Buy Box', 'The ASIN(s) below are currently displaying as an \'Add-On\' with \'Limited Stock\'. Could you please let us know why it is considered \'Add-On\', immediately REMOVE that restriction, and explain what we need to do in order to resolve the \'Limited Stock\' issue?\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(9, 1, 'ASIN is currently displaying \'Not Released Yet\' in BB', 'Manage My Catalog > Buy Box', 'The ASIN(s) below are currently displaying \'Not Released Yet\'. Could you please let us know why it is displaying \'Not Released Yet\' and explain what we need to do to IMMEDIATELY resolve this issue?\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(10,1, 'ASIN is currently displaying \'Prime Exclusive\' in BB', 'Manage My Catalog > Buy Box', 'The ASIN(s) below are currently displaying as \'Prime Exclusive\'. Could you please let us know WHY it is \'Prime Exclusive\' AND immediately REMOVE that restriction?\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(11, 1, 'ASIN is OOS - Out of Stock', 'Manage My Catalog > Availability Change', 'The ASIN(s) below are currently showing as Out Of Stock. Could you please ensure there are no issues or exceptions preventing this ASIN from being ordered by Amazon? Thank you, kindly.\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(12, 1, 'ASIN is Redirecting', 'Manage My Catalog > Availability Change', 'The ASIN(s) below are currently being redirected to another ASIN. Can you let us know why this is happening and assist us to IMMEDIATELY correct it?\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(13, 1, 'ASIN lands on a 404 (Dogs of Amazon) Page', 'Manage My Catalog > Availability Change', 'The ASIN(s) below are currently redirecting to a "Dogs of Amazon" Page. Could you please let us know why this is happening and what we need to do in order to IMMEDIATELY resolve the issue? Thank you, kindly.\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(14, 1, 'ASIN only has 3P Offers in the Buy Box', 'Manage My Catalog > Buy Box', 'Could you reinstate the buy box for the ASIN(s) listed below? We should own the buy box for this ASIN and currently we do not. Thank you, kindly.\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),

(15, 2, 'Add 1 or more Bullet Feature(s)', 'Manage My Catalog > Item Detail Edit', 'Could you please update the bullets for the ASINs in the attached document? This is important as we want the bullets to reflect the item properly and provide the best customer service possible. An attempt was made to perform the update using the self-service tools in vendor central, however the update would not flow through properly.\n\nLet me know if you have any questions. \nThank you so much!', 'No', 'Y', NOW(), 0, NULL, NULL),
(16, 2, 'Add Description(s)', 'Manage My Catalog > Item Detail Edit', 'Could you please update the product descriptions for the ASINs in the attached document? This is important as we want the description to reflect the item properly and provide the best customer service possible.  An attempt was made to perform the update using the self-service tools in vendor central, however the update would not flow through properly.\n\nLet me know if you have any questions. \nThank you so much!', 'No', 'Y', NOW(), 0, NULL, NULL),
(17, 2, 'Aggregate ratings and reviews', 'Manage My Catalog > Customer reviews related queries', 'Please ensure these reviews aggregate for the following parent ASINs:\n\n[INSERT PARENT ASIN]\n\nThe reviews are currently separated by Child ASIN, and should be aggregated together by Parent ASIN.\n\nPlease do not close this case out until you have completed this task, and please send me proof of your success for our records. Thanks for all of your help with this request!', '', 'Y', NOW(), 0, NULL, NULL),
(18, 2, 'Brand By-Line Change', 'Manage My Catalog > Item Detail Edit', 'Could you kindly update the Brand By-Line on the list of ASINs below? I\'ve included a screenshot of what, specifically, I\'m, requesting to be updated. The Brand By-Line has a box with an arrow pointing to it. Thank you.\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(19, 2, 'Case Pack Update', 'Manage My Catalog > Item Detail Edit', 'Could you kindly update the Case Pack for the ASINs within the attached Case Pack Change Request? Thank you.', 'No', 'Y', NOW(), 0, NULL, NULL),
(20, 2, 'Change / Update Ingredients', 'Manage My Catalog > Item Detail Edit', 'Could you kindly update the INGREDIENTS for the following ASIN(s) as indicated below:\n\n[INSERT ASIN(s)]\nUpdate INGREDIENTS to: [INSERT UPDATED INGREDIENTS]\n\nThank you', '', 'Y', NOW(), 0, NULL, NULL),
(21, 2, 'Change / Update Title', 'Manage My Catalog > Item Title Edit', 'Could you kindly update the PRODUCT TITLE for the following ASIN(s) as indicated below:\n\n[INSERT ASIN(s)]\nUpdate PRODUCT TITLE to: [INSERT UPDATED TITLE]\n\nThank you', '', 'Y', NOW(), 0, NULL, NULL),
(22, 2, 'Inquiry regarding Rejection Status of A+ Content', 'Manage My Catalog > A+ Content', 'Could you please explain to me why the A+ Content for ASIN [INSERT ASIN(s)] was REJECTED and what needs to be done in order for it to be APPROVED and Published on site. Thank you.', '', 'Y', NOW(), 0, NULL, NULL),
(23, 2, 'Merge of Duplicate ASINs', 'Manage My Catalog > Duplicates', 'Could you kindly merge ASIN [INSERT ASIN TO BE MERGED] into ASIN [INSERT ASIN TO KEEP] as ASIN [INSERT ASIN TO BE MERGED] is a duplicate ASIN — Be sure to RETAIN ASIN [INSERT ASIN TO KEEP]. If necessary to do so, please perform deprecation. Thank you.', 'Yes', 'Y', NOW(), 0, NULL, NULL),
(24, 2, 'MSDS/HazMat Issue(s)', 'Manage My Catalog > MSDS/Supplemental Hazmat Information', 'There appears to be a HazMat Issue with the ASIN(s) Listed below:\n[INSERT ASIN(s)]\n\nCould you, kindly, inform me what the issue is specifically and what needs to be done in order to resolve the issue. Thank you', '', 'Y', NOW(), 0, NULL, NULL),
(25, 2, 'MSDS/Hazmat Upload', 'Product Compliance > SDS and Exemption Sheets Submissions', 'A hazmat flag has incorrectly been applied to the ASIN(s) listed below:\n[INSERT ASIN(s)]\n\nAttached you\'ll find the SDS sheet(s) for the respective ASIN(s). \n\nPlease confirm that you have received this and that it removes the hazmat flag from the relevant ASIN(s).', '', 'Y', NOW(), 0, NULL, NULL),
(26, 2, 'Removal of A+ Content from ASIN(s)', 'Manage My Catalog > A+ Content', 'Could you kindly remove the A+ Content for ASIN [INSERT ASIN(s)] from the Product Detail Page immediately? We tried to use the Self-Service tool and remove the A+ Content via that method, however it isn\'t working properly.  Thank you for your assistance with this issue.', '', 'Y', NOW(), 0, NULL, NULL),
(27, 2, 'Remove 1 or more Bullet Feature(s)', 'Manage My Catalog > Item Detail Edit', 'Hello, could you kindly remove Bullet Feature(s) [INSERT BF #(s) YOU WANT REMOVED - EXAMPLE 1 & 3] from the below ASIN(s)? We attempted to use the self-service tool to perform the update, however we were unable to update properly via that method.\n\n[INSERT ASIN(s)]\n\nThank you very much.','', 'Y', NOW(), 0, NULL, NULL),
(28, 2, 'Remove Description(s)', 'Manage My Catalog > Item Detail Edit', 'Please remove the Product Description from the ASIN(s) listed below. An attempt was made to use the self-service too, however it wouldn\'t update properly.                              \n\n[INSERT ASIN(s)]\n\nThank you.', '', 'Y', NOW(), 0, NULL, NULL),
(29, 2, 'Request a GIM (ASIN Data) Export', 'Manage My Catalog > Item Detail Edit', 'Could you kindly provide a GIM Data Export for the ASIN(s) listed below:\n\n[INSERT ASIN(s)]\n\nThank you', '', 'Y', NOW(), 0, NULL, NULL),
(30, 2, 'Request BHKs for ASIN(s)', 'Manage My Catalog > Item Detail Edit', 'Could you kindly provide an export of the Browse Hidden Keywords and Subject Keywords for the ASINs listed below:\n\n[INSERT ASIN(s)]\n\nThank you.', '', 'Y', NOW(), 0, NULL, NULL),
(31, 2, 'Submit new BHKs for ASIN(s)', 'Manage My Catalog > Item Detail Edit', 'Could you please update the Hidden Keywords for the ASINs in the attached document? \n\nLet me know if you have any questions. \nThank you so much! ', 'No', 'Y', NOW(), 0, NULL, NULL),
(32, 2, 'Update 1 or more Bullet Feature(s)', 'Manage My Catalog > Item Detail Edit', 'Could you please update the bullet features for the ASINs in the attached document? This is important as we want the bullets to reflect the item properly and provide the best customer service possible.  An attempt was made to perform the update using the self-service tools in vendor central, however the update would not flow through properly.\n\nLet me know if you have any questions. \nThank you so much!', 'No', 'Y', NOW(), 0, NULL, NULL),
(33, 2, 'Update Description(s)', 'Manage My Catalog > Item Detail Edit', 'Could you please update the product descriptions for the ASINs in the attached document? This is important as we want the description to reflect the item properly and provide the best customer service possible.  An attempt was made to perform the update using the self-service tools in vendor central, however the update would not flow through properly.\n\nLet me know if you have any questions. \nThank you so much!', 'No', 'Y', NOW(), 0, NULL, NULL),
(34, 2, 'Update GTIN', 'Manage My Catalog > Item Detail Edit', 'Kindly update the following field for the ASIN(s) as requested in the attached spreadsheet:\n\nGTIN.Value\n\nAs proof that this is our product, please see our website located here:\n[INSERT WEBSITE LINK TO PRODUCT]\n\nAdditionally, I\'ve provided a screenshot of our GS1 Certificate for this product.\n[ATTACH SCREENSHOT FROM GS1 WEBSITE]\n\nThank you', 'No', 'Y', NOW(), 0, NULL, NULL),
(35, 2, 'Update Model Number', 'Manage My Catalog > Item Detail Edit', 'Kindly update the following field for the ASIN(s) as requested in the attached spreadsheet:\nModel_Number.Value\nThank you', 'No', 'Y', NOW(), 0, NULL, NULL),
(36, 2, 'Update Item Package Dimensions', 'Manage My Catalog > Item Detail Edit', 'Could you kindly update the ITEM PACKAGE DIMENSIONS for the ASIN indicated below. An attempt was made to update this via the self-service tool in vendor central but we were unable to complete it. Thank you.\n\nASIN: [INSERT ASIN(s)]\nITEM PACKAGE HEIGHT: [INSERT ITEM PACKAGE HEIGHT]\nITEM PACKAGE LENGTH: [INSERT ITEM PACKAGE LENGTH]\nITEM PACKAGE WIDTH: [INSERT ITEM PACKAGE WIDTH]\nITEM PACKAGE WEIGHT: [INSERT ITEM PACKAGE WEIGHT]', 'Yes', 'Y', NOW(), 0, NULL, NULL),
(37, 2, 'Update Item Dimensions', 'Manage My Catalog > Item Detail Edit', 'Could you kindly update the ITEM DIMENSIONS for the ASIN indicated below. An attempt was made to update this via the self-service tool in vendor central but we were unable to complete it. Thank you.\n\nASIN: [INSERT ASIN(s)]\nITEM HEIGHT: [INSERT ITEM HEIGHT]\nITEM LENGTH: [INSERT ITEM LENGTH]\nITEM WIDTH: [INSERT ITEM WIDTH]\nITEM WEIGHT: [INSERT ITEM WEIGHT]', 'Yes', 'Y', NOW(), 0, NULL, NULL),
(38, 2, 'Update UPC', 'Manage My Catalog > Item Detail Edit', 'Kindly update the following field for the ASIN(s) as requested in the attached spreadsheet:\nUPC.Value\nThank you', 'No', 'Y', NOW(), 0, NULL, NULL),
(39, 2, 'Update Part Number', 'Manage My Catalog > Item Detail Edit', 'Kindly update the following field for the ASIN(s) as requested in the attached spreadsheet:\nPart_Number.Value\nThank you', 'No', 'Y', NOW(), 0, NULL, NULL),
(41, 2, 'Add an ASIN / multiple ASIN(s) to a variation', 'Manage My Catalog > Variation - Twister', 'Could you kindly ADD the ASIN(s) below to the EXISTING VARIATION located here: [INSERT LINK TO VARIATION]. Please use the variant name(s) EXACTLY AS PROVIDED. Thank you.\n\nASIN: [INSERT ASIN TO BE ADDED]    \nVariant Name: [INSERT VARIANT NAME]   ', '', 'Y', NOW(), 0, NULL, NULL),
(42, 2, 'Break a Variation', 'Manage My Catalog > Variation - Twister', 'Could you completely BREAK the variation located here: [INSERT LINK TO VARIATION]. Please ensure all ASINs are stand-alone AND none of them contain a parent ASIN. Thank you.', 'No', 'Y', NOW(), 0, NULL, NULL),
(43, 2, 'Create a NEW Variation', 'Manage My Catalog > Variation - Twister', 'Could you kindly create a NEW Variation per the attached Variation Request Form? Please use the Variant Names EXACTLY as provided. Thank you.', 'No', 'Y', NOW(), 0, NULL, NULL),
(44, 2, 'Remove an ASIN / multiple ASIN(s) from a variation', 'Manage My Catalog > Variation - Twister', 'Could you kindly remove the ASIN(s) below from the variation they’re currently in:  \n\n[INSERT ASIN(s)]. \n\nPlease ensure the above ASIN is stand-alone and that they do not contain a parent ASIN. Thank you.', '', 'Y', NOW(), 0, NULL, NULL),
(45, 2, 'Update a tile name (variant name) for a variation', 'Manage My Catalog > Variation - Twister', 'Could you kindly update the Variant Name for the following ASIN(s) as requested below:\n\n[INSERT ASIN(s)]\nUpdate Variant Name from: [INSERT CURRENT VARIANT NAME]\nTo: [INSERT UPDATED VARIANT NAME]\n\nThank you.', '', 'Y', NOW(), 0, NULL, NULL),
(46, 2, 'Remove all Bullet Features Except the First', 'Manage My Catalog > Item Detail Edit', 'Could you kindly remove ALL BULLET FEATURES from the ASIN(s) below EXCEPT the FIRST Bullet Feature?  An attempt was made to perform the update using the self-service tools in vendor central, however the update would not flow through properly. Thank you for your assistance with this.\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(47, 2, 'Remove all Images Except the MAIN Image', 'Manage My Catalog > Item Detail Edit', 'Could you kindly remove ALL IMAGES from the ASIN(s) below EXCEPT the MAIN Image? Thank you for your assistance with this.\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(48, 2, 'Inquiry regarding Video Upload Status', 'Images and Video > Video Upload Issues', 'Could you kindly provide a status update on the Video uploaded for ASIN(s) [INSERT ASIN(s)]\n\nThe Video was uploaded via the Self-Serve Video Upload tool in Vendor Central - and can be accessed via this Vendor Central Link:\n\n[INSERT UPLOAD LINK FOR VIDEO]\n\nThank you', '', 'Y', NOW(), 0, NULL, NULL),
(49, 2, 'Inquiry regarding Video Upload Rejection', 'Images and Video > Video Upload Issues', 'We attempted to upload a video via the self-service tool in Vendor Central for ASIN [INSERT ASIN(s)]. Unfortunately, the video was REJECTED. Can you please clarify WHY the video for this ASIN was rejected and NOT uploaded? Thank you, kindly.', '', 'Y', NOW(), 0, NULL, NULL),
(50, 2, 'Removal of Image(s)', 'Images and Video > Request Image Removal', 'Could you kindly remove the images with red boxes around them in the attached screenshot? Thank you for your immediate assistance on this.', '', 'Y', NOW(), 0, NULL, NULL),
(51, 2, 'Removal of Video from PDP', 'Images and Video > Request Video Removal', 'Could you kindly remove all VIDEOS from the ASIN(s) listed below:\n\n[INSERT ASIN(s)]\n\nThank you for your immediate assistance on this.', '', 'Y', NOW(), 0, NULL, NULL),
(52, 2, 'Removing an incorrect pack callout overlay from a MAIN image', 'Images and Video > Image Upload Issues', 'Could you kindly REMOVE the \'PACK\' Image Overlay that is currently on the MAIN Image of ASIN [INSERT ASIN(s)].  It is currently causing a very poor customer experience and should be removed immediately. Thank you for your quick attention on this.', '', 'Y', NOW(), 0, NULL, NULL),
(53, 2, 'Removal of DUPLICATE Image', 'Images and Video > Request Image Removal', 'Could you kindly remove the image with VARIANT NAME [INSERT VARIANT NAME OF IMAGE TO BE REMOVED]? It is a duplicate.\n\nPlease see the attached screenshot -- the image to be removed has a red box around it. Thank you for quick attention on this.', 'No', 'Y', NOW(), 0, NULL, NULL),
(75, 2, 'Review Aggregation (within a variation)', 'Manage my Catalog > Variation - Twister', 'Could you look into why our parent is not showing aggregated reviews despite having set up a properly created variation. Would you please push reviews of the ASIN\'s family (listed below) through item pipeline so that reviews can aggregate together correctly?\n\n[INSERT ASIN(s)]\n\nThank you for urgently looking into this issue for us.', '', 'Y', NOW(), 0, NULL, NULL),
(76, 2, 'Review Removal', 'Manage my Catalog > Customer reviews related queries', '###Kindly review and remove the Customer Review for ASIN [INSERT ASIN(s)] located here:\n\n[INSERT URL LINK TO CUSTOMER REVIEW]\n\nWe are asking for it to be removed because [INSERT REASON FOR REVIEW TO BE REMOVED - EXAMPLES: PROVIDES INCORRECT INFORMATION; MAKES A FALSE CLAIM; REFERS TO THE SHIPPING vs. THE PRODUCT]\n\nPlease remove this review immediately as it provides a negative customer experience in addition to breaking Amazon\'s Terms and Conditions for Reviews. Thank you', 'Yes', 'Y', NOW(), 0, NULL, NULL),
(83, 2, '3P ASIN Removal - Lacking FDA Approval', 'Report a marketplace violation > Other marketplace policy violation', 'Good day to you -- We have found 1 or more ASIN(s) which are currently NOT allowed to be sold in the US due to them LACKING FDA Approval. Kindly remove the ASIN(s) below IMMEDIATELY from Amazon.com. \n\n[INSERT ASIN(s)]\n\nThank you for your prompt and urgent assistance with this issue.', '', 'Y', NOW(), 0, NULL, NULL),
(85, 2, 'Variation Violation - Removal of 3P ASINs from Retail ASIN(s)', 'Report a marketplace violation > Incorrect Variation', 'Our Retail ASIN has been incorrectly variated with 3rd Party Seller ASINs and SHOULD NOT BE. These ASINs continue to latch onto our offerings and provide a poor customer experience. We have submitted SEVERAL RBS Cases in VC and the 3Ps seem to come back after an hour of RBS executing the fix. Please shut these 3Ps down or gate them from variating against our ASINs. Please see this case to completion and confirm that the changes will be maintained.\n\nOur RETAIL ASIN(s) affected:\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(86, 2, 'Copyright Infringement', 'Report a Violation > Copyright Infringement', 'The images used on these ASINs are being used WITHOUT AUTHORIZATION on the product detail page. The photos being used were created by and are owned by us, the manufacturer of the product. The images are being used WITHOUT Authorization and because of that we are requesting that you remove them from these ASINs IMMEDIATELY.\n\nI am including, as proof of the use without authorization, our Retail ASIN(s)\n[INSERT ASIN(s)] -- you can clearly see the images on the 3rd Party ASINs have been stolen from our Retail ASIN(s) [INSERT ASIN(s)]. Kindly remove our images from all reported infringing ASINs immediately. Thank you kindly for your help.', '', 'Y', NOW(), 0, NULL, NULL),

(54, 3, 'Addition of a Newer Version Widget', 'Manage My Catalog > Item Detail Edit', 'Could you please add a NEWER VERSION WIDGET onto the OLD VERSION which is ASIN [INSERT ASIN OF OLD VERSION] which directs shoppers to the NEW VERSION which is ASIN [INSERT ASIN OF NEW VERSION]. Thank you for your quick action and immediate assistance with this.', 'Yes', 'Y', NOW(), 0, NULL, NULL),
(55, 3, 'Addition of Complete the Set Widget', 'Manage My Catalog > Item Detail Edit', 'Attached, please find a request to add a Complete the Set Widget to 1 or more ASIN(s).\n\nThe Complete the Set Widget is located on this ASIN Detail Page for your reference:\nhttps://www.amazon.com/dp/B011CHL5KS\n\nAs an additional reference, attached you’ll find a screenshot of what the Complete the Set Widget looks like. \n[INSERT SCREENSHOT OF COMPLETE THE SET ON A DETAIL PAGE - SAMPLE CAN BE FOUND HERE: https://flywheeldigital.atlassian.net/wiki/spaces/RCTH/pages/693928210/COMPLETE+THE+SET+WIDGET]\n\nThank you for handling this urgently. ', 'No', 'Y', NOW(), 0, NULL, NULL),
(56, 3, 'Addition to a Browse Node', 'Manage My Catalog > Wrong categorization', 'Could you kindly ADD the ASIN(s) listed below to the following Browse Node(s):\n[INSERT ASIN(s)]\n\n[INSERT NODE PATH]\n[INSERT NODE #]\n\nThank you for your attention on this request.', '', 'Y', NOW(), 0, NULL, NULL),
(57, 3, 'Removal from a Browse Node', 'Manage My Catalog > Wrong categorization', 'Could you kindly remove the ASIN(s) listed below from the following Browse Node:\n\n[INSERT ASIN(s)]\n\n[INSERT NODE PATH]\n[INSERT NODE #]\n\nThank you for your attention on this request.', '', 'Y', NOW(), 0, NULL, NULL),
(58, 3, 'Removal of Complete the Set Widget', 'Manage My Catalog > Item Detail Edit', 'Could you please delete the COMPLETE THE SET Widget from the following ASIN(s):\n\n[INSERT ASIN(s)]\n\nThank you for your attention on this request.', '', 'Y', NOW(), 0, NULL, NULL),
(59, 3, 'Removal of Newer Version Widget', 'Manage My Catalog > Item Detail Edit', 'Could you please REMOVE the Newer Version Widget CURRENTLY on the Product Detail Page of ASIN [INSERT ASIN]. Thank you for urgently removing this. ', '', 'Y', NOW(), 0, NULL, NULL),
(60, 3, 'Update of a Newer Version Widget', 'Manage My Catalog > Item Detail Edit', '###Could you kindly UPDATE the CURRENT Newer Version Widget on the Product Detail Page of ASIN [INSERT ASIN WHERE NEVA CURRENTLY LIVES] which CURRENTLY points to ASIN [INSERT ASIN CURRENTLY POINTING TO]. \n\nCould you please UPDATE so that the Newer Version Widget on ASIN [INSERT ASIN WHERE NEVA CURRENTLY LIVES] points to an UPDATED Newer Version Which should be ASIN [INSERT NEW ASIN TO POINT TO]. \n\nThank you for your attention in this urgent matter.', '', 'Y', NOW(), 0, NULL, NULL),

(61, 4, 'Inquiry into HIGH Buy Box Price', 'Manage My Catalog > Buy Box', 'Currently, the buy box price for ASIN [INSERT ASIN(s)] is very HIGH - Can you please provide additional information to us regarding WHY the buy box price is so high? We also, kindly, request if you could compare the price on other websites for this product. We appreciate you adjusting the price to match the MSRP that is currently loaded into Amazon\'s System for this ASIN. Thank you.', '', 'Y', NOW(), 0, NULL, NULL),
(62, 4, 'Inquiry into LOW Buy Box Price', 'Manage My Catalog > Buy Box', 'Currently, the buy box price for ASIN [INSERT ASIN(s)] is very LOW - Can you please provide additional information to us regarding WHY the buy box price is so low? We also, kindly, request if you could compare the price on other websites for this product. We appreciate you adjusting the price to match the MSRP that is currently loaded into Amazon\'s System for this ASIN. Thank you.', '', 'Y', NOW(), 0, NULL, NULL),
(63, 4, 'Update the MSRP', 'Manage My Catalog > Buy Box', '###Could you kindly update the MSRP for the ASIN(s) As Indicated below:\n\nASIN:   [INSERT ASIN(s)]\nUpdate MSRP to : [INSERT MSRP]\n\nWe attempted to make the update via Vendor Central\'s Self-Service tool, however the update would not properly go through. Thank you for your prompt assistance.', 'Yes', 'Y', NOW(), 0, NULL, NULL),

(64, 5, 'Coupon Removed', 'Promotions and Marketing > Vendor Coupons - General Question', '###Kindly remove the ASIN(s) listed below from the noted Campaign(s). ALL OTHER ASINs in the campaign should remain LIVE.\n\nVPC Title:  [INSERT FULL CAMPAIGN NAME]\nCoupon:  [INSERT COUPON NAME]\nASIN to Be Removed:  [INSERT ASIN TO BE REMOVED]\n\nThank you for your QUICK ATTENTION IN THIS URGENT MATTER.', '', 'Y', NOW(), 0, NULL, NULL),
(65, 5, 'Coupon Updated', 'Promotions and Marketing > Vendor Coupons - General Question', '###Could you please Update the following Coupon as requested:\n\nVPC Title:  [INSERT FULL CAMPAIGN NAME]\nCoupon:  [INSERT COUPON NAME]\nASIN:  [INSERT ASIN(s)]\n\n[INSERT THE UPDATE YOU WISH TO PERFORM ON THIS ASIN HERE]\n\nThank you for your QUICK ATTENTION IN THIS URGENT MATTER.', '', 'Y', NOW(), 0, NULL, NULL),
(66, 5, 'Potentially Inappropriate ', 'Promotions and Marketing > Check Status of Promotion', '###Could you please remove the notification from ASIN [INSERT ASIN(s)] that states it is "Potentially Inappropriate"? It is currently prohibiting me from [INSERT ACTION THATS BEING PROHIBITED]. \n\nThis ASIN is NOT INAPPROPRIATE as it is [EXPLAIN WHAT THE PRODUCT IS AND WHAT IT DOES -- EXPLAIN WHY IT IS NOT INAPPROPRIATE]. Kindly remove the warning that this ASIN is "Potentially Inappropriate" immediately. Thank you.', '', 'Y', NOW(), 0, NULL, NULL),
(67, 5, 'Subscribe and Save Missing', 'Promotions and Marketing > Subscribe and Save', 'Currently, ASIN [INSERT ASIN(s)] does not have the Subscribe and Save option available within the buy box. Could you, kindly, look into this and reinstate it immediately? Thank you very much. ', '', 'Y', NOW(), 0, NULL, NULL),

(40, 6, 'GTIN Goldlist Export', 'Manage My Catalog > Item Detail Edit', 'Please forward me a copy of the GTIN goldlist for our entire catalog (ASINs attached). Please be sure to include the following fields: ASIN, UPC Value, GTIN Value, GTIN#2 Value, Model Number Value and Vendor SKU.  Thank you in advance for your help.', 'No', 'Y', NOW(), 0, NULL, NULL),

(68, 7, 'Add Brand Code to an NIS', 'Manage my Catalog > New Item Setup', 'Could you please add a new Brand Name/Brand Code for the following Brand within our New Item Set-Up Form? For reference, I\'ve attached a screenshot from an NIS and have a red arrow pointing to the field I\'m referencing. Thank you for your assistance. \n\n[INSERT BRAND NAME]', 'No', 'Y', NOW(), 0, NULL, NULL),
(69, 7, 'NIS Submission Status', 'Manage my Catalog > New Item Setup', 'Would you please confirm when you are going to approve the New Item SetUp form with Tracking Number [INSERT NIS TRACKING NUMBER]. Let us know if you need any information to expedite this submission, thank you.', 'No', 'Y', NOW(), 0, NULL, NULL),
(70, 7, 'NIS Template Access', 'Manage my Catalog > New Item Setup', 'Would you please proved our account access to [INSERT CATEGORY] new item setup template. Thank you, kindly, for your prompt assistance', 'No', 'Y', NOW(), 0, NULL, NULL),

(71, 8, 'Amazon\'s cost on PO does not match cost setup in catalog', 'Purchase Order Management > Discount or Cost Correction', 'Would you please investigate why is there different cost for ASIN [INSERT ASIN(s)] on PO [INSERT PO #] vs what is listed within cost management? Please find the PO & Cost Sheet Referenced for the ASIN in Question ATTACHED. Thank you.', '', 'Y', NOW(), 0, NULL, NULL),
(72, 8, 'Preferred Vendor Code Update', 'Manage my Catalog > Availability Change', 'Could you please update the preferred vendor code for ASIN [INSERT ASIN(s)] to be [INSERT VENDOR CODE]. We are the brand owner and manufacturer of the product and provide Amazon the lowest cost. Thank you in advance for your urgent attention on this.', '', 'Y', NOW(), 0, NULL, NULL),
(73, 8, 'Replenishment Status Update', 'Manage my Catalog > Availability Change', 'Would you please update replenishment code for ASIN [INSERT ASIN(s)] to [INSERT REP CODE UPDATING TO] at item level and vendor level. Thank you for your prompt assistance with this URGENT matter.', '', 'Y', NOW(), 0, NULL, NULL),
(74, 8, 'Request to Remove ALL Exclusions from an ASIN (which may be preventing Amazon\'s system from issuing PO\'s)', 'Manage my Catalog > Item Detail Edit', 'Could you please remove ALL EXCLUSIONS from the ASIN(s) listed below that may be preventing them from being ordered by Amazon\'s internal system. Please advise if you find anything. Thank you in advance for your urgent attention on this.\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(77, 8, 'ASIN in "Sourcing" Reporting that need to be in "Manufacturing" as well -- ARA PREMIUM', 'Reports - Amazon Retail Analytics > ARA Premium - Troubleshooting', 'The ASIN(s) below need to be added under the distributor view "manufacturing" within our ARA catalog. They are currently in "sourcing," and need to be added to "manufacturing" as well.     \n\n[INSERT ASIN(s)]\n\nThank you for your URGENT and PROMPT attention in making these corrections.', '', 'Y', NOW(), 0, NULL, NULL),
(78, 8, 'ASIN in "Sourcing" Reporting that need to be in "Manufacturing" as well -- ARA BASIC', 'Reports - Amazon Retail Analytics > ARA Basic - Troubleshooting', 'The ASIN(s) below need to be added under the distributor view "manufacturing" within our ARA catalog. They are currently in "sourcing," and need to be added to "manufacturing" as well.     \n\n[INSERT ASIN(s)]\n\nThank you for your URGENT and PROMPT attention in making these corrections.', '', 'Y', NOW(), 0, NULL, NULL),
(79, 8, 'Brand Code Update', 'Manage my Catalog > Item Detail Edit', 'Could you kindly update the Brand Code on the ASIN(s) below to: [INSERT UPDATED BRAND CODE] Thank you in advance for your assistance.', '', 'Y', NOW(), 0, NULL, NULL),
(80, 8, 'Error with VINE Enrollment', 'Promotions and Marketing > Vine program: General questions', 'Currently, when attempting to enroll ASIN(s) [INSERT ASIN(s)] into VINE, we are receiving an error and are unable to complete the enrollment. See the attached screenshot of the error message we\'re seeing on site. \n\nCould you assist us with resolving this issue PROMPTLY? We need to proceed with enrollment QUICKLY. Thank you for your assistance.', '', 'Y', NOW(), 0, NULL, NULL),
(81, 8, 'Status of VINE Product Shipment Arrival at FC', 'Promotions and Marketing > Vine program: Inventory and shipments', 'Could you please provide me with a Status update on a VINE Shipment that was sent to Amazon? \n\nASIN(s): [INSERT ASIN(s)]\nPO: [INSERT PO #]\nShipment #: [INSERT SHIPMENT #]\n\nThank you for prioritizing this URGENT Request. ', '', 'Y', NOW(), 0, NULL, NULL),
(82, 8, 'ASIN is Supressed in Search', 'Manage my Catalog > Availability change', 'ASIN [INSERT ASIN(s)] is currently supressed and unsearchable on site. Could you kindly look into why this is happening and let us know what needs to be done in order to correct it? Thank you for your assistance.', '', 'Y', NOW(), 0, NULL, NULL),
(84, 8, 'TEST BUY: UPC of Product received via test buy DID NOT match the UPC of the ASIN purchased', 'Report a marketplace violation > Product not as described', 'We performed a test buy on ASIN [INSERT ASIN(s)] -- and purchased from the following Seller:\n[INSERT SELLER NAME]\nMerchant ID: [INSERT MERCHANT ID OF SELLER]\nASIN [INSERT ASIN(s)] has the following UPC:\n[INSERT CORRECT UPC]\nThe product we received, however had this UPC:\n[INSERT UPC OF PRODUCT RECEIVED VIA TEST BUY]\nKindly remove this seller\'s offer from ASIN [INSERT ASIN(s)] as they are selling a product OTHER THAN what\'s listed for ASIN [INSERT ASIN(s)].\n\nThank you for your prompt and urgent assistance with this issue.', 'Yes', 'Y', NOW(), 0, NULL, NULL),
(87, 8, 'Request Bin Check - Expired Product', 'Manage my Catalog > Item Detail Edit', 'Please run a bin check on the ASINs listed below. I would like to know if any inventory Amazon has is expired. Thank you in advance for your help.\n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(88, 8, 'Request Bin Check - Inventory', 'Manage my Catalog > Item Detail Edit', 'Please run a bin check on the ASINs listed below.  I would like to know how much inventory Amazon has of the ASIN(s) below and which FCs the inventory is located. Thank you in advance for your help. \n\n[INSERT ASIN(s)]', '', 'Y', NOW(), 0, NULL, NULL),
(89, 8, 'Request to Update the Pad Time on an ASIN (# days before expiration that Amazon has permission to sell the ASIN)', 'Manage my Catalog > Item Detail Edit', 'Please update the product attribute called PAD TIME for the ASIN(s) listed below:\n\n[INSERT ASIN(s)]\nUpdate PAD TIME to: [INSERT UPDATED PAD TIME]\n\nThank you in advance for your help.', '', 'Y', NOW(), 0, NULL, NULL),
(90, 8, 'Request to Update the Shelf Life on an ASIN (# days after production that an item is consumable)', 'Manage my Catalog > Item Detail Edit', 'Please update the product attribute called SHELF LIFE for the ASIN(s) listed below:\n\n[INSERT ASIN(s)]\nUpdate SHELF LIFE to: [INSERT UPDATED SHELF LIFE]\n\nThank you in advance for your help.', '', 'Y', NOW(), 0, NULL, NULL),
(91, 8, 'Remove Prep Flag - Bagging', 'Vendor Operational Performance (Chargebacks) > I disagree with the prep instructions assigned to my products', 'The following list of ASINs are currently receiving prep charges for bagging when they do NOT require them. These items are prepped in house and do not require any additional prep as they already meeting amazon\'s bagging guidelines before arriving at the FC. We have included detailed photos of all the the products to showcase that they do not need prep. Please remove the flag as soon as possible.   \n\n[INSERT ASINS AND PHOTOS] ', '', 'Y', NOW(), 0, NULL, NULL),
(92, 8, 'Remove Prep Flag -Taping', 'Vendor Operational Performance (Chargebacks) > I disagree with the prep instructions assigned to my products', 'The following list of ASINs are currently receiving prep charges for taping when they do NOT require them. These items are prepped in house and do not require any additional prep as they already meeting amazon\'s taping guidelines before arriving at the FC. We have included detailed photos of all the the products to showcase that they do not need prep. Please remove the flag as soon as possible.                                                                                                                      \n\n[INSERT ASINS AND PHOTOS] ', '', 'Y', NOW(), 0, NULL, NULL),
(93, 8, 'Damage allowance Adjustment', 'Accounting > Deduction - Product return (VRET)', '\nHello Team,\n\nWould you please integrate Damage allowance program as we are getting daily returns and it is becoming unprofitable to continue business this way.\n\nPlease provide additional details as to how we would move forward with this. Thank you', 'No', 'Y', NOW(), 0, NULL, NULL);




INSERT INTO `T_CASE_TYPE_INPUT_FIELDS`(`ID`, `CASE_TYPE_ID`, `LABEL`, `IS_ACTIVE`, `CREATED_ON`, `CREATED_BY`, `MODIFIED_ON`, `MODIFIED_BY`)
VALUES
(1, 20, 'Updated Ingredients', 'Y', NOW(), 0, NULL, NULL),
(2, 21, 'Updated Title', 'Y', NOW(), 0, NULL, NULL),
(3, 23, 'Asin To Keep', 'Y', NOW(), 0, NULL, NULL),
(4, 27, 'BF #(s) You want removed - EXAMPLE 1 & 3', 'Y', NOW(), 0, NULL, NULL),
(5, 34, 'website link to Product', 'Y', NOW(), 0, NULL, NULL),
(6, 35, 'Model Number', 'Y', NOW(), 0, NULL, NULL),
(7, 36, 'Package Height', 'Y', NOW(), 0, NULL, NULL),
(8, 36, 'Package Length', 'Y', NOW(), 0, NULL, NULL),
(9, 36, 'Package Width', 'Y', NOW(), 0, NULL, NULL),
(10, 36, 'Package Weight', 'Y', NOW(), 0, NULL, NULL),
(11, 37, 'Package Height', 'Y', NOW(), 0, NULL, NULL),
(12, 37, 'Package Length', 'Y', NOW(), 0, NULL, NULL),
(13, 37, 'Package Width', 'Y', NOW(), 0, NULL, NULL),
(14, 37, 'Package Weight', 'Y', NOW(), 0, NULL, NULL),
(15, 38, 'UPC', 'Y', NOW(), 0, NULL, NULL),
(16, 39, 'Part Number', 'Y', NOW(), 0, NULL, NULL),
(17, 41, 'Link to Variation', 'Y', NOW(), 0, NULL, NULL),
(18, 41, 'Variant Name', 'Y', NOW(), 0, NULL, NULL),
(19, 42, 'Link to Variation', 'Y', NOW(), 0, NULL, NULL),
(20, 45, 'Current Variant Name', 'Y', NOW(), 0, NULL, NULL),
(21, 45, 'Updated Variant Name', 'Y', NOW(), 0, NULL, NULL),
(22, 48, 'Upload Link for Video', 'Y', NOW(), 0, NULL, NULL),
(23, 53, 'Variant image name to be removed', 'Y', NOW(), 0, NULL, NULL),
(24, 54, 'Asin of New Version', 'Y', NOW(), 0, NULL, NULL),
(25, 56, 'Node Path', 'Y', NOW(), 0, NULL, NULL),
(26, 56, 'Node Number', 'Y', NOW(), 0, NULL, NULL),
(27, 57, 'Node Path', 'Y', NOW(), 0, NULL, NULL),
(28, 57, 'Node Number', 'Y', NOW(), 0, NULL, NULL),
(29, 60, 'Asin Currently Pointing To', 'Y', NOW(), 0, NULL, NULL),
(30, 60, 'New Asin To Point To', 'Y', NOW(), 0, NULL, NULL),
(31, 63, 'MSRP', 'Y', NOW(), 0, NULL, NULL),
(32, 64, 'Full Campaign Name', 'Y', NOW(), 0, NULL, NULL),
(33, 64, 'Coupon Name', 'Y', NOW(), 0, NULL, NULL),
(34, 65, 'Full Campaign Name', 'Y', NOW(), 0, NULL, NULL),
(35, 65, 'Coupon Name', 'Y', NOW(), 0, NULL, NULL),
(36, 65, 'Update You wish to Perform', 'Y', NOW(), 0, NULL, NULL),
(37, 66, 'Action Being Prohibited, Explain What', 'Y', NOW(), 0, NULL, NULL),
(38, 66, 'Why Asin is Inappropriate', 'Y', NOW(), 0, NULL, NULL),
(39, 68, 'Brand name', 'Y', NOW(), 0, NULL, NULL),
(40, 69, 'Nis tracking number', 'Y', NOW(), 0, NULL, NULL),
(41, 70, 'Category', 'Y', NOW(), 0, NULL, NULL),
(42, 71, 'PO Number', 'Y', NOW(), 0, NULL, NULL),
(43, 72, 'Vendor Code', 'Y', NOW(), 0, NULL, NULL),
(44, 73, 'Rep code to update', 'Y', NOW(), 0, NULL, NULL),
(45, 76, 'URL link to Customer Review', 'Y', NOW(), 0, NULL, NULL),
(46, 76, 'Reason for review to be removed', 'Y', NOW(), 0, NULL, NULL),
(47, 79, 'Brand Code', 'Y', NOW(), 0, NULL, NULL),
(48, 84, 'Seller name', 'Y', NOW(), 0, NULL, NULL),
(49, 84, 'Merchant ID of Seller', 'Y', NOW(), 0, NULL, NULL),
(50, 84, 'UPC of product', 'Y', NOW(), 0, NULL, NULL),
(51, 84, 'Incorrect UPC', 'Y', NOW(), 0, NULL, NULL),
(52, 89, 'Manual for Updated PAD time', 'Y', NOW(), 0, NULL, NULL),
(53, 90, 'Manual for Shelf life', 'Y', NOW(), 0, NULL, NULL);
