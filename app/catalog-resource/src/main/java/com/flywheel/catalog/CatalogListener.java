package com.flywheel.catalog;

import com.flywheel.catalog.api.model.sync.*;
import com.flywheel.catalog.api.service.CatalogSyncConsumerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;

@Component
class CatalogListener {

    CatalogSyncConsumerService catalogSyncConsumerService;

    public CatalogListener(CatalogSyncConsumerService catalogSyncConsumerService) {
        this.catalogSyncConsumerService = catalogSyncConsumerService;
    }

    private static final Logger _logger = LoggerFactory.getLogger(CatalogListener.class);

    @KafkaListener(
            topics = "${kafka.config.consumer.change.topic.product.change.qualifier}",
            groupId = "${kafka.config.consumer.group}",
            containerFactory = KafkaConsumerConfig.LISTENER_CONTAINER_FACTORY
    )
    void productChangeListener(@Payload @NotEmpty List<@Valid OwnedItemChangeMessage> messages,
                                      @Header(KafkaHeaders.RECEIVED_MESSAGE_KEY) List<String> receivedKeys,
                                      @Header(KafkaHeaders.RECEIVED_PARTITION_ID) List<Integer> receivedPartitions,
                                      @Header(KafkaHeaders.OFFSET) List<Long> offsets,
                                      @Header(KafkaHeaders.RECEIVED_TIMESTAMP) List<Long> receivedTimestamps) {

        _logger.info("Received {} message(s) for topic {} from offset {}", messages.size(), Topic.CHANGE, offsets.stream().findFirst().orElse(0L));

        final List<WrappedMessage<OwnedItemChangeMessage>> wrappedMessages =
                addMetadata(messages, receivedKeys, receivedPartitions, offsets, receivedTimestamps);

        catalogSyncConsumerService.processCatalogChanges(wrappedMessages);

        _logger.info("Processed {} of {} message(s) for topic {} from offset {}", wrappedMessages.size(), messages.size(), Topic.CHANGE, offsets.stream().findFirst().orElse(0L));
    }

    @KafkaListener(
            topics = "${kafka.config.consumer.change.topic.product.discovery.qualifier}",
            groupId = "${kafka.config.consumer.group}",
            containerFactory = KafkaConsumerConfig.LISTENER_CONTAINER_FACTORY
    )
    void productCreateDeleteListener(@Payload @NotEmpty List<@Valid OwnedItemDiscoveryMessage> messages,
                               @Header(KafkaHeaders.RECEIVED_MESSAGE_KEY) List<String> receivedKeys,
                               @Header(KafkaHeaders.RECEIVED_PARTITION_ID) List<Integer> receivedPartitions,
                               @Header(KafkaHeaders.OFFSET) List<Long> offsets,
                               @Header(KafkaHeaders.RECEIVED_TIMESTAMP) List<Long> receivedTimestamps) {

        _logger.info("Received {} message(s) for topic {} from offset {}", messages.size(), Topic.CREATE_DELETE, offsets.stream().findFirst().orElse(0L));

        final List<WrappedMessage<OwnedItemDiscoveryMessage>> wrappedMessages =
                addMetadata(messages, receivedKeys, receivedPartitions, offsets, receivedTimestamps);

        catalogSyncConsumerService.processCatalogCreateDelete(wrappedMessages);

        _logger.info("Processed {} of {} message(s) for topic {} from offset {}", wrappedMessages.size(), messages.size(), Topic.CREATE_DELETE, offsets.stream().findFirst().orElse(0L));
    }


    private <T extends MessageBaseDefinition> List<WrappedMessage<T>> addMetadata(List<T> messages,
                                                                                  List<String> keys,
                                                                                  List<Integer> partitions,
                                                                                  List<Long> offsets,
                                                                                  List<Long> timestamps) {

        final List<WrappedMessage<T>> wrappedMessages = new ArrayList<>();
        //loop through all the messages and merge the receivedKey, receivedPartition, offset, timestamp
        for(int i = 0; i < messages.size(); i++) {

            WrappedMessage<T> mappedMessage = new WrappedMessage<>(
                    messages.get(i),
                    keys.get(i),
                    partitions.get(i),

                    offsets.get(i),
                    timestamps.get(i));

            //add to the list
            wrappedMessages.add(mappedMessage);
        }
        //return the merged List of messages with metadata
        return wrappedMessages;
    }
}