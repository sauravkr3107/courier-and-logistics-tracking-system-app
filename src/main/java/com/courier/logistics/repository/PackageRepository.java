package com.courier.logistics.repository;

import com.courier.logistics.entity.PackageEntity;
import com.courier.logistics.enums.PackageType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PackageRepository extends JpaRepository<PackageEntity, Long> {

    List<PackageEntity> findByPackageType(PackageType packageType);
}
