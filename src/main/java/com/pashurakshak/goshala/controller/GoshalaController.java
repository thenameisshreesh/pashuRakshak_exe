package com.pashurakshak.goshala.controller;

import com.pashurakshak.goshala.dto.Dtos.*;
import com.pashurakshak.goshala.service.GoshalaService;
import com.pashurakshak.goshala.service.StorageService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class GoshalaController {
    private final GoshalaService service;
    private final StorageService storage;

    public GoshalaController(GoshalaService service, StorageService storage) {
        this.service = service;
        this.storage = storage;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("status", "UP");
        m.put("service", "pashurakshak-goshala-backend");
        m.put("photoStorageConfigured", storage.isConfigured());
        m.put("timestamp", Instant.now());
        return m;
    }

    @GetMapping("/goshalas")
    public List<GoshalaSummary> list() {
        return service.list();
    }

    @GetMapping("/goshalas/{code}")
    public GoshalaDetail detail(@PathVariable String code) {
        return service.detail(code);
    }

    @PostMapping(value = "/goshalas", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GoshalaSummary> create(@RequestParam String name,
                                                 @RequestParam int declaredCowCount,
                                                 @RequestPart(required = false) MultipartFile image) {
        String url = storage.upload(image);
        return ResponseEntity.status(201).body(service.create(name, declaredCowCount, url));
    }

    @GetMapping("/goshalas/{code}/next-tag-id")
    public NextTagResponse nextTag(@PathVariable String code) {
        return service.nextTag(code);
    }

    @PostMapping("/goshalas/{code}/cows")
    public ResponseEntity<CowDto> addCow(@PathVariable String code, @Valid @RequestBody AddCowRequest req) {
        return ResponseEntity.status(201).body(service.addCow(code, req));
    }
}
