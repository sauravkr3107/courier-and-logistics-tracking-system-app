package com.courier.logistics.controller;

import com.courier.logistics.entity.Warehouse;
import com.courier.logistics.service.WarehouseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @PostMapping
    public ResponseEntity<Warehouse> createWarehouse(@Valid @RequestBody Warehouse warehouse) {
        Warehouse savedWarehouse = warehouseService.createWarehouse(warehouse);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedWarehouse);
    }

    @GetMapping
    public List<Warehouse> getAllWarehouses() {
        return warehouseService.getAllWarehouses();
    }

    @GetMapping("/{id}")
    public Warehouse getWarehouseById(@PathVariable Long id) {
        return warehouseService.getWarehouseById(id);
    }

    @GetMapping("/location/{location}")
    public List<Warehouse> getWarehousesByLocation(@PathVariable String location) {
        return warehouseService.getWarehousesByLocation(location);
    }

    @GetMapping("/capacity/{capacity}")
    public List<Warehouse> getWarehousesByCapacity(@PathVariable Integer capacity) {
        return warehouseService.getWarehousesByCapacity(capacity);
    }

    @GetMapping("/capacity/greater-than/{capacity}")
    public List<Warehouse> getWarehousesByCapacityGreaterThan(@PathVariable Integer capacity) {
        return warehouseService.getWarehousesByCapacityGreaterThan(capacity);
    }

    @PutMapping("/{id}")
    public Warehouse updateWarehouse(@PathVariable Long id, @Valid @RequestBody Warehouse warehouse) {
        return warehouseService.updateWarehouse(id, warehouse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteWarehouse(@PathVariable Long id) {
        warehouseService.deleteWarehouse(id);
        return ResponseEntity.ok(Map.of("message", "Warehouse deleted successfully"));
    }
}
