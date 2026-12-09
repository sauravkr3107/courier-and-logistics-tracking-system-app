package com.courier.logistics.dto;

import com.courier.logistics.enums.PackageType;
import com.courier.logistics.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Request body used only for creating a Shipment.
 *
 * A Shipment needs references to an existing customer, warehouse and delivery
 * agent, plus the package and payment details. This DTO keeps the JSON simple
 * and avoids sending incomplete nested entities.
 */
@Getter
@Setter
@NoArgsConstructor
public class ShipmentRequest {

    /** Optional. If empty, the service generates a unique tracking number. */
    private String trackingNumber;

    @NotBlank(message = "Source is required")
    private String source;

    @NotBlank(message = "Destination is required")
    private String destination;

    @NotNull(message = "Weight is required")
    @Positive(message = "Weight must be greater than zero")
    private Double weight;

    @NotNull(message = "Delivery date is required")
    private LocalDate deliveryDate;

    @NotNull(message = "Customer id is required")
    private Long customerId;

    @NotNull(message = "Warehouse id is required")
    private Long warehouseId;

    @NotNull(message = "Delivery agent id is required")
    private Long deliveryAgentId;

    @NotNull(message = "Package type is required")
    private PackageType packageType;

    @NotNull(message = "Fragile flag is required")
    private Boolean fragile;

    @NotBlank(message = "Dimensions are required")
    private String dimensions;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    /** Optional. Defaults to the shipment source. */
    private String initialLocation;

    /** Optional. Defaults to "Shipment created". */
    private String remarks;
}
