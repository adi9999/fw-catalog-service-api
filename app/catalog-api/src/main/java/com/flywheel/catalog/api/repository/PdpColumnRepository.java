package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.pdp.PdpColumnModel;
import com.flywheel.commons.repository.AbstractRepository;

import java.util.List;

/**
 * @author z.shahid
 */

public interface PdpColumnRepository extends AbstractRepository<PdpColumnModel>{

    List<PdpColumnModel> getAllByValues(List<String> values);

}
