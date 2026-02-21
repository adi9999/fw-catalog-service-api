package com.flywheel.catalog.api.model.sync;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

public class OwnedItemDiscoveryMessage extends MessageBaseDefinition {

    public Map<String, String> properties;

    public Optional<Map<String, String>> getProperties() {
        return Optional.ofNullable(properties);
    }

    private static final Logger _logger = LoggerFactory.getLogger(OwnedItemChangeMessage.class);


    public void setProperties(Map<String, String> properties) {
        this.properties = properties;
    }

    @JsonIgnore
    public boolean isValid() {
        switch (getEvent()){
            case create:
            case upsert:
                return Optional.ofNullable(properties).isPresent();
            case delete:
                return Optional.ofNullable(properties).isEmpty();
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

        return getProperties().map(prop -> prop.entrySet().stream().map(property ->

                Optional.ofNullable(property.getValue()).map( value ->
                    new CatalogUpdateModel(this,
                            value,
                            ProductAttributes.FromString(property.getKey()),
                            businessUnitId,
                            clientAccountId

                )).orElse(null)).filter(Objects::nonNull).collect(Collectors.toList())).orElse(
                        Collections.singletonList(new CatalogUpdateModel(
                                this,
                                null,
                                ProductAttributes.ALL_SEGMENTATIONS,
                                businessUnitId,
                                clientAccountId)));

    }
}
