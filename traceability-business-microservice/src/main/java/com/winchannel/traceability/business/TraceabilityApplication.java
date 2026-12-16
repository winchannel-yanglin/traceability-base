package com.winchannel.traceability.business;

import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.client.RestTemplate;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/4/2317:10
 */
@EnableAsync
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableSchedulerLock(defaultLockAtMostFor = "PT50S")
@Slf4j
public class TraceabilityApplication {
    public static void main(String[] args) {
        SpringApplication.run(TraceabilityApplication.class,args);
        log.info("溯源业务服务启动完成");
    }

    @Bean
    public RestTemplate restTemplate(){
        return  new RestTemplate();
    }
}
