package com.flywheel.catalog.api.model.sync;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.validation.constraints.NotNull;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class OwnedItemChangeMessage extends MessageBaseDefinition {

    @NotNull
    private final String propertyId;
    private final Object value;

    private static final Logger _logger = LoggerFactory.getLogger(OwnedItemChangeMessage.class);

    public OwnedItemChangeMessage(String propertyId,
                                  Object value) {

        this.propertyId = propertyId;
        this.value = value;
    }
    public String getPropertyId() {
        return propertyId;
    }

    public Optional<Object> getValue() {
        return Optional.ofNullable(value);
    }

    @JsonIgnore
    public boolean isValid() {
        switch (getEvent()){
            case create:
            case upsert:
                return Optional.ofNullable(propertyId).flatMap(ignoredProperty -> Optional.ofNullable(value).map(ignoredValue -> true)).orElse(false);
            case delete:
                return Optional.ofNullable(propertyId).isPresent();
            default:
                return true;
        }
    }

    @Override
    public List<CatalogUpdateModel> prepareForProcessor(Long businessUnitId, Long clientAccountId) {

        if(!this.isValid()) {
            _logger.error("Property and Value are required for Create and Property is required for delete");
            return Collections.emptyList();
        }


        return Collections.singletonList(
                new CatalogUpdateModel(
                        this,
                        this.getValue().orElse(null),
                        ProductAttributes.FromString(this.getPropertyId()),
                        businessUnitId,
                        clientAccountId)
        );
    }
}
