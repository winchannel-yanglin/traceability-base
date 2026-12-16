package com.winchannel.traceability.business.controller;

import cn.hutool.core.util.ObjectUtil;
import com.winchannel.traceability.business.service.TailInteractiveService;
import com.winchannel.traceability.business.util.JsonUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.CdcAfterSaleReturnForm;
import com.winchannel.traceability.commons.domain.traceability.dto.OrderStatusForm;
import com.winchannel.traceability.commons.domain.traceability.enums.ChannelTypeEnum;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author renlf
 * @Description
 * @Date 2022/5/26
 **/

@RestController
@Slf4j
@RequestMapping(value = "/tail/interactive/")
@Api(tags = "长尾、京东订单退货交互接口")
public class TailInteractiveController {

    @Autowired
    TailInteractiveService tailInteractiveService;

    @ApiOperation(value = "RTM修改订单状态", notes = "修改订单状态", produces = "application/json")
    @PostMapping(value = "updateOrderStatusToRtm")
    public ResponseResult updateOrderStatusToRtm(@RequestBody OrderStatusForm orderStatusForm){
        Assert.notNull(orderStatusForm,"参数不能为空。");
        log.info("TailInteractiveController------updateOrderStatusToRtm :"+orderStatusForm);
        return tailInteractiveService.updateOrderStatusToRtm(orderStatusForm);
    }

    @ApiOperation(value = "中外运修改订单状态", notes = "修改订单状态", produces = "application/json")
    @PostMapping(value = "updateOrderStatus")
    public ResponseResult updateOrderStatusToZwy(@RequestBody OrderStatusForm orderStatusForm){
        Assert.notNull(orderStatusForm,"参数不能为空。");
        log.info("TailInteractiveController------updateOrderStatusToZwy :"+orderStatusForm);
        return ResponseResult.seccess(tailInteractiveService.updateOrderStatusToZwy(orderStatusForm));
    }

    @ApiOperation(value = "中外运售后退货同步", notes = "中外运售后退货同步", produces = "application/json")
    @PostMapping(value = "syncAfterSaleReturnToZwy")
    public ResponseResult syncAfterSaleReturnToZwy(@RequestBody CdcAfterSaleReturnForm cdcAfterSaleReturnForm){
        ResponseResult responseResult = new ResponseResult();
        log.info("==####中外运售后退货，请求入参:{}", JsonUtil.toJSONString(cdcAfterSaleReturnForm));
        //1.入参校验
        if(cdcAfterSaleReturnForm == null
                || !ChannelTypeEnum.CHANNEL_TYPE_2.getCode().equals(ObjectUtil.toString(cdcAfterSaleReturnForm.getChannel()))){
            return ResponseResult.error(BusinessCode.CODE_6001, Constant.MESSAGE.CODE_6001,"");
        }
        try{
            //2.业务处理
            responseResult = tailInteractiveService.syncAfterSaleReturnToZwy(cdcAfterSaleReturnForm);
        }catch (Exception e){
            e.printStackTrace();
            log.info("==####中外运售后退货，系统操作异常，msg:{},cdcAfterSaleReturnForm:{}",e.getMessage(),JsonUtil.toJSONString(cdcAfterSaleReturnForm));
            return ResponseResult.error(BusinessCode.CODE_500, Constant.MESSAGE.CODE_500,"");
        }
        return responseResult;
    }

}
