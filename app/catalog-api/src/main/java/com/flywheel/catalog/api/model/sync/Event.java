package com.flywheel.catalog.api.model.sync;

public enum Event {
    create,
    upsert,
    delete;
    public Boolean canInsert() {
        return !delete.equals(this);
    }

}
