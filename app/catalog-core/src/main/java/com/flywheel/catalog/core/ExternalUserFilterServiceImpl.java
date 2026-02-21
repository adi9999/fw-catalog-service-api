package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.filter.ExternalUserFilterModel;
import com.flywheel.catalog.api.repository.BusinessUnitRepository;
import com.flywheel.catalog.api.repository.ExternalUserFilterRepository;
import com.flywheel.catalog.api.service.AsinSegmentationTypeService;
import com.flywheel.catalog.api.service.ExternalUserFilterService;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.impl.AbstractServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 
 * @author mhameed
 *
 */
@Service
public class ExternalUserFilterServiceImpl extends AbstractServiceImpl<ExternalUserFilterModel>
		implements ExternalUserFilterService {

	@Autowired
	private AsinSegmentationTypeService astService;

	@Autowired
	private BusinessUnitRepository businessUnitRepository;

	@Autowired
	private ExternalUserFilterRepository repository;

	@Override
	public AbstractRepository<ExternalUserFilterModel> getRepository() {
		return repository;
	}


	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public Boolean createOrDelete(Long businessUnitId, ExternalUserFilterModel model) {

		if (!model.isShowToExternalUser()) {
			ExternalUserFilterModel eufModel = ExternalUserFilterModel.build(model.getFilterLabel(),
					model.getFilterName(), model.getFilterSection(), model.getFilterType());
			eufModel.setShowToExternalUser(Boolean.FALSE);
			eufModel.setBusinessUnit(businessUnitRepository.findById(businessUnitId));
			//manages transaction context automatically
			create(eufModel);
			return Boolean.TRUE;
		} else {
			ExternalUserFilterModel eufModel = repository.findByBuLabelSectionType(businessUnitId,
					model.getFilterLabel(), model.getFilterSection(), model.getFilterType());
			if (eufModel != null) {
				//manages transaction context automatically
				delete(eufModel);
			}
			return Boolean.FALSE;
		}

	}

}
