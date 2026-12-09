package com.courier.logistics.service;

import com.courier.logistics.entity.Customer;
import com.courier.logistics.entity.Shipment;
import com.courier.logistics.enums.ShipmentStatus;
import com.courier.logistics.exception.BadRequestException;
import com.courier.logistics.exception.ResourceNotFoundException;
import com.courier.logistics.repository.CustomerRepository;
import com.courier.logistics.repository.ShipmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ShipmentRepository shipmentRepository;

    public CustomerService(CustomerRepository customerRepository, ShipmentRepository shipmentRepository) {
        this.customerRepository = customerRepository;
        this.shipmentRepository = shipmentRepository;
    }

    @Transactional
    public Customer createCustomer(Customer customer) {
        String email = customer.getEmail().trim().toLowerCase();
        String phone = customer.getPhone().trim();

        validateUniqueEmailAndPhone(email, phone, null);

        customer.setEmail(email);
        customer.setPhone(phone);

        return customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Customer getCustomerById(Long id) {
        return findCustomerById(id);
    }

    @Transactional(readOnly = true)
    public Customer getCustomerByEmail(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        return customerRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));
    }

    @Transactional(readOnly = true)
    public Customer getCustomerByPhone(String phone) {
        return customerRepository.findByPhone(phone.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with phone: " + phone));
    }

    @Transactional
    public Customer updateCustomer(Long id, Customer updatedCustomer) {
        Customer existingCustomer = findCustomerById(id);

        String email = updatedCustomer.getEmail().trim().toLowerCase();
        String phone = updatedCustomer.getPhone().trim();

        validateUniqueEmailAndPhone(email, phone, id);

        existingCustomer.setName(updatedCustomer.getName());
        existingCustomer.setEmail(email);
        existingCustomer.setPhone(phone);
        existingCustomer.setAddress(updatedCustomer.getAddress());

        return customerRepository.save(existingCustomer);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = findCustomerById(id);

        // Business rule: a customer with an active shipment cannot be deleted.
        boolean hasActiveShipment = shipmentRepository.existsByCustomerIdAndStatusNotIn(
                id, List.of(ShipmentStatus.DELIVERED, ShipmentStatus.CANCELLED));

        if (hasActiveShipment) {
            throw new BadRequestException("Customer cannot be deleted because an active shipment exists");
        }

        // Only completed/cancelled shipments remain. Remove them first so the
        // database foreign key does not stop the customer deletion.
        List<Shipment> oldShipments = shipmentRepository.findByCustomerId(id);
        if (!oldShipments.isEmpty()) {
            shipmentRepository.deleteAll(oldShipments);
        }

        customerRepository.delete(customer);
    }

    @Transactional(readOnly = true)
    public Page<Customer> getCustomersWithPagination(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return customerRepository.findAll(PageRequest.of(page, size, sort));
    }

    private Customer findCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    private void validateUniqueEmailAndPhone(String email, String phone, Long currentCustomerId) {
        if (currentCustomerId == null) {
            if (customerRepository.existsByEmail(email)) {
                throw new BadRequestException("Customer email already exists: " + email);
            }
            if (customerRepository.existsByPhone(phone)) {
                throw new BadRequestException("Customer phone already exists: " + phone);
            }
        } else {
            if (customerRepository.existsByEmailAndIdNot(email, currentCustomerId)) {
                throw new BadRequestException("Customer email already exists: " + email);
            }
            if (customerRepository.existsByPhoneAndIdNot(phone, currentCustomerId)) {
                throw new BadRequestException("Customer phone already exists: " + phone);
            }
        }
    }
}
