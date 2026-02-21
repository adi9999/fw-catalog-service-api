package com.flywheel.catalog.core;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.model.rbstickettracker.RBSTicketTrackerModel;
import com.flywheel.catalog.api.repository.RBSTicketTrackerRepository;
import com.flywheel.catalog.api.service.RBSTicketTrackerService;
import com.flywheel.catalog.client.AdminServiceClient;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.impl.AbstractServiceImpl;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RBSTicketTrackerServiceImpl extends AbstractServiceImpl<RBSTicketTrackerModel>
		implements RBSTicketTrackerService {

	@Autowired
	private RBSTicketTrackerRepository repository;

	@Autowired
	private AdminServiceClient adminClient;

	@Override
	public AbstractRepository<RBSTicketTrackerModel> getRepository() {

		return repository;
	}

	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public RBSTicketTrackerModel updateModel(RBSTicketTrackerModel model) {

		RBSTicketTrackerModel prevModel = repository.findById(model.getId());
		prevModel.setTicketNo(model.getTicketNo());
		if(model.getCreatedBy()!=null) {
			prevModel.setModifiedBy(model.getCreatedBy());
			prevModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));
		}
		model = repository.update(prevModel);
		return model;
	}

	@Override
	/*
	 * Forced to use Transactional annotation here due to underlying dependency on Hibernate.
	 * Hibernate requires a single session to be preserved to be able to lazy load the relevant entities later.
	 * Using Transactional annotation only to ensure that the session is preserved for any lazy loading later.
	 * Consider refactoring by either using native queries in favor of Hibernate/JPA or use explicit DTO Projection
	 * in JPA query to avoid having to use a Transactional annotation redundantly here.
	 * As an Example DTO Projection, please check BudgetRepositoryImpl#getMaxFlightEndByBudgetarySegment method.
	 * */
	@Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED, readOnly = true)
	public List<RBSTicketTrackerModel> getAllRBSTicketNumbersByAsinId(Long asinId, String startDate, String endDate,
			String token) {

		DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd,HH:mm:ss aaa");
		Date sd = null;
		Date ed = null;
		try {
			endDate = endDate+ ",23:59:59 PM";
			startDate = startDate+ ",00:00:00 AM";
			sd = formatter.parse(startDate);
			ed = formatter.parse(endDate);
		} catch (ParseException e) {
			print(e);
		}
		
		
		List<RBSTicketTrackerModel> models = repository.getAllRBSTicketNumbersByAsinId(asinId, sd, ed);

		for (RBSTicketTrackerModel model : models) {
			if(model.getCreatedBy() !=null) {
				model.setName(adminClient.getNameById(model.getCreatedBy(), token));
			}
		}
		return models;
	}

}
