package com.health.common.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.SequenceValueItem;
import jakarta.persistence.LockModeType;

@Repository
public interface SequenceValueItemRepository extends JpaRepository<SequenceValueItem, String> {
	
	// Fetches the entity with a row lock to ensure consistency during updates
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SequenceValueItem s WHERE s.seqName = :seqName")
    Optional<SequenceValueItem> findBySeqNameForUpdate(@Param("seqName") String seqName);
		
}
