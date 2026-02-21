package com.flywheel.catalog.api.model.sync;


import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class CatalogUpdateModel extends MessageBaseDefinition {

    private final Long flywheelBusinessUnitId;

    private final ProductAttributes changedProperty;

    private final Object propertyValue;

    private final Long clientAccountId;


    public CatalogUpdateModel(
            MessageBaseDefinition baseMessage,
            Object propertyValue,
            ProductAttributes changedProperty,
            Long flywheelBusinessUnitId,
            Long clientAccountId) {

        super(baseMessage);
        this.propertyValue = propertyValue;
        this.changedProperty = changedProperty;
        this.flywheelBusinessUnitId = flywheelBusinessUnitId;
        this.clientAccountId = clientAccountId;
    }

    public Long getFlywheelBusinessUnitId() {
        return flywheelBusinessUnitId;
    }

    public ProductAttributes getChangedProperty() {
        return changedProperty;
    }

    public Optional<Object> getPropertyValue() {
        return Optional.ofNullable(propertyValue);
    }

    public Long getClientAccountId() {
        return clientAccountId;
    }


    @Override
    public List<CatalogUpdateModel> prepareForProcessor(Long businessUnitId, Long clientAccountId) {
        return Collections.singletonList(new CatalogUpdateModel(
                this,
                this.getPropertyValue(),
                this.getChangedProperty(),
                businessUnitId,
                clientAccountId));
    }
}
