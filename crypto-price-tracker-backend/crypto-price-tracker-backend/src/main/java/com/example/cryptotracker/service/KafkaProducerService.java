package com.example.cryptotracker.service;

import com.example.cryptotracker.model.PriceAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducerService.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.kafka.alerts-topic:price-alerts}")
    private String alertsTopic;

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Generic publisher used by the specific helpers below.
     * eventType examples: ALERT_CREATED, ALERT_UPDATED, ALERT_DISABLED
     */
    public void publishAlert(PriceAlert alert, String eventType) {
        if (alert == null)
            return;
        String payload = String.format(
                "{\"event\":\"%s\",\"id\":%d,\"user\":\"%s\",\"symbol\":\"%s\",\"vs\":\"%s\",\"target\":%s,\"direction\":\"%s\",\"active\":%s}",
                safe(eventType),
                alert.getId(),
                safe(alert.getUser() != null ? alert.getUser().getEmail() : null),
                safe(alert.getSymbol()),
                safe(alert.getVsCurrency()),
                alert.getTargetPrice(),
                alert.getDirection(),
                alert.isActive());
        log.info("Publishing to {}: {}", alertsTopic, payload);
        kafkaTemplate.send(alertsTopic, payload);
    }

    public void publishCreated(PriceAlert alert) {
        publishAlert(alert, "ALERT_CREATED");
    }

    public void publishUpdated(PriceAlert alert) {
        publishAlert(alert, "ALERT_UPDATED");
    }

    public void publishDisabled(PriceAlert alert) {
        publishAlert(alert, "ALERT_DISABLED");
    }

    private String safe(Object o) {
        return o == null ? "" : o.toString();
    }
}