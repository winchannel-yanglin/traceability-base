package com.winchannel.traceability.business.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

/**
 * @author zwq
 * @version 1.0
 * @description: TODO
 * @date 2024/6/11 11:24
 */
@Configuration
public class ScheduledTaskConfiguration implements SchedulingConfigurer {

    /**
     * Callback allowing a {@link TaskScheduler}
     * TaskScheduler} and specific {@link Task}
     * instances to be registered against the given the {@link ScheduledTaskRegistrar}
     *
     * @param taskRegistrar the registrar to be configured.
     */
    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        //获取当前系统可用的处理器数量
        final ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();
        int core = Runtime.getRuntime().availableProcessors();
        // 设置线程池大小
        taskScheduler.setPoolSize(core*2);
        // 初始化调度器
        taskScheduler.initialize();
        taskRegistrar.setTaskScheduler(taskScheduler);
    }
}
