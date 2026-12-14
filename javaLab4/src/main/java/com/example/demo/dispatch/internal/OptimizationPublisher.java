package com.example.demo.dispatch.internal;

import com.example.demo.optimization.outbox.OptimizationOutbox;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class OptimizationPublisher {
    private final OptimizationOutbox outbox;
    private final KafkaTemplate<String, String> kafka;
    private final String topic;
    public OptimizationPublisher(OptimizationOutbox outbox, KafkaTemplate<String, String> kafka,
            @Value("${app.optimization.request-topic}") String topic) {
        this.outbox = outbox;
        this.kafka = kafka;
        this.topic = topic;
    }
    public void publish(UUID id) throws Exception {
        outbox.publish(id, payload -> kafka.send(topic, id.toString(), payload).get(15, TimeUnit.SECONDS));
    }
}
