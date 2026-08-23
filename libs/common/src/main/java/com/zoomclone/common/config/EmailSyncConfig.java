package com.zoomclone.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class EmailSyncConfig {

        @Bean("emailExecutor")
        public Executor audienceStreamExecutor(
                @Value("${email.executor.core-pool-size:5}") int corePoolSize,
                @Value("${email.executor.max-pool-size:10}") int maxPoolSize,
                @Value("${email.executor.queue-capacity:20}") int queueCapacity) {
            ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
            executor.setCorePoolSize(corePoolSize);
            executor.setMaxPoolSize(maxPoolSize);
            executor.setQueueCapacity(queueCapacity);
            executor.setThreadNamePrefix("email-executor-");
            executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
            executor.setWaitForTasksToCompleteOnShutdown(false);
            executor.initialize();
            return executor;
        }
}
