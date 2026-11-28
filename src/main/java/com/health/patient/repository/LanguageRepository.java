package com.health.patient.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.PreferLanguage;

@Repository
public interface LanguageRepository extends JpaRepository<PreferLanguage, String> {

    
    @Query("SELECT pl.languages FROM PreferLanguage pl WHERE pl.abbreviation = :langCode OR pl.langCode = :langCode")
    String getLanguageByCode(@Param("langCode") String langCode);
    
    @Query("SELECT l FROM PreferLanguage l WHERE LOWER(l.languages) LIKE LOWER(CONCAT(:languages, '%')) ORDER BY l.languages ASC")
    List<PreferLanguage> findByLanguagesContainingIgnoreCase(@Param("languages") String search, Pageable pageable);


}
