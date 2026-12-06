package com.pashurakshak.goshala.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/** Uploads goshala photos to a public Supabase Storage bucket. */
@Service
public class StorageService {
    private final String supabaseUrl;
    private final String serviceKey;
    private final String bucket;

    public StorageService(@Value("${supabase.url:}") String supabaseUrl,
                          @Value("${supabase.service-key:}") String serviceKey,
                          @Value("${supabase.bucket:goshala-photos}") String bucket) {
        this.supabaseUrl = supabaseUrl.endsWith("/") ? supabaseUrl.substring(0, supabaseUrl.length() - 1) : supabaseUrl;
        this.serviceKey = serviceKey;
        this.bucket = bucket;
    }

    public boolean isConfigured() {
        return !supabaseUrl.isBlank() && !serviceKey.isBlank();
    }

    /** Returns the public URL, or null when no file / storage not configured. */
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        if (!isConfigured()) return null;
        String type = file.getContentType() == null ? "image/jpeg" : file.getContentType();
        String ext = type.contains("png") ? "png" : type.contains("webp") ? "webp" : "jpg";
        String path = UUID.randomUUID() + "." + ext;
        try {
            RestClient.create().post()
                    .uri(supabaseUrl + "/storage/v1/object/" + bucket + "/" + path)
                    .header("Authorization", "Bearer " + serviceKey)
                    .header("apikey", serviceKey)
                    .contentType(MediaType.parseMediaType(type))
                    .body(file.getBytes())
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Photo upload failed: " + e.getMessage());
        }
        return supabaseUrl + "/storage/v1/object/public/" + bucket + "/" + path;
    }
}
