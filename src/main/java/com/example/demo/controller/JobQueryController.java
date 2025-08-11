package com.example.demo.controller;

import com.example.demo.dto.JobDTO;
import com.example.demo.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class JobQueryController {

    private final JobService jobService;

    @GetMapping("/jobs")
    public Page<JobDTO> list(
            @RequestParam(required = false) String function,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Long postedAfter,
            @RequestParam(required = false) Long postedBefore,
            Pageable pageable
    ) {
        return jobService.search(function, location, postedAfter, postedBefore, pageable);
    }

}
