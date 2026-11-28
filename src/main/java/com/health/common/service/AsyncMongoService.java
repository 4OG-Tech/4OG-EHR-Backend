package com.health.common.service;

import java.io.InputStream;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.health.common.dto.ReadFileDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AsyncMongoService {
	
	private final MongoDBService mongoDBService;

	//@Async("mongoUploadExecutor")
    public CompletableFuture<Void> uploadAsync(String dbName, String dataResourceId, MultipartFile file) {
        try {
        	mongoDBService.uploadFileOptimized(dbName, dataResourceId, file);
        	return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            throw new CompletionException(e);
        }
    }
	
	
	@Async("mongoUploadExecutor")
	public CompletableFuture<MultipartFile> getAndSetFile(String dbName, String oldDataResourceId, ReadFileDTO oldFileDTO) {
	    ReadFileDTO fileDTO = mongoDBService.getFileOptimized(dbName, oldDataResourceId);
	    MultipartFile file = mongoDBService.convertToMultipartFile(fileDTO);

	    oldFileDTO.setContentType(fileDTO.getContentType());
	    oldFileDTO.setFileContent(fileDTO.getFileContent());
	    oldFileDTO.setFileName(fileDTO.getFileName());
	    oldFileDTO.setFileSize(fileDTO.getFileSize());

	    return CompletableFuture.completedFuture(file);
	}
	
	
	@Async("mongoUploadExecutor")
	public CompletableFuture<List<ReadFileDTO>> getFilesAsync(String dbName, List<String> dataResourceIds) {
	    try { 
	        return CompletableFuture.completedFuture(mongoDBService.getFilesAsync(dbName, dataResourceIds));
	    } catch (Exception e) {
	        throw new CompletionException(e);
	    }
	}

	
	@Async("mongoUploadExecutor")
    public CompletableFuture<Void> deleteFilesAsync(String dbName, List<String> dataResourceIds) {
        try {
        	mongoDBService.deleteFilesAsync(dbName, dataResourceIds);
            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            throw new CompletionException(e);
        }
    }
	
	
	@Async("mongoUploadExecutor")
    public CompletableFuture<String> generateSHA256Async(InputStream inputStream) {
		try {
	        return CompletableFuture.completedFuture(mongoDBService.generateSHA256Hash(inputStream));
	    } catch (Exception e) {
	        throw new CompletionException(e);
	    }
    }
	
}
