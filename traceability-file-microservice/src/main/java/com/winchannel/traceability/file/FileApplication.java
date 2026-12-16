package com.winchannel.traceability.file;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/4/2317:10
 */
@SpringBootApplication
@EnableDiscoveryClient
@Slf4j
public class FileApplication {
    public static void main(String[] args) {
        SpringApplication.run(FileApplication.class,args);
        log.info("文件服务启动完成");
    }
}
