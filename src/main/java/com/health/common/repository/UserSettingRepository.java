package com.health.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.UserSetting;
import com.health.model.entity.UserSettingIdCK;
import com.health.users.dto.UserSettingDTO;

@Repository
public interface UserSettingRepository  extends JpaRepository<UserSetting, UserSettingIdCK> {
	
	@Query("SELECT us.value1 FROM UserSetting us WHERE us.partyId = :partyId AND us.id.settingTypeId = 'date-format'")
	String findDateFormatByPartyId(@Param("partyId") String partyId);
	
	 @Query("SELECT new com.health.users.dto.UserSettingDTO(us.id.settingTypeId, us.value1) " +
	           "FROM UserSetting us WHERE us.partyId = :partyId")
	    List<UserSettingDTO> findByPartyId(@Param("partyId") String partyId);
	 
	 @Query("SELECT new com.health.users.dto.UserSettingDTO(us.id.settingTypeId, us.value1) " +
	           "FROM UserSetting us WHERE us.id.userLoginId = :userLoginId")
	    List<UserSettingDTO> findByUserLoginId(@Param("userLoginId") String userLoginId);
	
	 @Query("SELECT new com.health.users.dto.UserSettingDTO(us.id.settingTypeId, us.value1) " +
	           "FROM UserSetting us WHERE us.partyId = :partyId")
	    List<UserSettingDTO> findSettingTypeIdAndValue1ByPatientPartyId(@Param("partyId") String partyId);

		@Query("SELECT us FROM UserSetting us WHERE us.partyId = :partyId AND us.id.settingTypeId = 'doctor-schedule'")
		UserSetting findDoctorScheduleByPartyId(@Param("partyId") String partyId);
		
		@Modifying
	    @Transactional
	    @Query("DELETE FROM UserSetting us WHERE us.partyId = :partyId AND us.id.settingTypeId = 'doctor-schedule'")
	    void deleteDoctorScheduleByPartyId(@Param("partyId") String partyId);
		
		//@Query("SELECT us.value1 FROM UserSetting us WHERE us.partyId = :partyId AND us.id.settingTypeId = :settingTypeId")
		//String findByPartyIdAndSettingTypeId(@Param("partyId") String partyId, @Param("settingTypeId") String settingTypeId);
		
		@Query(value = "SELECT VALUE1 FROM USER_SETTING WHERE PARTY_ID = :partyId AND SETTING_TYPE_ID = :settingTypeId LIMIT 1", nativeQuery = true)
		String findByPartyIdAndSettingTypeId(@Param("partyId") String partyId,@Param("settingTypeId") String settingTypeId);

		@Query("""
			    SELECT CASE 
			             WHEN p.emailNotifications = 'Y' AND us.value1 = 'true' THEN true 
			             ELSE false 
			           END
			    FROM Person p
			    JOIN UserSetting us ON us.partyId = p.partyId
			    WHERE us.id.settingTypeId = 'patient-create'
			      AND p.partyId = :partyId
			""")
	   Boolean isPatientCreationEmail(@Param("partyId") String partyId);
		
	   @Query("SELECT us.value1 FROM UserSetting us WHERE us.partyId = :partyId AND us.id.settingTypeId = 'on-ehr-complete-notify'")
	   String findEhrCompleteStatusByPartyId(@Param("partyId") String partyId);
	   
	   @Query("SELECT us.value1 FROM UserSetting us WHERE us.partyId = :partyId AND us.id.settingTypeId = 'on-ehr-complete-notify-party-id'")
	   String findEhrCompleteUserListByPartyId(@Param("partyId") String partyId);

}
