package com.flywheel.catalog.core;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.model.pdp.PdpColumnModel;
import com.flywheel.catalog.api.repository.PdpColumnRepository;
import com.flywheel.catalog.api.service.PdpColumnService;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.impl.AbstractServiceImpl;

/**
 * @author z.shahid
 *
 */
@Service
public class PdpColumnServiceImpl extends AbstractServiceImpl<PdpColumnModel> implements PdpColumnService {

	@Autowired
	private PdpColumnRepository repository;

	@Override
	public AbstractRepository<PdpColumnModel> getRepository() {
		return repository;
	}

}
