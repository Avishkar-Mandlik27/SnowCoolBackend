package com.snowCool.controller;

import com.snowCool.dto.CustomerDTO;
import com.snowCool.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.snowCool.config.JwtUtil;
import com.snowCool.repositories.UserRepository;
import com.snowCool.model.User;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {
    @Autowired
    private CustomerService customerService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtil jwtUtil;

    private User extractUser(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        try {
            String username = jwtUtil.getUsernameFromToken(token);
            User user = userRepository.findByUsername(username);
            if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token user");
            if (user.getActive() != null && !user.getActive()) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account disabled");
            }
            return user;
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
    }

    private boolean isAdmin(User user) {
        String role = user.getRole();
        return role != null && "ADMIN".equalsIgnoreCase(role.trim());
    }

    @PostMapping("/save")
    public CustomerDTO createCustomer(@RequestBody CustomerDTO customerDTO,
                                      @RequestHeader(value = "Authorization", required = false) String authHeader) {
        User user = extractUser(authHeader);
        String role = user.getRole();
        boolean allowed = isAdmin(user) || Boolean.TRUE.equals(user.getCanCreateCustomer());
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: insufficient permission");
        }
        return customerService.createCustomer(customerDTO);
    }

    @GetMapping("/getById/{id}")
    public CustomerDTO getCustomerById(@PathVariable int id,
                                       @RequestHeader(value = "Authorization", required = false) String authHeader) {
        User user = extractUser(authHeader);
        if (!isAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: only ADMIN can view customer details");
        }
        return customerService.getCustomerById(id);
    }

    @GetMapping("/getAllCustomers")
    public List<CustomerDTO> getAllCustomers(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        User user = extractUser(authHeader);
        if (!isAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: only ADMIN can list customers");
        }
        return customerService.getAllCustomers();
    }

    @GetMapping("/page")
    public Page<CustomerDTO> getCustomersPage(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestHeader(value = "Authorization", required = false) String authHeader) {
        User user = extractUser(authHeader);
        if (!isAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: only ADMIN can page customers");
        }
        return customerService.getCustomersPage(PageRequest.of(page, size));
    }

    @PutMapping("/update/{id}")
    public CustomerDTO updateCustomer(@PathVariable int id, @RequestBody CustomerDTO customerDTO,
                                      @RequestHeader(value = "Authorization", required = false) String authHeader) {
        User user = extractUser(authHeader);
        if (!isAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: only ADMIN can update customers");
        }
        return customerService.updateCustomer(id, customerDTO);
    }

    @DeleteMapping("/deleteById/{id}")
    public void deleteCustomer(@PathVariable int id,
                               @RequestHeader(value = "Authorization", required = false) String authHeader) {
        User user = extractUser(authHeader);
        if (!isAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: only ADMIN can delete customers");
        }
        customerService.deleteCustomer(id);
    }

    @GetMapping("/search")
    public List<CustomerDTO> search(@RequestParam(required = false) String name,
                                    @RequestParam(required = false) String contactNumber,
                                    @RequestParam(required = false) String email,
                                    @RequestHeader(value = "Authorization", required = false) String authHeader) {
        User user = extractUser(authHeader);
        if (!isAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: only ADMIN can search customers");
        }
        return customerService.search(name, contactNumber, email);
    }
}
