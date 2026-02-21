drop table if exists staging.changereport_20190523;

select * into staging.changereport_20190523 from ams.changereport;

drop table ams.changereport;
CREATE TABLE ams.changereport
(
	id INTEGER IDENTITY NOT NULL ENCODE lzo,
	country VARCHAR(50) ENCODE lzo,
	download_date TIMESTAMP,
	previous_download_date TIMESTAMP ENCODE lzo,
	asin VARCHAR(3000) ENCODE lzo DISTKEY,
	product_title VARCHAR(65535) ENCODE lzo,
	product_image VARCHAR(65535) ENCODE lzo,
	current VARCHAR(65535) ENCODE lzo,
	previous VARCHAR(65535) ENCODE lzo,
	status VARCHAR(100) DEFAULT 'OPEN'::character varying ENCODE lzo,
	confid_fk INTEGER ENCODE lzo,
	isflywheelasin BOOLEAN DEFAULT 0,
	avg_pcogs_per_day NUMERIC(20, 2) ENCODE lzo,
	platform VARCHAR(100) ENCODE lzo,
	comments VARCHAR(65535) ENCODE lzo,
	avg_observed_price NUMERIC(18, 2) ENCODE lzo,
	product_group VARCHAR(65535) ENCODE lzo,
	product_group_rank INTEGER ENCODE lzo,
	uri VARCHAR(65535) ENCODE lzo,
	keyword VARCHAR(65535) ENCODE lzo,
	source_createdon TIMESTAMP ENCODE lzo,
	createdon TIMESTAMP DEFAULT getdate() ENCODE lzo,
	pcogs NUMERIC(20, 2) ENCODE lzo,
	brand VARCHAR(255) ENCODE lzo,
	screenshot_url VARCHAR(65535) ENCODE lzo,
	consumer_availability VARCHAR(500) ENCODE lzo,
	units_in_stock INTEGER ENCODE lzo,
	open_pos INTEGER ENCODE lzo,
	actionid INTEGER ENCODE lzo
)
SORTKEY
(
	asin,
	country,
	download_date,
	id,
	isflywheelasin
);

ALTER TABLE ams.changereport
ADD CONSTRAINT changereport_pkey
PRIMARY KEY (id);


insert into ams.changereport(country, download_date, previous_download_date, asin, product_title, product_image, current, previous, status, confid_fk, isflywheelasin, avg_pcogs_per_day, platform, 
comments, avg_observed_price, product_group, product_group_rank, uri, keyword, source_createdon, createdon, pcogs, brand, screenshot_url, consumer_availability, units_in_stock, open_pos, actionid)
select country, download_date, previous_download_date, asin, product_title, product_image, current, previous, status, confid_fk, isflywheelasin, avg_pcogs_per_day, platform, 
comments, avg_observed_price, product_group, product_group_rank, uri, keyword, source_createdon, createdon, pcogs, brand, screenshot_url, consumer_availability, units_in_stock, open_pos, actionid 
from staging.changereport_20190523;

