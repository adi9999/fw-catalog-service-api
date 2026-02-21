package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.brandgrouping.BrandGroupDetailModel;
import com.flywheel.commons.repository.AbstractRepository;

import java.util.List;

public interface BrandGroupDetailRepository  extends AbstractRepository<BrandGroupDetailModel> {

 boolean brandsAlreadyGrouped(Long brandId, Long businessUnit);

 boolean deleteBrandGroupDetailsByGroupId(Long id);

 void bulkDeleteBrandGroupDetailsById(List<Long> ids);


  List<BrandGroupDetailModel> BrandGroupDetailsByGroupId(Long groupId);

 BrandGroupDetailModel BrandGroupDetailsByCountryId(Long businessUnitId, Long brandCountryId);

}
