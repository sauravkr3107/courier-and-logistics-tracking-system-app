package com.courier.logistics.repository;

import com.courier.logistics.entity.Shipment;
import com.courier.logistics.enums.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    List<Shipment> findByCustomerId(Long customerId);

    List<Shipment> findByWarehouseId(Long warehouseId);

    List<Shipment> findByDeliveryAgentId(Long deliveryAgentId);

    List<Shipment> findBySourceIgnoreCaseAndDestinationIgnoreCase(String source, String destination);

    List<Shipment> findByDeliveryDate(LocalDate deliveryDate);

    boolean existsByTrackingNumber(String trackingNumber);

    boolean existsByCustomerIdAndStatusNotIn(Long customerId, Collection<ShipmentStatus> statuses);

    boolean existsByWarehouseId(Long warehouseId);

    boolean existsByDeliveryAgentId(Long deliveryAgentId);

    boolean existsByPaymentId(Long paymentId);
}
