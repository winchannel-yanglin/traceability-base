package com.winchannel.traceability.business.controller;


import com.winchannel.traceability.business.service.OrderNoSignService;
import com.winchannel.traceability.commons.domain.traceability.dto.OrderNoSignByOrderNoDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author ljs
 * @since 2022-03-28
 */
@RestController
@RequestMapping("/api/traceability/orderNoSign")
@Api(tags = "打印标识")
public class OrderNoSignController {
    @Autowired
    OrderNoSignService orderNoSignService;


    /**
     * @throws
     * @Description: 统计打印次数
     * @author ljs
     * @date 2022-03-28
     */
    @ApiOperation(value = "打印标识", notes = "打印标识", produces = "application/json")
    @PostMapping(value = "/orderNoSignByOrderNo")
    public ResponseResult uploadMail(@RequestBody OrderNoSignByOrderNoDto orderNoSignByOrderNoDto) {
        return orderNoSignService.orderNoSignByOrderNo(orderNoSignByOrderNoDto);
    }

}

