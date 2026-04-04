package com.aiblog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池配置
 * 包含两个独立线程池:
 * 1. 业务线程池 - 用于常规业务异步处理
 * 2. 定时任务线程池 - 用于 Quartz 定时任务执行
 */
@Configuration
@EnableAsync
public class ThreadPoolConfig {

    /**
     * 业务线程池
     * 用于常规业务异步处理，如异步记录日志、发送通知等
     */
    @Bean(name = "businessExecutor")
    public Executor businessExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 核心线程数：CPU 密集型任务 (N+1) 或 IO 密集型任务 (2N)
        // 这里设置为 IO 密集型，假设服务器为 4 核，则设置为 8
        executor.setCorePoolSize(8);
        
        // 最大线程数
        executor.setMaxPoolSize(16);
        
        // 队列容量
        executor.setQueueCapacity(200);
        
        // 线程名称前缀
        executor.setThreadNamePrefix("business-async-");
        
        // 线程空闲时间 (秒)
        executor.setKeepAliveSeconds(60);
        
        // 拒绝策略：当队列和线程池都满时，由调用线程处理
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        // 等待所有任务结束后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        
        // 等待时间 (秒)
        executor.setAwaitTerminationSeconds(60);
        
        return executor;
    }

    /**
     * 定时任务线程池
     * 专门用于 Quartz 定时任务执行，与业务线程池隔离
     */
    @Bean(name = "scheduledExecutor")
    public Executor scheduledExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 核心线程数：定时任务通常不会太多，设置适中
        executor.setCorePoolSize(4);
        
        // 最大线程数：防止定时任务并发过高
        executor.setMaxPoolSize(8);
        
        // 队列容量：定时任务一般按时执行，队列不需要太大
        executor.setQueueCapacity(50);
        
        // 线程名称前缀
        executor.setThreadNamePrefix("scheduled-task-");
        
        // 线程空闲时间 (秒)
        executor.setKeepAliveSeconds(120);
        
        // 拒绝策略：当队列和线程池都满时，由调用线程处理
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        // 等待所有任务结束后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        
        // 等待时间 (秒)
        executor.setAwaitTerminationSeconds(120);
        
        return executor;
    }
}
