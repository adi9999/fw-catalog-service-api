package com.flywheel.catalog.api.model.salescorrelationmodel;

import java.math.BigDecimal;

public class CurrentPreviousValueModel {
    private BigDecimal current;
    private BigDecimal previous;

    public CurrentPreviousValueModel(BigDecimal current, BigDecimal previous) {
        this.current = current;
        this.previous = previous;
    }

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
