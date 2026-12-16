package com.winchannel.traceability.messages;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021年7月28日10:14:49
 */
@SpringBootApplication
@EnableDiscoveryClient
@Slf4j
public class MessagesApplication {
    public static void main(String[] args) {
        SpringApplication.run(MessagesApplication.class,args);
        log.info("消息服务启动完成");
    }
}
