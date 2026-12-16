package com.winchannel.traceability.gateway.health;

import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 健康检查用，请勿删除
 * @date 2021/5/2515:00
 */
@RestController
public class TestController {


    @GetMapping(value = "/test")
    @ApiOperation(value = "健康检查用，请勿删除", notes = "健康检查用，请勿删除", produces = "application/json")
    public String test() throws UnknownHostException {
        return "hello " + InetAddress.getLocalHost().getHostAddress();
    }


}
