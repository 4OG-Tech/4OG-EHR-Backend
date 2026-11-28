package com.health.config;

import java.util.concurrent.Executor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class MongoAsyncConfig {

	@Bean("mongoUploadExecutor")
	public Executor mongoUploadExecutor() {
	    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
	    executor.setCorePoolSize(10);  // Increased from 4
	    executor.setMaxPoolSize(20);   // Increased from 10
	    executor.setQueueCapacity(50); // Adjust based on load
	    executor.setThreadNamePrefix("MongoUpload-");
	    executor.initialize();
	    return executor;
	}
	
}
