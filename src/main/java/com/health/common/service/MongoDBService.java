package com.health.common.service;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Blob;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.StreamSupport;
import javax.imageio.ImageIO;
import javax.sql.rowset.serial.SerialBlob;
import org.bson.BsonString;
import org.bson.BsonValue;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsOperations;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.health.common.dto.FileUploadResponse;
import com.health.common.dto.ImageUploadRequest;
import com.health.common.dto.ProfileImgDTO;
import com.health.common.dto.ReadFileDTO;
import com.health.common.repository.DataResourceRepository;
import com.health.common.repository.PartyImageDataResourceRepository;
import com.health.config.MongoConfig;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.model.entity.DataResource;
import com.health.model.entity.PartyImageDataResource;
import com.health.model.entity.PartyImageDataResourceIdCK;
import com.health.util.Utils;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.gridfs.model.GridFSUploadOptions;
import com.mongodb.client.model.Filters;
import jakarta.transaction.Transactional;
import jakarta.xml.bind.DatatypeConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class MongoDBService {

    private final MongoConfig mongoConfig;
    private final DataResourceRepository dataResourceRepository;
    private final PartyImageDataResourceRepository partyImageDataResourceRepository;
    

    public ProfileImgDTO getImageById(String databaseName, String partyId, int width, int height) {
        try {
            
            
        	//String imgId = partyImageDataResourceRepository.findDataResourceIdByPartyIdAndType(partyId, "PROFILE");
        	
        	List<String> ids = partyImageDataResourceRepository.findProfileImagesOrdered(partyId, "PROFILE");
        	String imgId = ids.isEmpty() ? null : ids.get(0);
        	
        	if(Utils.isEmpty(imgId)){
        		return null;
        	}
        	
        	// Get GridFsTemplate dynamically
            GridFsTemplate gridFsTemplate = mongoConfig.getGridFsTemplate(databaseName);

            Query query = new Query(Criteria.where("_id").is(imgId));
            GridFSFile gridFSFile = gridFsTemplate.findOne(query);

            if (gridFSFile == null) {
                return new ProfileImgDTO(null, "Image not found", null, 0L); // ✅ Send message instead of error
            }

            GridFsOperations gridFsOperations = mongoConfig.getGridFsTemplate(databaseName);
            InputStream inputStream = gridFsOperations.getResource(gridFSFile).getInputStream();
            byte[] imageData = inputStream.readAllBytes();

            // Resize the image dynamically based on provided width and height
            byte[] resizedImageData = resizeImage(imageData, width, height);

            Blob blobData = new SerialBlob(resizedImageData);

            return new ProfileImgDTO(
                blobData,
                "image/jpeg", // Default content type
                gridFSFile.getFilename(),
                (long) resizedImageData.length
            );

        } catch (IOException | SQLException e) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND);
        }
    }

    
    
    private byte[] resizeImage(byte[] imageData, int width, int height) throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(imageData);
        BufferedImage originalImage = ImageIO.read(bais);

        // Create a new image with the required size
        Image scaledImage = originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        // Draw the scaled image
        Graphics2D g2d = resizedImage.createGraphics();
        g2d.drawImage(scaledImage, 0, 0, null);
        g2d.dispose();

        // Convert BufferedImage to byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(resizedImage, "png", baos);
        return baos.toByteArray();
    }
    
    @Transactional
    public boolean saveImage(ImageUploadRequest uploadRequest, String dataResourceId) throws IOException {
        // Delete existing image if any
        if (!deleteImage(uploadRequest.getPartyId(), uploadRequest.getType())) {
            return false;
        }

        // Process and save the new image
        return processAndSaveImage(uploadRequest, dataResourceId);
    }

    private boolean processAndSaveImage(ImageUploadRequest uploadRequest, String dataResourceId) throws IOException {
        GridFSBucket gridFs = mongoConfig.getGridFSBucket(AppConstants.MONGO_DB_PROFILE);

        // Create DATA_RESOURCE record	
        DataResource dataResource = new DataResource();
        dataResource.setDataResourceId(dataResourceId);
        dataResource.setDataResourceTypeId("IMAGE_OBJECT");
        dataResource.setCreatedDate(Utils.getSQLTimestamp());
        // Set other fields as needed
        dataResourceRepository.save(dataResource);

        // Process image (resized or original)
        try (InputStream inputStream = processImage(uploadRequest)) {

            // Upload to GridFS
            GridFSUploadOptions options = new GridFSUploadOptions()
                .metadata(new Document("resourceId", dataResourceId).append("contentType", "image/png"));

            String fileName = uploadRequest.getOriginalFilename();
            BsonValue customId = new BsonString(dataResourceId);

            gridFs.uploadFromStream(customId, fileName, inputStream, options);

            // Create PARTY_IMAGE_DATA_RESOURCE record
            PartyImageDataResource partyImage = new PartyImageDataResource();
            partyImage.setId(new PartyImageDataResourceIdCK(uploadRequest.getPartyId(), dataResourceId));
            partyImage.setType(uploadRequest.getType());
            partyImage.setFileSize(uploadRequest.getImageSize()); // Unified method

            partyImageDataResourceRepository.save(partyImage);

            // Log audit if needed
            return true;
        }
    }


    private InputStream processImage(ImageUploadRequest uploadRequest) throws IOException {
        InputStream originalInputStream = uploadRequest.getImageInputStream();
        BufferedImage originalImage = ImageIO.read(originalInputStream);

        if (originalImage == null) {
            throw new IOException("Unable to decode image from input stream");
        }

        if (uploadRequest.isResizeableHeight()) {
            double targetHeight = 1500;
            double targetWidth = (targetHeight * originalImage.getWidth()) / originalImage.getHeight();

            BufferedImage resizedImage = new BufferedImage((int) targetWidth, (int) targetHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = resizedImage.createGraphics();
            g.setComposite(AlphaComposite.Src);
            g.drawImage(originalImage, 0, 0, (int) targetWidth, (int) targetHeight, null);
            g.dispose();

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(resizedImage, "jpeg", out);
            return new ByteArrayInputStream(out.toByteArray());
        } else {
            // Return original stream if no resize
            return uploadRequest.getImageInputStream();
        }
    }

    @Transactional
    public boolean deleteImage(String partyId, String type) {
        try {
            PartyImageDataResource partyImage = partyImageDataResourceRepository.findByIdPartyIdAndType(partyId, type);
            
            if (!Utils.isEmpty(partyImage)) {
                String dataResourceId = partyImage.getId().getDataResourceId();
                
                // Delete from GridFS
                GridFSBucket gridFs = mongoConfig.getGridFSBucket(AppConstants.MONGO_DB_PROFILE);
                GridFSFile gridFSFile = gridFs.find(Filters.eq("_id", dataResourceId)).first();
                
                if (!Utils.isEmpty(gridFSFile)) {
                    gridFs.delete(gridFSFile.getId());
                }
                
                // Delete database records
                partyImageDataResourceRepository.delete(partyImage);
                dataResourceRepository.deleteById(dataResourceId);
                
                // Log audit
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Mongo db Common operations
    @Transactional
    public FileUploadResponse uploadFile(String dbName, String dataResourceId, MultipartFile file) {
    	try {
            GridFSBucket gridFSBucket = mongoConfig.getGridFSBucket(dbName);
            BsonValue customId = new BsonString(dataResourceId);
            byte[] fileBytes = file.getBytes();
            String sha256Hash = Utils.generateSHA256(new ByteArrayInputStream(fileBytes));

            // Set file metadata
            Document metadata = new Document("resourceId", dataResourceId)
                    .append("contentType", file.getContentType());

            GridFSUploadOptions options = new GridFSUploadOptions().metadata(metadata);

            // Upload the file
            try (InputStream uploadStream = new ByteArrayInputStream(fileBytes)) {
                gridFSBucket.uploadFromStream(customId, file.getOriginalFilename(), uploadStream, options);
            }

            // Return upload info
            return FileUploadResponse.builder()
                    .dataResourceId(dataResourceId)
                    .fileName(file.getOriginalFilename())
                    .fileSize(file.getSize())
                    .contentType(file.getContentType())
                    .sha256Hash(sha256Hash)
                    .build();

        } catch (Exception e) {
            throw new GlobalException(ResponseMessage.FILE_UPLOAD_FAILED);
        }
    }
    
    public ReadFileDTO getFile(String dbName, String dataResourceId) {
        GridFSBucket gridFSBucket = mongoConfig.getGridFSBucket(dbName);

        GridFSFile gridFSFile = gridFSBucket.find(Filters.eq("metadata.resourceId", dataResourceId)).first();
        if (!Utils.isEmpty(gridFSFile)) {
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                gridFSBucket.downloadToStream(gridFSFile.getId(), baos);

                Document metadata = gridFSFile.getMetadata();
                String fileName = gridFSFile.getFilename();
                String contentType = metadata.getString("contentType");

                return ReadFileDTO.builder()
                        .fileContent(baos.toByteArray())
                        .fileName(fileName)
                        .contentType(contentType)
                        .fileSize(gridFSFile.getLength())
                        .build();

            } catch (IOException e) {
                throw new GlobalException("Unable to read file");
            }
        }
        return null;
    }
    
    public List<ReadFileDTO> getFiles(String dbName, List<String> dataResourceIds) {
        GridFSBucket gridFSBucket = mongoConfig.getGridFSBucket(dbName);

        // 1. Bulk fetch all files using $in
        MongoCursor<GridFSFile> cursor = gridFSBucket.find(
                Filters.in("metadata.resourceId", dataResourceIds)
        ).iterator();

        // 2. Map resourceId -> GridFSFile
        Map<String, GridFSFile> resourceFileMap = new ConcurrentHashMap<>();
        while (cursor.hasNext()) {
            GridFSFile file = cursor.next();
            String resourceId = file.getMetadata().getString("resourceId");
            resourceFileMap.put(resourceId, file);
        }

        // 3. Build DTOs, skipping missing or null resource IDs
        return dataResourceIds.parallelStream()
                .map(resourceId -> {
                	if(!Utils.isEmpty(resourceId)) {
                        GridFSFile file = resourceFileMap.get(resourceId);
                        if (file == null) return null;

                        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                            gridFSBucket.downloadToStream(file.getId(), baos);

                            Document metadata = file.getMetadata();
                            return ReadFileDTO.builder()
                                    .fileContent(baos.toByteArray())
                                    .fileName(file.getFilename())
                                    .contentType(metadata.getString("contentType"))
                                    .fileSize(file.getLength())
                                    .resourceId(metadata.getString("resourceId")) 
                                    .build();
                        } catch (IOException e) {
                            return null; // Optionally log this event
                        }
                	}
                	return null;
                })
                .filter(Objects::nonNull) // Remove nulls from the result
                .toList();
    }
    
    @Transactional
    public void deleteFileStrict(String dbName, String dataResourceId) {
        try {
            GridFSBucket gridFSBucket = mongoConfig.getGridFSBucket(dbName);
            gridFSBucket.delete(new BsonString(dataResourceId));
        } catch (Exception e) {
            throw new GlobalException(ResponseMessage.FILE_DELETE_FAILED);
        }
    }
    
    public void deleteFile(String dbName, String dataResourceId) {
        try {
            GridFSBucket gridFSBucket = mongoConfig.getGridFSBucket(dbName);
            gridFSBucket.delete(new BsonString(dataResourceId));
        } catch (Exception e) {
            // Silent fail with logging
            log.warn("MongoDB rollback deletion failed for file ID: {} from DB: {}", dataResourceId, dbName, e);
        }
    }
    
    public ResponseEntity<byte[]> prepareDownloadFileResponse(String dbName, String dataResourceId) {
        ReadFileDTO fileDTO = getFile(dbName, dataResourceId);
        if (fileDTO == null) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Invalid or missing resource ID: " + dataResourceId);
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(fileDTO.getContentType()));
        headers.setContentDisposition(ContentDisposition.builder("attachment")
                .filename(fileDTO.getFileName())
                .build());
        headers.setContentLength(fileDTO.getFileSize());

        return new ResponseEntity<>(fileDTO.getFileContent(), headers, HttpStatus.OK);
    }

    public MultipartFile convertToMultipartFile(ReadFileDTO readFileDTO) {
    	if (readFileDTO == null) {
    	    throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"File not found.");
    	}
    	return new MockMultipartFile(
                "file",                                // form field name
                readFileDTO.getFileName(),             // original filename
                readFileDTO.getContentType(),          // content type
                readFileDTO.getFileContent()           // file content as byte[]
        );
    }
    
    // Mongo DB Optimized methods
    public void uploadFileOptimized(String dbName, String dataResourceId, MultipartFile file, MessageDigest digest) {
        GridFSBucket gridFSBucket = mongoConfig.getGridFSBucket(dbName);
        BsonValue customId = new BsonString(dataResourceId);

        // 1MB chunk size for better throughput
        GridFSUploadOptions options = new GridFSUploadOptions()
            .chunkSizeBytes(4 * 1024 * 1024)
            .metadata(new Document("resourceId", dataResourceId)
                .append("contentType", file.getContentType()));
        if(digest == null) {
        	try {
				digest = MessageDigest.getInstance("SHA-256");
			} catch (NoSuchAlgorithmException e) {
				log.warn("File Upload Filed" + e);
			}
        }
		try (DigestInputStream dis = new DigestInputStream(file.getInputStream(), digest)) {
            gridFSBucket.uploadFromStream(customId, file.getOriginalFilename(), dis, options);
        } catch (IOException e) {
        	log.warn("File Upload Filed" + e);
		} 
    }
    
    public void uploadFileOptimized(String dbName, String dataResourceId, MultipartFile file) {
    	long startTime = System.nanoTime();
    	GridFSBucket gridFSBucket = mongoConfig.getGridFSBucket(dbName);
        
        GridFSUploadOptions options = new GridFSUploadOptions()
            .chunkSizeBytes(4 * 1024 * 1024)
            .metadata(new Document("resourceId", dataResourceId)
            		.append("contentType", file.getContentType()));
        
        try (InputStream stream = file.getInputStream()) {  // 32KB buffer
            gridFSBucket.uploadFromStream(
                new BsonString(dataResourceId),
                file.getOriginalFilename(),
                stream,
                options
            );
        } catch (IOException e) {
        	if (log.isWarnEnabled()) {
                log.warn("Upload failed for {}: {}", dataResourceId, e.toString());
            }
		} finally {
			long durationMs = (System.nanoTime() - startTime) / 1_000_000;
	        if (log.isDebugEnabled()) {
	            log.debug("Uploaded {} ({} MB) in {} ms", 
	                dataResourceId, 
	                file.getSize() / (1024 * 1024), 
	                durationMs);
	        }
		}
    }
    
    public ReadFileDTO getFileOptimized(String dbName, String dataResourceId) {
        GridFSBucket gridFSBucket = mongoConfig.getGridFSBucket(dbName);
        
        GridFSFile gridFSFile = gridFSBucket.find(Filters.eq("metadata.resourceId", dataResourceId)).first();
        if (gridFSFile == null) return null;

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream(Math.toIntExact(gridFSFile.getLength()))) {
            gridFSBucket.downloadToStream(gridFSFile.getId(), baos);

            Document metadata = gridFSFile.getMetadata();
            return ReadFileDTO.builder()
                    .fileContent(baos.toByteArray())
                    .fileName(gridFSFile.getFilename())
                    .contentType(metadata.getString("contentType"))
                    .fileSize(gridFSFile.getLength())
                    .build();
        } catch (IOException e) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Unable to read file" + e);
        }
    }
    
    public List<ReadFileDTO> getFilesAsync(String dbName, List<String> dataResourceIds) {
        GridFSBucket gridFSBucket = mongoConfig.getGridFSBucket(dbName);
        
        // Batch fetch all matching files
        List<Bson> filters = dataResourceIds.stream()
                .filter(id -> !Utils.isEmpty(id))
                .map(id -> Filters.eq("metadata.resourceId", id))
                .toList();
                
        if (filters.isEmpty()) return Collections.emptyList();
        
        Bson query = Filters.or(filters);
        
        // Process in parallel
        try (MongoCursor<GridFSFile> cursor = gridFSBucket.find(query).batchSize(100).iterator()) {
            return StreamSupport.stream(
                    Spliterators.spliteratorUnknownSize(cursor, Spliterator.ORDERED), 
                    true) // parallel processing
                .map(file -> {
                    try (ByteArrayOutputStream baos = new ByteArrayOutputStream(Math.toIntExact(file.getLength()))) {
                        gridFSBucket.downloadToStream(file.getId(), baos);
                        
                        Document metadata = file.getMetadata();
                        return ReadFileDTO.builder()
                                .fileContent(baos.toByteArray())
                                .fileName(file.getFilename())
                                .contentType(metadata.getString("contentType"))
                                .fileSize(file.getLength())
                                .build();
                    } catch (IOException e) {
                        log.error("Failed to process file {}", file.getId(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();
        }
    }
    
    public void deleteFilesAsync(String dbName, List<String> dataResourceIds) {
        GridFSBucket gridFSBucket = mongoConfig.getGridFSBucket(dbName);
        
        dataResourceIds.parallelStream().forEach(id -> {
            try {
                if (!Utils.isEmpty(id)) {
                    gridFSBucket.delete(new BsonString(id));
                }
            } catch (Exception e) {
                log.warn("Failed to delete file {} from {}", id, dbName, e);
            }
        });
    }
    
    public String generateSHA256Hash(InputStream inputStream) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
            return DatatypeConverter.printHexBinary(digest.digest()).toLowerCase();
        } catch (Exception e) {
            throw new GlobalException("Could not generate SHA-256 hash");
        } finally {
            try {
                inputStream.close();
            } catch (IOException e) {
                log.error("input stream close get error");
            }
        }
    }
    
}
