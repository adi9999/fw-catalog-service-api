drop table if exists ams.changedashboardactions;
CREATE TABLE ams.changedashboardactions
(
	id INTEGER IDENTITY ENCODE lzo,
	actions VARCHAR(100) ENCODE lzo,
	colorcode VARCHAR(50) ENCODE lzo
)
DISTSTYLE EVEN;


insert into ams.changedashboardactions(actions, colorcode)
values('New Change', 'primary');
insert into ams.changedashboardactions(actions, colorcode)
values('In Progress', 'warning');
insert into ams.changedashboardactions(actions, colorcode)
values('Complete', 'success');

update ams.changereport
set actionid = (select id from ams.changedashboardactions where actions = 'New Change')
where actionid IN (1, 2, 3, 4, 5, 41, 73, 74, 75);