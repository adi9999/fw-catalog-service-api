package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.sync.LegacyBusinessUnitModel;

import java.util.List;

public interface LegacyBusinessUnitMappingRepository {

    List<LegacyBusinessUnitModel> fetchBusinessUnitMapping(List<String> centralBusinessUnitId);
}
