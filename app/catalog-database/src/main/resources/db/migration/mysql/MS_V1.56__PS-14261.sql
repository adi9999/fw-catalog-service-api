DROP TABLE IF EXISTS T_CASE_OTHER_DETAILS;
CREATE TABLE T_CASE_OTHER_DETAILS
(
	ID bigint auto_increment,
	CASE_LANGUAGE_DETAIL_ID bigint not null,
	ASIN_ID bigint not null,
	OTHER_DETAILS varchar(500) not null,
	CREATED_ON datetime default CURRENT_TIMESTAMP null,
	CREATED_BY bigint null,
	MODIFIED_ON datetime null,
	MODIFIED_BY bigint null,
	PRIMARY KEY (`ID`),
    UNIQUE KEY `ID_UNIQUE` (`ID`),
    constraint T_CASE_OTHER_DETAILS_T_ASIN_fk
        foreign key (ASIN_ID) references T_ASIN (ID) ON DELETE NO ACTION ON UPDATE CASCADE
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
