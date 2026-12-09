package com.courier.logistics.service;

import com.courier.logistics.entity.PackageEntity;
import com.courier.logistics.enums.PackageType;
import com.courier.logistics.exception.ResourceNotFoundException;
import com.courier.logistics.repository.PackageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PackageService {

    private final PackageRepository packageRepository;

    public PackageService(PackageRepository packageRepository) {
        this.packageRepository = packageRepository;
    }

    @Transactional(readOnly = true)
    public List<PackageEntity> getAllPackages() {
        return packageRepository.findAll();
    }

    @Transactional(readOnly = true)
    public PackageEntity getPackageById(Long id) {
        return packageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Package not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<PackageEntity> getPackagesByType(PackageType packageType) {
        return packageRepository.findByPackageType(packageType);
    }
}
