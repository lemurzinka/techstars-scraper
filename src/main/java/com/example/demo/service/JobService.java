package com.example.demo.service;

import com.example.demo.domain.entity.Job;
import com.example.demo.domain.repository.JobRepository;
import com.example.demo.dto.JobDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.JoinType;
import java.util.Locale;



@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;


    @Transactional(readOnly = true)
    public Page<JobDTO> search(String function, String location, Long after, Long before, Pageable pageable) {
        Specification<Job> spec = (root, query, cb) -> cb.conjunction();

        if (function != null && !function.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("laborFunction"), function));
        }

        if (location != null && !location.isBlank()) {
            spec = spec.and((root, q, cb) -> {
                var loc = root.join("locations", JoinType.LEFT);
                String like = "%" + location.toLowerCase(Locale.ENGLISH) + "%";
                return cb.or(
                        cb.like(cb.lower(loc.get("rawText")), like),
                        cb.like(cb.lower(loc.get("city")), like),
                        cb.like(cb.lower(loc.get("region")), like),
                        cb.like(cb.lower(loc.get("country")), like)
                );
            });
        }

        if (after != null)
            spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("postedAtEpochSec"), after));

        if (before != null)
            spec = spec.and((root, q, cb) -> cb.lessThanOrEqualTo(root.get("postedAtEpochSec"), before));

        Page<Job> page = jobRepository.findAll(spec, pageable);
        return page.map(JobDTO::fromEntity);
    }




}
