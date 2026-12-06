package com.pashurakshak.goshala.controller;

import com.pashurakshak.goshala.dto.Dtos.*;
import com.pashurakshak.goshala.service.VerificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class VerificationController {
    private final VerificationService service;

    public VerificationController(VerificationService service) {
        this.service = service;
    }

    @GetMapping("/verify/tag/{tagId}")
    public TagCheckResponse check(@PathVariable String tagId, @RequestParam String goshalaCode) {
        return service.check(goshalaCode, tagId);
    }

    @PostMapping("/verifications")
    public ResponseEntity<VerificationSummary> save(@Valid @RequestBody SaveVerificationRequest req) {
        return ResponseEntity.status(201).body(service.save(req));
    }

    @GetMapping("/verifications")
    public List<VerificationSummary> history(@RequestParam String goshalaCode) {
        return service.history(goshalaCode);
    }
}
