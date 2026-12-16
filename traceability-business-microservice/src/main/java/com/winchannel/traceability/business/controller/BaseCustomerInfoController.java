package com.winchannel.traceability.business.controller;


import com.winchannel.traceability.commons.domain.user.dto.CustomerInfoDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.business.service.BaseCustomerInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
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
 * @author lijiasen
 * @since 2021-05-14
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/customerInfo")
@Api(tags = "根据类型查询用户身份列表")
public class BaseCustomerInfoController {
    @Autowired
    BaseCustomerInfoService iBaseCustomerInfoService;

    /**
     * @throws
     * @Description: 分页查询
     * @author ljs
     * @date 2021/5/12
     */
    @ApiOperation(value = "分页查询", notes = "分页查询", produces = "application/json")
    @PostMapping(value = "/getCustomerInfoListPage")
    public ResponseResult getCustomerInfoListPage(@RequestBody CustomerInfoDto customerInfoDto) {
        return iBaseCustomerInfoService.getPageList(customerInfoDto);

    }

}
