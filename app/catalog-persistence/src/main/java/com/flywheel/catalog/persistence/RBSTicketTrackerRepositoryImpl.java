package com.flywheel.catalog.persistence;

import java.util.Date;
import java.util.List;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.rbstickettracker.RBSTicketTrackerModel;
import com.flywheel.catalog.api.repository.RBSTicketTrackerRepository;
import com.flywheel.catalog.persistence.entity.RBSTicketTrackerEntity;
import com.flywheel.catalog.persistence.mapper.RBSTicketTrackerPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;

@Repository
public class RBSTicketTrackerRepositoryImpl extends AbstractRepositoryImpl<RBSTicketTrackerEntity, RBSTicketTrackerModel> implements RBSTicketTrackerRepository{

	@Autowired
	private RBSTicketTrackerPersistenceMapper mapper;
	
	@SuppressWarnings("rawtypes")
	@Override
	public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending,
			Boolean addSorting, Root root, CriteriaQuery query) {
		
		return query;
	}

	@Override
	public AbstractPersistenceMapper<RBSTicketTrackerEntity, RBSTicketTrackerModel> getMapper() {
		
		return mapper;
	}

	@Override
	public List<RBSTicketTrackerModel> getAllRBSTicketNumbersByAsinId(Long asinId, Date startDate, Date endDate) {

		TypedQuery<RBSTicketTrackerEntity> getQuery = getReplicaEntityManager().
				createNamedQuery(
						RBSTicketTrackerEntity.GET_RBS_NUMBERS_BY_ASIN_ID,
						RBSTicketTrackerEntity.class);

		getQuery.setParameter("asinId", asinId);
		getQuery.setParameter("startDate", startDate);
		getQuery.setParameter("endDate", endDate);

		List<RBSTicketTrackerEntity> results = getQuery.getResultList();

		return mapper.toModels(results);
	}

}
