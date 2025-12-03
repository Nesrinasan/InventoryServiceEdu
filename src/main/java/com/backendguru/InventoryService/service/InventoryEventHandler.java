package com.backendguru.InventoryService.service;

import com.backendguru.InventoryService.dto.CreatedOrderEvent;
import com.backendguru.InventoryService.dto.InventoryCreatedEvent;
import com.backendguru.InventoryService.dto.OrderRejectedEvent;
import com.backendguru.InventoryService.dto.ProductDto;
import com.backendguru.InventoryService.exception.InsufficientStockException;
import com.backendguru.InventoryService.exception.ProductNotFoundException;
import com.backendguru.InventoryService.model.Inventory;
import com.backendguru.InventoryService.repo.InventoryRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;


@Component
public class InventoryEventHandler {

    private static final Logger log = LoggerFactory.getLogger(InventoryEventHandler.class);

    private final InventoryRepository inventoryRepository;

    private final KafkaMessageProducer kafkaMessageProducer;

    private final ObjectMapper objectMapper;



    public InventoryEventHandler(ObjectMapper objectMapper, InventoryRepository inventoryRepository, KafkaMessageProducer kafkaMessageProducer, InventoryRepository inventoryRepository1, KafkaMessageProducer kafkaMessageProducer1, ObjectMapper objectMapper1) {

        this.inventoryRepository = inventoryRepository1;
        this.kafkaMessageProducer = kafkaMessageProducer1;
        this.objectMapper = objectMapper1;
    }


    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 3000, multiplier = 3),
            include = {DataAccessResourceFailureException.class, DataAccessResourceFailureException.class})
    @KafkaListener(
            topics = "order_created_event",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleProductCreatedEvent(CreatedOrderEvent event, Acknowledgment acknowledgment) {
        try{
            ProductDto productDto = event.getProductDto();
            Long userId = event.getUserId();
            String idOrder = event.getIdOrder();
            processStockReservation(productDto);
            sendInventory(idOrder, userId);
            acknowledgment.acknowledge();

        }catch (ProductNotFoundException | InsufficientStockException e){
            createFailExceptionProduce(event.getIdOrder(), e.getMessage());
            acknowledgment.acknowledge();

        }catch (Exception e){
            throw e;
        }

    }

    private void createFailExceptionProduce(String idOrder, String message) {
        OrderRejectedEvent orderRejectedEvent = new OrderRejectedEvent();
        orderRejectedEvent.setOrderId(idOrder);
        orderRejectedEvent.setReason(message);
        try {
            String value = objectMapper.writeValueAsString(orderRejectedEvent);
            kafkaMessageProducer.sendInventoryFailMessage(value);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private void sendInventory(String idOrder, Long userId) {
        InventoryCreatedEvent inventoryCreatedEvent = new InventoryCreatedEvent();
        inventoryCreatedEvent.setOrderId(idOrder);
        inventoryCreatedEvent.setUserId(userId);
        try {
            String value = objectMapper.writeValueAsString(inventoryCreatedEvent);
            kafkaMessageProducer.sendInventoryCreatedMessage(value);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

    }

    private void processStockReservation(ProductDto productDto) {
        Inventory inventory = inventoryRepository.findByIdProduct(productDto.getId())
                .orElseThrow(() -> new ProductNotFoundException("Ürün stok yok."));

        Long availableQuantity = inventory.getAvailableQuantity();
        if(availableQuantity < productDto.getQuantity()){
            throw new InsufficientStockException("Stok yetersiz hatasız");
        }

        inventory.setAvailableQuantity(inventory.getAvailableQuantity() - productDto.getQuantity());
        inventory.setReservedQuantity(productDto.getQuantity() + inventory.getReservedQuantity());
        inventoryRepository.save(inventory);
    }


}