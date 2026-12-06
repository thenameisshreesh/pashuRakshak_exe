package com.pashurakshak.goshala.repository;

import com.pashurakshak.goshala.model.VerificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VerificationLogRepository extends JpaRepository<VerificationLog, Long> {
    List<VerificationLog> findBySessionIdOrderByScannedAtAsc(Long sessionId);
}
