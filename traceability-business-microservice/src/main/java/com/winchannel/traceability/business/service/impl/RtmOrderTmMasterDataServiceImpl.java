package com.winchannel.traceability.business.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.business.mapper.RtmOrderTmMasterDataMapper;
import com.winchannel.traceability.business.mapper.TraceMdmQrCodeMapper;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.DateUtil;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.traceability.model.*;
import com.winchannel.traceability.commons.domain.traceability.vo.RtmOrderTmMasterDataVO;
import com.winchannel.traceability.commons.domain.traceability.vo.SelectCustomerGpsInfoVo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author dyq
 * @since 2022-10-24
 */
@Service
@Log4j2
public class RtmOrderTmMasterDataServiceImpl extends ServiceImpl<RtmOrderTmMasterDataMapper, RtmOrderTmMasterData> implements IRtmOrderTmMasterDataService {
    @Autowired
    private RtmOrderTmMasterDataMapper rtmOrderTmMasterDataMapper;
    @Autowired
    private TraceTransService traceTransService;
    @Autowired
    private TailInteractiveService tailInteractiveService;
    @Autowired
    private TraceMdmQrCodeMapper traceMdmQrCodeMapper;
    @Autowired
    private OrderNoRecordService orderNoRecordService;

    @Resource
    private InterfaceInvokLogService interfaceInvokLogService;

    @Override
    public ResponseResult selectWaitingCancelRtmOrderTmMasterDataList(SelectWaitingCancelRtmOrderTmRequestDTO selectWaitingCancelRtmOrderTmRequestDTO) {
        log.info("pc端待取消订单查询列表传入的参数为：{}",selectWaitingCancelRtmOrderTmRequestDTO);
        Integer pageNum = selectWaitingCancelRtmOrderTmRequestDTO.getPageNum() == null ? 1 : selectWaitingCancelRtmOrderTmRequestDTO.getPageNum();
        Integer pageSize = selectWaitingCancelRtmOrderTmRequestDTO.getPageSize() == null ? 20 : selectWaitingCancelRtmOrderTmRequestDTO.getPageSize();
        Page<RtmOrderTmMasterData> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<RtmOrderTmMasterData> qw = new LambdaQueryWrapper<>();
        qw.orderByDesc(RtmOrderTmMasterData::getId);
        //取消订单
        qw.eq(RtmOrderTmMasterData::getOrderStatus,Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
        if (StringUtils.isNotBlank(selectWaitingCancelRtmOrderTmRequestDTO.getGyDoNumber())) {
            qw.eq(RtmOrderTmMasterData::getGyDoNumber,selectWaitingCancelRtmOrderTmRequestDTO.getGyDoNumber());
        }
        if (StringUtils.isNotBlank(selectWaitingCancelRtmOrderTmRequestDTO.getOrderNo())) {
            qw.eq(RtmOrderTmMasterData::getOrderNo,selectWaitingCancelRtmOrderTmRequestDTO.getOrderNo());
        }
        if(StringUtils.isNotBlank(selectWaitingCancelRtmOrderTmRequestDTO.getOrderDeliveryTimeStart())){
            qw.ge(RtmOrderTmMasterData::getOrderDeliveryTime,selectWaitingCancelRtmOrderTmRequestDTO.getOrderDeliveryTimeStart());
        }
        if(StringUtils.isNotBlank(selectWaitingCancelRtmOrderTmRequestDTO.getOrderDeliveryTimeEnd())){
            qw.le(RtmOrderTmMasterData::getOrderDeliveryTime,selectWaitingCancelRtmOrderTmRequestDTO.getOrderDeliveryTimeEnd());
        }
        // 用户信息载入
        try {
            UserUtilVo userData = UserUtil.getUserData();
            User user = userData.getUser();
            if(!Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())){
                qw.in(RtmOrderTmMasterData::getSpCode,userData.getUserDataPermission());
            }
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            ResponseResult.error();
        }
        qw.exists("select t.order_no,count(t.bead_barcode) from trace_trans t where t.is_deleted = 0 and t.cust_type ='SP' and  t.trans_type ='out' GROUP BY t.order_no HAVING count(t.bead_barcode) <= order_num");
        Page<RtmOrderTmMasterData> rtmOrderTmMasterDataPage= rtmOrderTmMasterDataMapper.selectPage(page, qw);
        //实体类型待转换，暂时这样写
        /*Page<RtmOrderTmMasterDataVO> resultPage = new Page<>(pageNum, pageSize);
        if(!Objects.isNull(rtmOrderTmMasterDataPage) && !CollectionUtils.isEmpty(rtmOrderTmMasterDataPage.getRecords())){
            List<RtmOrderTmMasterData> records = rtmOrderTmMasterDataPage.getRecords();
            List<RtmOrderTmMasterDataVO> rtmOrderTmMasterDataVOList = BeanUtil.copyList(records, RtmOrderTmMasterDataVO.class);
            resultPage.setRecords(rtmOrderTmMasterDataVOList);
            resultPage.setTotal(rtmOrderTmMasterDataPage.getTotal());
        }*/
        Page<RtmOrderTmMasterDataVO> resultPage = BeanUtil.convertBuildPage(rtmOrderTmMasterDataPage, RtmOrderTmMasterDataVO.class);
        return ResponseResult.seccess(resultPage);
    }

    @Override
    public ResponseResult saveRtmOrderTmData(SaveRtmOrderMasterDataDto saveRtmOrderMasterDataDto) {
        log.info("-------------saveRtmOrderTmData ----- start :params:{}",saveRtmOrderMasterDataDto);
        LambdaQueryWrapper<RtmOrderTmMasterData> rtmOrderMasterDataQueryWrapper = new LambdaQueryWrapper<>();
            rtmOrderMasterDataQueryWrapper.in(RtmOrderTmMasterData::getOrderNo, saveRtmOrderMasterDataDto.getOrderNo());
            rtmOrderMasterDataQueryWrapper.orderByDesc(RtmOrderTmMasterData::getId);
            //包含删除的旧数据
        List<RtmOrderTmMasterData> rtmOrderMasterDataList = rtmOrderTmMasterDataMapper.selectAll(rtmOrderMasterDataQueryWrapper);
        log.info("-------------saveRtmOrderTmData ----- get list size By orderNo :{}",rtmOrderMasterDataList.size());
        if(rtmOrderMasterDataList.isEmpty()){
            RtmOrderTmMasterData rtmOrderMasterData = new RtmOrderTmMasterData();
            BeanUtils.copyProperties(saveRtmOrderMasterDataDto, rtmOrderMasterData);
            //发货时间赋值
            rtmOrderMasterData.setOrderDeliveryTime(saveRtmOrderMasterDataDto.getOrderSubmitShipGoodsDate());
            if(StringUtils.isEmpty(rtmOrderMasterData.getOrderIssueType())){
                rtmOrderMasterData.setOrderIssueType(Constant.ORDERINSSUETYPE.ORDERINSSUETYPEONE);
            }
            if(StringUtils.isEmpty(rtmOrderMasterData.getOrderStatus())){
                rtmOrderMasterData.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO);
            }
            this.baseMapper.insert(rtmOrderMasterData);
        }
        return ResponseResult.seccess();
    }

    @Override
    public ResponseResult selectScanNoOutAndCanceledRtmOrderList(SelectScanNoOutAndCanceledRtmOrderDTO dto){

        return null;
    }
    @Override
    public ResponseResult waitingCancelTmOrderToCancel(PcWaitingCancelOrderDto pcWaitingCancelOrderDto) {
        log.info("-------pc cancel params：{}",pcWaitingCancelOrderDto);
        String usetName = null;
        try {
            usetName = UserUtil.getUserData().getUser().getCode();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
        List<RtmOrderTmMasterData> rtmOrderMasterDataResult = rtmOrderTmMasterDataMapper.selectList(new LambdaQueryWrapper<RtmOrderTmMasterData>()
                .eq(RtmOrderTmMasterData::getOrderNo, pcWaitingCancelOrderDto.getOrderNo())
                .eq(RtmOrderTmMasterData::getIsDeleted, 0)
                .orderByDesc(RtmOrderTmMasterData::getId));
        if(CollectionUtils.isEmpty(rtmOrderMasterDataResult)) {
            log.info("waitingCancelTmOrderToCancel-rtmOrderMasterDataResult: is  null");
            return ResponseResult.seccess();
        }
        if (Constant.ORDERINSSUETYPE.ORDERINSSUETYPEONE.equals(rtmOrderMasterDataResult.get(0).getOrderIssueType())) {
            LambdaQueryWrapper<TraceTrans> traceTransQueryWrapper = new LambdaQueryWrapper<>();
            traceTransQueryWrapper.eq(TraceTrans::getOrderNo, pcWaitingCancelOrderDto.getOrderNo());
            List<TraceTrans> traceTransList = this.traceTransService.list(traceTransQueryWrapper);
            if (traceTransList.isEmpty()) {
                log.info("waitingCancelTmOrderToCancel-traceTransList.isEmpty(): is  null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
            }
            // 判断订单来源，中外运乜有出货记录的
            traceTransQueryWrapper.eq(TraceTrans::getTransType, Constant.TRANSTYPE.OUT);
            traceTransQueryWrapper.eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP);
            List<TraceTrans> tList = traceTransService.list(traceTransQueryWrapper);
            if (tList.isEmpty()) {
                log.info("waitingCancelTmOrderToCancel-tList.isEmpty(): is  null");
                //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095);
            }else{
                //添加记录
                final String userName1 = usetName;
                tList.forEach(x->{
                    //添加退货记录
                    TraceTrans traceTransBean = new TraceTrans();
                    traceTransBean.setQrCode(x.getQrCode());
                    traceTransBean.setSapCustno(x.getSapCustno());
                    traceTransBean.setCustName(x.getCustName());
                    traceTransBean.setCustType(Constant.USER_TYPE.SUER_SP);
                    traceTransBean.setTransType(Constant.TRANSTYPE.RETURN);
                    traceTransBean.setTimeStamp(DateUtil.getDate());
                    traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
                    traceTransBean.setCreatedTime(new Date());
                    traceTransBean.setCreatedBy(userName1);
                    traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                    traceTransBean.setCustomerGpsId(x.getCustomerGpsId());
                    traceTransBean.setVersion(0);
                    traceTransBean.setBeadBarcode(x.getBeadBarcode());
                    traceTransBean.setGyDoNumber(x.getGyDoNumber());
                    traceTransBean.setSkuCode(x.getSkuCode());
                    traceTransBean.setLinkType(x.getLinkType());
                    traceTransBean.setOrderNo(x.getOrderNo());
                    //判断是否保存过，保存过则不进行保存了
                    LambdaQueryWrapper<TraceTrans> traceTransLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    traceTransLambdaQueryWrapper.eq(TraceTrans::getOrderNo,x.getOrderNo());
                    traceTransLambdaQueryWrapper.eq(TraceTrans::getBeadBarcode,x.getBeadBarcode());
                    traceTransLambdaQueryWrapper.eq(TraceTrans::getQrCode,x.getQrCode());
                    traceTransLambdaQueryWrapper.eq(TraceTrans::getTransType,Constant.TRANSTYPE.RETURN);
                    traceTransLambdaQueryWrapper.eq(TraceTrans::getCustType,Constant.USER_TYPE.SUER_SP);
                    List<TraceTrans> transListDb = traceTransService.list(traceTransLambdaQueryWrapper);
                    if(CollectionUtils.isEmpty(transListDb)){
                        traceTransService.save(traceTransBean);
                    }
                    //修改主数据退单状态
                    QueryWrapper qrQueryWrapper = new QueryWrapper();
                    qrQueryWrapper.eq("qr_code",x.getQrCode());
                    qrQueryWrapper.eq("bead_barcode",x.getBeadBarcode());
                    TraceMdmQrCode  traceMdmQrCodeBean = new TraceMdmQrCode();
                    traceMdmQrCodeBean.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SY_FALSE);
                    traceMdmQrCodeMapper.update(traceMdmQrCodeBean,qrQueryWrapper);
                    //删除出库记录
                    traceTransService.removeById(x.getTransId());
                    //删除订单出库记录
                    QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
                    orderNoRecordQueryWrapper.eq("order_no",x.getOrderNo());
                    orderNoRecordQueryWrapper.eq("order_status",Constant.ORDERStATUS.ORDERStATUS_SIX);
                        orderNoRecordService.remove(orderNoRecordQueryWrapper);
                    //查询是否是最后一个是的话添加退单完成记录
                    QueryWrapper traceTransListQueryWrapper = new QueryWrapper();
                    traceTransListQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
                    traceTransListQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
                    traceTransListQueryWrapper.eq("order_no", x.getOrderNo());
                    if(traceTransService.count(traceTransListQueryWrapper)<=0){
                        OrderNoRecord orderNoRecord = new OrderNoRecord();
                        orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO);
                        orderNoRecord.setOrderNo(x.getOrderNo());
                        orderNoRecordService.save(orderNoRecord);
                    }
                });
            }
            //删除出库记录
            traceTransService.remove(traceTransQueryWrapper);
        }
        //更新订单信息
        /*LambdaQueryWrapper<RtmOrderTmMasterData> qrQueryWrapper = new LambdaQueryWrapper<>();
        qrQueryWrapper.eq(RtmOrderTmMasterData::getOrderNo, pcWaitingCancelOrderDto.getOrderNo());
        RtmOrderTmMasterData rtmOrderMasterData = new RtmOrderTmMasterData();
        rtmOrderMasterData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
        rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
        rtmOrderMasterData.setUpdatedTime(new Date());
        rtmOrderTmMasterDataMapper.update(rtmOrderMasterData, qrQueryWrapper);*/
        //调用rtm订单接口更新订单信息
        OrderStatusForm rtmtoparm = new OrderStatusForm();
        rtmtoparm.setChannel(1);
        rtmtoparm.setOrderNo(Arrays.asList(pcWaitingCancelOrderDto.getOrderNo()));
        rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
        rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.tm_cancel_succeeded);
        rtmtoparm.setRefundTraceOptype(Constant.RTM_CANCEL_ORDER_SINGLE_SCAN_TYPE.TYPE_ONE);
        tailInteractiveService.toRtm(rtmtoparm);
        //删除订单信息
        rtmOrderTmMasterDataMapper.delete(Wrappers.<RtmOrderTmMasterData>lambdaQuery().eq(RtmOrderTmMasterData::getOrderNo,pcWaitingCancelOrderDto.getOrderNo()));
        return new ResponseResult<>();
    }


    @Override
    public ResponseResult delay24CancelTmOrderToCancel(PcWaitingCancelOrderDto pcWaitingCancelOrderDto) {
        log.info("-------rtm cancel order  params：{}",pcWaitingCancelOrderDto);
        LambdaQueryWrapper<TraceTrans> traceTransQueryWrapper = new LambdaQueryWrapper<>();
        traceTransQueryWrapper.eq(TraceTrans::getOrderNo, pcWaitingCancelOrderDto.getOrderNo());
        traceTransQueryWrapper.eq(TraceTrans::getTransType,Constant.TRANSTYPE.OUT);
        traceTransQueryWrapper.eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP);
        List<TraceTrans> traceTransList = traceTransService.list(traceTransQueryWrapper);
        if (traceTransList.isEmpty()) {
            log.info("waitingCancelTmOrderToCancel-traceTransList.isEmpty(): is  null");
            return  ResponseResult.seccess();
        }else{
            //添加记录
            traceTransList.forEach(x->{
                //添加退货记录
                TraceTrans traceTransBean = new TraceTrans();
                traceTransBean.setQrCode(x.getQrCode());
                traceTransBean.setSapCustno(x.getSapCustno());
                traceTransBean.setCustName(x.getCustName());
                traceTransBean.setCustType(Constant.USER_TYPE.SUER_SP);
                traceTransBean.setTransType(Constant.TRANSTYPE.RETURN);
                traceTransBean.setTimeStamp(DateUtil.getDate());
                traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
                traceTransBean.setCreatedTime(new Date());
                traceTransBean.setCreatedBy(x.getCreatedBy());
                traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                traceTransBean.setCustomerGpsId(x.getCustomerGpsId());
                traceTransBean.setVersion(0);
                traceTransBean.setBeadBarcode(x.getBeadBarcode());
                traceTransBean.setGyDoNumber(x.getGyDoNumber());
                traceTransBean.setSkuCode(x.getSkuCode());
                traceTransBean.setLinkType(x.getLinkType());
                traceTransBean.setOrderNo(x.getOrderNo());
                //设置退回仓库名称（出库等于退库）
                traceTransBean.setCustomerGpsFactoryName(x.getCustomerGpsFactoryName());
                //设置退单类型
                traceTransBean.setRefundTraceOptype(Constant.REFUNDTRACE_OPTYPE.REFUND_21);
                //判断是否保存过，保存过则不进行保存了
                LambdaQueryWrapper<TraceTrans> traceTransLambdaQueryWrapper = new LambdaQueryWrapper<>();
                traceTransLambdaQueryWrapper.eq(TraceTrans::getOrderNo,x.getOrderNo());
                traceTransLambdaQueryWrapper.eq(TraceTrans::getBeadBarcode,x.getBeadBarcode());
                traceTransLambdaQueryWrapper.eq(TraceTrans::getQrCode,x.getQrCode());
                traceTransLambdaQueryWrapper.eq(TraceTrans::getTransType,Constant.TRANSTYPE.RETURN);
                traceTransLambdaQueryWrapper.eq(TraceTrans::getCustType,Constant.USER_TYPE.SUER_SP);
                List<TraceTrans> transListDb = traceTransService.list(traceTransLambdaQueryWrapper);
                if(CollectionUtils.isEmpty(transListDb)){
                    traceTransService.save(traceTransBean);
                }
                //修改主数据退单状态
                QueryWrapper qrQueryWrapper = new QueryWrapper();
                qrQueryWrapper.eq("qr_code",x.getQrCode());
                qrQueryWrapper.eq("bead_barcode",x.getBeadBarcode());
                TraceMdmQrCode  traceMdmQrCodeBean = new TraceMdmQrCode();
                traceMdmQrCodeBean.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SY_FALSE);
                traceMdmQrCodeMapper.update(traceMdmQrCodeBean,qrQueryWrapper);
                //删除出库记录
                traceTransService.removeById(x.getTransId());
                //删除订单出库记录
                QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
                orderNoRecordQueryWrapper.eq("order_no",x.getOrderNo());
                orderNoRecordQueryWrapper.eq("order_status",Constant.ORDERStATUS.ORDERStATUS_SIX);
                orderNoRecordService.remove(orderNoRecordQueryWrapper);
                //查询是否是最后一个是的话添加退单完成记录
                QueryWrapper traceTransListQueryWrapper = new QueryWrapper();
                traceTransListQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
                traceTransListQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
                traceTransListQueryWrapper.eq("order_no", x.getOrderNo());
                if(traceTransService.count(traceTransListQueryWrapper)<=0){
                    OrderNoRecord orderNoRecord = new OrderNoRecord();
                    orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO);
                    orderNoRecord.setOrderNo(x.getOrderNo());
                    orderNoRecordService.save(orderNoRecord);
                }
            });
            //删除出库记录
            traceTransService.remove(traceTransQueryWrapper);
            //删除缓存记录
            traceTransQueryWrapper.clear();
            traceTransQueryWrapper.eq(TraceTrans::getOrderNo, pcWaitingCancelOrderDto.getOrderNo());
            traceTransQueryWrapper.eq(TraceTrans::getTransType,Constant.TRANSTYPE.RETURN_DRAFT);
            traceTransQueryWrapper.eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP);
            traceTransService.remove(traceTransQueryWrapper);
        }
        /*
        //rtm那边已经更改了订单状态这边无需再发送请求到rtm
        //调用rtm订单接口更新订单信息
        OrderStatusForm rtmtoparm = new OrderStatusForm();
        rtmtoparm.setChannel(1);
        rtmtoparm.setOrderNo(Arrays.asList(pcWaitingCancelOrderDto.getOrderNo()));
        rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
        rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.tm_cancel_succeeded);
        tailInteractiveService.toRtm(rtmtoparm);*/
        //删除订单信息（包含normal订单）
        rtmOrderTmMasterDataMapper.delete(Wrappers.<RtmOrderTmMasterData>lambdaQuery().eq(RtmOrderTmMasterData::getOrderNo,pcWaitingCancelOrderDto.getOrderNo()));
        //保存调用日志
        InterfaceInvokLog interfaceInvokLog = new InterfaceInvokLog();
        interfaceInvokLog.setInvokUrl("delay24CancelTmOrderToCancel");
        interfaceInvokLog.setRequest(JSON.toJSONString(pcWaitingCancelOrderDto));
        interfaceInvokLog.setResponse("success");
        interfaceInvokLog.setCreatedTime(new Date());
        interfaceInvokLogService.save(interfaceInvokLog);
        return new ResponseResult<>();
    }



    @Override
    public ResponseResult selectCustomerGpsInfo(SelectCustomerGpsInfoDto selectCustomerGpsInfoDto) {
        log.info("selectCustomerGpsInfo param:{}", selectCustomerGpsInfoDto);
        if (null == selectCustomerGpsInfoDto || StringUtils.isEmpty(selectCustomerGpsInfoDto.getOrderNo())) {
            return ResponseResult.error("param error");
        }
        return ResponseResult.seccess(rtmOrderTmMasterDataMapper.selectCustomerGpsInfo(selectCustomerGpsInfoDto.getOrderNo()));
    }


}
