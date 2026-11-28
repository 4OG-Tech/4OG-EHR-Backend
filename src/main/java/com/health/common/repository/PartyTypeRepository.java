package com.health.common.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.health.model.entity.PartyType;

@Repository
public interface PartyTypeRepository extends JpaRepository<PartyType, String> {

	List<PartyType> findAllByParentType_PartyTypeId(String parentTypeId);
	
	Optional<PartyType> findByPartyTypeId(String partyTypeId);
	
}
