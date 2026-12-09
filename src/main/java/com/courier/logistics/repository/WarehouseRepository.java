package com.courier.logistics.repository;

import com.courier.logistics.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    List<Warehouse> findByLocationContainingIgnoreCase(String location);

    List<Warehouse> findByCapacity(Integer capacity);

    List<Warehouse> findByCapacityGreaterThan(Integer capacity);

    boolean existsByContactNo(String contactNo);

    boolean existsByContactNoAndIdNot(String contactNo, Long id);
}
