package com.courier.logistics.service;

import com.courier.logistics.dto.ShipmentRequest;
import com.courier.logistics.entity.Customer;
import com.courier.logistics.entity.DeliveryAgent;
import com.courier.logistics.entity.PackageEntity;
import com.courier.logistics.entity.Payment;
import com.courier.logistics.entity.Shipment;
import com.courier.logistics.entity.TrackingHistory;
import com.courier.logistics.entity.Warehouse;
import com.courier.logistics.enums.PaymentStatus;
import com.courier.logistics.enums.ShipmentStatus;
import com.courier.logistics.exception.BadRequestException;
import com.courier.logistics.exception.ResourceNotFoundException;
import com.courier.logistics.repository.CustomerRepository;
import com.courier.logistics.repository.DeliveryAgentRepository;
import com.courier.logistics.repository.ShipmentRepository;
import com.courier.logistics.repository.WarehouseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ShipmentService {

    // Simple weight-based pricing used by the project.
    private static final double RATE_PER_KG = 50.0;
    private static final double FRAGILE_EXTRA_CHARGE = 100.0;

    private final ShipmentRepository shipmentRepository;
    private final CustomerRepository customerRepository;
    private final WarehouseRepository warehouseRepository;
    private final DeliveryAgentRepository deliveryAgentRepository;

    public ShipmentService(ShipmentRepository shipmentRepository,
                           CustomerRepository customerRepository,
                           WarehouseRepository warehouseRepository,
                           DeliveryAgentRepository deliveryAgentRepository) {
        this.shipmentRepository = shipmentRepository;
        this.customerRepository = customerRepository;
        this.warehouseRepository = warehouseRepository;
        this.deliveryAgentRepository = deliveryAgentRepository;
    }

    @Transactional
    public Shipment createShipment(ShipmentRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + request.getCustomerId()));

        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Warehouse not found with id: " + request.getWarehouseId()));

        DeliveryAgent deliveryAgent = deliveryAgentRepository.findById(request.getDeliveryAgentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Delivery agent not found with id: " + request.getDeliveryAgentId()));

        // Business rule: an unavailable agent cannot be assigned.
        if (!Boolean.TRUE.equals(deliveryAgent.getAvailabilityStatus())) {
            throw new BadRequestException("Delivery agent is not available for assignment");
        }

        String trackingNumber = resolveTrackingNumber(request.getTrackingNumber());

        PackageEntity packageEntity = new PackageEntity();
        packageEntity.setPackageType(request.getPackageType());
        packageEntity.setFragile(request.getFragile());
        packageEntity.setDimensions(request.getDimensions());

        Payment payment = new Payment();
        payment.setAmount(calculatePrice(request.getWeight(), request.getFragile()));
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setPaymentDateTime(LocalDateTime.now());

        Shipment shipment = new Shipment();
        shipment.setTrackingNumber(trackingNumber);
        shipment.setSource(request.getSource());
        shipment.setDestination(request.getDestination());
        shipment.setWeight(request.getWeight());
        shipment.setShipmentDateTime(LocalDateTime.now());
        shipment.setDeliveryDate(request.getDeliveryDate());
        shipment.setStatus(ShipmentStatus.CREATED);
        shipment.setCustomer(customer);
        shipment.setWarehouse(warehouse);
        shipment.setDeliveryAgent(deliveryAgent);
        shipment.setPackageEntity(packageEntity);
        shipment.setPayment(payment);

        TrackingHistory trackingHistory = new TrackingHistory();
        trackingHistory.setLocation(
                request.getInitialLocation() == null || request.getInitialLocation().isBlank()
                        ? request.getSource()
                        : request.getInitialLocation());
        trackingHistory.setRemarks(
                request.getRemarks() == null || request.getRemarks().isBlank()
                        ? "Shipment created"
                        : request.getRemarks());
        trackingHistory.setStatus(ShipmentStatus.CREATED);
        trackingHistory.setShipment(shipment);
        shipment.getTrackingHistories().add(trackingHistory);

        // The agent becomes unavailable while this shipment is assigned.
        deliveryAgent.setAvailabilityStatus(false);
        deliveryAgentRepository.save(deliveryAgent);

        // Package, payment and tracking history are saved with the shipment.
        return shipmentRepository.save(shipment);
    }

    @Transactional(readOnly = true)
    public List<Shipment> getAllShipments() {
        return shipmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Shipment getShipmentById(Long id) {
        return findShipmentById(id);
    }

    @Transactional(readOnly = true)
    public Shipment getShipmentByTrackingNumber(String trackingNumber) {
        return shipmentRepository.findByTrackingNumber(trackingNumber.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shipment not found with tracking number: " + trackingNumber));
    }

    @Transactional
    public Shipment updateShipmentStatus(Long id, ShipmentStatus status) {
        Shipment shipment = findShipmentById(id);
        shipment.setStatus(status);

        TrackingHistory trackingHistory = new TrackingHistory();
        trackingHistory.setLocation(shipment.getDestination());
        trackingHistory.setRemarks("Shipment status updated to " + status);
        trackingHistory.setStatus(status);
        trackingHistory.setShipment(shipment);
        shipment.getTrackingHistories().add(trackingHistory);

        // Once a shipment is finished, the agent can take new work.
        if (status == ShipmentStatus.DELIVERED || status == ShipmentStatus.CANCELLED) {
            if (shipment.getDeliveryAgent() != null) {
                shipment.getDeliveryAgent().setAvailabilityStatus(true);
            }
        }

        return shipmentRepository.save(shipment);
    }

    @Transactional
    public Shipment assignDeliveryAgent(Long shipmentId, Long deliveryAgentId) {
        Shipment shipment = findShipmentById(shipmentId);

        DeliveryAgent newAgent = deliveryAgentRepository.findById(deliveryAgentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Delivery agent not found with id: " + deliveryAgentId));

        // Business rule: an unavailable agent cannot be assigned.
        if (!Boolean.TRUE.equals(newAgent.getAvailabilityStatus())) {
            throw new BadRequestException("Delivery agent is not available for assignment");
        }

        DeliveryAgent currentAgent = shipment.getDeliveryAgent();
        if (currentAgent != null && !currentAgent.getId().equals(newAgent.getId())) {
            currentAgent.setAvailabilityStatus(true);
        }

        shipment.setDeliveryAgent(newAgent);
        newAgent.setAvailabilityStatus(false);

        if (shipment.getStatus() == ShipmentStatus.CREATED) {
            shipment.setStatus(ShipmentStatus.ASSIGNED);
        }

        return shipmentRepository.save(shipment);
    }

    @Transactional
    public Shipment assignWarehouse(Long shipmentId, Long warehouseId) {
        Shipment shipment = findShipmentById(shipmentId);

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Warehouse not found with id: " + warehouseId));

        shipment.setWarehouse(warehouse);
        return shipmentRepository.save(shipment);
    }

    @Transactional
    public void deleteShipment(Long id) {
        Shipment shipment = findShipmentById(id);

        if (shipment.getDeliveryAgent() != null) {
            shipment.getDeliveryAgent().setAvailabilityStatus(true);
        }

        shipmentRepository.delete(shipment);
    }

    @Transactional(readOnly = true)
    public List<Shipment> getShipmentsByCustomer(Long customerId) {
        return shipmentRepository.findByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public List<Shipment> getShipmentsByWarehouse(Long warehouseId) {
        return shipmentRepository.findByWarehouseId(warehouseId);
    }

    @Transactional(readOnly = true)
    public List<Shipment> getShipmentsByDeliveryAgent(Long deliveryAgentId) {
        return shipmentRepository.findByDeliveryAgentId(deliveryAgentId);
    }

    @Transactional(readOnly = true)
    public List<Shipment> getShipmentsBySourceAndDestination(String source, String destination) {
        return shipmentRepository.findBySourceIgnoreCaseAndDestinationIgnoreCase(source, destination);
    }

    @Transactional(readOnly = true)
    public List<Shipment> getShipmentsByDeliveryDate(LocalDate deliveryDate) {
        return shipmentRepository.findByDeliveryDate(deliveryDate);
    }

    @Transactional(readOnly = true)
    public Page<Shipment> getShipmentsWithPagination(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return shipmentRepository.findAll(PageRequest.of(page, size, sort));
    }

    private Shipment findShipmentById(Long id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found with id: " + id));
    }

    private String resolveTrackingNumber(String requestedTrackingNumber) {
        if (requestedTrackingNumber == null || requestedTrackingNumber.isBlank()) {
            return generateTrackingNumber();
        }

        String trackingNumber = requestedTrackingNumber.trim().toUpperCase();
        if (shipmentRepository.existsByTrackingNumber(trackingNumber)) {
            throw new BadRequestException("Tracking number already exists: " + trackingNumber);
        }

        return trackingNumber;
    }

    private String generateTrackingNumber() {
        String trackingNumber;

        do {
            trackingNumber = "TRK-" + UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 10)
                    .toUpperCase();
        } while (shipmentRepository.existsByTrackingNumber(trackingNumber));

        return trackingNumber;
    }

    private double calculatePrice(Double weight, Boolean fragile) {
        double amount = weight * RATE_PER_KG;

        if (Boolean.TRUE.equals(fragile)) {
            amount += FRAGILE_EXTRA_CHARGE;
        }

        return Math.round(amount * 100.0) / 100.0;
    }
}
