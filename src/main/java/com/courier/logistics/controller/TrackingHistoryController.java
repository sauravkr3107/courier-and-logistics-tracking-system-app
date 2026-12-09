package com.courier.logistics.controller;

import com.courier.logistics.entity.TrackingHistory;
import com.courier.logistics.enums.ShipmentStatus;
import com.courier.logistics.service.TrackingHistoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tracking-history")
public class TrackingHistoryController {

    private final TrackingHistoryService trackingHistoryService;

    public TrackingHistoryController(TrackingHistoryService trackingHistoryService) {
        this.trackingHistoryService = trackingHistoryService;
    }

    @GetMapping
    public List<TrackingHistory> getAllTrackingHistory() {
        return trackingHistoryService.getAllTrackingHistory();
    }

    @GetMapping("/{id}")
    public TrackingHistory getTrackingHistoryById(@PathVariable Long id) {
        return trackingHistoryService.getTrackingHistoryById(id);
    }

    @GetMapping("/tracking/{trackingNumber}")
    public List<TrackingHistory> getTrackingHistoryByTrackingNumber(@PathVariable String trackingNumber) {
        return trackingHistoryService.getTrackingHistoryByTrackingNumber(trackingNumber);
    }

    @GetMapping("/status/{status}")
    public List<TrackingHistory> getTrackingHistoryByStatus(@PathVariable ShipmentStatus status) {
        return trackingHistoryService.getTrackingHistoryByStatus(status);
    }
}
