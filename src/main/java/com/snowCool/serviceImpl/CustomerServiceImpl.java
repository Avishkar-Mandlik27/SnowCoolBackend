package com.snowCool.serviceImpl;

import com.snowCool.dto.CustomerDTO;
import com.snowCool.model.Customer;
import com.snowCool.repositories.CustomerRepository;
import com.snowCool.service.CustomerService;
import com.snowCool.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl implements CustomerService {
    @Autowired
    private CustomerRepository customerRepository;

    private Customer dtoToEntity(CustomerDTO dto) {
        Customer c = new Customer();
        c.setName(dto.getName());
        c.setAddress(dto.getAddress());
        c.setContactNumber(dto.getContactNumber());
        c.setEmail(dto.getEmail());
        return c;
    }

    private CustomerDTO entityToDto(Customer c) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(c.getId());      
        dto.setName(c.getName());
        dto.setAddress(c.getAddress());
        dto.setContactNumber(c.getContactNumber());
        dto.setEmail(c.getEmail());
        return dto;
    }

    @Override
    public CustomerDTO createCustomer(CustomerDTO customerDTO) {
        Customer customer = dtoToEntity(customerDTO);
        Customer saved = customerRepository.save(customer);
        return entityToDto(saved);
    }

    @Override
    public CustomerDTO getCustomerById(int id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomException("Customer not found with id: " + id));
        return entityToDto(customer);
    }

    @Override
    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public CustomerDTO updateCustomer(int id, CustomerDTO customerDTO) {
        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new CustomException("Customer not found with id: " + id));
        existing.setName(customerDTO.getName());
        existing.setAddress(customerDTO.getAddress());
        existing.setContactNumber(customerDTO.getContactNumber());
        existing.setEmail(customerDTO.getEmail());
        Customer updated = customerRepository.save(existing);
        return entityToDto(updated);
    }

    @Override
    public void deleteCustomer(int id) {
        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new CustomException("Customer not found with id: " + id));
        customerRepository.delete(existing);
    }

    @Override
    public Page<CustomerDTO> getCustomersPage(Pageable pageable) {
        return customerRepository.findAll(pageable)
            .map(this::entityToDto);
    }

    @Override
    public List<CustomerDTO> search(String name, String contactNumber, String email) {
        return customerRepository.search(name, contactNumber, email)
            .stream()
            .map(this::entityToDto)
            .collect(java.util.stream.Collectors.toList());
    }
}
