drop table if exists ams.t_asin_flyway_backup_20200131;
select * into ams.t_asin_flyway_backup_20200131 from ams.t_asin;

drop table ams.t_asin;
CREATE TABLE ams.t_asin
(
	id BIGINT NOT NULL primary key ,
	is_active CHAR(1) ENCODE lzo,
	asin VARCHAR(255) ENCODE zstd,
	asin_title VARCHAR(1000) ENCODE zstd,
	is_deleted CHAR(1) ENCODE lzo,
	is_scrapable CHAR(1) ENCODE lzo,
	client_account_id BIGINT ENCODE zstd,
	upc VARCHAR(65535) ENCODE zstd,
	createdon TIMESTAMP DEFAULT getdate() ENCODE zstd,
	cost DOUBLE PRECISION ENCODE zstd,
	product_image VARCHAR(1000) ENCODE zstd,
	uri VARCHAR(1000) ENCODE zstd
)
DISTSTYLE ALL
SORTKEY
(
	id
);



INSERT INTO ams.t_asin (id
       , is_active
       , asin
       , asin_title
       , is_deleted
       , is_scrapable
       , client_account_id
       , upc
       , createdon
       , cost
       , product_image
       , uri
) select * from ams.t_asin_flyway_backup_20200131;

