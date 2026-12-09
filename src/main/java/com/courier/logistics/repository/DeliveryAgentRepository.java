package com.courier.logistics.repository;

import com.courier.logistics.entity.DeliveryAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryAgentRepository extends JpaRepository<DeliveryAgent, Long> {

    Optional<DeliveryAgent> findByVehicleNo(String vehicleNo);

    Optional<DeliveryAgent> findByPhone(String phone);

    List<DeliveryAgent> findByRatingGreaterThan(Double rating);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    boolean existsByVehicleNo(String vehicleNo);

    boolean existsByVehicleNoAndIdNot(String vehicleNo, Long id);
}
