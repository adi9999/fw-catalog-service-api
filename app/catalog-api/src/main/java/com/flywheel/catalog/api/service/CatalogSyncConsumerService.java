package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.sync.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

public interface CatalogSyncConsumerService {
    void processCatalogChanges(List<WrappedMessage<@NotNull @Valid OwnedItemChangeMessage>> messages);

    void processCatalogCreateDelete(List<WrappedMessage<@NotNull @Valid OwnedItemDiscoveryMessage>> messages);
}
