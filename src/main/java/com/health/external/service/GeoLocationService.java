package com.health.external.service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import jakarta.servlet.http.HttpServletRequest;

public class GeoLocationService {

    private final String accessKey;
    private final String baseUrl;

    public GeoLocationService(String accessKey, String baseUrl) {
        this.accessKey = accessKey;
        this.baseUrl = baseUrl;
    }

    /**
     * Fetches the geolocation details of the requesting IP address.
     * 
     */
    public String getGeoLocation(HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        String geoLocation = "{}"; // Default to empty JSON

        // Handle local or reserved IPs
        if (ip.equalsIgnoreCase("0:0:0:0:0:0:0:1") || ip.startsWith("192.168") || ip.equalsIgnoreCase("65.98.91.125")) {
            ip = "71.6.197.51"; // Override IP for local/reserved cases
        }

        // Construct the API URL
        String apiUrl = baseUrl + ip + "?access_key=" + accessKey + "&output=json&fields=country_code,city,ip,country_name,region_name,time_zone.id,zip,region_code";

        // Use try-with-resources to automatically close InputStream and BufferedReader
        try (InputStream is = new URL(apiUrl).openConnection().getInputStream();
             BufferedReader br = new BufferedReader(new InputStreamReader(is))) {

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }

            geoLocation = sb.toString().replaceAll("[()]", ""); // Remove parentheses

        } catch (Exception e) {
            // Log the exception if needed
            System.err.println("Error fetching geolocation: " + e.getMessage());
        }

        return geoLocation;
    }
}