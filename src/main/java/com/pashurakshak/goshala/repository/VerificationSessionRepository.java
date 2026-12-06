package com.pashurakshak.goshala.repository;

import com.pashurakshak.goshala.model.VerificationSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VerificationSessionRepository extends JpaRepository<VerificationSession, Long> {
    List<VerificationSession> findByGoshalaIdOrderByCreatedAtDesc(Long goshalaId);
}
