package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.competitiveasin.CompetitiveAsinModel;
import com.flywheel.catalog.api.repository.CompetitiveAsinRepository;
import com.flywheel.catalog.api.service.CompetitiveAsinService;
import com.flywheel.commons.dbquery.AdminDBQuery;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.AbstractServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class CompetitiveAsinServiceImpl extends AbstractServiceImpl<CompetitiveAsinModel>
		implements CompetitiveAsinService {

	@Autowired
	@Qualifier("RedshiftTransactionHandler")
	private TransactionHandler redshiftTransactionHandler;

	@Autowired
	@Qualifier("MySqlTransactionHandler")
	private TransactionHandler mysqlTransactionHandler;

	@Autowired
	CompetitiveAsinRepository repository;

	@Override
	public AbstractRepository<CompetitiveAsinModel> getRepository() {

		return repository;
	}

	//TODO: this method is subpar - needs to be redone
	@Override
	public Integer updateCompetitiveAsinCost(String ids, Float cost) {

		Integer updatedCount = -1;
		if (ids.contains(",")) {

			//TODO: running CRUDs on Redshift directly - needs mitigation
			updatedCount = redshiftTransactionHandler.runInTransaction(() -> {
				String sqlQuery = AdminDBQuery.getUpdateMultipleCompetitiveAsinCostQuery(ids, cost);
				return repository.updateOnRedshift(sqlQuery);
			});

			List<CompetitiveAsinModel> toUpdate = new ArrayList<>();

			String[] idList = ids.split(",");
			for (String id : idList) {
				CompetitiveAsinModel competitiveAsinModel = repository.findById(Long.parseLong(id));
				competitiveAsinModel.setCost(cost);
				toUpdate.add(competitiveAsinModel);
			}

			mysqlTransactionHandler.runInTransaction(() -> repository.bulkUpdate(toUpdate, 500));

		} else {

			//TODO: running CRUDs on Redshift directly - needs mitigation
			updatedCount = redshiftTransactionHandler.runInTransaction(() -> {
				String sqlQuery = AdminDBQuery.getUpdateSingleAsinCostQuery(Long.parseLong(ids), cost);
				return repository.updateOnRedshift(sqlQuery);
			});

			CompetitiveAsinModel competitiveAsinModel = repository.findById(Long.parseLong(ids));
			competitiveAsinModel.setCost(cost);
			mysqlTransactionHandler.runInTransaction(() -> repository.update(competitiveAsinModel));
		}

		return updatedCount;
	}

}
