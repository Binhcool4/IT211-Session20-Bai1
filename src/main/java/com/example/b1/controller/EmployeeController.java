package com.example.b1.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        return ResponseEntity.ok(Map.of(
                "status", "Thanh cong",
                "data", "Chao mung ban den voi He thong Quan ly Nhan su (EMS)"
        ));
    }
}