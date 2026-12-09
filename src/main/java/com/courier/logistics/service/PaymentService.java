package com.courier.logistics.service;

import com.courier.logistics.entity.Payment;
import com.courier.logistics.enums.PaymentStatus;
import com.courier.logistics.exception.BadRequestException;
import com.courier.logistics.exception.ResourceNotFoundException;
import com.courier.logistics.repository.PaymentRepository;
import com.courier.logistics.repository.ShipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ShipmentRepository shipmentRepository;

    public PaymentService(PaymentRepository paymentRepository, ShipmentRepository shipmentRepository) {
        this.paymentRepository = paymentRepository;
        this.shipmentRepository = shipmentRepository;
    }

    @Transactional(readOnly = true)
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Payment getPaymentById(Long id) {
        return findPaymentById(id);
    }

    @Transactional
    public Payment updatePaymentStatus(Long id, PaymentStatus paymentStatus) {
        Payment payment = findPaymentById(id);
        payment.setPaymentStatus(paymentStatus);

        return paymentRepository.save(payment);
    }

    @Transactional
    public void deletePayment(Long id) {
        Payment payment = findPaymentById(id);

        // A shipment must always have a payment, so a linked payment cannot be deleted.
        if (shipmentRepository.existsByPaymentId(id)) {
            throw new BadRequestException("Payment cannot be deleted because it is linked to a shipment");
        }

        paymentRepository.delete(payment);
    }

    private Payment findPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
    }
}
