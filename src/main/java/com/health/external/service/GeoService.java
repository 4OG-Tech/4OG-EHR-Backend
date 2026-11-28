package com.health.external.service;

import org.springframework.stereotype.Service;

import com.health.common.dto.GeoCountryTeleDTO;
import com.health.common.dto.GeoResponseDTO;
import com.health.external.repository.GeoRepository;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GeoService {

    private final GeoRepository geoRepository;

    public String getCountryCodeFromCountry(String countryCode) {
        if (Utils.isEmpty(countryCode)) {
            throw new IllegalArgumentException("Country code cannot be null or empty");
        }
        Optional<String> geoId = geoRepository.findGeoIdByCountryCode(countryCode);

        return geoId.orElse(countryCode); // Return the found GEO_ID or the original countryCode if not found
    }

    public List<GeoCountryTeleDTO> getGeoWithTeleCodes() {
        List<Object[]> results = geoRepository.findGeoWithTeleCodes();
        return results.stream().map(row -> 
            new GeoCountryTeleDTO(
                (String) row[0],  // geoCode
                (String) row[1],  // geoName
                (String) row[2],  // geoTypeId
                (String) row[3],  // countryCode
                (String) row[4],  // teleCode
                (String) row[5]	  // geoId
            )
        ).toList();
    }
    
    public List<GeoResponseDTO> getGeoByGeoId(String geoId) {
        return geoRepository.findGeoByGeoId(geoId);
    }
}
