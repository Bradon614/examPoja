package com.example.demo.concurrency;

import com.example.demo.PojaGenerated;
import java.util.concurrent.Executor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@PojaGenerated
@Configuration
@EnableAsync
public class AsyncConf {

  @Bean(name = "imageTaskExecutor")
  public Executor imageTaskExecutor() {
    var executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(2);
    executor.setMaxPoolSize(5);
    executor.setQueueCapacity(50);
    executor.setThreadNamePrefix("image-async-");
    executor.initialize();
    return executor;
  }
}
