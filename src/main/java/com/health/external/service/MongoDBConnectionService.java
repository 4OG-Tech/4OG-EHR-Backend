package com.health.external.service;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.mongodb.client.MongoClient;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSBuckets;
import com.mongodb.client.gridfs.GridFSDownloadStream;
import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.model.Filters;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


import org.springframework.stereotype.Service;

@Service
public class MongoDBConnectionService {

    private final GridFSBucket gridFsBucket;

    public MongoDBConnectionService(MongoClient mongoClient) {
        this.gridFsBucket = GridFSBuckets.create(mongoClient.getDatabase("healthLabDb"));
    }

    public void downloadFile(String fileId, HttpServletRequest request, HttpServletResponse response) {
        try {
            // Find the file by string ID
            GridFSFile file = gridFsBucket.find(Filters.eq("_id", fileId)).first();

            if (file == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found", null);
            }

            String fileName = file.getFilename().toLowerCase();
            int fileLength = (int) file.getLength();

            // List of allowed extensions
            String[] allowedExtensions = {"doc", "docx", "pdf", "txt", "jpg", "jpeg", "png"};
            boolean isAllowed = false;
            for (String ext : allowedExtensions) {
                if (fileName.endsWith("." + ext)) {
                    isAllowed = true;
                    break;
                }
            }

            if (!isAllowed) {
                throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported file type", null);
            }

            // Set response headers
            ServletContext servletContext = request.getServletContext();
            String mimeType = servletContext.getMimeType(fileName);
            if (mimeType == null) mimeType = "application/octet-stream";

            response.setContentType(mimeType);
            response.setContentLength(fileLength);
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

            // Open the download stream using the file's GridFSFile
            GridFSDownloadStream inputStream = gridFsBucket.openDownloadStream(file.getId());
            ServletOutputStream outStream = response.getOutputStream();
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outStream.write(buffer, 0, bytesRead);
            }

            inputStream.close();
            outStream.close();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error downloading file", e);
        }
    }

}

