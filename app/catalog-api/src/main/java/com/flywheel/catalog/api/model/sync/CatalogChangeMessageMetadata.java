package com.flywheel.catalog.api.model.sync;

public class CatalogChangeMessageMetadata {
    private final String receivedKey;
    private final Integer receivedPartition;
    private final Long offset;
    private final Long receivedTimeStamp;

    public CatalogChangeMessageMetadata(String receivedKey, Integer receivedPartition, Long offset, Long receivedTimeStamp) {
        this.receivedKey = receivedKey;
        this.receivedPartition = receivedPartition;
        this.offset = offset;
        this.receivedTimeStamp = receivedTimeStamp;
    }

    public String getReceivedKey() {
        return receivedKey;
    }

    public Integer getReceivedPartition() {
        return receivedPartition;
    }

    public Long getOffset() {
        return offset;
    }

    public Long getReceivedTimeStamp() {
        return receivedTimeStamp;
    }
}
