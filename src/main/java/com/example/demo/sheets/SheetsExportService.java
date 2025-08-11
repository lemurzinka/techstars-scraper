package com.example.demo.sheets;

import com.example.demo.domain.entity.Job;
import com.example.demo.domain.entity.Location;
import com.example.demo.domain.entity.Tag;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.AppendValuesResponse;
import com.google.api.services.sheets.v4.model.ValueRange;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SheetsExportService {

    private final Sheets sheets;

    public void appendJobs(String spreadsheetId, String sheetName, List<Job> jobs, boolean includeHeader) throws Exception {
        List<List<Object>> values = new ArrayList<>();

        if (includeHeader) {
            values.add(List.of("Position", "Company", "Job URL", "PostedAt", "Locations", "Tags"));
        }

        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        for (Job j : jobs) {
            String locations = j.getLocations() == null ? "" :
                    j.getLocations().stream().map(Location::toString).collect(Collectors.joining(", "));
            String tags = j.getTags() == null ? "" :
                    j.getTags().stream().map(Tag::toString).collect(Collectors.joining(", "));
            String posted = j.getPostedAtEpochSec() == null ? "" :
                    Instant.ofEpochSecond(j.getPostedAtEpochSec())
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                            .format(fmt);

            values.add(List.of(
                    nullToEmpty(j.getPositionName()),
                    nullToEmpty(j.getOrganization() != null ? j.getOrganization().getTitle() : ""),
                    nullToEmpty(j.getJobPageUrl()),
                    posted,
                    locations,
                    tags
            ));
        }


        ValueRange body = new ValueRange().setValues(values);
        AppendValuesResponse resp = sheets.spreadsheets().values()
                .append(spreadsheetId, sheetName + "!A1", body)
                .setValueInputOption("RAW")
                .setInsertDataOption("INSERT_ROWS")
                .execute();
    }

    private static String nullToEmpty(String s) { return s == null ? "" : s; }
}