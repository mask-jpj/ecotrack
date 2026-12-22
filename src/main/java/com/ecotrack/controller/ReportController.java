package com.ecotrack.controller;

import com.ecotrack.service.CsvExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.nio.charset.StandardCharsets;

@Controller
public class ReportController {
    private final CsvExportService csv;

    public ReportController(CsvExportService csv) {
        this.csv = csv;
    }

    @GetMapping("/reports/{name}.csv")
    public ResponseEntity<byte[]> export(@PathVariable String name) {
        byte[] body = csv.export(name).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ecotrack-" + name.replaceAll("[^a-z]", "") + ".csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(body);
    }
}
