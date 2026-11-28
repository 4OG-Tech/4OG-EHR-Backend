package com.health.settings.controller;
import com.health.patient.dto.InpatientDTO;
import com.health.settings.dto.RoomWithBedsDTO;
import com.health.settings.service.RoomsAndBedsService;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/settings/rooms-and-beds")
public class RoomsAndBedsController {

    private final RoomsAndBedsService roomsAndBedsService;

    @GetMapping("/rooms-to-assign")
    public ResponseEntity<List<RoomWithBedsDTO>> getAllRoomsToAssign(
            @RequestParam(name = "searchKey", required = false) String searchKey,
            @RequestParam(name = "admissionId", required = false) String admissionId
    ) {
    	return ResponseEntity.ok(roomsAndBedsService.getAllRoomsToAssign(searchKey, admissionId));
    }

    @GetMapping("/get-all-rooms-list")
    public ResponseEntity<Map<String, Object>> getAllRoomsList(
            @RequestParam(name = "searchResult", required = false) String searchResult,
            @RequestParam(name = "roomTypeValue", required = false) String roomTypeValue,
            @RequestParam(name = "hospitalWard", required = false) String hospitalWard,
            @RequestParam(name = "floorNo", required = false) String floorNo,
            @RequestParam(name = "minPrice", required = false) String minPrice,
            @RequestParam(name = "maxPrice", required = false) String maxPrice,
            @RequestParam(name = "roomStatusValue", required = false) String roomStatusValue,
            @PageableDefault(page = 0, size = 10) Pageable pageable
    ) {
        return Utils.buildPaginatedResponse("rooms", roomsAndBedsService.getAllRoomsList(
                searchResult, roomTypeValue, hospitalWard, floorNo, minPrice, maxPrice, roomStatusValue, pageable));
    }

    @PostMapping("/save-room")
    public ResponseEntity<Object> saveRoom(@RequestBody RoomWithBedsDTO dto) {
    	return roomsAndBedsService.saveRoom(dto);
    	}

    @DeleteMapping("/delete-room")
    public ResponseEntity<Object> deleteRoom(@RequestParam("roomId") List<String> roomIds) {
        return ResponseEntity.ok(roomsAndBedsService.deleteRoom(roomIds));
    }

    @GetMapping("/get-all-beds-list")
    public ResponseEntity<Map<String, Object>> getAllBedsList(
            @RequestParam(name = "hospitalRoomId") String hospitalRoomId,
            @RequestParam(name = "searchResult", required = false) String searchResult,
            @RequestParam(name = "bedStatus", required = false) String bedStatus,
            @RequestParam(name = "dateFilter", required = false) String dateFilter,
            @PageableDefault(page = 0, size = 10) Pageable pageable
    ) {
        Date fromDate = null;
        Date toDate = null;
        if (!Utils.isEmpty(dateFilter)) {
            Map<String, Date> range = Utils.getDateRange(dateFilter, null, null);
            fromDate = range.get("startDate");
            toDate = range.get("endDate");
        }
        return Utils.buildPaginatedResponse("beds", roomsAndBedsService.getAllBedsList(
                hospitalRoomId, searchResult, bedStatus, fromDate, toDate, pageable));
    }

    @PostMapping("/save-bed")
    public ResponseEntity<Object> saveBed(@RequestBody InpatientDTO payload) {
        return ResponseEntity.ok(roomsAndBedsService.saveBed(payload));
    }

    @DeleteMapping("/delete-bed/{bedId}")
    public ResponseEntity<Object> deleteBed(@PathVariable("bedId") String bedId) {
        return ResponseEntity.ok(roomsAndBedsService.deleteBed(bedId));
    }
}