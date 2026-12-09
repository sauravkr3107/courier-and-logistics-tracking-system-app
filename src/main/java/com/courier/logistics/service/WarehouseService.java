package com.courier.logistics.service;

import com.courier.logistics.entity.Warehouse;
import com.courier.logistics.exception.BadRequestException;
import com.courier.logistics.exception.ResourceNotFoundException;
import com.courier.logistics.repository.ShipmentRepository;
import com.courier.logistics.repository.WarehouseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final ShipmentRepository shipmentRepository;

    public WarehouseService(WarehouseRepository warehouseRepository, ShipmentRepository shipmentRepository) {
        this.warehouseRepository = warehouseRepository;
        this.shipmentRepository = shipmentRepository;
    }

    @Transactional
    public Warehouse createWarehouse(Warehouse warehouse) {
        String contactNo = warehouse.getContactNo().trim();

        if (warehouseRepository.existsByContactNo(contactNo)) {
            throw new BadRequestException("Warehouse contact number already exists: " + contactNo);
        }

        warehouse.setContactNo(contactNo);
        return warehouseRepository.save(warehouse);
    }

    @Transactional(readOnly = true)
    public List<Warehouse> getAllWarehouses() {
        return warehouseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Warehouse getWarehouseById(Long id) {
        return findWarehouseById(id);
    }

    @Transactional(readOnly = true)
    public List<Warehouse> getWarehousesByLocation(String location) {
        return warehouseRepository.findByLocationContainingIgnoreCase(location);
    }

    @Transactional(readOnly = true)
    public List<Warehouse> getWarehousesByCapacity(Integer capacity) {
        return warehouseRepository.findByCapacity(capacity);
    }

    @Transactional(readOnly = true)
    public List<Warehouse> getWarehousesByCapacityGreaterThan(Integer capacity) {
        return warehouseRepository.findByCapacityGreaterThan(capacity);
    }

    @Transactional
    public Warehouse updateWarehouse(Long id, Warehouse updatedWarehouse) {
        Warehouse existingWarehouse = findWarehouseById(id);

        String contactNo = updatedWarehouse.getContactNo().trim();

        if (warehouseRepository.existsByContactNoAndIdNot(contactNo, id)) {
            throw new BadRequestException("Warehouse contact number already exists: " + contactNo);
        }

        existingWarehouse.setName(updatedWarehouse.getName());
        existingWarehouse.setLocation(updatedWarehouse.getLocation());
        existingWarehouse.setCapacity(updatedWarehouse.getCapacity());
        existingWarehouse.setContactNo(contactNo);

        return warehouseRepository.save(existingWarehouse);
    }

    @Transactional
    public void deleteWarehouse(Long id) {
        Warehouse warehouse = findWarehouseById(id);

        // Business rule: prevent deletion if a shipment exists for this warehouse.
        if (shipmentRepository.existsByWarehouseId(id)) {
            throw new BadRequestException("Warehouse cannot be deleted because a shipment exists");
        }

        warehouseRepository.delete(warehouse);
    }

    private Warehouse findWarehouseById(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with id: " + id));
    }
}
