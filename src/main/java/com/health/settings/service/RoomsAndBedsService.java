package com.health.settings.service;

import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.model.entity.HospitalBed;
import com.health.model.entity.HospitalRoom;
import com.health.model.entity.HospitalRoom.RoomType;
import com.health.model.entity.Party;
import com.health.patient.dto.InpatientDTO;
import com.health.patient.repository.InpatientAdmissionRepository;
import com.health.settings.dto.BedDetailsDTO;
import com.health.settings.dto.ListBedDTO;
import com.health.settings.dto.ListRoomDTO;
import com.health.settings.dto.RoomWithBedsDTO;
import com.health.settings.repository.HospitalBedRepository;
import com.health.settings.repository.HospitalRoomRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomsAndBedsService {

    private final HospitalRoomRepository hospitalRoomRepository;
    private final HospitalBedRepository hospitalBedRepository;
    private final InpatientAdmissionRepository inpatientAdmissionRepository;
    private final PersonRepository personRepository;
    private final CommonService commonService;

    public List<RoomWithBedsDTO> getAllRoomsToAssign(String searchValue, String admissionId) {
    	try {
            // Fetch rooms with beds
            List<Object[]> roomDataList = hospitalRoomRepository.findAllRoomsToAssign(
                    CurrentUserUtils.getGrandParentId(), searchValue
            );

            List<RoomWithBedsDTO> result = new ArrayList<>();

            for (Object[] roomData : roomDataList) {
                String roomId = (String) roomData[0];
                String roomNo = (String) roomData[1];
                String hospitalWard = (String) roomData[2];
                String floorNo = (String) roomData[3];
                String roomType = roomData[4] != null ? roomData[4].toString() : null;
                String roomPrice = roomData[5] != null ? roomData[5].toString() : null;
                Object availBeds = roomData[6];
                Object totalBeds = roomData[7];

                // Fetch bed details for this room
                List<Object[]> bedDataList = hospitalBedRepository.findAvailableBedsByRoomId(roomId);
                List<BedDetailsDTO> beds = new ArrayList<>();

                for (Object[] bedData : bedDataList) {
                    String bedId = (String) bedData[0];
                    String bedNo = (String) bedData[1];
                    beds.add(new BedDetailsDTO(bedId, bedNo));
                }

                // Create room DTO with bed details
                if(!beds.isEmpty()) {
                    RoomWithBedsDTO roomDTO = new RoomWithBedsDTO(
                            roomId,
                            roomNo,
                            hospitalWard,
                            floorNo,
                            roomType,
                            roomPrice,
                            null,
                            null,
                            totalBeds,
                            availBeds,
                            beds
                    );	
                    result.add(roomDTO);
                }
            }

            inpatientAdmissionRepository.findByAdmissionId(admissionId).ifPresent(admission -> {
            	boolean roomMatched = false;
            	String roomId = admission.getHospitalBed().getHospitalRoom().getRoomId();
            	String bedId = admission.getHospitalBed().getBedId();
            	String bedNo = admission.getHospitalBed().getBedNo();
				List<BedDetailsDTO> bed = new ArrayList<>();
				bed.add(new BedDetailsDTO(bedId, bedNo));
				
            	for (RoomWithBedsDTO rooms : result) {
					if(rooms.getRoomId().equals(roomId)) {
						List<BedDetailsDTO> allBeds = rooms.getBeds();
						allBeds.add(new BedDetailsDTO(bedId, bedNo));
						rooms.setBeds(allBeds);
						roomMatched = true;
					}
				}
            	
            	if(!roomMatched) {
                	hospitalRoomRepository.findById(roomId).ifPresent(roomDetails -> {
                    	if(!Utils.isEmpty(searchValue)) {
                    		if(searchValue.contains(roomDetails.getRoomNo()) || 
                    				searchValue.contains(roomDetails.getHospitalWard()) || 
                    				searchValue.contains(roomDetails.getFloorNo())) {
            					RoomWithBedsDTO roomDTO = new RoomWithBedsDTO(
            							roomDetails.getRoomId(),
            							roomDetails.getRoomNo(),
            							roomDetails.getHospitalWard(),
            							roomDetails.getFloorNo(),
            							roomDetails.getRoomType().toString(),
            							roomDetails.getRoomPrice(),
            							null,
            							null,
            							roomDetails.getTotalBeds(),
            							Integer.parseInt("1"),
            							bed
                                );
                            	result.add(roomDTO);
							} else {
								return;
                    		}
                    	}
    				});
            	}
            });
            return result;
        } catch (Exception e) {
            log.error("Error fetching rooms to assign", e);
            return List.of();
        }
    }

    public Page<ListRoomDTO> getAllRoomsList(String searchResult, String roomTypeValue, String hospitalWard,
            String floorNo, String minPrice, String maxPrice, String roomStatusValue, Pageable pageable) {
        HospitalRoom.RoomStatus roomStatus = null;
        HospitalRoom.RoomType roomType = null;
        if (roomStatusValue != null && !roomStatusValue.isBlank()) {
            roomStatus = HospitalRoom.RoomStatus.valueOf(roomStatusValue.toUpperCase().replace(' ', '_'));
        }
        if (roomTypeValue != null && !roomTypeValue.isBlank()) {
            roomType = HospitalRoom.RoomType.valueOf(roomTypeValue.toUpperCase().replace(' ', '_'));
        }
        return hospitalRoomRepository.findRoomsByFilters(
                CurrentUserUtils.getGrandParentId(), searchResult == null ? null : searchResult.trim(), roomType, hospitalWard, floorNo, minPrice, maxPrice, roomStatus, pageable)
                .map(this::mapToRoomDTO);
    }

    private ListRoomDTO mapToRoomDTO(HospitalRoom room) {
        List<Object[]> availableBeds = hospitalBedRepository.findAvailableBedsByRoomId(room.getRoomId());
        List<String> availableBedNumbers = availableBeds.stream().map(a -> (String) a[1]).toList();
        return new ListRoomDTO(
                room.getRoomId(),
                room.getRoomNo(),
                room.getHospitalWard(),
                room.getFloorNo(),
                room.getRoomType() != null ? room.getRoomType().name() : null,
                room.getTotalBeds(),
                room.getRoomPrice(),
                room.getRoomStatus() != null ? room.getRoomStatus().name() : null,
                availableBeds.size(),
                availableBedNumbers
        );
    }

    @Transactional
    public ResponseEntity<Object> saveRoom(RoomWithBedsDTO payload) {

	    String hospitalRoomNo = payload.getRoomNo();
	    String hospitalWard = payload.getHospitalWard();
	    String floorNo = payload.getFloorNo();
	    String roomTypeStr = payload.getRoomType();
	    String roomPrice = payload.getRoomPrice();
	    String toUpdateId = payload.getRoomId();
	    
	    validateRoomAndBedInputs(hospitalRoomNo, hospitalWard, floorNo, roomTypeStr, roomPrice);
	    
	    List<BedDetailsDTO> beds = payload.getBeds() != null ? payload.getBeds() : List.of();
	
	    String parentPartyId = CurrentUserUtils.getGrandParentId();
	    String roomStatusStr = payload.getRoomStatus() != null && !payload.getRoomStatus().isBlank()
	            ? payload.getRoomStatus()
	            : "AVAILABLE";
	
	    boolean toEdit = toUpdateId != null && !toUpdateId.isBlank();
	
	    if (!hospitalRoomNo.matches("^[a-zA-Z0-9]+$")) {
	    	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Room Number should only contain alphanumeric values.");
	    }
	
	    HospitalRoom.RoomType roomType = HospitalRoom.RoomType.valueOf(roomTypeStr);
	    HospitalRoom.RoomStatus roomStatus = HospitalRoom.RoomStatus.valueOf(roomStatusStr);
	
	    if (!toEdit) {
	        // check duplicate
	        boolean exists = hospitalRoomRepository.existsByPartyPartyIdAndHospitalWardAndFloorNoAndRoomNo(parentPartyId, hospitalWard, floorNo, hospitalRoomNo);
	        if (exists) {
	        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Room number already exists in this block.");
	        }
	
	        HospitalRoom room = new HospitalRoom();
	        room.setRoomId(commonService.getNextSequenceValue("HOSPITAL_ROOM_ID"));
	        room.setRoomNo(hospitalRoomNo);
	        room.setHospitalWard(hospitalWard);
	        room.setFloorNo(floorNo);
	        room.setRoomType(roomType);
	        room.setRoomPrice(roomPrice);
	        room.setRoomStatus(roomStatus);
	        room.setTotalBeds(String.valueOf(beds.size()));
	        
	        // set party relation
	        Party p = new Party();
	        p.setPartyId(parentPartyId);
	        room.setParty(p);
	
	        HospitalRoom savedRoom = hospitalRoomRepository.save(room);
	
	        // add beds
	        Set<String> bedNoSet = new HashSet<>();
	        for (BedDetailsDTO bed : beds) {
	            String bedNo = bed.getBedNo();
	            if (bedNo == null || bedNo.isBlank()) continue;
	            
	            if (!bedNoSet.add(bedNo)) {
	            	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Duplicate bed number " + bedNo + " found in input data.");
	            }
	            
	            HospitalBed hb = new HospitalBed();
	            hb.setBedId(commonService.getNextSequenceValue("HOSPITAL_BED_ID"));
	            hb.setBedNo(bedNo);
	            hb.setBedStatus(HospitalBed.BedStatus.AVAILABLE);
	            hb.setHospitalRoom(savedRoom);
	            hospitalBedRepository.save(hb);
	        }
	        return ResponseEntity.ok(ResponseDTO.success(Map.of("message", "Room has been added."), ResponseMessage.SAVE_SUCCESS));
	    } else {
	        // edit mode
	        if (toUpdateId == null || toUpdateId.isBlank()) {
	        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "roomId is required for edit.");
	        }
	
	        long occupiedCount = hospitalBedRepository.countByHospitalRoomRoomIdAndBedStatus(toUpdateId, HospitalBed.BedStatus.OCCUPIED);
	        if (occupiedCount > 0) {
	        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Unable to edit the room because its beds are occupied.");
	        }
	
	        Optional<HospitalRoom> maybe = hospitalRoomRepository.findById(toUpdateId);
	        if (maybe.isEmpty()) {
	        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Room not found.");
	        }
	        
	        HospitalRoom room = maybe.get();
	
	        // check uniqueness for edit
	        Optional<HospitalRoom> other = hospitalRoomRepository.findByPartyPartyIdAndHospitalWardAndFloorNoAndRoomNo(parentPartyId, hospitalWard, floorNo, hospitalRoomNo);
	        if (other.isPresent() && !other.get().getRoomId().equals(toUpdateId)) {
	            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The room has already been added for this block.");
	        }
	
	        room.setRoomNo(hospitalRoomNo);
	        room.setHospitalWard(hospitalWard);
	        room.setFloorNo(floorNo);
	        room.setRoomType(roomType);
	        room.setRoomPrice(roomPrice);
	        room.setRoomStatus(roomStatus);
	        hospitalRoomRepository.save(room);
	        return ResponseEntity.ok(ResponseDTO.success(Map.of("message", "Room has been modified."), ResponseMessage.SAVE_SUCCESS));
	    }
    }

    @Transactional
    public ResponseEntity<Object> deleteRoom(List<String> roomIds) {
    	for (String roomId : roomIds) {
    		long occupiedCount = hospitalBedRepository.countByHospitalRoomRoomIdAndBedStatus(roomId, HospitalBed.BedStatus.OCCUPIED);
            if (occupiedCount > 0) {
                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Unable to delete the room because its beds are occupied.");
            }

            // delete beds
            List<HospitalBed> beds = hospitalBedRepository.findByHospitalRoomRoomId(roomId);
            hospitalBedRepository.deleteAll(beds);

            // delete room
            hospitalRoomRepository.deleteById(roomId);
		}
        return ResponseEntity.ok(ResponseDTO.success(Map.of("message", "The room has been deleted successfully."), ResponseMessage.SAVE_SUCCESS));
    }

    public Page<ListBedDTO> getAllBedsList(String hospitalRoomId, String searchValue, String bedStatusValue,
            Date fromDate, Date toDate, Pageable pageable) {
        HospitalBed.BedStatus bedStatus = null;
        if (bedStatusValue != null && !bedStatusValue.isBlank()) {
            bedStatus = HospitalBed.BedStatus.valueOf(bedStatusValue.toUpperCase());
        }
        return hospitalBedRepository.findBedsByFilters(hospitalRoomId, searchValue, bedStatus, fromDate, toDate, pageable)
                .map(this::mapToBedDTO);
    }

    private ListBedDTO mapToBedDTO(HospitalBed bed) {
        String admissionDate = null;
        String occupiedByName = null;
        String occupiedById = null;

        if (bed.getOccupiedBy() != null && bed.getBedStatus() != null && bed.getBedStatus() == HospitalBed.BedStatus.OCCUPIED) {
            String patientId = bed.getOccupiedBy().getPartyId();
            Date admDate = inpatientAdmissionRepository.findActiveAdmissionDateByBedId(bed.getBedId());
            admissionDate = Utils.isEmpty(admDate) ? null : Utils.convertDateToUserFormat(admDate, CurrentUserUtils.getDateFormat(), String.class);
            occupiedByName = personRepository.findFullNameByPartyId(patientId);
            occupiedById = patientId;
        }

        return new ListBedDTO(
                bed.getBedId(),
                bed.getBedNo(),
                bed.getBedStatus() != null ? bed.getBedStatus().name() : null,
                admissionDate,
                occupiedByName,
                occupiedById
        );
    }

    @Transactional
    public ResponseEntity<Object> saveBed(InpatientDTO payload) {
        String bedId = payload.getBedId();
        String bedNo = payload.getBedNo();
        String roomId = payload.getRoomId();

        Utils.validateFieldLength(bedNo, 10, "Bed Number");
        
        // Validate required fields
        if (bedNo == null || bedNo.isBlank() || roomId == null || roomId.isBlank()) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Bed Number and Room ID are required.");
        }

        if (!bedNo.matches("^[a-zA-Z0-9]+$")) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Bed Number should only contain alphanumeric values.");
        }

        // Check if bedId is present - determines create or edit operation
        if (bedId == null || bedId.isBlank()) {
            // CREATE operation
            boolean exists = hospitalBedRepository.existsByHospitalRoomRoomIdAndBedNo(roomId, bedNo);
            if (exists) {
                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Bed number " + bedNo + " already exists for this Room");
            }

            HospitalBed hb = new HospitalBed();
            hb.setBedId(commonService.getNextSequenceValue("HOSPITAL_BED_ID"));
            hb.setBedNo(bedNo);
            hb.setBedStatus(HospitalBed.BedStatus.AVAILABLE);
            HospitalRoom room = hospitalRoomRepository.findById(roomId)
                    .orElseThrow(() -> new RuntimeException("Room not found"));
            hb.setHospitalRoom(room);
            hospitalBedRepository.save(hb);

            int current = 0;
            try {
                current = Integer.parseInt(room.getTotalBeds());
            } catch (Exception ignored) {}
            room.setTotalBeds(String.valueOf(current + 1));
            hospitalRoomRepository.save(room);
	        return ResponseEntity.ok(ResponseDTO.success(Map.of("message", "New Bed has been added"), ResponseMessage.SAVE_SUCCESS));
        } else {
            HospitalBed bed = hospitalBedRepository.findById(bedId)
                    .orElseThrow(() -> new RuntimeException("Bed not found"));
            if (!bed.getBedNo().equals(bedNo)) {
                boolean exists = hospitalBedRepository.existsByHospitalRoomRoomIdAndBedNo(roomId, bedNo);
                if (exists) {
                    throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Bed number " + bedNo + " already exists for this Room");
                }
            }

            bed.setBedNo(bedNo);
            hospitalBedRepository.save(bed);
	        return ResponseEntity.ok(ResponseDTO.success(Map.of("message", "Bed has been updated."), ResponseMessage.SAVE_SUCCESS));
        }
    }

    @Transactional
    public ResponseEntity<Object> deleteBed(String bedId) {
        HospitalBed bed = hospitalBedRepository.findById(bedId).orElse(null);
        if (bed == null) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Bed not found.");
        }
        if (bed.getBedStatus() == HospitalBed.BedStatus.OCCUPIED) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Unable to delete the bed because it is occupied.");
        }

        hospitalBedRepository.deleteById(bedId);

        HospitalRoom room = hospitalRoomRepository.findById(bed.getHospitalRoom().getRoomId()).orElse(null);
        if (room != null) {
            int current = 0;
            try {
                current = Integer.parseInt(room.getTotalBeds());
            } catch (Exception ignored) {}
            room.setTotalBeds(String.valueOf(Math.max(0, current - 1)));
            hospitalRoomRepository.save(room);
	        return ResponseEntity.ok(ResponseDTO.success(Map.of("message", "The bed has been deleted successfully."), ResponseMessage.SAVE_SUCCESS));
        } else {
        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Room data not found for bed deletion.");
        }
    }
    
    private void validateRoomAndBedInputs(String roomNo, String hospitalWard, String floorNo, String roomTypeStr, String roomPrice) {
        Utils.validateFieldLength("Room Number", 10, roomNo);
        Utils.validateFieldLength("Hospital Ward", 20, hospitalWard);
        Utils.validateFieldLength("Floor Number", 5, floorNo);
        Utils.validateFieldLength("Room Price", 10, roomPrice);
        try {
            RoomType.valueOf(roomTypeStr);
        } catch (IllegalArgumentException e) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid Room Type: " + roomTypeStr);
        }
    }
}