DROP TABLE IF EXISTS T_DATA_DOWNLOAD_COLUMN;

create table `T_DATA_DOWNLOAD_COLUMN` (
	`ID` bigint auto_increment primary key,
	`VALUE` varchar (100) NOT NULL,
	`LABEL` varchar (100) NOT NULL,
	`DATA_TYPE` varchar (50) NOT NULL,
	`CREATED_ON` datetime DEFAULT CURRENT_TIMESTAMP,
	`CREATED_BY` double,
	`MODIFIED_ON` datetime,
	`MODIFIED_BY` double
);

insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('utctime','Download Date/Time','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('keyword','Keyword','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('placement','Placement','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('brand','Brand','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('asin','Asin','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('page','Page','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('search_dept_sponsored','Search Department Sponsored','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('search_dept','Search Department','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('rank','Rank','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('flywheel_asin','Flywheel Asin','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('platform','Platform','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('price','Price','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('url','URL','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('zonename','Zone Name','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('zoneid','Zone Id','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('filename','File Name','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('scrape_source','Scrape Source','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('search_dept_dropdown','Search Department Dropdown','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('search_dept_dropdown_id','Search Department Dropdown Id','SOV');
insert into `T_DATA_DOWNLOAD_COLUMN` (`VALUE`,`LABEL`,`DATA_TYPE`) values('other_sellers_price','Other Sellers Price','SOV');