package com.winchannel.traceability.business.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.winchannel.traceability.business.exception.BusinessException;
import com.winchannel.traceability.business.feign.UserInfoService;
import com.winchannel.traceability.business.mapper.RtmOrderMasterDataMapper;
import com.winchannel.traceability.business.mapper.TraceOrderOutPushLogMapper;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.DateUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.MD5;
import com.winchannel.traceability.commons.domain.traceability.dto.CdcAfterSaleReturnDto;
import com.winchannel.traceability.commons.domain.traceability.dto.CdcAfterSaleReturnForm;
import com.winchannel.traceability.commons.domain.traceability.dto.OrderStatusForm;
import com.winchannel.traceability.commons.domain.traceability.model.InterfaceInvokLog;
import com.winchannel.traceability.commons.domain.traceability.model.RtmOrderMasterData;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCode;
import com.winchannel.traceability.commons.domain.traceability.model.TraceTrans;
import com.winchannel.traceability.commons.domain.traceability.vo.OrderStatusAndSecondOrderStatusVO;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import springfox.documentation.spring.web.json.Json;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author renlf
 * @Description
 * @Date 2022/5/26
 **/
@Slf4j
@Service
public class TailInteractiveServiceImpl implements TailInteractiveService {


    @Value("${tail.token.userid}")
    String userid;
    @Value("${tail.token.pwd}")
    String pwd;

    @Value("${tail.url.ip}")
    String tailUrlIp;
    @Value("${tail.api.token}")
    String tailUrltoken;
    @Value("${tail.api.updateOrder}")
    String tailUrlUpdateOrder;

    @Value("${b2bClient.url}")
    String rtmUrl;
    @Value("${b2bClient.rtmUpdateStatus}")
    String rtmUpdateStatus;

    @Value("${b2bClient.rtmUpdateJdStatus}")
    String rtmUpdateJdStatus;

    /**
     * 第三方订单（天猫二期、京东订单、天猫养车订单）
     */
    public static final List<String> orderTypeList = Arrays.asList("2","3","4");

    /**
     * 待取消订单状态
     */
    private static final List<String> waitCancelStatusList = Arrays.asList(Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.cancelled_delivered,Constant.RTM_ORDER_TWO_LEVEL_STATUS.store_pickup_succeeded,Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_failed);


    @Resource
    RtmOrderMasterDataMapper rtmOrderMasterDataMapper;
    @Autowired
    TraceOrderOutPushLogMapper traceOrderOutPushLogMapper;


    @Resource
    private RtmOrderMasterDataService rtmOrderMasterDataService;
    @Resource
    private TraceMdmQrCodeService traceMdmQrCodeService;
    @Resource
    private HttpServletRequest request;
    @Autowired
    InterfaceInvokLogService interfaceInvokLogService;
    @Value("${header.clientId}")
    private String clientId;
    @Value("${header.key}")
    private String key;

    @Autowired
    TraceTransService traceTransService;

    @Resource
    UserInfoService userInfoService;

    @Override
    public String getTailToken() {
        JSONObject JSON = new JSONObject();
        JSON.put("userid",userid);
        JSON.put("pwd",pwd);
        Map<String,Object> param = new HashMap<>();
        param.put("service", "restServiceNew");
        param.put("method", "newLogin");
        param.put("params",JSON.toJSONString());

        log.info("请求参数：{}",param);
        HttpResponse execute = HttpRequest.post(tailUrlIp + tailUrltoken)
                .contentType("application/x-www-form-urlencoded").form(param).execute();
        JSONObject jsonObject = JSONObject.parseObject(execute.body());
        log.info("响应参数：{}",jsonObject);
        if (!StringUtils.isEmpty(jsonObject) && jsonObject.get("flag").equals("1")){
            return jsonObject.get("tonken").toString();
        }else {
            log.info("获取token失败");
            throw new BusinessException(5001,"获取长尾token失败。");
        }
    }

    @Override
    public Boolean updateZWYOrderNo(String orderNo, String status) {
        JSONObject JSON = new JSONObject();
        JSON.put("tonken",this.getTailToken());
        JSON.put("status",status);
        JSON.put("orderno",orderNo);

        Map<String,Object> param = new HashMap<>();
        param.put("service", "restServiceNew");
        param.put("method", "executeProcedureNew");
        param.put("procedureName", "wmwhse50.long_tail_edi_pkg.orderstusset");
        param.put("params",JSON.toJSONString());

        log.info("请求参数：{}",param);
        HttpResponse execute = HttpRequest.post(tailUrlIp + tailUrlUpdateOrder)
                .contentType("application/x-www-form-urlencoded").form(param).execute();
        JSONObject jsonObject = JSONObject.parseObject(execute.body());
        log.info("响应参数：{}",jsonObject);
        // 不再调用接口的形式返回，已返回参数形式告知rtm
        /*if(!StringUtils.isEmpty(jsonObject)){
            Object flag = jsonObject.get("flag");
            if(flag!=null&&"2".equals(flag)){
                List<RtmOrderMasterData> rtmOrderMasterData = rtmOrderMasterDataService.getBaseMapper().selectList(new LambdaQueryWrapper<RtmOrderMasterData>()
                        .eq(RtmOrderMasterData::getOrderNo, orderNo));
                RtmOrderMasterData rtmOrderData = rtmOrderMasterData.get(0);
                rtmOrderData.setUpdatedTime(new Date());
                rtmOrderData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                rtmOrderData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
                log.info("接口增强溯源更新：{}",rtmOrderData);
                rtmOrderMasterDataService.updateById(rtmOrderData);
                //同步RTM
                OrderStatusForm rtmtoparm = new OrderStatusForm();
                rtmtoparm.setChannel(1);
                rtmtoparm.setOrderNo(Arrays.asList(orderNo));
                rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
                this.toRtm(rtmtoparm);
            }
        }*/

        //保存调用日志
        InterfaceInvokLog interfaceInvokLog = new InterfaceInvokLog();
        interfaceInvokLog.setInvokUrl(tailUrlIp + tailUrlUpdateOrder);
        interfaceInvokLog.setRequest(param.toString());
        interfaceInvokLog.setResponse(jsonObject.toJSONString());
        interfaceInvokLog.setCreatedTime(new Date());
        interfaceInvokLogService.save(interfaceInvokLog);
        if (!StringUtils.isEmpty(jsonObject) && (jsonObject.get("flag").equals("1")|| jsonObject.get("flag").equals("2"))){
            if(Objects.equals("RET",status)){
                if(jsonObject.get("flag").equals("1")){
                    // 订单状态需要进行二次改变
                    return  false;
                }else if(jsonObject.get("flag").equals("2")){
                    // 订单状态不再进行二次改变
                    return  true;
                }
            }
            return true;
        }else {
            log.info("订单状态更新接口失败");
            return false;
//            throw new BusinessException(5002,"订单状态更新接口失败。");
        }
    }

    @Override
    @Transactional
    public ResponseResult updateOrderStatusToRtm(OrderStatusForm orderStatusForm) {
        ExecutorService executor = Executors.newCachedThreadPool();
        executor.submit(() -> interfaceInvokLogService.saveInterfaceInvokLog("updateOrderStatusToRtm", JSON.toJSONString(orderStatusForm),null));

        this.checkToken();
        List<OrderStatusAndSecondOrderStatusVO> resultDataVO = new ArrayList<>();
        for (String str: orderStatusForm.getOrderNo()) {
            //返回对象创建
            OrderStatusAndSecondOrderStatusVO orderStatusAndSecondOrderStatusVO = OrderStatusAndSecondOrderStatusVO.builder()
                    .orderNo(str)
                    .orderStatus(orderStatusForm.getOrderStatus())
                    .secondLevelOrderStatus(orderStatusForm.getSecondLevelOrderStatus())
                    .build();
            List<RtmOrderMasterData> rtmOrderMasterData = rtmOrderMasterDataService.getBaseMapper().selectList(new LambdaQueryWrapper<RtmOrderMasterData>()
                    .eq(RtmOrderMasterData::getOrderNo, str)
                    .eq(RtmOrderMasterData::getIsDeleted, 0));
            Assert.isTrue(rtmOrderMasterData.size()>0, "不存在该订单。");
            RtmOrderMasterData rtmOrderData = rtmOrderMasterData.get(0);
            rtmOrderMasterData.get(0).setUpdatedTime(new Date());
            log.info("TailInteractiveServiceImpl------updateOrderStatusToRtm :" +rtmOrderData.getSource());
            if(Constant.SOURCE.CDC_RDC_LINK.equals(rtmOrderData.getSource())){ //关于中外运
                if (orderStatusForm.getOrderStatus().equals(Constant.RTMORDERSTATUS.RTMORDERTYPESEVEN)
                        && orderStatusForm.getSecondLevelOrderStatus().equals(Constant.RTM_ORDER_TWO_LEVEL_STATUS.true_received)) { //待取消
                    rtmOrderMasterData.get(0).setOrderStatus(orderStatusForm.getOrderStatus());
                    rtmOrderMasterData.get(0).setSecondLevelOrderStatus(orderStatusForm.getSecondLevelOrderStatus());
                    rtmOrderMasterDataService.updateById(rtmOrderMasterData.get(0));
                }else{
                    if (orderStatusForm.getSecondLevelOrderStatus().equals(Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected_cancelled)
                    || orderStatusForm.getSecondLevelOrderStatus().equals(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled)
                    || orderStatusForm.getSecondLevelOrderStatus().equals(Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered_cancelled)
                    ){ //待取消
                        //调用中外运待取消状态
                        Boolean ret = this.updateZWYOrderNo(str, "RET");
                        //返回2时则通知rtm(接口返回参数的形式)同时修改订单状态
                        if(!ret){
                            rtmOrderMasterData.get(0).setOrderStatus(orderStatusForm.getOrderStatus());
                            rtmOrderMasterData.get(0).setSecondLevelOrderStatus(orderStatusForm.getSecondLevelOrderStatus());
                            rtmOrderMasterDataService.updateById(rtmOrderMasterData.get(0));
                            // 中外运接口退单失败则告知rtm系统（设置返回信息传入的什么返回的是什么）
                            orderStatusAndSecondOrderStatusVO.setOrderStatus(orderStatusForm.getOrderStatus());
                            orderStatusAndSecondOrderStatusVO.setSecondLevelOrderStatus(orderStatusForm.getSecondLevelOrderStatus());
                        }else{
                            rtmOrderMasterData.get(0).setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                            rtmOrderMasterData.get(0).setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
                            rtmOrderMasterDataService.updateById(rtmOrderMasterData.get(0));
                            // 中外运接口退单成功则告知rtm系统（设置返回信息）
                            orderStatusAndSecondOrderStatusVO.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                            orderStatusAndSecondOrderStatusVO.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
                        }

                    }else if(orderStatusForm.getSecondLevelOrderStatus().equals(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded)
                    && (Constant.RTMORDERTYPE.RTMORDERTYPEJD.equals(rtmOrderMasterData.get(0).getOrderType())
                            || Constant.RTMORDERTYPE.RTMORDERTYPETM.equals(rtmOrderMasterData.get(0).getOrderType())
                            || Constant.RTMORDERTYPE.RTM_TM_CAR.equals(rtmOrderMasterData.get(0).getOrderType())
                            || Constant.RTMORDERTYPE.RTMORDERTYPEJD_POP.equals(rtmOrderMasterData.get(0).getOrderType()))){
                        //对于外运仓订单，未扫第一条码且是京东订单，直接告知外运订单已取消，无需处理外运返回的结果
                        Boolean ret = this.updateZWYOrderNo(str, "RET");
                        log.info("==####对于外运仓订单，未扫第一条码且是京东/天猫二期订单，直接告知外运订单已取消，无需处理外运返回的结果,外运返回结果，ret:{}",ret);
                        rtmOrderMasterData.get(0).setOrderStatus(orderStatusForm.getOrderStatus());
                        rtmOrderMasterData.get(0).setSecondLevelOrderStatus(orderStatusForm.getSecondLevelOrderStatus());
                        rtmOrderMasterDataService.updateById(rtmOrderMasterData.get(0));
                    }else if (orderStatusForm.getSecondLevelOrderStatus().equals(Constant.RTM_ORDER_TWO_LEVEL_STATUS.store_pickup_failed)){ //取货失败
                        //调用中外运待取货失败
                        Boolean ret = this.updateZWYOrderNo(str, "CL");
                        if (ret){ //修改订单状态
                            rtmOrderMasterData.get(0).setOrderStatus(orderStatusForm.getOrderStatus());
                            rtmOrderMasterData.get(0).setSecondLevelOrderStatus(orderStatusForm.getSecondLevelOrderStatus());
                            rtmOrderMasterDataService.updateById(rtmOrderMasterData.get(0));
                        }
                    }
                }
            }else if (Constant.SOURCE.WAREHOUSE_LINK.equals(rtmOrderData.getSource())){ //关于扫码抢
                    rtmOrderMasterData.get(0).setOrderStatus(orderStatusForm.getOrderStatus());
                    rtmOrderMasterData.get(0).setSecondLevelOrderStatus(orderStatusForm.getSecondLevelOrderStatus());
                    rtmOrderMasterDataService.updateById(rtmOrderMasterData.get(0));

            }else {
                return  ResponseResult.error("updateOrderStatusToRtm----source error");
            }
            resultDataVO.add(orderStatusAndSecondOrderStatusVO);
        }
        log.info("rtm系统调用接口返回的参数为：{}",resultDataVO);
       return  ResponseResult.seccess(resultDataVO);
    }

    @Override
    @Transactional
    public Boolean updateOrderStatusToZwy(OrderStatusForm orderStatusForm) {
        this.checkToken();
        for (String str: orderStatusForm.getOrderNo()) {
            List<RtmOrderMasterData> rtmOrderMasterData = rtmOrderMasterDataService.getBaseMapper().selectList(new LambdaQueryWrapper<RtmOrderMasterData>()
                    .eq(RtmOrderMasterData::getOrderNo, str)
                    .eq(RtmOrderMasterData::getIsDeleted, 0));
            Assert.isTrue(rtmOrderMasterData.size()>0, "不存在该订单。");
            rtmOrderMasterData.get(0).setOrderStatus(orderStatusForm.getOrderStatus());
            rtmOrderMasterData.get(0).setSecondLevelOrderStatus(orderStatusForm.getSecondLevelOrderStatus());
            rtmOrderMasterDataService.updateById(rtmOrderMasterData.get(0));

            //同步RTM
            OrderStatusForm rtmtoparm = new OrderStatusForm();
            rtmtoparm.setChannel(1);
            rtmtoparm.setOrderNo(Arrays.asList(str));
            rtmtoparm.setOrderStatus(orderStatusForm.getOrderStatus());
            rtmtoparm.setSecondLevelOrderStatus(orderStatusForm.getSecondLevelOrderStatus());
            if(Constant.RTMORDERTYPE.RTMORDERTYPEJD.equalsIgnoreCase(rtmOrderMasterData.get(0).getOrderType())
                    || Constant.RTMORDERTYPE.RTMORDERTYPEJD_POP.equalsIgnoreCase(rtmOrderMasterData.get(0).getOrderType())
                    || Constant.RTMORDERTYPE.RTMORDERTYPETM.equalsIgnoreCase(rtmOrderMasterData.get(0).getOrderType())
                    || Constant.RTMORDERTYPE.RTM_TM_CAR.equalsIgnoreCase(rtmOrderMasterData.get(0).getOrderType())){
                this.toRtmJD(rtmtoparm);
            }else{
                this.toRtm(rtmtoparm);
            }

        }
        return true;
    }

    public static void main(String[] args) {
        Long date = new Date().getTime();
        System.out.println(date);
        String sb = "TRACE" + date + "WfTraceVxzPtl"; //SfTraceSxzPtl 生产连接地址
        String tokenTrue = MD5.getMD5(sb);
        System.out.println(tokenTrue);
    }
    /**
     * 校验token
     * @return
     */
    private Boolean checkToken(){
        String form_clientId = request.getHeader("clientId");
        String timestamp = request.getHeader("timestamp");
        String token = request.getHeader("token");

        StringBuffer sb = new StringBuffer().append(form_clientId).append(timestamp).append(key);
        String tokenTrue = MD5.getMD5(sb.toString());
        log.info("TailInteractiveServiceImpl-----------------checkToken--------------------- :"+tokenTrue);
        if (!tokenTrue.equals(token)){ //验失败
            throw new BusinessException(3002, "请求参数错误");
        }
        return true;
    }

    @Override
    public Boolean toRtm(OrderStatusForm orderStatusForm) {
        JSONObject json = new JSONObject();
        json.put("orderNo", orderStatusForm.getOrderNo());
        json.put("channel", orderStatusForm.getChannel());
        json.put("orderStatus", orderStatusForm.getOrderStatus());
        json.put("cancelDate", orderStatusForm.getCancelDate()==null?"":orderStatusForm.getCancelDate());
        json.put("submitShipGoodsDate", orderStatusForm.getSubmitShipGoodsDate()==null?"":orderStatusForm.getSubmitShipGoodsDate());
        json.put("secondLevelOrderStatus", orderStatusForm.getSecondLevelOrderStatus());
        json.put("refundTraceOptype", orderStatusForm.getRefundTraceOptype()==null ? "":orderStatusForm.getRefundTraceOptype());

        Date date = new Date();
        String timestamp = String.valueOf(date.getTime());
        StringBuffer sb = new StringBuffer(clientId).append(timestamp).append(key);
        String token = MD5.getMD5(sb.toString());

        log.info("TailInteractiveServiceImpl---------toRtm start ：{}",json);
        HttpResponse execute = HttpRequest.post(rtmUrl + rtmUpdateStatus)
                .header("clientId", clientId)
                .header("timestamp", timestamp)
                .header("token", token)
                .header("Content-Type", "application/json; charset=UTF-8")
                .body(json.toJSONString()).execute();
        JSONObject jsonObject = JSONObject.parseObject(execute.body());
        log.info("TailInteractiveServiceImpl-------toRtm end {}",jsonObject);

        //保存调用日志
        InterfaceInvokLog interfaceInvokLog = new InterfaceInvokLog();
        interfaceInvokLog.setInvokUrl(rtmUrl + rtmUpdateStatus);
        interfaceInvokLog.setRequest(json.toJSONString());
        interfaceInvokLog.setResponse(jsonObject.toJSONString());
        interfaceInvokLog.setCreatedTime(new Date());
        interfaceInvokLogService.save(interfaceInvokLog);

        if (!StringUtils.isEmpty(jsonObject) && jsonObject.get("code").equals(0)){
            return true;
        }else {
            log.info("TailInteractiveServiceImpl------toRtm error");
            return false;
//            throw new BusinessException(5002,"TailInteractiveServiceImpl-------toRtm error。");
        }


    }

    public Boolean toRtmJD(OrderStatusForm orderStatusForm) {
        JSONObject json = new JSONObject();
        json.put("orderNo", orderStatusForm.getOrderNo());
        json.put("channel", orderStatusForm.getChannel());
        json.put("orderStatus", orderStatusForm.getOrderStatus());
        json.put("cancelDate", orderStatusForm.getCancelDate()==null?"":orderStatusForm.getCancelDate());
        json.put("submitShipGoodsDate", orderStatusForm.getSubmitShipGoodsDate()==null?"":orderStatusForm.getSubmitShipGoodsDate());
        json.put("secondLevelOrderStatus", orderStatusForm.getSecondLevelOrderStatus());
        json.put("refundTraceOptype", orderStatusForm.getRefundTraceOptype()==null ? "":orderStatusForm.getRefundTraceOptype());

        Date date = new Date();
        String timestamp = String.valueOf(date.getTime());
        StringBuffer sb = new StringBuffer(clientId).append(timestamp).append(key);
        String token = MD5.getMD5(sb.toString());

        log.info("TailInteractiveServiceImpl---------toRtmJD start ：{}",json);
        HttpResponse execute = HttpRequest.post(rtmUrl + rtmUpdateJdStatus)
                .header("clientId", clientId)
                .header("timestamp", timestamp)
                .header("token", token)
                .header("Content-Type", "application/json; charset=UTF-8")
                .body(json.toJSONString()).execute();
        JSONObject jsonObject = JSONObject.parseObject(execute.body());
        log.info("TailInteractiveServiceImpl-------toRtmJD end {}",jsonObject);

        //保存调用日志
        InterfaceInvokLog interfaceInvokLog = new InterfaceInvokLog();
        interfaceInvokLog.setInvokUrl(rtmUrl + rtmUpdateStatus);
        interfaceInvokLog.setRequest(json.toJSONString());
        interfaceInvokLog.setResponse(jsonObject.toJSONString());
        interfaceInvokLog.setCreatedTime(new Date());
        interfaceInvokLogService.save(interfaceInvokLog);

        List<String> orderNoList = orderStatusForm.getOrderNo();
        if (!StringUtils.isEmpty(jsonObject) && jsonObject.get("code").equals(0)){
            if(!CollectionUtils.isEmpty(orderNoList) && "6".equals(orderStatusForm.getOrderStatus())){
                traceOrderOutPushLogMapper.batchUpdate(orderStatusForm.getOrderNo(),"1",Constant.TRANSTYPE.OUT, ObjectUtil.toString(jsonObject.get("code")), ObjectUtil.toString(jsonObject.get("msg")));
                log.info("==####第三方订单出库完成推送RTM，成功记录更新成功，orderNoList:{}", JsonUtil.toJSONString(orderNoList));
            }
            return true;
        }else {
            log.info("TailInteractiveServiceImpl------toRtmJD error");
            if(!CollectionUtils.isEmpty(orderNoList) && "6".equals(orderStatusForm.getOrderStatus())){
                traceOrderOutPushLogMapper.batchUpdate(orderStatusForm.getOrderNo(),"2",Constant.TRANSTYPE.OUT, ObjectUtil.toString(jsonObject.get("code")), ObjectUtil.toString(jsonObject.get("msg")));
                log.info("==####第三方订单出库完成推送RTM，失败记录更新成功，orderNoList:{}", JsonUtil.toJSONString(orderNoList));
            }
            return false;
//            throw new BusinessException(5002,"TailInteractiveServiceImpl-------toRtm error。");
        }


    }


    @Override
    public Boolean toRtmTmOrder(OrderStatusForm orderStatusForm) {
        JSONObject json = new JSONObject();
        json.put("orderNo", orderStatusForm.getOrderNo());
        json.put("channel", orderStatusForm.getChannel());
        json.put("orderStatus", orderStatusForm.getOrderStatus());
        json.put("cancelDate", orderStatusForm.getCancelDate()==null?"":orderStatusForm.getCancelDate());
        json.put("submitShipGoodsDate", orderStatusForm.getSubmitShipGoodsDate()==null?"":orderStatusForm.getSubmitShipGoodsDate());
        json.put("secondLevelOrderStatus", orderStatusForm.getSecondLevelOrderStatus());
        Date date = new Date();
        String timestamp = String.valueOf(date.getTime());
        StringBuffer sb = new StringBuffer(clientId).append(timestamp).append(key);
        String token = MD5.getMD5(sb.toString());
        String rtmTmOrderUrl = "/api/order/12686/v1/delayUpdateOrderStatus";
        log.info("TailInteractiveServiceImpl---------toRtmTmOrder start ：{}",json);
        HttpResponse execute = HttpRequest.post(rtmUrl + rtmTmOrderUrl)
                .header("clientId", clientId)
                .header("timestamp", timestamp)
                .header("token", token)
                .header("Content-Type", "application/json; charset=UTF-8")
                .body(json.toJSONString()).execute();
        JSONObject jsonObject = JSONObject.parseObject(execute.body());
        log.info("TailInteractiveServiceImpl-------toRtmTmOrder end {}",jsonObject);
        //保存调用日志
        InterfaceInvokLog interfaceInvokLog = new InterfaceInvokLog();
        interfaceInvokLog.setInvokUrl(rtmUrl + rtmTmOrderUrl);
        interfaceInvokLog.setRequest(json.toJSONString());
        interfaceInvokLog.setResponse(jsonObject.toJSONString());
        interfaceInvokLog.setCreatedTime(new Date());
        interfaceInvokLogService.save(interfaceInvokLog);
        if (!StringUtils.isEmpty(jsonObject) && jsonObject.get("code").equals(0)){
            return true;
        }else {
            log.info("TailInteractiveServiceImpl------toRtmTmOrder error");
            return false;
        }
    }

    /**
     * 中外运售后退货同步
     * @param cdcAfterSaleReturnForm
     * @return
     */
    @Transactional
    @Override
    public ResponseResult syncAfterSaleReturnToZwy(CdcAfterSaleReturnForm cdcAfterSaleReturnForm) {
        //1.外运请求记录存储
        InterfaceInvokLog interfaceInvokLog = new InterfaceInvokLog();
        interfaceInvokLog.setInvokUrl("syncAfterSaleReturnToZwy");
        interfaceInvokLog.setRequest(JsonUtil.toJSONString(cdcAfterSaleReturnForm));
        interfaceInvokLog.setResponse("");
        interfaceInvokLog.setCreatedTime(new Date());
        interfaceInvokLogService.save(interfaceInvokLog);

        //2.token权限校验
        if(!this.checkZwyToken()){
            return ResponseResult.error(BusinessCode.CODE_6004, Constant.MESSAGE.CODE_6004,"");
        }

        List<CdcAfterSaleReturnDto> orders = cdcAfterSaleReturnForm.getReturnOrders();
        if(CollectionUtils.isEmpty(orders)){
            log.info("==####订单信息为空，不处理直接返回成功！");
            return ResponseResult.seccess();
        }

        //异常返回
        String msg = "";
        //3.遍历处理
        for(CdcAfterSaleReturnDto cdcAfterSaleReturnDto : orders){
            //1.1 判断该条码对应订单 是否是待取消订单（非售后退货订单）
            RtmOrderMasterData rtmOrderMasterData = rtmOrderMasterDataMapper.selectOne(new LambdaQueryWrapper<RtmOrderMasterData>()
                    .eq(RtmOrderMasterData::getOrderNo, cdcAfterSaleReturnDto.getOrderNo())
                    .eq(RtmOrderMasterData::getIsDeleted, 0));
            if(rtmOrderMasterData == null || (!Constant.RTMORDERSTATUS.RTMORDERTYPESEVEN.equals(rtmOrderMasterData.getOrderStatus()) && !rtmOrderMasterData.getOrderNo().substring(0, 1).equalsIgnoreCase("Y"))){
                log.error("==####售后退货逐条扫描结果：RTM订单主数据不存在，或该订单不属于售后退货订单，rtmOrderMasterData:{}",JsonUtil.toJSONString(rtmOrderMasterData));
                msg = msg + "订单orderNo["+cdcAfterSaleReturnDto.getOrderNo()+"]不属于售后退货订单；";
                continue;
            }
            if(Constant.RTMORDERSTATUS.RTMORDERTYPETWO.equals(rtmOrderMasterData.getOrderStatus())){
                log.error("==####售后退货逐条扫描结果：该轮胎对应订单已取消，rtmOrderMasterData:{}",JsonUtil.toJSONString(rtmOrderMasterData));
                continue;
            }

            //3.2查看是否有出库记录
            QueryWrapper traceTransQueryWrapper = new QueryWrapper();
            traceTransQueryWrapper.eq("order_no", cdcAfterSaleReturnDto.getOrderNo());
            traceTransQueryWrapper.eq("bead_barcode", cdcAfterSaleReturnDto.getBarCode());
            traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
            traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
            traceTransQueryWrapper.eq("is_deleted", 0);
            List<TraceTrans> traceTransList = traceTransService.list(traceTransQueryWrapper);
            if(CollectionUtils.isEmpty(traceTransList)){
                msg = msg + "通过orderNo["+cdcAfterSaleReturnDto.getOrderNo()+"]和barCode["+cdcAfterSaleReturnDto.getBarCode()+"]未查询到订单出库记录；";
                log.error("==####中外运售后退货同步，订单:{},对应条码:{},无出库记录，直接过滤不处理！", cdcAfterSaleReturnDto.getOrderNo(),cdcAfterSaleReturnDto.getBarCode());
                continue;
            }

            //3.3判断售后退货订单类型（当前只支持范围：京东订单、天猫订单）
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("order_code", cdcAfterSaleReturnDto.getOrderNo());
            qrCodQueryWrapper.eq("bead_barcode", cdcAfterSaleReturnDto.getBarCode());
            qrCodQueryWrapper.eq("is_deleted", 0);
            //校验Completed Flag
            List<TraceMdmQrCode> traceMdmQrCodeList = traceMdmQrCodeService.getBaseMapper().selectList(qrCodQueryWrapper);
            if(CollectionUtils.isEmpty(traceMdmQrCodeList) || !orderTypeList.contains(traceMdmQrCodeList.get(0).getOrderType())){
                log.error("==####中外运售后退货同步，订单:{},对应条码:{},无绑定记录或订单类型为非天猫京东订单，直接过滤不处理！", cdcAfterSaleReturnDto.getOrderNo(),cdcAfterSaleReturnDto.getBarCode());
                msg = msg + "订单orderNo["+cdcAfterSaleReturnDto.getOrderNo()+"]不属于第三方订单；";
                continue;
            }

            //3.4判断该条码是否已退货
            TraceMdmQrCode traceMdmQrCode = traceMdmQrCodeList.get(0);
            QueryWrapper traceTransQueryWrapper1 = new QueryWrapper();
            traceTransQueryWrapper1.eq("order_no", cdcAfterSaleReturnDto.getOrderNo());
            traceTransQueryWrapper1.eq("bead_barcode", cdcAfterSaleReturnDto.getBarCode());
            traceTransQueryWrapper1.eq("trans_type", Constant.TRANSTYPE.RETURN);
            traceTransQueryWrapper1.eq("cust_type", Constant.USER_TYPE.USER_CDC);
            traceTransQueryWrapper1.eq("is_deleted", 0);
            List<TraceTrans> traceTransList1 = traceTransService.list(traceTransQueryWrapper1);
            if(!CollectionUtils.isEmpty(traceTransList1)){
                log.error("==####中外运售后退货同步，订单:{},对应条码:{},已存在退货记录，直接过滤不处理！", cdcAfterSaleReturnDto.getOrderNo(),cdcAfterSaleReturnDto.getBarCode());
                continue;
            }

            //3.5生成售后退货记录
            saveTraceTrans(traceMdmQrCode, Constant.TRANSTYPE.RETURN, "4");

            //3.6解绑二维码和条形码
            traceMdmQrCodeService.removeById(traceMdmQrCode.getId());

            //3.7清理出库记录
            QueryWrapper traceout = new QueryWrapper();
            traceout.eq("order_no", cdcAfterSaleReturnDto.getOrderNo());
            traceout.eq("bead_barcode", cdcAfterSaleReturnDto.getBarCode());
            traceout.eq("cust_type", Constant.USER_TYPE.USER_CDC);
            traceout.eq("trans_type", Constant.TRANSTYPE.OUT);
            traceTransService.remove(traceout);


            //3.8判断是否已全部退货，全部退货则更新rtm_order_master_data表
            QueryWrapper returnQueryWrapper = new QueryWrapper();
            returnQueryWrapper.eq("order_no", cdcAfterSaleReturnDto.getOrderNo());
            returnQueryWrapper.eq("trans_type", Constant.TRANSTYPE.RETURN);
            returnQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
            returnQueryWrapper.eq("is_deleted", 0);
            List<TraceTrans> returnList = traceTransService.list(returnQueryWrapper);
            Integer orderNum = Integer.parseInt(rtmOrderMasterData.getOrderNum()==null?"0":rtmOrderMasterData.getOrderNum());
            log.info("==####中外运售后退货同步，orderNum:{},returnNum:{},订单数量等于退货数量时，允许更改订单状态！", orderNum,returnList.size());
            if(returnList.size() == orderNum){
                rtmOrderMasterData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
                rtmOrderMasterDataMapper.updateById(rtmOrderMasterData);

                //天猫养车订单全部退货后，需同步取消状态至RTM
                if(Constant.RTMORDERTYPE.RTM_TM_CAR.equals(rtmOrderMasterData.getOrderType())){
                    OrderStatusForm rtmtoparm = new OrderStatusForm();
                    rtmtoparm.setChannel(1);
                    rtmtoparm.setOrderNo(Arrays.asList(rtmOrderMasterData.getOrderNo()));
                    rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                    rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
                    this.toRtmJD(rtmtoparm);
                    log.info("==####中外运售后退货同步，天猫养车订单全部退货后，需同步取消状态至RTM，orderNo:{}",rtmOrderMasterData.getOrderNo());
                }
            }
        }
        //新增异常返回
        if(org.apache.commons.lang.StringUtils.isNotBlank(msg)){
            ResponseResult result = new ResponseResult();
            result.setCode(-110);
            result.setMsg(msg);
            return result;
        }
        return ResponseResult.seccess();
    }

    /**
     * 生成出入库记录
     * @param traceMdmQrCode
     * @param transType
     * @param refundTraceOptType
     */
    public void saveTraceTrans(TraceMdmQrCode traceMdmQrCode, String transType, String refundTraceOptType) {
        TraceTrans traceTrans = new TraceTrans();
        traceTrans.setQrCode(traceMdmQrCode.getQrCode());
        traceTrans.setBeadBarcode(traceMdmQrCode.getBeadBarcode());
        traceTrans.setTransType(transType);
        traceTrans.setOrderNo(traceMdmQrCode.getRtmOrder());
        traceTrans.setCustType(Constant.USER_TYPE.USER_CDC);
        traceTrans.setSapCustno(traceMdmQrCode.getReplacementQrCode());
        if (Constant.TRANSTYPE.OUT.equals(transType)) {
            try {
                log.info("同步仓库编码：{}", traceMdmQrCode.getReplacementQrCode());
                ResponseResult customerInfoByCustCode = userInfoService.getCustomerInfoByCustCode(traceMdmQrCode.getReplacementQrCode());
                log.info("调用接口返回值customerInfoByCustCode：{}", customerInfoByCustCode);
                if (customerInfoByCustCode != null && customerInfoByCustCode.getCode().equals(BusinessCode.CODE_OK) && customerInfoByCustCode.getData() != null) {
                    CustomerInfo customerInfo = JSON.parseObject(JSON.toJSONString(customerInfoByCustCode.getData()), CustomerInfo.class);
                    traceTrans.setCustName(customerInfo.getCustName());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        //设置售后退货标识
        if(Constant.TRANSTYPE.RETURN.equalsIgnoreCase(transType) && "4".equals(refundTraceOptType)){
            traceTrans.setRefundTraceOptype(refundTraceOptType);
        }

        traceTrans.setGyDoNumber(traceMdmQrCode.getGyDoNumber());
        traceTrans.setTimeZone(traceMdmQrCode.getTimeZone());
        traceTrans.setSkuCode(traceMdmQrCode.getSapMaterialNumber());
        traceTrans.setTimeStamp(DateUtil.getDate());
        traceTrans.setCreatedTime(new Date());
        traceTrans.setVersion(0);
        traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
        traceTransService.save(traceTrans);
    }

    /**
     * 获取订单数量
     * @param orderNo
     * @return
     */
    public Integer getOrderNum(String orderNo){
        QueryWrapper<RtmOrderMasterData> qw = new QueryWrapper();
        qw.eq("order_no", orderNo);
        qw.eq("is_deleted", 0);
        List<RtmOrderMasterData> rtmOrderMasterData = rtmOrderMasterDataMapper.selectList(qw);
        Integer orderNum=0;
        if(rtmOrderMasterData.size()>0){
            for (RtmOrderMasterData rtmOrderMasterDatum : rtmOrderMasterData) {
                orderNum=orderNum+Integer.parseInt(rtmOrderMasterDatum.getOrderNum()==null?"0":rtmOrderMasterDatum.getOrderNum());
            }
        }
        return orderNum;
    }

    /**
     * 校验token（zwy）
     * @return
     */
    private Boolean checkZwyToken(){
        String form_clientId = request.getHeader("clientId");
        String timestamp = request.getHeader("timestamp");
        String token = request.getHeader("token");

        StringBuffer sb = new StringBuffer().append(form_clientId).append(timestamp).append(key);
        String tokenTrue = MD5.getMD5(sb.toString());
        log.info("==####校验token-TailInteractiveServiceImpl,token:{},sb:{},checkToken:{}",token,sb.toString(),tokenTrue);
        if (!tokenTrue.equals(token)){
            //验失败
            return false;
        }
        return true;
    }
}
