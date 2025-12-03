package com.backendguru.InventoryService.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class KafkaMessageProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${spring.kafka.producer.topic-name-created-inventory}")
    private String inventory_created_message;

    @Value("${spring.kafka.producer.topic-name-fail-inventory}")
    private String inventory_created_fail_message;

    public KafkaMessageProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }


    public void sendInventoryCreatedMessage(String message) {
        CompletableFuture<SendResult<String, String>> future =
                kafkaTemplate.send(inventory_created_message, message);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                System.out.println("Mesaj başarıyla gönderildi! Offset: {}" +
                        result.getRecordMetadata().offset());
            } else {
                System.out.println("Mesaj gönderilirken hata oluştu: {}"+ ex.getMessage());
            }
        });
    }

    public void sendInventoryFailMessage(String message) {
        CompletableFuture<SendResult<String, String>> future =
                kafkaTemplate.send(inventory_created_fail_message, message);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                System.out.println("Mesaj başarıyla gönderildi! Offset: {}" +
                        result.getRecordMetadata().offset());
            } else {
                System.out.println("Mesaj gönderilirken hata oluştu: {}"+ ex.getMessage());
            }
        });
    }


}