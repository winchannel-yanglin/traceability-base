package com.winchannel.traceability.business.controller;


import com.winchannel.traceability.business.service.BaseService;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.BaseParamsDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author dyq
 * @since 2023-02-18
 */
@RestController
@RequestMapping("/api/traceability/base")
@Api(tags = "baseControler")
public class BaseController {

    @Resource
    private BaseService baseService;
    /**
     *@description  校验当前登陆用户的仓库信息
     *@params
     *@return  
     *@author dyq
     *@date  2023/2/18
     */
    @PostMapping(value = "/checkUserPermissionType")
    @ApiOperation(value = "校验当前登陆用户的仓库信息", notes = "校验当前登陆用户的仓库信息", produces = "application/json")
    public ResponseResult checkUserPermissionType( @RequestBody BaseParamsDto baseParamsDto) {
        // 这里默认校验服务商
        baseParamsDto.setUserType(Constant.USER_TYPE.SUER_SP);
        baseParamsDto.setLocationStatus("1");
        return baseService.checkUserPermissionType(baseParamsDto);

    }

    /**
     *@description  仓库获取未完成的发货单信息
     *@params
     *@return
     *@author dyq
     *@date  2023/2/18
     */
    @PostMapping(value = "/getCurrentUser")
    @ApiOperation(value = "获取当前登陆用户信息", notes = "获取当前登陆用户信息", produces = "application/json")
    public ResponseResult getCurrentUser( @RequestBody BaseParamsDto baseParamsDto) {
        return baseService.getCurrentUser(baseParamsDto);

    }




}
