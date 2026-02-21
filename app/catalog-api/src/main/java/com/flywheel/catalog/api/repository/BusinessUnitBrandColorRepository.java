package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.brandgrouping.BusinessUnitBrandColorModel;
import com.flywheel.commons.repository.AbstractRepository;

import java.util.List;
import java.util.Map;

/**
 *
 * @author nauzeb.akhtar
 */

public interface BusinessUnitBrandColorRepository  extends AbstractRepository<BusinessUnitBrandColorModel> {

    List<BusinessUnitBrandColorModel> findByBrandAndBU(Long brandCountryId, Long businessUnit);

    boolean findByColorAndBU(String color, Long businessUnit);

    Map<String, String> getStoreBrandColor(List<Long> brandsList, int bu);
}
