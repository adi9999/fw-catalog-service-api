package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.brandgrouping.SovBrandCountryModel;
import com.flywheel.commons.repository.AbstractRepository;

import java.util.List;
import java.util.Map;

public interface SovBrandCountryRepository  extends AbstractRepository<SovBrandCountryModel> {

    Map<String, Long> getBrandIds(int bu, List<String> brands);
}
