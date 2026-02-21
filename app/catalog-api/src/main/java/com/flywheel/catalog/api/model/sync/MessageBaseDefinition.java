package com.flywheel.catalog.api.model.sync;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)

public abstract class MessageBaseDefinition {

    private UUID organizationId;
    @NotNull
    private UUID businessUnitId;
    @NotNull
    private String domain;
    @NotNull
    private String region;
    @NotNull
    private String productCode;
    @NotNull
    private Event event;

    public MessageBaseDefinition() {}

    public MessageBaseDefinition(MessageBaseDefinition clone) {
        this.organizationId = clone.getOrganizationId();
        this.businessUnitId = clone.getBusinessUnitId();
        this.domain = clone.getDomain();
        this.event = clone.getEvent();
        this.region = clone.getRegion();
        this.productCode = clone.getProductCode();
    }

    @JsonProperty("centralOrganizationId")
    public UUID getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(UUID organizationId) {
        this.organizationId = organizationId;
    }

    @NotNull
    @JsonProperty("centralBusinessUnitId")
    public UUID getBusinessUnitId() {
        return businessUnitId;
    }

    public void setBusinessUnitId(UUID businessUnitId) {
        this.businessUnitId = businessUnitId;
    }

    @NotNull
    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    @NotNull
    @JsonProperty("market")
    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    @NotNull
    @JsonProperty("rpc")
    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    @NotNull
    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null) return false;
        if (!MessageBaseDefinition.class.isAssignableFrom(object.getClass())) return false;
        final MessageBaseDefinition model = (MessageBaseDefinition) object;

        return model.businessUnitId.equals(businessUnitId) &&
                model.domain.equals(domain) && model.region.equals(region) && model.productCode.equals(productCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(businessUnitId, domain, region, productCode);
    }

    public abstract List<CatalogUpdateModel> prepareForProcessor(final Long businessUnitId, final Long clientAccountId);

}
