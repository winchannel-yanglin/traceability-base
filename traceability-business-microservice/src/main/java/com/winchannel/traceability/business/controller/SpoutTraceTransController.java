package com.winchannel.traceability.business.controller;


import com.winchannel.traceability.business.service.ISpoutTraceTransService;
import com.winchannel.traceability.commons.domain.traceability.dto.SpoutTraceTransDTO;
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
 * @since 2023-02-10
 */
@RestController
@RequestMapping("/api/traceability/spout-trace-trans")
@Api(tags = "转库记录操作",value = "转库记录操作")
public class SpoutTraceTransController {
    @Resource
    ISpoutTraceTransService iSpoutTraceTransService;
    
    /**
     *@description pc端list查询接口信息
     *@params
     *@return  
     *@author dyq
     *@date  2023/2/17
     */
    @ApiOperation("列表查询")
    @PostMapping(value = "/listPage")
    public ResponseResult listPage(@RequestBody SpoutTraceTransDTO spoutTraceTransDTO){
        return  iSpoutTraceTransService.listPage(spoutTraceTransDTO);
    }




}
