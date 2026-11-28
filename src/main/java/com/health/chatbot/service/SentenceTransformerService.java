package com.health.chatbot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class SentenceTransformerService {
    
    private static final String PYTHON_SCRIPT = """
        import json
        import sys
        from sentence_transformers import SentenceTransformer
        
        def generate_embedding(text):
            try:
                model = SentenceTransformer('all-MiniLM-L6-v2')
                embedding = model.encode(text)
                return embedding.tolist()
            except Exception as e:
                print(f"Error: {e}", file=sys.stderr)
                return []
        
        if __name__ == "__main__":
            if len(sys.argv) != 2:
                print("Usage: python script.py <text>", file=sys.stderr)
                sys.exit(1)
            
            text = sys.argv[1]
            embedding = generate_embedding(text)
            print(json.dumps(embedding))
        """;
    
    private static final int EMBEDDING_DIMENSION = 384;
    
    public List<Float> generateEmbedding(String text) {
        try {
            log.debug("Generating embedding for text: {}", text.substring(0, Math.min(100, text.length())));
            
            // Create a temporary Python script file
            String tempScriptPath = createTempPythonScript();
            
            // Execute Python script with the text as argument
            ProcessBuilder processBuilder = new ProcessBuilder(
                "python3", tempScriptPath, text
            );
            
            Process process = processBuilder.start();
            
            // Read the output
            StringBuilder result = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
            }
            
            // Read errors if any
            StringBuilder errors = new StringBuilder();
            try (BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = errorReader.readLine()) != null) {
                    errors.append(line);
                }
            }
            
            int exitCode = process.waitFor();
            
            if (exitCode != 0) {
                log.error("Python script failed with exit code: {}, errors: {}", exitCode, errors);
                return generateFallbackEmbedding(text);
            }
            
            // Parse the JSON output
            String jsonOutput = result.toString().trim();
            return parseEmbeddingResponse(jsonOutput);
            
        } catch (Exception e) {
            log.error("Error generating embedding: {}", e.getMessage(), e);
            return generateFallbackEmbedding(text);
        }
    }
    
    private String createTempPythonScript() throws IOException {
        java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("sentence_transformer", ".py");
        java.nio.file.Files.write(tempFile, PYTHON_SCRIPT.getBytes());
        return tempFile.toString();
    }
    
    private List<Float> parseEmbeddingResponse(String jsonResponse) {
        try {
            // Simple JSON parsing for array of floats
            jsonResponse = jsonResponse.trim();
            if (jsonResponse.startsWith("[") && jsonResponse.endsWith("]")) {
                String arrayContent = jsonResponse.substring(1, jsonResponse.length() - 1);
                String[] numbers = arrayContent.split(",");
                
                List<Float> embedding = new ArrayList<>();
                for (String number : numbers) {
                    embedding.add(Float.parseFloat(number.trim()));
                }
                
                if (embedding.size() != EMBEDDING_DIMENSION) {
                    log.warn("Embedding dimension mismatch. Expected: {}, Got: {}", 
                            EMBEDDING_DIMENSION, embedding.size());
                    return normalizeEmbeddingSize(embedding);
                }
                
                return embedding;
            }
            
            throw new IllegalArgumentException("Invalid JSON array format");
            
        } catch (Exception e) {
            log.error("Error parsing embedding response: {}", e.getMessage());
            throw new RuntimeException("Failed to parse embedding response", e);
        }
    }
    
    private List<Float> normalizeEmbeddingSize(List<Float> embedding) {
        List<Float> normalized = new ArrayList<>(EMBEDDING_DIMENSION);
        
        if (embedding.size() > EMBEDDING_DIMENSION) {
            return embedding.subList(0, EMBEDDING_DIMENSION);
        } else {
            normalized.addAll(embedding);
            while (normalized.size() < EMBEDDING_DIMENSION) {
                normalized.add(0.0f);
            }
            return normalized;
        }
    }
    
    private List<Float> generateFallbackEmbedding(String text) {
        log.info("Generating fallback embedding for text");
        List<Float> embedding = new ArrayList<>(EMBEDDING_DIMENSION);
        
        // Generate deterministic embedding based on text hash
        int hash = text.hashCode();
        java.util.Random random = new java.util.Random(hash);
        
        for (int i = 0; i < EMBEDDING_DIMENSION; i++) {
            embedding.add((random.nextFloat() * 2) - 1);
        }
        
        return embedding;
    }
    
    public int getEmbeddingDimension() {
        return EMBEDDING_DIMENSION;
    }
}