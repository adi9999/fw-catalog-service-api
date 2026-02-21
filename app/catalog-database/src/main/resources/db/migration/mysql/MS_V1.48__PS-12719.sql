DROP TABLE IF EXISTS T_FW_CLIENT_ACCOUNT;
CREATE TABLE T_FW_CLIENT_ACCOUNT
(
	ID bigint auto_increment,
	NAME varchar(100) not null,
	USERNAME varchar(100) not null,
	PASSWORD varchar(50) not null,
	REGION char(2) not null,
	QRCODE varchar(500) null,
	CREATED_ON datetime default CURRENT_TIMESTAMP null,
	CREATED_BY bigint null,
	MODIFIED_ON datetime null,
	MODIFIED_BY bigint null,
	constraint ID_UNIQUE
		unique (ID)
);