package com.winchannel.traceability.messages.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: swagger2配置
 * @date 2021/4/279:07
 */
@Configuration
@EnableSwagger2
public class Swagger2Config {


    @Bean
    public Docket webApiConfig(){
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("webApi")
                .apiInfo(webApiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.winchannel.traceability.messages"))//api接口包扫描路径
//                .paths(Predicate.not(PathSelectors.regex("/error.*")))
                .build();
    }
    //配置在线文档的基本信息
    private ApiInfo webApiInfo() {
        return new ApiInfoBuilder()
                .title("Traceability后台管理系统接口文档")
                .description("本文档为Traceability后台服务接口文档")
                .contact(new Contact("赢销通","",""))
                .version("1.0")
                .build();
    }


}
