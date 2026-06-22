package com.jsubsidy.service;

import com.jsubsidy.entity.Employer;
import com.jsubsidy.repository.EmployerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployerService {
    private final EmployerRepository employerRepository;

    public List<Employer> findAll() {
        return employerRepository.findAll();
    }

    public Employer findById(Long id) {
        return employerRepository.findById(id).orElseThrow(() -> new RuntimeException("用人单位不存在: " + id));
    }

    public Employer save(Employer employer) {
        return employerRepository.save(employer);
    }
}
