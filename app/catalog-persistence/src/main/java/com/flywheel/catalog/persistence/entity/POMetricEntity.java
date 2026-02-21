package com.flywheel.catalog.persistence.entity;

import com.flywheel.commons.entity.AbstractEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 *
 * @author nauzeb.akhtar
 *
 */
@Entity
@Table(name = "T_PO_METRIC")
public class POMetricEntity extends AbstractEntity {

    private String metric;

    @Column(name = "METRIC", nullable = false, length = 100)
    public String getMetric() {
        return metric;
    }

    public void setMetric(String metric) {
        this.metric = metric;
    }
}
