package com.health.messages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.AssignMessage;

@Repository
public interface AssignMessageRepository extends JpaRepository<AssignMessage, String> {
	
	
	@Query(value = "SELECT * FROM ASSIGN_MESSAGE a WHERE a.DOCTOR_PARTY_ID IN :doctorPartyIds AND LOWER(CAST(a.NOTES AS CHAR)) LIKE CONCAT('%', LOWER(:search), '%') "
			+ "ORDER BY a.MESSAGE_ASSIGN_ID DESC ", nativeQuery = true)	
	List<AssignMessage> findByDoctorPartyIdAndNotes(@Param("doctorPartyIds") List<String> doctorPartyIds, @Param("search") String search);




}
