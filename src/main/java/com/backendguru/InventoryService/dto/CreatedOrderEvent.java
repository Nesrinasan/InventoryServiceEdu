package com.backendguru.InventoryService.dto;

import java.io.Serializable;
import java.util.List;

public class CreatedOrderEvent implements Serializable {
    private ProductDto productDto;

    private String idOrder;

    private Long userId;

    public ProductDto getProductDto() {
        return productDto;
    }

    public void setProductDto(ProductDto productDto) {
        this.productDto = productDto;
    }

    public String getIdOrder() {
        return idOrder;
    }

    public void setIdOrder(String idOrder) {
        this.idOrder = idOrder;
    }


    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
