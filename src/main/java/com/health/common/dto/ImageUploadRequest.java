package com.health.common.dto;

import lombok.Data;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;

import org.springframework.web.multipart.MultipartFile;

import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;

@Data
public class ImageUploadRequest {
    private String partyId;
    private String type;
    private boolean resizeableHeight;
    private MultipartFile file;
    private String base64Image;

    public ImageUploadRequest(String partyId, String type, boolean resizeableHeight, MultipartFile file,String base64Image) {
        this.partyId = partyId;
        this.type = type;
        this.resizeableHeight = resizeableHeight;
        this.file = file;
        this.base64Image = base64Image;
    }
    
    public boolean isBase64Upload() {
        return base64Image != null && !base64Image.isBlank();
    }
    
    public InputStream getImageInputStream() throws IOException {
        if (isBase64Upload()) {
            byte[] decodedBytes = Base64.getDecoder().decode(base64Image.split(",").length > 1 
                ? base64Image.split(",")[1] 
                : base64Image);
            return new ByteArrayInputStream(decodedBytes);
        } else if (file != null) {
            return file.getInputStream();
        }
        throw new GlobalException(ResponseMessage.NOT_FOUND,"No valid image source provided");
    }
    
    public long getImageSize() throws IOException {
        if (isBase64Upload()) {
            String base64Data = base64Image.contains(",") ? base64Image.split(",")[1] : base64Image;
            return Base64.getDecoder().decode(base64Data).length;
        } else {
            return file.getSize();
        }
    }

    public String getOriginalFilename() {
        return isBase64Upload() ? "image.png" : file.getOriginalFilename();
    }

    
}
