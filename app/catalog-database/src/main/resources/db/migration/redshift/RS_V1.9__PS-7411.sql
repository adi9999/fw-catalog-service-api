insert into ams.consumeravailability(consumeravailability,  colorcode, availabilitygroup)
select distinct p.standardized_availability , '#7F84E8', 'LA'
from ams.pdp p
left join ams.consumeravailability ca on ca.consumeravailability = p.standardized_availability
where ca.consumeravailability is null;