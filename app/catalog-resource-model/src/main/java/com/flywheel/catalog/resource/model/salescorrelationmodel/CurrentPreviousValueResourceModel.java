package com.flywheel.catalog.resource.model.salescorrelationmodel;

import java.math.BigDecimal;

public class CurrentPreviousValueResourceModel {
    private BigDecimal current;
    private BigDecimal previous;

    public BigDecimal getCurrent() {
        return current;
    }

    public void setCurrent(BigDecimal current) {
        this.current = current;
    }

    public BigDecimal getPrevious() {
        return previous;
    }

    public void setPrevious(BigDecimal previous) {
        this.previous = previous;
    }
}
