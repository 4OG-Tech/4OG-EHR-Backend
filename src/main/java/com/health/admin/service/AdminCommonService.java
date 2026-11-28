package com.health.admin.service;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import com.health.admin.repository.AdminCommonRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminCommonService {

	private final AdminCommonRepository adminCommonRepository;
    
	public List<Map<String, Object>> searchDoctors(String search) {
        return adminCommonRepository.searchDoctors(AdminUtils.emptyToNull(search))
                .stream()
                .map(this::mapToSearchResult).toList();
    }

    public List<Map<String, Object>> searchPatients(String search) {
        return adminCommonRepository.searchPatients(AdminUtils.emptyToNull(search))
                .stream()
                .map(this::mapToSearchResult).toList();
    }
    
	public List<Map<String, String>> getOrganizations(String search) {
		return adminCommonRepository.searchOrganizations(AdminUtils.emptyToNull(search))
				.stream()
				.map(row -> Map.of(
						"partyId", AdminUtils.safeString(row, 0) != null ? AdminUtils.safeString(row, 0) : "",
						"groupName", AdminUtils.safeString(row, 1) != null ? AdminUtils.safeString(row, 1) : "")).toList();
	}

    private Map<String, Object> mapToSearchResult(Object[] obj) {
        String partyId    = AdminUtils.isEmpty(obj[0]) ? "" : obj[0].toString();
        String firstName  = AdminUtils.isEmpty(obj[1]) ? "" : obj[1].toString().trim();
        String lastName   = AdminUtils.isEmpty(obj[2]) ? "" : obj[2].toString().trim();
        String fullName   = (firstName + " " + lastName).trim();
        return Map.of("label", AdminUtils.isEmpty(fullName) ? "-" : fullName, "value", partyId);
    }
    
}
