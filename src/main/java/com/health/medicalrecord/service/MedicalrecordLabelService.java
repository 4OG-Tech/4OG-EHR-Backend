package com.health.medicalrecord.service;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.common.repository.ModuleLabelRepository;
import com.health.common.repository.PartyLabelRepository;
import com.health.common.service.CommonService;
import com.health.constants.ResponseMessage;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.repository.HealthCareLaboratoryRepository;
import com.health.model.entity.ModuleLabel;
import com.health.model.entity.ModuleLabelIdCK;
import com.health.model.entity.PartyLabel;
import com.health.model.entity.PartyLabelIdCK;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalrecordLabelService {
    
    private final ModuleLabelRepository moduleLabelRepository;
    private final PartyLabelRepository partyLabelRepository;
    private final CommonService commonService;
    
    public void saveLabels(String moduleAssignId, String module, List<String> labels) {
        if (Utils.isEmpty(labels)) {
            // Delete all existing labels if no labels provided
            Set<String> existingLabelIds = moduleLabelRepository.findLabelIdsByModuleIdAndType(moduleAssignId, module);
            if (!existingLabelIds.isEmpty()) {
                moduleLabelRepository.deleteAllByLabelIds(existingLabelIds, moduleAssignId, module);
                moduleLabelRepository.flush();
            }
            return;
        }

        String organizationPartyId = CurrentUserUtils.getGrandParentId();
        Set<String> validLabelIds = new HashSet<>();

        // Process each label value from payload
        Set<String> uniqueLabels = new HashSet<>(labels);
        for (String labelValue : uniqueLabels) {
            // Check if this value exists as a LABEL_ID in PartyLabel table
            boolean exists = partyLabelRepository.existsByLabelIdAndPartyId(labelValue, organizationPartyId);
            
            if (exists) {
                // Label ID exists in PartyLabel, use it as-is
                validLabelIds.add(labelValue);
            } else {
                String newLabelId = commonService.getNextSequenceValue("PARTY_LABEL");
                PartyLabel partyLabel = new PartyLabel();
                PartyLabelIdCK partyLabelIdCK = new PartyLabelIdCK();
                partyLabelIdCK.setPartyId(organizationPartyId);
                partyLabelIdCK.setLabelId(newLabelId);
                partyLabelIdCK.setModule(module);
                partyLabelIdCK.setLabel(labelValue); // Use labelValue as label name
                partyLabel.setId(partyLabelIdCK);
                partyLabelRepository.save(partyLabel);
                validLabelIds.add(newLabelId);
            }
        }
        
        partyLabelRepository.flush();

        // Always update module labels with validLabelIds
        if (!validLabelIds.isEmpty()) {
            Set<String> existingModuleLabelIds = moduleLabelRepository.findLabelIdsByModuleIdAndType(moduleAssignId, module);
            if (!existingModuleLabelIds.isEmpty()) {
                moduleLabelRepository.deleteAllByLabelIds(existingModuleLabelIds, moduleAssignId, module);
                moduleLabelRepository.flush();
            }

            List<ModuleLabel> moduleLabelList = new ArrayList<>();
            for (String labelId : validLabelIds) {
                ModuleLabel moduleLabel = new ModuleLabel();
                ModuleLabelIdCK moduleLabelIdCK = new ModuleLabelIdCK();
                moduleLabelIdCK.setLabelId(labelId);
                moduleLabelIdCK.setModuleAssignId(moduleAssignId);
                moduleLabelIdCK.setModule(module);
                moduleLabel.setId(moduleLabelIdCK);
                moduleLabelList.add(moduleLabel);
            }
            if (!moduleLabelList.isEmpty()) {
                moduleLabelRepository.saveAll(moduleLabelList);
                moduleLabelRepository.flush();
            }
        }
    }
    
    public List<Map<String, String>> getEHRLabels(String moduleName) {
        String organizationPartyId = CurrentUserUtils.getGrandParentId();
        List<String> labels = partyLabelRepository.findLabelsByPartyId(organizationPartyId, moduleName);
        
        return labels.stream()
            .map(label -> {
            	 Map<String, String> labelMap = new HashMap<>();
            	String[] parts = label.split(",", 2);
                if (parts.length == 2) {
                    labelMap.put("value", parts[0].trim());
                    labelMap.put("label", parts[1].trim());
                } else {
                    labelMap.put("value", label.trim());
                    labelMap.put("label", label.trim());
                }
                
                return labelMap;
            })
            .collect(Collectors.toList());
    }

    
    public ResponseEntity<Object> editLabel(String labelId, String labalNamee) {
		String partyId = CurrentUserUtils.getGrandParentId();

	    PartyLabel existing = partyLabelRepository.findLabel(labelId)
	        .orElseThrow(() -> new RuntimeException("Label not found"));

	    partyLabelRepository.updateLabel(
	            partyId,
	            labelId,
	            existing.getId().getModule(),
	            labalNamee
	    );
		return ResponseEntity.ok(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
    }
    
    public ResponseEntity<Object> deleteLabel(String labelId, String labalNamee) {
    	String partyId = CurrentUserUtils.getGrandParentId();
	    PartyLabel existing = partyLabelRepository.findLabel(labelId)
	        .orElseThrow(() -> new RuntimeException("Label not found"));
		    partyLabelRepository.deleteLabel(
		            partyId,
		            labelId,
		            existing.getId().getModule(),
		            labalNamee
		    );
			return ResponseEntity.ok(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
    	
    }
}