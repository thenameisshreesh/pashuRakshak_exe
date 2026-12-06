package com.pashurakshak.goshala;

import com.pashurakshak.goshala.dto.Dtos.*;
import com.pashurakshak.goshala.service.ApiException;
import com.pashurakshak.goshala.service.GoshalaService;
import com.pashurakshak.goshala.service.VerificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class VerificationFlowTests {
    @Autowired GoshalaService goshalas;
    @Autowired VerificationService verification;

    private static AddCowRequest cow(String tag) {
        return new AddCowRequest(tag, "Gauri", "Gir", 12, "Female", "Old", null);
    }

    @Test
    void validForeignUnknownAndDuplicate() {
        GoshalaSummary a = goshalas.create("Alpha Goshala", 2, null);
        GoshalaSummary b = goshalas.create("Beta Goshala", 2, null);
        assertTrue(a.code().startsWith("G"));
        assertNotEquals(a.code(), b.code());

        String tagA = goshalas.nextTag(a.code()).tagId();
        goshalas.addCow(a.code(), cow(tagA));
        String tagB = goshalas.nextTag(b.code()).tagId();
        goshalas.addCow(b.code(), cow(tagB));

        assertEquals("VALID", verification.check(a.code(), tagA).status());
        TagCheckResponse foreign = verification.check(a.code(), tagB);
        assertEquals("FOREIGN", foreign.status());
        assertEquals(b.code(), foreign.ownerGoshalaCode());
        assertEquals("UNKNOWN", verification.check(a.code(), "NOPE-1").status());

        ApiException dup = assertThrows(ApiException.class, () -> goshalas.addCow(b.code(), cow(tagA)));
        assertEquals(409, dup.getStatus().value());
        assertThrows(ApiException.class, () -> goshalas.detail("G9999"));

        VerificationSummary s = verification.save(new SaveVerificationRequest(a.code(), List.of(
                new LogEntry(tagA, "VALID", null, Instant.now()),
                new LogEntry(tagB, "VALID", null, Instant.now()))));
        assertEquals(1, s.validCount());
        assertEquals(1, s.invalidCount());
    }
}
