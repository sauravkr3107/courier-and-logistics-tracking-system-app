package com.courier.logistics.controller;

import com.courier.logistics.dto.ShipmentRequest;
import com.courier.logistics.entity.Shipment;
import com.courier.logistics.enums.ShipmentStatus;
import com.courier.logistics.service.ShipmentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @PostMapping
    public ResponseEntity<Shipment> createShipment(@Valid @RequestBody ShipmentRequest request) {
        Shipment savedShipment = shipmentService.createShipment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedShipment);
    }

    @GetMapping
    public List<Shipment> getAllShipments() {
        return shipmentService.getAllShipments();
    }

    @GetMapping("/{id}")
    public Shipment getShipmentById(@PathVariable Long id) {
        return shipmentService.getShipmentById(id);
    }

    @GetMapping("/tracking/{trackingNumber}")
    public Shipment getShipmentByTrackingNumber(@PathVariable String trackingNumber) {
        return shipmentService.getShipmentByTrackingNumber(trackingNumber);
    }

    @PutMapping("/{id}/status")
    public Shipment updateShipmentStatus(@PathVariable Long id,
                                         @RequestParam ShipmentStatus status) {
        return shipmentService.updateShipmentStatus(id, status);
    }

    @PutMapping("/{id}/assign-agent/{deliveryAgentId}")
    public Shipment assignDeliveryAgent(@PathVariable Long id,
                                        @PathVariable Long deliveryAgentId) {
        return shipmentService.assignDeliveryAgent(id, deliveryAgentId);
    }

    @PutMapping("/{id}/assign-warehouse/{warehouseId}")
    public Shipment assignWarehouse(@PathVariable Long id,
                                    @PathVariable Long warehouseId) {
        return shipmentService.assignWarehouse(id, warehouseId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteShipment(@PathVariable Long id) {
        shipmentService.deleteShipment(id);
        return ResponseEntity.ok(Map.of("message", "Shipment deleted successfully"));
    }

    @GetMapping("/customer/{customerId}")
    public List<Shipment> getShipmentsByCustomer(@PathVariable Long customerId) {
        return shipmentService.getShipmentsByCustomer(customerId);
    }

    @GetMapping("/warehouse/{warehouseId}")
    public List<Shipment> getShipmentsByWarehouse(@PathVariable Long warehouseId) {
        return shipmentService.getShipmentsByWarehouse(warehouseId);
    }

    @GetMapping("/agent/{deliveryAgentId}")
    public List<Shipment> getShipmentsByDeliveryAgent(@PathVariable Long deliveryAgentId) {
        return shipmentService.getShipmentsByDeliveryAgent(deliveryAgentId);
    }

    @GetMapping("/search")
    public List<Shipment> getShipmentsBySourceAndDestination(@RequestParam String source,
                                                             @RequestParam String destination) {
        return shipmentService.getShipmentsBySourceAndDestination(source, destination);
    }

    @GetMapping("/delivery-date")
    public List<Shipment> getShipmentsByDeliveryDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return shipmentService.getShipmentsByDeliveryDate(date);
    }

    @GetMapping("/page")
    public Page<Shipment> getShipmentsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return shipmentService.getShipmentsWithPagination(page, size, sortBy, direction);
    }
}
