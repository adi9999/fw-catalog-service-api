package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.brandgrouping.SearchQueryBrandGroupModel;
import com.flywheel.catalog.api.model.sov.BrandGroupingModel;
import com.flywheel.catalog.api.model.sov.SovBrandAsinModel;
import com.flywheel.commons.repository.AbstractRepository;

import java.util.List;
import java.util.Map;

public interface SearchQueryBrandGroupRepository extends AbstractRepository<SearchQueryBrandGroupModel> {

    /**
     * find brand group by business unit id and name
     * @param businessUnitId
     * @param name
     * @return
     */
    boolean findGroupByNameAndBusinessUnit(Long businessUnitId, String name);

    boolean findGroupByColorAndBusinessUnit(Long businessUnitId, String color);

    boolean findGroupByColor(Long Id, String color);

    boolean findGroupByName(Long buId,Long Id, String name);

    Map<String, BrandGroupingModel> getGroupedBrands(int bu, List<String> brands);

    List<SovBrandAsinModel> getAllGroupDetails(Long groupId, int size);
}
