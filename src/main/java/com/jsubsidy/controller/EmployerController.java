package com.jsubsidy.controller;

import com.jsubsidy.dto.ApiResult;
import com.jsubsidy.entity.Employer;
import com.jsubsidy.service.EmployerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employers")
@RequiredArgsConstructor
public class EmployerController {
    private final EmployerService employerService;

    @GetMapping
    public ApiResult<List<Employer>> list() {
        return ApiResult.success(employerService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResult<Employer> detail(@PathVariable Long id) {
        return ApiResult.success(employerService.findById(id));
    }

    @PostMapping
    public ApiResult<Employer> create(@RequestBody Employer employer) {
        return ApiResult.success(employerService.save(employer));
    }
}
