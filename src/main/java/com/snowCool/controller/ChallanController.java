package com.snowCool.controller;

import com.snowCool.dto.ChallanDTO;
import com.snowCool.service.ChallanService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.snowCool.config.JwtUtil;

@RestController
@RequestMapping("/api/v1/challans")
public class ChallanController {
    @Autowired
    private ChallanService challanService;

    @Autowired
    private JwtUtil jwtUtil;

    private String extractRole(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        try {
            String role = jwtUtil.getRoleFromToken(token);
            return role != null ? role.trim() : null;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
    }

    @PostMapping("/create")
    public ChallanDTO createChallan(@Valid @RequestBody ChallanDTO challanDTO,
                                    @RequestHeader(value = "Authorization", required = false) String authHeader) {
    	
    	System.out.println(challanDTO);
    	
        String role = extractRole(authHeader);
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: only ADMIN can create challans");
        }
        if (challanDTO.getCustomerId() == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid customerId: must be a valid customer id");
        }
        return challanService.createChallan(challanDTO);
    }

    @GetMapping("/getByChallanId/{id}")
    public ChallanDTO getChallanById(@PathVariable int id,
                                     @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String role = extractRole(authHeader);
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: only ADMIN can view challans");
        }
        return challanService.getChallanById(id);
    }

    @GetMapping("/getAllChallan")
    public List<ChallanDTO> getAllChallans(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        String role = extractRole(authHeader);
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: only ADMIN can list challans");
        }
        return challanService.getAllChallans();
    }

    @PutMapping("updateChallanById/{id}")
    public ChallanDTO updateChallan(@PathVariable int id, @RequestBody ChallanDTO challanDTO,
                                    @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String role = extractRole(authHeader);
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: only ADMIN can update challans");
        }
        return challanService.updateChallan(id, challanDTO);
    }

    @DeleteMapping("deleteChallanById/{id}")
    public void deleteChallan(@PathVariable int id,
                              @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String role = extractRole(authHeader);
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: only ADMIN can delete challans");
        }
        challanService.deleteChallan(id);
    }
}
