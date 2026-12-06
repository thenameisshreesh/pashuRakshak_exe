package com.pashurakshak.goshala.service;

import com.pashurakshak.goshala.dto.Dtos.*;
import com.pashurakshak.goshala.model.Cow;
import com.pashurakshak.goshala.model.Goshala;
import com.pashurakshak.goshala.model.VerificationLog;
import com.pashurakshak.goshala.model.VerificationSession;
import com.pashurakshak.goshala.repository.CowRepository;
import com.pashurakshak.goshala.repository.VerificationLogRepository;
import com.pashurakshak.goshala.repository.VerificationSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class VerificationService {
    private final GoshalaService goshalaService;
    private final CowRepository cows;
    private final VerificationSessionRepository sessions;
    private final VerificationLogRepository logs;

    public VerificationService(GoshalaService goshalaService, CowRepository cows,
                               VerificationSessionRepository sessions, VerificationLogRepository logs) {
        this.goshalaService = goshalaService;
        this.cows = cows;
        this.sessions = sessions;
        this.logs = logs;
    }

    @Transactional(readOnly = true)
    public TagCheckResponse check(String goshalaCode, String tagId) {
        Goshala g = goshalaService.require(goshalaCode);
        String tag = tagId.trim();
        return cows.findByTagIdWithGoshala(tag)
                .map(c -> classify(g, c))
                .orElse(new TagCheckResponse(tag, "UNKNOWN", null, null, null));
    }

    static TagCheckResponse classify(Goshala scanning, Cow cow) {
        Goshala owner = cow.getGoshala();
        boolean same = owner.getId().equals(scanning.getId());
        return new TagCheckResponse(cow.getTagId(), same ? "VALID" : "FOREIGN",
                owner.getCode(), owner.getName(), cow.getName());
    }

    /** Re-classifies every log server-side so clients cannot fake VALID entries. */
    @Transactional
    public VerificationSummary save(SaveVerificationRequest req) {
        Goshala g = goshalaService.require(req.goshalaCode());
        VerificationSession s = new VerificationSession();
        s.setGoshala(g);
        s = sessions.saveAndFlush(s);

        int valid = 0, invalid = 0;
        for (LogEntry e : req.logs()) {
            TagCheckResponse r = check(g.getCode(), e.tagId());
            VerificationLog l = new VerificationLog();
            l.setSession(s);
            l.setTagId(e.tagId().trim());
            l.setStatus(r.status());
            l.setOwnerGoshalaCode(r.ownerGoshalaCode());
            l.setScannedAt(e.scannedAt() != null ? e.scannedAt() : Instant.now());
            logs.save(l);
            if ("VALID".equals(r.status())) valid++; else invalid++;
        }
        s.setTotalScans(req.logs().size());
        s.setValidCount(valid);
        s.setInvalidCount(invalid);
        sessions.save(s);
        return toSummary(s, g.getCode());
    }

    @Transactional(readOnly = true)
    public List<VerificationSummary> history(String goshalaCode) {
        Goshala g = goshalaService.require(goshalaCode);
        return sessions.findByGoshalaIdOrderByCreatedAtDesc(g.getId()).stream()
                .map(s -> toSummary(s, g.getCode())).toList();
    }

    private VerificationSummary toSummary(VerificationSession s, String code) {
        List<LogEntry> entries = logs.findBySessionIdOrderByScannedAtAsc(s.getId()).stream()
                .map(l -> new LogEntry(l.getTagId(), l.getStatus(), l.getOwnerGoshalaCode(), l.getScannedAt()))
                .toList();
        return new VerificationSummary(s.getId(), code, s.getTotalScans(), s.getValidCount(),
                s.getInvalidCount(), s.getCreatedAt(), entries);
    }
}
