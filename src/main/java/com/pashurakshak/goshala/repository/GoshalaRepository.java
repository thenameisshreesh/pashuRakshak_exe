package com.pashurakshak.goshala.repository;

import com.pashurakshak.goshala.model.Goshala;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface GoshalaRepository extends JpaRepository<Goshala, Long> {
    Optional<Goshala> findByCodeIgnoreCase(String code);
}
