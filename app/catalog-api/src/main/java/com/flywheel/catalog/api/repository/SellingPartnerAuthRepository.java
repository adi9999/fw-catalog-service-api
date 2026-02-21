package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.sellingpartnerapi.SellingPartnerAuthModel;
import com.flywheel.commons.repository.AbstractRepository;

import java.util.Map;

public interface SellingPartnerAuthRepository extends AbstractRepository<SellingPartnerAuthModel> {

    Map<Long, SellingPartnerAuthModel> getSellingPartnerAuthMap(Long clientAccountId);
}
