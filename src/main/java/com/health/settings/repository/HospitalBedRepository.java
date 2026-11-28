package com.health.settings.repository;

import com.health.model.entity.HospitalBed;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface HospitalBedRepository extends JpaRepository<HospitalBed, String> {

    @Query("""
        SELECT hb.bedId, hb.bedNo
        FROM HospitalBed hb
        WHERE hb.hospitalRoom.roomId = :roomId
            AND hb.bedStatus = 'AVAILABLE'
    """)
    List<Object[]> findAvailableBedsByRoomId(@Param("roomId") String roomId);

    Optional<HospitalBed> findByBedId(String bedId);

    @Modifying
    @Query("""
        UPDATE HospitalBed hb
        SET hb.occupiedBy.partyId = :patientId, hb.bedStatus = 'OCCUPIED'
        WHERE hb.bedId = :bedId
        """)
    void updateBedAsOccupied(@Param("bedId") String bedId, @Param("patientId") String patientId);

    @Modifying
    @Query("""
        UPDATE HospitalBed hb
        SET hb.occupiedBy = null, hb.bedStatus = 'AVAILABLE'
        WHERE hb.bedId = :bedId
        """)
    void updateBedAsAvailable(@Param("bedId") String bedId);

    @Query("""
        SELECT hb.bedNo, hr.roomNo
        FROM HospitalBed hb
        JOIN hb.hospitalRoom hr
        WHERE hr.roomId = :roomId AND hb.bedId = :bedId
        """)
    List<Object[]> findBedAndRoomNoByIds(@Param("roomId") String roomId, @Param("bedId") String bedId);

    // New helper methods - simple query
    Page<HospitalBed> findByHospitalRoomRoomId(String roomId, Pageable pageable);

    @Query("""
	    SELECT DISTINCT hb
	    FROM HospitalBed hb
	    LEFT JOIN InpatientAdmission ia ON ia.hospitalBed.bedId = hb.bedId AND ia.status = 'ADMITTED'
	    WHERE hb.hospitalRoom.roomId = :roomId
	      AND (:searchValue IS NULL OR LOWER(hb.bedNo) LIKE LOWER(CONCAT('%', :searchValue, '%')))
	      AND (:bedStatus IS NULL OR hb.bedStatus = :bedStatus)
	      AND (:fromDate IS NULL OR ia.admissionDate BETWEEN :fromDate AND :toDate)
	    ORDER BY hb.bedId DESC
	    """
	)
	Page<HospitalBed> findBedsByFilters(
	        @Param("roomId") String roomId,
	        @Param("searchValue") String searchValue,
	        @Param("bedStatus") HospitalBed.BedStatus bedStatus,
	        @Param("fromDate") Date fromDate,
	        @Param("toDate") Date toDate,
	        Pageable pageable
	);

    long countByHospitalRoomRoomIdAndBedStatus(String roomId, HospitalBed.BedStatus status);

    long countByHospitalRoomRoomId(String roomId);

    // Extra helpers used by service
    boolean existsByHospitalRoomRoomIdAndBedNo(String roomId, String bedNo);

    List<HospitalBed> findByHospitalRoomRoomId(String roomId);
}
