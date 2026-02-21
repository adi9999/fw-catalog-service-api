delimiter $$
DROP TABLE IF EXISTS T_AUTOMATED_CASES;$$


Drop Table IF EXISTS T_AUTOMATED_CASES;$$
create table T_AUTOMATED_CASES
(
ID bigint auto_increment primary key,
ASIN_ID bigint not null,
CASE_TYPE_ID bigint not null,
CREATED_ON datetime default CURRENT_TIMESTAMP null,
CREATED_BY bigint null,
MODIFIED_ON datetime null,
MODIFIED_BY bigint null,
constraint FK_AUTOMATED_CASES_TO_ASIN
foreign key (ASIN_ID) references T_ASIN (ID)
on update cascade on delete cascade,
constraint FK_AUTOMATED_CASES_TO_CASE_TYPE
foreign key (CASE_TYPE_ID) references T_CASE_TYPE (ID)
on update cascade on delete cascade
);$$
	
