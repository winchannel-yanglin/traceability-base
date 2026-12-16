package com.winchannel.traceability.business.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.ParameterBuilder;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.schema.ModelRef;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.service.Parameter;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: swagger2配置
 * @date 2021/4/279:07
 */
@Configuration
@EnableSwagger2
//@Profile(value = "dev")
public class Swagger2Config {

    @Bean
    public Docket webApiConfig(){
        List<Parameter> parameterList =new ArrayList<>();
        parameterList.add(new ParameterBuilder()
                .name("token")
                .description("token")
                .modelRef(new ModelRef("string"))
                .parameterType("header")
                .required(false)
                .build());

        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("webApi")
                .apiInfo(webApiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.winchannel.traceability.business"))//api接口包扫描路径
//                .paths(Predicate.not(PathSelectors.regex("/error.*")))
                .build()
                .enable(true)
                .globalOperationParameters(parameterList);
    }
    //配置在线文档的基本信息
    private ApiInfo webApiInfo() {
        return new ApiInfoBuilder()
                .title("Traceability后台管理系统接口文档")
                .description("本文档为Traceability后台业务服务接口文档")
                .contact(new Contact("赢销通","",""))
                .version("1.0")
                .build();
    }


}
