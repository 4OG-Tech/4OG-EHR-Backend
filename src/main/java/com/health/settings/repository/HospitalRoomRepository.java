package com.health.settings.repository;

import com.health.model.entity.HospitalRoom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for HospitalRoom entity.
 */
@Repository
public interface HospitalRoomRepository extends JpaRepository<HospitalRoom, String> {

    @Query("""
        SELECT
            hr.roomId,
            hr.roomNo,
            hr.hospitalWard,
            hr.floorNo,
            hr.roomType,
            hr.roomPrice,
            COALESCE(COUNT(CASE WHEN hb.bedStatus = 'AVAILABLE' THEN 1 END), 0) AS totalBeds,
            COALESCE(COUNT(hb.bedId), 0) AS totalBedsAll
        FROM HospitalRoom hr
        LEFT JOIN HospitalBed hb ON hr.roomId = hb.hospitalRoom.roomId
        WHERE hr.party.partyId = :partyId
            AND hr.roomStatus = 'AVAILABLE'
            AND (:searchValue IS NULL
                OR LOWER(hr.roomNo) LIKE LOWER(CONCAT('%', :searchValue, '%'))
                OR LOWER(hr.hospitalWard) LIKE LOWER(CONCAT('%', :searchValue, '%'))
                OR LOWER(hr.floorNo) LIKE LOWER(CONCAT('%', :searchValue, '%')))
        GROUP BY hr.roomId, hr.roomNo, hr.hospitalWard, hr.floorNo, hr.roomType, hr.roomPrice
        ORDER BY
            CASE
                WHEN :searchValue IS NOT NULL THEN hr.roomNo
                ELSE NULL
            END,
            CASE
                WHEN :searchValue IS NULL THEN COALESCE(COUNT(CASE WHEN hb.bedStatus = 'AVAILABLE' THEN 1 END), 0)
                ELSE NULL
            END DESC
    """)
    List<Object[]> findAllRoomsToAssign(
            @Param("partyId") String partyId,
            @Param("searchValue") String searchValue
    );

    @Query("""
        SELECT hr
        FROM HospitalRoom hr
        WHERE hr.party.partyId = :partyId
          AND (:searchValue IS NULL OR LOWER(hr.roomNo) LIKE LOWER(CONCAT('%', :searchValue, '%')))
          AND (:roomType IS NULL OR hr.roomType = :roomType)
          AND (:hospitalWard IS NULL OR LOWER(hr.hospitalWard) LIKE LOWER(CONCAT('%', :hospitalWard, '%')))
          AND (:floorNo IS NULL OR hr.floorNo = :floorNo)
          AND (:minPrice IS NULL OR CAST(hr.roomPrice AS double) >= CAST(:minPrice AS double))
          AND (:maxPrice IS NULL OR CAST(hr.roomPrice AS double) <= CAST(:maxPrice AS double))
          AND (:roomStatus IS NULL OR hr.roomStatus = :roomStatus)
        ORDER BY hr.roomId DESC
    """)
    Page<HospitalRoom> findRoomsByFilters(
            @Param("partyId") String partyId,
            @Param("searchValue") String searchValue,
            @Param("roomType") HospitalRoom.RoomType roomType,
            @Param("hospitalWard") String hospitalWard,
            @Param("floorNo") String floorNo,
            @Param("minPrice") String minPrice,
            @Param("maxPrice") String maxPrice,
            @Param("roomStatus") HospitalRoom.RoomStatus roomStatus,
            Pageable pageable
    );

    // Helper methods for save/edit
    boolean existsByPartyPartyIdAndHospitalWardAndFloorNoAndRoomNo(String partyId, String hospitalWard, String floorNo, String roomNo);

    Optional<HospitalRoom> findByPartyPartyIdAndHospitalWardAndFloorNoAndRoomNo(String partyId, String hospitalWard, String floorNo, String roomNo);
}