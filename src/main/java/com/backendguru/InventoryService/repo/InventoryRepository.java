package com.backendguru.InventoryService.repo;

import com.backendguru.InventoryService.model.Inventory;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface InventoryRepository extends CrudRepository<Inventory, Long> {

    Optional<Inventory>  findByIdProduct(Long idProduct);
}
