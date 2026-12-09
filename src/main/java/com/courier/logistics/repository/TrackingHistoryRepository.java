package com.courier.logistics.repository;

import com.courier.logistics.entity.TrackingHistory;
import com.courier.logistics.enums.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrackingHistoryRepository extends JpaRepository<TrackingHistory, Long> {

    List<TrackingHistory> findByShipmentTrackingNumber(String trackingNumber);

    List<TrackingHistory> findByStatus(ShipmentStatus status);
}
