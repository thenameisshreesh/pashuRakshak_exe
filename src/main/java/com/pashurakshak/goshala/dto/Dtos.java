package com.pashurakshak.goshala.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public final class Dtos {
    private Dtos() {}

    public record CowDto(Long id, String tagId, String name, String breed, Integer ageYears,
                         String gender, String condition, String notes) {}

    public record GoshalaSummary(Long id, String code, String name, String imageUrl,
                                 int declaredCowCount, long registeredCowCount) {}

    public record GoshalaDetail(Long id, String code, String name, String imageUrl,
                                int declaredCowCount, long registeredCowCount, List<CowDto> cows) {}

    public record AddCowRequest(@NotBlank @Size(max = 64) String tagId,
                                @NotBlank @Size(max = 120) String name,
                                @Size(max = 80) String breed,
                                @Min(0) @Max(60) Integer ageYears,
                                @Size(max = 16) String gender,
                                @Size(max = 32) String condition,
                                @Size(max = 500) String notes) {}

    public record NextTagResponse(String tagId) {}

    /** status: VALID | FOREIGN | UNKNOWN */
    public record TagCheckResponse(String tagId, String status, String ownerGoshalaCode,
                                   String ownerGoshalaName, String cowName) {}

    public record LogEntry(@NotBlank String tagId, @NotBlank String status,
                           String ownerGoshalaCode, Instant scannedAt) {}

    public record SaveVerificationRequest(@NotBlank String goshalaCode,
                                          @NotNull @Valid List<LogEntry> logs) {}

    public record VerificationSummary(Long id, String goshalaCode, int totalScans, int validCount,
                                      int invalidCount, Instant createdAt, List<LogEntry> logs) {}
}
