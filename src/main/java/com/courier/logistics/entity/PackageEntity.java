package com.courier.logistics.entity;

import com.courier.logistics.enums.PackageType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "packages")
@Getter
@Setter
@NoArgsConstructor
public class PackageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Package type is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PackageType packageType;

    @NotNull(message = "Fragile flag is required")
    @Column(nullable = false)
    private Boolean fragile;

    @NotBlank(message = "Dimensions are required")
    @Column(nullable = false)
    private String dimensions;
}
