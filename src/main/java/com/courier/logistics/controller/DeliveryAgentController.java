package com.courier.logistics.controller;

import com.courier.logistics.entity.DeliveryAgent;
import com.courier.logistics.service.DeliveryAgentService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agents")
public class DeliveryAgentController {

    private final DeliveryAgentService deliveryAgentService;

    public DeliveryAgentController(DeliveryAgentService deliveryAgentService) {
        this.deliveryAgentService = deliveryAgentService;
    }

    @PostMapping
    public ResponseEntity<DeliveryAgent> createDeliveryAgent(@Valid @RequestBody DeliveryAgent deliveryAgent) {
        DeliveryAgent savedAgent = deliveryAgentService.createDeliveryAgent(deliveryAgent);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedAgent);
    }

    @GetMapping
    public List<DeliveryAgent> getAllDeliveryAgents() {
        return deliveryAgentService.getAllDeliveryAgents();
    }

    @GetMapping("/{id}")
    public DeliveryAgent getDeliveryAgentById(@PathVariable Long id) {
        return deliveryAgentService.getDeliveryAgentById(id);
    }

    @GetMapping("/vehicle/{vehicleNo}")
    public DeliveryAgent getDeliveryAgentByVehicleNo(@PathVariable String vehicleNo) {
        return deliveryAgentService.getDeliveryAgentByVehicleNo(vehicleNo);
    }

    @GetMapping("/contact/{phone}")
    public DeliveryAgent getDeliveryAgentByPhone(@PathVariable String phone) {
        return deliveryAgentService.getDeliveryAgentByPhone(phone);
    }

    @GetMapping("/rating/{rating}")
    public List<DeliveryAgent> getDeliveryAgentsByRatingGreaterThan(@PathVariable Double rating) {
        return deliveryAgentService.getDeliveryAgentsByRatingGreaterThan(rating);
    }

    @PutMapping("/{id}")
    public DeliveryAgent updateDeliveryAgent(@PathVariable Long id,
                                             @Valid @RequestBody DeliveryAgent deliveryAgent) {
        return deliveryAgentService.updateDeliveryAgent(id, deliveryAgent);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteDeliveryAgent(@PathVariable Long id) {
        deliveryAgentService.deleteDeliveryAgent(id);
        return ResponseEntity.ok(Map.of("message", "Delivery agent deleted successfully"));
    }

    @PutMapping("/{id}/availability")
    public DeliveryAgent updateAvailability(@PathVariable Long id,
                                            @RequestParam Boolean availabilityStatus) {
        return deliveryAgentService.updateAvailability(id, availabilityStatus);
    }
}
