package com.health.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSBuckets;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

@Configuration
@RequiredArgsConstructor
public class MongoConfig {

    private final MongoClient mongoClient;
    private final MongoDatabaseFactory mongoDatabaseFactory;
    private final MongoConverter mongoConverter;

    // 1. Get MongoDatabase by name
    public MongoDatabase getDatabase(String dbName) {
        return mongoClient.getDatabase(dbName);
    }

    // 2. Get MongoTemplate for any database
    public MongoTemplate getMongoTemplate(String dbName) {
        return new MongoTemplate(mongoClient, dbName);
    }

    // 3. Get GridFSBucket for any database
    public GridFSBucket getGridFSBucket(String dbName) {
        return GridFSBuckets.create(getDatabase(dbName));
    }

    // 4. Optional: default MongoTemplate for configured DB
    @Bean
    public MongoTemplate defaultMongoTemplate() {
        return new MongoTemplate(mongoDatabaseFactory, mongoConverter);
    }

    // 5. Create GridFsTemplate for any database
    public GridFsTemplate getGridFsTemplate(String dbName) {
        MongoTemplate mongoTemplate = getMongoTemplate(dbName);
        return new GridFsTemplate(mongoTemplate.getMongoDatabaseFactory(), mongoTemplate.getConverter());
    }
}
