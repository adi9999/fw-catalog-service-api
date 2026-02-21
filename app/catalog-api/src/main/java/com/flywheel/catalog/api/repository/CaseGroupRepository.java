package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.casecreator.CaseGroupModel;
import com.flywheel.commons.repository.AbstractRepository;
import java.util.List;
/**
 * @author z.shahid
 *
 */

public interface CaseGroupRepository extends AbstractRepository<CaseGroupModel> {

    @Deprecated
    List<CaseGroupModel> findAllByRegion(String region);

    @Deprecated
    String getRegionByBusinessUnit(Long businessUnitId);
}
