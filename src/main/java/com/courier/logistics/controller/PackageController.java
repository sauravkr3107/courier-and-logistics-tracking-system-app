package com.courier.logistics.controller;

import com.courier.logistics.entity.PackageEntity;
import com.courier.logistics.enums.PackageType;
import com.courier.logistics.service.PackageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/packages")
public class PackageController {

    private final PackageService packageService;

    public PackageController(PackageService packageService) {
        this.packageService = packageService;
    }

    @GetMapping
    public List<PackageEntity> getAllPackages() {
        return packageService.getAllPackages();
    }

    @GetMapping("/{id}")
    public PackageEntity getPackageById(@PathVariable Long id) {
        return packageService.getPackageById(id);
    }

    @GetMapping("/type/{packageType}")
    public List<PackageEntity> getPackagesByType(@PathVariable PackageType packageType) {
        return packageService.getPackagesByType(packageType);
    }
}
