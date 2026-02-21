package com.flywheel.catalog.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.model.pdp.PdpColumnModel;
import com.flywheel.catalog.api.repository.ChangeReportColumnRepository;
import com.flywheel.catalog.api.service.ChangeReportColumnService;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.impl.AbstractServiceImpl;

/**
 * @author fmushtaq
 *
 */
@Service
public class ChangeReportColumnServiceImpl extends AbstractServiceImpl<PdpColumnModel>
		implements ChangeReportColumnService {

	@Autowired
	private ChangeReportColumnRepository repository;

	@Override
	public AbstractRepository<PdpColumnModel> getRepository() {
		return repository;
	}

}
