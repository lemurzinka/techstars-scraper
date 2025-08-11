package com.example.demo.domain.repository;

import com.example.demo.domain.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {
    boolean existsByJobPageUrl(String jobPageUrl);
    Optional<Job> findByJobPageUrl(String jobPageUrl);
    List<Job> findByLaborFunctionContainingIgnoreCase(String keyword);
}
