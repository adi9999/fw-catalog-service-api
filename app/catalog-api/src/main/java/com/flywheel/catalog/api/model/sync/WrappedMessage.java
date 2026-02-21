package com.flywheel.catalog.api.model.sync;

public class WrappedMessage<T extends MessageBaseDefinition> {
    private final T message;
    private final String receivedKey;
    private final Integer partition;
    private final Long offset;
    private final Long receivedTimestamp;

    public WrappedMessage(T message, String receivedKey, Integer partition, Long offset, Long receivedTimestamp) {
        this.message = message;
        this.receivedKey = receivedKey;
        this.partition = partition;
        this.offset = offset;
        this.receivedTimestamp = receivedTimestamp;
    }

    public T getMessage() {
        return message;
    }

    public String getReceivedKey() {
        return receivedKey;
    }

    public Integer getPartition() { return partition; }

    public Long getOffset() {
        return offset;
    }

    public Long getReceivedTimestamp() {
        return receivedTimestamp;
    }
}
