package com.auth.Auth.Service.MQ.Kafka;

import com.auth.Auth.Service.MQ.Interface.Producer;
import com.auth.Auth.Service.MQ.Topic.Topics;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "messaging.provider", havingValue = "kafka")
public class KafkaProducer implements Producer {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaProducer.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void send(Object topic, Object event) {
        String topicName;

        if (topic instanceof Topics) {
            topicName = ((Topics) topic).getTopic(); // Calls your Lombok getter smoothly
        } else if (topic instanceof String) {
            topicName = (String) topic;
        } else {
            LOGGER.error("Cannot process message routing. Invalid Topic type: [{}]",
                    topic != null ? topic.getClass().getSimpleName() : "null");
            return;
        }

        if (event == null) {
            LOGGER.error("Aborting broadcast. Event payload is null for topic: [{}]", topicName);
            return;
        }

        LOGGER.info("Streaming event [{}] into Kafka topic channel: [{}]",
                event.getClass().getSimpleName(), topicName);

        this.kafkaTemplate.send(topicName, event).whenComplete((result, ex) -> {
            if (ex == null) {
                LOGGER.info("Successfully delivered event to partition [{}] with offset [{}]",
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                LOGGER.error("Critical failure delivering message to Kafka cluster on topic: [{}]", topicName, ex);
            }
        });
    }
}
