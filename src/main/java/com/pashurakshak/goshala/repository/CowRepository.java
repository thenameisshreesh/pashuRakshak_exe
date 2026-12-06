package com.pashurakshak.goshala.repository;

import com.pashurakshak.goshala.model.Cow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface CowRepository extends JpaRepository<Cow, Long> {
    boolean existsByTagIdIgnoreCase(String tagId);

    @Query("select c from Cow c join fetch c.goshala where upper(c.tagId) = upper(?1)")
    Optional<Cow> findByTagIdWithGoshala(String tagId);

    List<Cow> findByGoshalaIdOrderByIdAsc(Long goshalaId);

    long countByGoshalaId(Long goshalaId);
}
