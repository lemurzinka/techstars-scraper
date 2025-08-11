package com.example.demo.controller;



import com.example.demo.domain.entity.Job;
import com.example.demo.domain.repository.JobRepository;
import com.example.demo.sheets.SheetsExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import java.util.List;

@RestController
@RequiredArgsConstructor
public class ExportController {

    private final JobRepository repo;
    private final SheetsExportService sheetsExport;

    @PostMapping("/export/sheets")
    public ResponseEntity<?> exportToSheets(
            @RequestParam String spreadsheetId,
            @RequestParam(defaultValue = "Jobs") String sheetName,
            @RequestParam(defaultValue = "true") boolean header
    ) throws Exception {
        List<Job> jobs = repo.findAll();
        sheetsExport.appendJobs(spreadsheetId, sheetName, jobs, header);
        return ResponseEntity.ok("Exported " + jobs.size() + " jobs to Google Sheets: " + sheetName);
    }
}
