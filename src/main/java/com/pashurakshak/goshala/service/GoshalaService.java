package com.pashurakshak.goshala.service;

import com.pashurakshak.goshala.dto.Dtos.*;
import com.pashurakshak.goshala.model.Cow;
import com.pashurakshak.goshala.model.Goshala;
import com.pashurakshak.goshala.repository.CowRepository;
import com.pashurakshak.goshala.repository.GoshalaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class GoshalaService {
    private final GoshalaRepository goshalas;
    private final CowRepository cows;

    public GoshalaService(GoshalaRepository goshalas, CowRepository cows) {
        this.goshalas = goshalas;
        this.cows = cows;
    }

    @Transactional(readOnly = true)
    public List<GoshalaSummary> list() {
        return goshalas.findAll().stream()
                .sorted((a, b) -> b.getId().compareTo(a.getId()))
                .map(g -> new GoshalaSummary(g.getId(), g.getCode(), g.getName(), g.getImageUrl(),
                        g.getDeclaredCowCount(), cows.countByGoshalaId(g.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public Goshala require(String code) {
        return goshalas.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Goshala ID '" + code.trim() + "' not found"));
    }

    @Transactional(readOnly = true)
    public GoshalaDetail detail(String code) {
        Goshala g = require(code);
        List<CowDto> list = cows.findByGoshalaIdOrderByIdAsc(g.getId()).stream().map(GoshalaService::toDto).toList();
        return new GoshalaDetail(g.getId(), g.getCode(), g.getName(), g.getImageUrl(),
                g.getDeclaredCowCount(), list.size(), list);
    }

    @Transactional
    public GoshalaSummary create(String name, int declaredCowCount, String imageUrl) {
        if (name == null || name.isBlank()) throw new ApiException(HttpStatus.BAD_REQUEST, "Goshala name is required");
        if (declaredCowCount < 1 || declaredCowCount > 5000)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Number of cows must be between 1 and 5000");
        Goshala g = new Goshala();
        g.setCode("TMP" + UUID.randomUUID().toString().substring(0, 10));
        g.setName(name.trim());
        g.setDeclaredCowCount(declaredCowCount);
        g.setImageUrl(imageUrl);
        g = goshalas.saveAndFlush(g);
        g.setCode(String.format("G%04d", g.getId()));
        g = goshalas.save(g);
        return new GoshalaSummary(g.getId(), g.getCode(), g.getName(), g.getImageUrl(), declaredCowCount, 0);
    }

    @Transactional(readOnly = true)
    public NextTagResponse nextTag(String code) {
        Goshala g = require(code);
        long n = cows.countByGoshalaId(g.getId()) + 1;
        String tag;
        do {
            tag = String.format("PR-%s-%03d", g.getCode(), n++);
        } while (cows.existsByTagIdIgnoreCase(tag));
        return new NextTagResponse(tag);
    }

    @Transactional
    public CowDto addCow(String code, AddCowRequest r) {
        Goshala g = require(code);
        String tag = r.tagId().trim();
        var existing = cows.findByTagIdWithGoshala(tag);
        if (existing.isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Tag " + tag + " is already registered to goshala " + existing.get().getGoshala().getCode());
        }
        if (cows.countByGoshalaId(g.getId()) >= g.getDeclaredCowCount()) {
            throw new ApiException(HttpStatus.CONFLICT, "All " + g.getDeclaredCowCount() + " declared cows are already registered");
        }
        Cow c = new Cow();
        c.setGoshala(g);
        c.setTagId(tag);
        c.setName(r.name().trim());
        c.setBreed(r.breed());
        c.setAgeYears(r.ageYears());
        c.setGender(r.gender());
        c.setCondition(r.condition());
        c.setNotes(r.notes());
        return toDto(cows.save(c));
    }

    static CowDto toDto(Cow c) {
        return new CowDto(c.getId(), c.getTagId(), c.getName(), c.getBreed(), c.getAgeYears(),
                c.getGender(), c.getCondition(), c.getNotes());
    }
}
