package com.winchannel.traceability.basis;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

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
@EnableSwagger2
public class BasisApplication {
    public static void main(String[] args) {
        SpringApplication.run(BasisApplication.class,args);
        log.info("溯源用户基础服务启动完成");
    }

    @Autowired
    private RestTemplateBuilder builder;

    // 使用RestTemplateBuilder来实例化RestTemplate对象，spring默认已经注入了RestTemplateBuilder实例
    @Bean
    public RestTemplate restTemplate() {
        return builder.build();
    }
}
