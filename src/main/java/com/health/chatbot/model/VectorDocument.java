package com.health.chatbot.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VectorDocument {
    private String id;
    private String content;
    private String title;
    private String category;
    private List<Float> embedding;
    private Map<String, Object> metadata;
    private String relatedLink;
    private float[] embeddingArray;
    private Double distance; // Distance from query vector (lower is better)
    
    public float[] getEmbeddingAsArray() {
        if (embeddingArray == null && embedding != null) {
            embeddingArray = new float[embedding.size()];
            for (int i = 0; i < embedding.size(); i++) {
                embeddingArray[i] = embedding.get(i);
            }
        }
        return embeddingArray;
    }
}