package com.health.medicalrecord.service;

import com.health.constants.AppConstants;
import com.health.medicalrecord.dto.ListAttachFileDTO;
import com.health.medicalrecord.repository.HealthCarePartyImageDataResourceRepository;
import com.health.common.repository.DataResourceRepository;
import com.health.common.service.MongoDBService;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.health.exception.GlobalException;
import com.health.constants.ResponseMessage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthCareAttachFileCleanerService {

    private final HealthCarePartyImageDataResourceRepository healthCarePartyImageDataResourceRepository;

    private final DataResourceRepository dataResourceRepository;

    private final MongoDBService mongoDBService;

    public void deleteAllAttachmentsByVisitId(String visitId) {
        List<ListAttachFileDTO> imageData =
            healthCarePartyImageDataResourceRepository.findAllAttachFileByVisitId(visitId);

        if (imageData != null && !imageData.isEmpty()) {
            for (ListAttachFileDTO fileDTO : imageData) {
                String attachFileId = fileDTO.getAttachFileId();
                if (attachFileId != null) {
                    deleteInternal(attachFileId);
                }
            }
        }
    }

    private void deleteInternal(String attachFileId) {
        healthCarePartyImageDataResourceRepository.findById(attachFileId).ifPresentOrElse(file -> {
            String resourceId = file.getDataResourceId();
            healthCarePartyImageDataResourceRepository.deleteById(attachFileId);

            if (!Utils.isEmpty(resourceId)) {
                dataResourceRepository.deleteById(resourceId);
                CompletableFuture.runAsync(() ->
                    mongoDBService.deleteFile(AppConstants.MONGO_DB_ATTACH_FILE, resourceId)
                );
            }
        }, () -> {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
        });
    }
}
