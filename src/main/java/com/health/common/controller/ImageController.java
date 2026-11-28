package com.health.common.controller;

import java.io.IOException;

import org.apache.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.health.common.dto.ImageUploadRequest;
import com.health.common.dto.ProfileImgDTO;
import com.health.common.service.CommonService;
import com.health.common.service.MongoDBService;
import com.health.util.CurrentUserUtils;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/profile")
public class ImageController {
	
	private final MongoDBService mongoDBImageService;
	private final CommonService commonService;
	
	@GetMapping
	public ResponseEntity<ProfileImgDTO> getProfileImage() {
	    ProfileImgDTO image = mongoDBImageService.getImageById("healthProfileImage", CurrentUserUtils.getPartyId(), 140, 140);
	    return image != null ? ResponseEntity.ok(image) : ResponseEntity.noContent().build();
	}
	
	
	 @PostMapping("/upload")
	    public ResponseEntity<Boolean> uploadImage(@RequestParam(value = "file", required = false)  MultipartFile file,
	    		@RequestParam(value = "base64Image", required = false) String base64Image,
	    		@RequestParam("partyId") String partyId,
	            @RequestParam("type") String type, 
	            @RequestParam(value = "resizeHeight", required = false) Boolean resizeHeight) throws IOException {
		 	ImageUploadRequest uploadRequest = new ImageUploadRequest(partyId, type, resizeHeight != null, file,base64Image);
	        String dataResourceId = String.valueOf(commonService.getNextSequenceValue("DATA_RESOURCE_ID"));
	        return ResponseEntity.ok(mongoDBImageService.saveImage(uploadRequest, dataResourceId));
	    }
	 
	 @DeleteMapping("/delete")
	 public ResponseEntity<Boolean> deleteImage(@RequestParam("partyId") String partyId, @RequestParam("type") String type) {
	     try {
	         boolean isDeleted = mongoDBImageService.deleteImage(partyId, type);
	         if (isDeleted) {
	             return ResponseEntity.ok(true);
	         } else {
	             return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(false);
	         }
	     } catch (Exception e) {
	         e.printStackTrace();
	         return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(false);
	     }
	 }
}
