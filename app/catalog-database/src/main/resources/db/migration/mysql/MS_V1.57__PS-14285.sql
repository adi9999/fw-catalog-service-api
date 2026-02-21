DROP TABLE IF EXISTS T_CASE_ADDITIONAL_EMAIL_SETTINGS;
create table T_CASE_ADDITIONAL_EMAIL_SETTINGS
(
	ID bigint auto_increment,
	BUSINESS_UNIT_ID bigint not null,
	BASE_LOOKUP_ID bigint not null,
	EMAIL_ADDRESS varchar(500) not null,
	CREATED_ON datetime default CURRENT_TIMESTAMP null,
	CREATED_BY bigint null,
	MODIFIED_ON datetime null,
	MODIFIED_BY bigint null,
	PRIMARY KEY (`ID`),
    UNIQUE KEY `ID_UNIQUE` (`ID`),
	constraint T_CASE_Additional_Email_Settings_T_BUSINESS_UNIT_ID_fk
    foreign key (BUSINESS_UNIT_ID) references T_BUSINESS_UNIT (ID) ON DELETE NO ACTION ON UPDATE CASCADE,
	constraint T_CASE_Additional_Email_Settings_BASE_Lookups_ID_fk
	foreign key (BASE_LOOKUP_ID) references BASE_Lookups (ID) ON DELETE NO ACTION ON UPDATE CASCADE

);