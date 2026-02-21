package com.flywheel.catalog;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.flywheel.catalog.api.model.sync.MessageBaseDefinition;
import com.flywheel.catalog.api.model.sync.OwnedItemChangeMessage;
import com.flywheel.catalog.api.model.sync.OwnedItemDiscoveryMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.header.Headers;
import org.apache.kafka.common.serialization.Deserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonTypeResolver;

import java.util.HashMap;
import java.util.Map;

@EnableKafka
@Configuration
class KafkaConsumerConfig {

    static final String LISTENER_CONTAINER_FACTORY = "kafkaListenerContainerFactory";

    static final String AUTO_OFFSET_REST_CONFIG = "earliest";

    static final Integer MAX_POLL_RECORDS_CONFIG = 5000;

    static final Integer MAX_POLL_INTERVAL_MS_CONFIG = 300000;

    static final Integer CONCURRENCY = 5;


    @Bean
    @Qualifier("kafkaDeserializer")
    Deserializer<MessageBaseDefinition> jsonDeserializer(ObjectMapper objectMapper,
                                                         @Value("${kafka.config.consumer.change.topic.product.discovery.qualifier}") String productDiscoveryTopic,
                                                         @Value("${kafka.config.consumer.change.topic.product.change.qualifier}") String productChangeTopic)
    {

        final JsonDeserializer<MessageBaseDefinition> jsonDeserializer = new JsonDeserializer<>(objectMapper);
        jsonDeserializer.addTrustedPackages("*");
        jsonDeserializer.setUseTypeHeaders(false);
        jsonDeserializer.setTypeResolver(new TypeResolver(productDiscoveryTopic, productChangeTopic));
        return new ErrorHandlingDeserializer<>(jsonDeserializer);
    }


    @Bean
    @Qualifier("${kafka.config.factory.consumer.qualifier}")
    ConsumerFactory<String, MessageBaseDefinition> kafkaConsumerFactory(@Value("${kafka.config.server}") String bootstrapServers,
                                                                        @Value("${kafka.config.consumer.group}") String groupId,
                                                                        @Qualifier("kafkaDeserializer") Deserializer<MessageBaseDefinition> catalogDeserializer) {

        final Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, AUTO_OFFSET_REST_CONFIG);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, MAX_POLL_RECORDS_CONFIG);
        props.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, MAX_POLL_INTERVAL_MS_CONFIG);

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), catalogDeserializer);
    }

    @Bean
    @Qualifier(LISTENER_CONTAINER_FACTORY)
    ConcurrentKafkaListenerContainerFactory<String, MessageBaseDefinition> kafkaListenerContainerFactory(@Qualifier("${kafka.config.factory.consumer.qualifier}") ConsumerFactory<String, MessageBaseDefinition> consumerFactory) {

        final ConcurrentKafkaListenerContainerFactory<String, MessageBaseDefinition> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setBatchListener(true);
        factory.setConcurrency(CONCURRENCY);
        return factory;
    }
    private static class TypeResolver implements JsonTypeResolver {

        private final String productDiscoveryTopic;
        private final String productChangeTopic;


        public TypeResolver(String productDiscoveryTopic, String productChangeTopic) {
            this.productDiscoveryTopic = productDiscoveryTopic;
            this.productChangeTopic = productChangeTopic;
        }

        private final JavaType ownedItemDiscoveryMessage = TypeFactory.defaultInstance().constructType(OwnedItemDiscoveryMessage.class);
        private final JavaType ownedItemChangedMessage = TypeFactory.defaultInstance().constructType(OwnedItemChangeMessage.class);

        @Override
        public JavaType resolveType (String topic,byte[] bytes, Headers headers){
            if (topic.equals(productDiscoveryTopic)) return ownedItemDiscoveryMessage;
            else if (topic.equals(productChangeTopic)) return ownedItemChangedMessage;
            throw new IllegalArgumentException();
        }
    }
}