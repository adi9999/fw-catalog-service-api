Set @max_id_lookup_category = (SELECT Max(ID) AS ID from BASE_LookupCategories);
INSERT INTO BASE_LookupCategories(ID,Code, Name, Description, CreatedBy, CreatedOn, IsPrivate)
VALUES ((@max_id_lookup_category+1),'Status Update Type', 'Status Update Type', 'Status Update Type for RBS','ssi',CURRENT_TIMESTAMP,1);

Set @max_id_lookup = (SELECT Max(BL.ID) AS ID from BASE_Lookups BL);
INSERT INTO BASE_Lookups (ID,lookupcatid, code, name, description, value, createdby, createdon,IsDeleted)
VALUES((@max_id_lookup+1),(Select ID from BASE_LookupCategories where code = 'Status Update Type'),'All','All','All',0,'ssi',CURRENT_TIMESTAMP,0),
       ((@max_id_lookup+2),(Select ID from BASE_LookupCategories where code = 'Status Update Type'),'Summary','Summary','Summary',0,'ssi',CURRENT_TIMESTAMP,0),
       ((@max_id_lookup+3),(Select ID from BASE_LookupCategories where code = 'Status Update Type'),'RBS','RBS','RBS',0,'ssi',CURRENT_TIMESTAMP,0);