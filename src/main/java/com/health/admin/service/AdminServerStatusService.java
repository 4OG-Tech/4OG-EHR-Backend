package com.health.admin.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.health.external.service.MailService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServerStatusService {

    private final MailService mailService;

    @Value("${server.log.file.path:/var/log/spring-boot/health-service.log}")
    private String logFilePath;

    @Value("${gcp.status.recipient:instanceoneserver@75health.com}")
    private String gcpStatusRecipient;

    public Map<String, Object> getServerStatus() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("diskSpace", getDiskSpaceStatus());
        status.put("mysqlMemory", getMysqlMemoryStatus());
        status.put("ramMemory", getRamMemoryStatus());
        status.put("mongoDbMemory", getMongoDbMemoryStatus());
        return status;
    }

    public Map<String, Object> getDiskSpaceStatus() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            String cmd = "df -h";
            Process process = Runtime.getRuntime().exec(cmd);
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

            String headerLine = reader.readLine();
            result.put("header", headerLine != null ? headerLine.trim() : "Filesystem Size Used Avail Use% Mounted on");

            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line.trim());
            }
            result.put("data", lines);
            reader.close();
            process.waitFor();
        } catch (Exception e) {
            log.error("Error getting disk space status", e);
            result.put("error", "Failed to retrieve disk space status");
        }
        return result;
    }

    public Map<String, Object> getMysqlMemoryStatus() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            String cmd = "du -h /var/lib/mysql";
            Process process = Runtime.getRuntime().exec(cmd);
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

            result.put("header", "Size Directory");

            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line.trim());
            }
            result.put("data", lines);
            reader.close();
            process.waitFor();
        } catch (Exception e) {
            log.error("Error getting MySQL memory status", e);
            result.put("error", "Failed to retrieve MySQL memory status");
        }
        return result;
    }

    public Map<String, Object> getRamMemoryStatus() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            String cmd = "free -m";
            Process process = Runtime.getRuntime().exec(cmd);
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

            String headerLine = reader.readLine();
            result.put("header", headerLine != null ? headerLine.trim() : "total used free shared buff/cache available");

            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line.trim());
            }
            result.put("data", lines);
            reader.close();
            process.waitFor();
        } catch (Exception e) {
            log.error("Error getting RAM memory status", e);
            result.put("error", "Failed to retrieve RAM memory status");
        }
        return result;
    }

    public Map<String, Object> getMongoDbMemoryStatus() {
        Map<String, Object> result = new LinkedHashMap<>();
        String[] databases = {"healthMongoDb", "healthProfileImage", "healthPhysicalImage", "healthPhysicalImageAssign"};

        List<Map<String, String>> dbStats = new ArrayList<>();
        for (String dbName : databases) {
            try {
                String cmd = "mongosh --quiet --eval \"printjson(db.stats(1024*1024*1024))\" " + dbName;
                String[] cmdArray = {"/bin/sh", "-c", cmd};
                Process process = Runtime.getRuntime().exec(cmdArray);
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

                String line;
                String dataSize = "N/A";
                while ((line = reader.readLine()) != null) {
                    line = line.replace("\"", "").trim();
                    if (line.contains("dataSize")) {
                        String[] parts = line.split(":");
                        if (parts.length > 1) {
                            dataSize = parts[1].replace(",", "").trim() + " GB";
                        }
                    }
                }
                reader.close();
                process.waitFor();

                Map<String, String> stat = new LinkedHashMap<>();
                stat.put("database", dbName);
                stat.put("dataSize", dataSize);
                dbStats.add(stat);
            } catch (Exception e) {
                log.error("Error getting MongoDB status for {}", dbName, e);
                Map<String, String> stat = new LinkedHashMap<>();
                stat.put("database", dbName);
                stat.put("dataSize", "Error");
                dbStats.add(stat);
            }
        }
        result.put("data", dbStats);
        return result;
    }

    public void downloadLogFile(HttpServletResponse response) throws IOException {
        File logFile = new File(logFilePath);

        if (!logFile.exists()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("Log file not found");
            return;
        }

        response.setContentType("text/plain");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + logFile.getName() + "\"");
        response.setContentLengthLong(logFile.length());

        try (FileInputStream inStream = new FileInputStream(logFile);
             OutputStream outStream = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inStream.read(buffer)) != -1) {
                outStream.write(buffer, 0, bytesRead);
            }
            outStream.flush();
        }
    }

    public Map<String, Object> sendGcpStatus() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            Map<String, Object> serverStatus = getServerStatus();
            String htmlContent = buildGcpStatusEmailContent(serverStatus);

            mailService.sendMail(
                    gcpStatusRecipient,
                    "GCP Backup Space and Server Status",
                    htmlContent
            );

            result.put("message", "GCP status email sent successfully");
            result.put("success", true);
        } catch (Exception e) {
            log.error("Error sending GCP status email", e);
            result.put("message", "Failed to send GCP status email: " + e.getMessage());
            result.put("success", false);
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private String buildGcpStatusEmailContent(Map<String, Object> serverStatus) {
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        StringBuilder html = new StringBuilder();

        html.append("<h3>Date and Time : ").append(formatter.format(new Date())).append("</h3>");

        // Disk Space
        Map<String, Object> disk = (Map<String, Object>) serverStatus.get("diskSpace");
        html.append("<h3>Disk Space Status</h3>");
        html.append("<pre style='font-family:monospace;background:#f5f5f5;padding:10px;'>");
        html.append(disk.get("header")).append("\n");
        List<String> diskLines = (List<String>) disk.get("data");
        if (diskLines != null) {
            diskLines.forEach(l -> html.append(l).append("\n"));
        }
        html.append("</pre>");

        // RAM Memory
        Map<String, Object> ram = (Map<String, Object>) serverStatus.get("ramMemory");
        html.append("<h3>RAM Memory Status</h3>");
        html.append("<pre style='font-family:monospace;background:#f5f5f5;padding:10px;'>");
        html.append(ram.get("header")).append("\n");
        List<String> ramLines = (List<String>) ram.get("data");
        if (ramLines != null) {
            ramLines.forEach(l -> html.append(l).append("\n"));
        }
        html.append("</pre>");

        // MySQL Memory
        Map<String, Object> mysql = (Map<String, Object>) serverStatus.get("mysqlMemory");
        html.append("<h3>MySQL Memory Status</h3>");
        html.append("<pre style='font-family:monospace;background:#f5f5f5;padding:10px;'>");
        html.append(mysql.get("header")).append("\n");
        List<String> mysqlLines = (List<String>) mysql.get("data");
        if (mysqlLines != null) {
            mysqlLines.forEach(l -> html.append(l).append("\n"));
        }
        html.append("</pre>");

        // MongoDB Memory
        Map<String, Object> mongo = (Map<String, Object>) serverStatus.get("mongoDbMemory");
        html.append("<h3>MongoDB Memory Status in GB</h3>");
        html.append("<table style='width:100%;border-collapse:collapse;'>");
        html.append("<tr><th style='border:1px solid;padding:.5em;text-align:left;'>Database</th>");
        html.append("<th style='border:1px solid;padding:.5em;text-align:left;'>Data Size</th></tr>");
        List<Map<String, String>> mongoStats = (List<Map<String, String>>) mongo.get("data");
        if (mongoStats != null) {
            mongoStats.forEach(stat -> {
                html.append("<tr>");
                html.append("<td style='border:1px solid;padding:.5em;'>").append(stat.get("database")).append("</td>");
                html.append("<td style='border:1px solid;padding:.5em;'>").append(stat.get("dataSize")).append("</td>");
                html.append("</tr>");
            });
        }
        html.append("</table>");

        return html.toString();
    }
}
