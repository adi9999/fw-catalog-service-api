package com.flywheel.catalog.api.service;

import com.flywheel.commons.filter.SellingPartnerFilter;

import java.io.IOException;

public interface SellingPartnerService {

    void updateAuthorization(SellingPartnerFilter filter) throws IOException, InterruptedException;
    Boolean findByClientAccountId(Long clientAccountId, String name);
}
