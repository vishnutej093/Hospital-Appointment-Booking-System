package com.hospital.controller;

import com.hospital.dto.ApiDtos.*;
import com.hospital.entity.Department;
import com.hospital.repository.DepartmentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    private final DepartmentRepository departments;
    public DepartmentController(DepartmentRepository departments) { this.departments = departments; }

    @GetMapping
    public List<DepartmentResponse> list() {
        return departments.findAllByOrderByNameAsc().stream()
                .map(d -> new DepartmentResponse(d.getId(), d.getName(), d.getDescription())).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse create(@Valid @RequestBody DepartmentRequest request) {
        if (departments.existsByNameIgnoreCase(request.name().trim())) throw new IllegalArgumentException("Department already exists");
        Department d = departments.save(new Department(request.name().trim(), request.description()));
        return new DepartmentResponse(d.getId(), d.getName(), d.getDescription());
    }
}
