package com.courier.logistics.service;

import com.courier.logistics.entity.DeliveryAgent;
import com.courier.logistics.exception.BadRequestException;
import com.courier.logistics.exception.ResourceNotFoundException;
import com.courier.logistics.repository.DeliveryAgentRepository;
import com.courier.logistics.repository.ShipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeliveryAgentService {

    private final DeliveryAgentRepository deliveryAgentRepository;
    private final ShipmentRepository shipmentRepository;

    public DeliveryAgentService(DeliveryAgentRepository deliveryAgentRepository,
                                ShipmentRepository shipmentRepository) {
        this.deliveryAgentRepository = deliveryAgentRepository;
        this.shipmentRepository = shipmentRepository;
    }

    @Transactional
    public DeliveryAgent createDeliveryAgent(DeliveryAgent deliveryAgent) {
        String phone = deliveryAgent.getPhone().trim();
        String vehicleNo = deliveryAgent.getVehicleNo().trim().toUpperCase();

        validateUniquePhoneAndVehicle(phone, vehicleNo, null);

        deliveryAgent.setPhone(phone);
        deliveryAgent.setVehicleNo(vehicleNo);

        if (deliveryAgent.getAvailabilityStatus() == null) {
            deliveryAgent.setAvailabilityStatus(true);
        }

        return deliveryAgentRepository.save(deliveryAgent);
    }

    @Transactional(readOnly = true)
    public List<DeliveryAgent> getAllDeliveryAgents() {
        return deliveryAgentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public DeliveryAgent getDeliveryAgentById(Long id) {
        return findDeliveryAgentById(id);
    }

    @Transactional(readOnly = true)
    public DeliveryAgent getDeliveryAgentByVehicleNo(String vehicleNo) {
        return deliveryAgentRepository.findByVehicleNo(vehicleNo.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent not found with vehicle number: " + vehicleNo));
    }

    @Transactional(readOnly = true)
    public DeliveryAgent getDeliveryAgentByPhone(String phone) {
        return deliveryAgentRepository.findByPhone(phone.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent not found with phone: " + phone));
    }

    @Transactional(readOnly = true)
    public List<DeliveryAgent> getDeliveryAgentsByRatingGreaterThan(Double rating) {
        return deliveryAgentRepository.findByRatingGreaterThan(rating);
    }

    @Transactional
    public DeliveryAgent updateDeliveryAgent(Long id, DeliveryAgent updatedAgent) {
        DeliveryAgent existingAgent = findDeliveryAgentById(id);

        String phone = updatedAgent.getPhone().trim();
        String vehicleNo = updatedAgent.getVehicleNo().trim().toUpperCase();

        validateUniquePhoneAndVehicle(phone, vehicleNo, id);

        existingAgent.setName(updatedAgent.getName());
        existingAgent.setPhone(phone);
        existingAgent.setVehicleNo(vehicleNo);
        existingAgent.setRating(updatedAgent.getRating());

        if (updatedAgent.getAvailabilityStatus() != null) {
            existingAgent.setAvailabilityStatus(updatedAgent.getAvailabilityStatus());
        }

        return deliveryAgentRepository.save(existingAgent);
    }

    @Transactional
    public DeliveryAgent updateAvailability(Long id, Boolean availabilityStatus) {
        if (availabilityStatus == null) {
            throw new BadRequestException("Availability status is required");
        }

        DeliveryAgent deliveryAgent = findDeliveryAgentById(id);
        deliveryAgent.setAvailabilityStatus(availabilityStatus);

        return deliveryAgentRepository.save(deliveryAgent);
    }

    @Transactional
    public void deleteDeliveryAgent(Long id) {
        DeliveryAgent deliveryAgent = findDeliveryAgentById(id);

        // Business rule: prevent deletion if a shipment is assigned to this agent.
        if (shipmentRepository.existsByDeliveryAgentId(id)) {
            throw new BadRequestException("Delivery agent cannot be deleted because a shipment is assigned");
        }

        deliveryAgentRepository.delete(deliveryAgent);
    }

    private DeliveryAgent findDeliveryAgentById(Long id) {
        return deliveryAgentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent not found with id: " + id));
    }

    private void validateUniquePhoneAndVehicle(String phone, String vehicleNo, Long currentAgentId) {
        if (currentAgentId == null) {
            if (deliveryAgentRepository.existsByPhone(phone)) {
                throw new BadRequestException("Delivery agent phone already exists: " + phone);
            }
            if (deliveryAgentRepository.existsByVehicleNo(vehicleNo)) {
                throw new BadRequestException("Vehicle number already exists: " + vehicleNo);
            }
        } else {
            if (deliveryAgentRepository.existsByPhoneAndIdNot(phone, currentAgentId)) {
                throw new BadRequestException("Delivery agent phone already exists: " + phone);
            }
            if (deliveryAgentRepository.existsByVehicleNoAndIdNot(vehicleNo, currentAgentId)) {
                throw new BadRequestException("Vehicle number already exists: " + vehicleNo);
            }
        }
    }
}
