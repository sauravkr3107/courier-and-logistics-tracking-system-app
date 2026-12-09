package com.courier.logistics.service;

import com.courier.logistics.entity.TrackingHistory;
import com.courier.logistics.enums.ShipmentStatus;
import com.courier.logistics.exception.ResourceNotFoundException;
import com.courier.logistics.repository.TrackingHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TrackingHistoryService {

    private final TrackingHistoryRepository trackingHistoryRepository;

    public TrackingHistoryService(TrackingHistoryRepository trackingHistoryRepository) {
        this.trackingHistoryRepository = trackingHistoryRepository;
    }

    @Transactional(readOnly = true)
    public List<TrackingHistory> getAllTrackingHistory() {
        return trackingHistoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public TrackingHistory getTrackingHistoryById(Long id) {
        return trackingHistoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking history not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<TrackingHistory> getTrackingHistoryByTrackingNumber(String trackingNumber) {
        return trackingHistoryRepository.findByShipmentTrackingNumber(trackingNumber.trim().toUpperCase());
    }

    @Transactional(readOnly = true)
    public List<TrackingHistory> getTrackingHistoryByStatus(ShipmentStatus status) {
        return trackingHistoryRepository.findByStatus(status);
    }
}
