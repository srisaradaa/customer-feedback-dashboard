package com.feedback.customerFeedback.controller;

import com.feedback.customerFeedback.model.feedback;
import com.feedback.customerFeedback.service.feedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.io.ByteArrayInputStream;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/feedback")
public class feedbackController {

    private final feedbackService service;
    public feedbackController(feedbackService service){
        this.service=service;
    }

    @PostMapping
    public ResponseEntity<feedback> addFeedback(@RequestBody feedback fb){
        feedback saved = service.saveFeedback(fb);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public List<feedback> getAllFeedback() {
        return service.getAllFeedback();
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary(){
        return service.getSummary();
    }

    @GetMapping("/export/csv")
    public ResponseEntity<Resource> exportToCSV() {
        ByteArrayInputStream stream = service.exportToCSV();
        InputStreamResource resource = new InputStreamResource(stream);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=feedback.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(resource);
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<Resource> exportToPDF() {
        ByteArrayInputStream stream = service.exportToPDF();
        InputStreamResource resource = new InputStreamResource(stream);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=feedback.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }

}