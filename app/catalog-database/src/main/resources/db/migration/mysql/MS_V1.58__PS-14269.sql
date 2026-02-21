Set @max_id_lookup_category = (SELECT Max(ID) AS ID from BASE_LookupCategories);
INSERT INTO BASE_LookupCategories(ID,Code, Name, Description, CreatedBy, CreatedOn, IsPrivate)
VALUES ((@max_id_lookup_category+1),'Case Automation Cadence', 'Case Automation Cadence', 'Case Automation Cadence Types for RBS','ssi',CURRENT_TIMESTAMP,1);

Set @max_id_lookup = (SELECT Max(BL.ID) AS ID from BASE_Lookups BL);
INSERT INTO BASE_Lookups ( ID, lookupcatid, code, name, description, value, createdby, createdon,IsDeleted)
VALUES((@max_id_lookup+1),(Select ID from BASE_LookupCategories where code = 'Case Automation Cadence'),'Daily','Daily','Daily',0,'ssi',CURRENT_TIMESTAMP,0),
       ((@max_id_lookup+2),(Select ID from BASE_LookupCategories where code = 'Case Automation Cadence'),'Tuesday, Thursday, Sunday','Tuesday, Thursday, Sunday','Tuesday, Thursday, Sunday',0,'ssi',CURRENT_TIMESTAMP,0);