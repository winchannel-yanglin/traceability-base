package com.winchannel.traceability.business.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.business.mapper.TraceRtmOrderTimeRecordMapper;
import com.winchannel.traceability.business.service.OrderNoSignService;
import com.winchannel.traceability.business.service.TraceRtmOrderTimeRecordService;
import com.winchannel.traceability.business.util.HttpClientUtils;
import com.winchannel.traceability.business.util.JsonUtil;
import com.winchannel.traceability.business.util.PrinterUtils;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.AddOrderTimeRecordDto;
import com.winchannel.traceability.commons.domain.traceability.dto.OrderTimeRecordDto;
import com.winchannel.traceability.commons.domain.traceability.dto.PrinterDto;
import com.winchannel.traceability.commons.domain.traceability.model.OrderNoSign;
import com.winchannel.traceability.commons.domain.traceability.model.TraceRtmOrderTimeRecord;
import com.winchannel.traceability.commons.domain.traceability.vo.GetOrderNumberListVo;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import net.sf.cglib.beans.BeanCopier;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TraceRtmOrderTimeRecordServiceImpl extends ServiceImpl<TraceRtmOrderTimeRecordMapper, TraceRtmOrderTimeRecord> implements TraceRtmOrderTimeRecordService {
    @Value("${httpClient.url}")
    public String httpClientUrl;
    @Resource
    PrinterUtils printerUtils;
    @Autowired
    OrderNoSignService orderNoSignService;
    @Override
    @Transactional
    public ResponseResult addOrderTimeRecord(String callType) throws Exception {
        JSONObject json = new JSONObject();
        List<AddOrderTimeRecordDto> body = new ArrayList<>();
        if (Constant.CALLTYPE.CALLTYPEONE.equals(callType)) {
            List<TraceRtmOrderTimeRecord> callTypeList = this.list();
            List<String> collect = callTypeList.stream().map(TraceRtmOrderTimeRecord::getOrderCode).collect(Collectors.toList());
            int batchSize = 500;
            int total = collect.size();
            int page = total / batchSize;
            if (total % batchSize != 0) {
                page += 1;
            }
            for (int i = 0; i < page; i++) {
                int start = i * batchSize;
                int end = (i + 1) * batchSize;
                if (end > total) {
                    end = total;
                }
                List<String> strings = collect.subList(start, end);
                json.put("orderList", strings);
                JSONObject jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12687/v1/getOrderTimeRecord", json.toString());
                JSONArray retData = jsonObject.getJSONArray("data");
                List<AddOrderTimeRecordDto> addOrderTimeRecordDtos = JSONObject.parseArray(retData.toJSONString(), AddOrderTimeRecordDto.class);
                body.addAll(addOrderTimeRecordDtos);
            }
        } else {
            JSONObject jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12687/v1/getOrderTimeRecord", json.toString());
            if (Objects.isNull(jsonObject.get("data"))) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
            }
            JSONArray retData = jsonObject.getJSONArray("data");
            body = JSONObject.parseArray(retData.toJSONString(), AddOrderTimeRecordDto.class);
        }
        log.info("TraceRtmOrderTimeRecordServiceImpl-addOrderTimeRecord-bodySize: " + body.size());
        Map<String,Integer> orderCodeMap = new HashMap<>();
        for (AddOrderTimeRecordDto orderTimeRecord : body) {
            log.info("TraceRtmOrderTimeRecordServiceImpl-addOrderTimeRecord-orderCode:" + orderTimeRecord.getOrderCode());
            QueryWrapper<TraceRtmOrderTimeRecord> rtmOrderQueryWrapper = new QueryWrapper();
            rtmOrderQueryWrapper.eq("order_code", orderTimeRecord.getOrderCode());
            List<TraceRtmOrderTimeRecord> rtmOrderList = this.list(rtmOrderQueryWrapper);
            TraceRtmOrderTimeRecord traceRtmOrderTimeRecord = new TraceRtmOrderTimeRecord();
            if(Objects.isNull(orderCodeMap.get(orderTimeRecord.getOrderCode()))){
                orderCodeMap.put(orderTimeRecord.getOrderCode(), Integer.valueOf(orderTimeRecord.getQuantity()));
            }else{
                Integer integer = orderCodeMap.get(orderTimeRecord.getOrderCode());
                Integer integer1 = Integer.valueOf(orderTimeRecord.getQuantity());
                Integer i = integer + integer1;
                orderCodeMap.put(orderTimeRecord.getOrderCode(),i);
            }
            //不存在新增
            if (rtmOrderList.isEmpty()) {
                log.info("TraceRtmOrderTimeRecordServiceImpl-addOrderTimeRecord-add-traceRtmOrderTimeRecord :" + traceRtmOrderTimeRecord);
                BeanCopier copier = BeanCopier.create(AddOrderTimeRecordDto.class, TraceRtmOrderTimeRecord.class, false);
                copier.copy(orderTimeRecord, traceRtmOrderTimeRecord, null);
                this.save(traceRtmOrderTimeRecord);
            } else {
                //存在更新
                log.info("TraceRtmOrderTimeRecordServiceImpl-addOrderTimeRecord-update-traceRtmOrderTimeRecord-orderTimeRecord :" + orderTimeRecord);
                log.info("TraceRtmOrderTimeRecordServiceImpl-addOrderTimeRecord-update-traceRtmOrderTimeRecord-traceRtmOrderTimeRecord :" + traceRtmOrderTimeRecord);
                if (StringUtils.isNotBlank(orderTimeRecord.getOrderConfirmationTime())) {
                    traceRtmOrderTimeRecord.setOrderConfirmationTime(orderTimeRecord.getOrderConfirmationTime());
                }
                if (StringUtils.isNotBlank(orderTimeRecord.getOrderShipmentTime())) {
                    traceRtmOrderTimeRecord.setOrderShipmentTime(orderTimeRecord.getOrderShipmentTime());
                }
                if (StringUtils.isNotBlank(orderTimeRecord.getOrderDeliveryTime())) {
                    traceRtmOrderTimeRecord.setOrderDeliveryTime(orderTimeRecord.getOrderDeliveryTime());
                }
                if (StringUtils.isNotBlank(orderTimeRecord.getStoreName())) {
                    traceRtmOrderTimeRecord.setStoreName(orderTimeRecord.getStoreName());
                }
                if (StringUtils.isNotBlank(orderTimeRecord.getQuantity())) {
                    traceRtmOrderTimeRecord.setQuantity(orderTimeRecord.getQuantity());
                }
                if (StringUtils.isNotBlank(orderTimeRecord.getRelCode())) {
                    traceRtmOrderTimeRecord.setRelCode(orderTimeRecord.getRelCode());
                }
                if (StringUtils.isNotBlank(orderTimeRecord.getSpCode())) {
                    traceRtmOrderTimeRecord.setSpCode(orderTimeRecord.getSpCode());
                }
                if (StringUtils.isNotBlank(orderTimeRecord.getOrderCategory())) {
                    traceRtmOrderTimeRecord.setOrderCategory(orderTimeRecord.getOrderCategory());
                }
                if (StringUtils.isNotBlank(orderTimeRecord.getCdcCode())) {
                    traceRtmOrderTimeRecord.setCdcCode(orderTimeRecord.getCdcCode());
                }
                if (StringUtils.isNotBlank(orderTimeRecord.getOrderSource())) {
                    traceRtmOrderTimeRecord.setOrderSource(orderTimeRecord.getOrderSource());
                }
                if (StringUtils.isNotBlank(orderTimeRecord.getRtmDelivVbeln())) {
                    traceRtmOrderTimeRecord.setRtmDelivVbeln(orderTimeRecord.getRtmDelivVbeln());
                }
                this.update(traceRtmOrderTimeRecord, rtmOrderQueryWrapper);
            }
        }
        //更新累加数
        for (String s : orderCodeMap.keySet()) {
            QueryWrapper<TraceRtmOrderTimeRecord> rtmOrderMapQueryWrapper = new QueryWrapper();
            rtmOrderMapQueryWrapper.eq("order_code",s);
            TraceRtmOrderTimeRecord traceRtmOrderTimeRecord = new TraceRtmOrderTimeRecord();
            Integer put = orderCodeMap.get(s);
            traceRtmOrderTimeRecord.setQuantity(put.toString());
            this.update(traceRtmOrderTimeRecord, rtmOrderMapQueryWrapper);
        }
        return ResponseResult.seccess();
    }

    @Override
    public IPage<TraceRtmOrderTimeRecord> getPageList(OrderTimeRecordDto orderTimeRecordDto) throws JsonProcessingException {
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String custType = infoBean.getCustType();
        IPage<TraceRtmOrderTimeRecord> page = new Page<>(orderTimeRecordDto.getPageNum(),orderTimeRecordDto.getPageSize());
        QueryWrapper<TraceRtmOrderTimeRecord> qw = new QueryWrapper<>();
        if (StringUtils.isNotBlank(orderTimeRecordDto.getOrderCode())){
            qw.like("order_code",orderTimeRecordDto.getOrderCode());
        }
        if (StringUtils.isNotBlank(orderTimeRecordDto.getStoreName())){
            qw.like("store_name",orderTimeRecordDto.getStoreName());
        }
        if (StringUtils.isNotBlank(orderTimeRecordDto.getOrderConfirmationTimeStart())){
            qw.gt("order_confirmation_time",orderTimeRecordDto.getOrderConfirmationTimeStart());
        }
        if (StringUtils.isNotBlank(orderTimeRecordDto.getOrderConfirmationTimeEnd())){
            qw.lt("order_confirmation_time",orderTimeRecordDto.getOrderConfirmationTimeEnd()+" 23:59:59");
        }
        qw.ne("order_source",Constant.RTMORDER_SOURCE.JD);
        //qw.ne("order_source",Constant.RTMORDER_SOURCE.JDPOP);
//        qw.notIn("order_source", Arrays.asList(Constant.RTMORDER_SOURCE.JD, Constant.RTMORDER_SOURCE.TM));
        qw.orderByDesc("created_time");
        if(StringUtils.isNotBlank(orderTimeRecordDto.getOrderCategory())){
//            qw.eq("order_category",orderTimeRecordDto.getOrderCategory());
            if(Constant.ORDERCATEGORY.LONGTAIL.equalsIgnoreCase(orderTimeRecordDto.getOrderCategory())
                    || Constant.ORDERCATEGORY.AGED.equalsIgnoreCase(orderTimeRecordDto.getOrderCategory())){
                //直送标签打印 增加天猫订单的标签打印(最终只展示天猫和长尾订单+天猫养车订单)
//                qw.eq("order_category",orderTimeRecordDto.getOrderCategory()).or().eq("order_source","TM");
                qw.and(s -> s.eq("order_category",orderTimeRecordDto.getOrderCategory())
                        .or().eq("order_source","TM")
                        .or().eq("order_source","TMCAR")
                        .or().eq("order_source",Constant.RTMORDER_SOURCE.JDPOP)
                        .or().eq("order_category", Constant.ORDERCATEGORY.AGED));
                log.info("==####直送标签打印列表查询，当前登录用户信息，infoBean:{}",JsonUtil.toJSONString(infoBean));
                /*if(Constant.USER_TYPE.USER_CDC.equalsIgnoreCase(custType) && StringUtils.isNotBlank(userCustCode)){
                    //仓库角色天猫和长尾订单+天猫养车订单
                    qw.eq("cdc_code",userCustCode);
                }*/
            }else{
                //标签打印 屏蔽天猫和天猫养车订单
//                qw.ne("order_source",Constant.RTMORDER_SOURCE.TM).ne("order_source",Constant.RTMORDER_SOURCE.TMCAR);
                qw.notIn("order_source",Arrays.asList(Constant.RTMORDER_SOURCE.TM,Constant.RTMORDER_SOURCE.TMCAR));
                qw.eq("order_category",orderTimeRecordDto.getOrderCategory());
            }
        }
        UserUtilVo userData = UserUtil.getUserData();
        User user = userData.getUser();
        log.info("==####直送标签打印列表查询，断点日志，userData:{}", JsonUtil.toJSONString(userData));
        if(Constant.ORDERCATEGORY.GY.equalsIgnoreCase(orderTimeRecordDto.getOrderCategory())){
            //order_category分类重新赋值，增加天猫订单
            if(StringUtils.isNotBlank(orderTimeRecordDto.getOrderCategory())){
                qw.in("order_category",Arrays.asList(Constant.ORDERCATEGORY.GY,Constant.ORDERCATEGORY.TM));
            }
            if(!Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())){
                qw.in("sp_code",userData.getUserDataPermission());
            }
            qw.ne("order_source",Constant.RTMORDER_SOURCE.JDPOP);

        }else{
            if(!Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())){
                qw.in("cdc_code",userData.getUserDataPermission());
            }
        }
        IPage<TraceRtmOrderTimeRecord> page1 = this.baseMapper.selectPage(page, qw);
        List<TraceRtmOrderTimeRecord> records = page1.getRecords();

        //直送标签打印列表，对应订单来源为天猫 去除DO单号为空的订单数据
        if((Constant.ORDERCATEGORY.LONGTAIL.equalsIgnoreCase(orderTimeRecordDto.getOrderCategory())
                || Constant.ORDERCATEGORY.AGED.equalsIgnoreCase(orderTimeRecordDto.getOrderCategory())) && CollectionUtils.isNotEmpty(records)){
            List<TraceRtmOrderTimeRecord> timeRecordList = new ArrayList<>();
            for(TraceRtmOrderTimeRecord traceRtmOrderTimeRecord:records){
                if((Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(traceRtmOrderTimeRecord.getOrderSource()) || Constant.RTMORDER_SOURCE.TMCAR.equalsIgnoreCase(traceRtmOrderTimeRecord.getOrderSource()))
                        && StringUtils.isBlank(traceRtmOrderTimeRecord.getRtmDelivVbeln())){
                    log.info("==####直送标签打印列表查询，天猫、天猫养车订单:{},Do单号为空，直接从列表中去除！",traceRtmOrderTimeRecord.getOrderCode());
                    continue;
                }
                timeRecordList.add(traceRtmOrderTimeRecord);
            }
            records = timeRecordList;
            page1.setRecords(records);
        }

        if(!Objects.isNull(records) && !records.isEmpty()){
            List<String> oList = records.stream().map(x -> x.getOrderCode()).collect(Collectors.toList());
            //查询订单是否打印过
            QueryWrapper<OrderNoSign> orderNoSignQueryWrapper = new QueryWrapper();
            orderNoSignQueryWrapper.in("order_no", oList);
            List<OrderNoSign> orderNoSignList = this.orderNoSignService.list(orderNoSignQueryWrapper);
            Map<String, String> orderNoSignMap = orderNoSignList.stream().collect(Collectors.toMap(x -> x.getOrderNo(), x -> x.getOrderNo()));
            records.stream().forEach(x->{
                String printType  = orderNoSignMap.get(x.getOrderCode());
                if(StringUtils.isNotBlank(printType)){
                    x.setPrintType(Constant.PRINTTYPE.PRINTTYPEYES);
                }
            });
            return page1;
        }
        return page1;
    }

    @Override
    public void tscPrinter(PrinterDto printerDto) {
//        Assert.isNull(printerDto,"参数不能为空");
        Assert.isTrue(StringUtils.isNotBlank(printerDto.getOrderCode()),"订单号不能为空");
        Assert.isTrue(StringUtils.isNotBlank(printerDto.getStoreName()),"门店名不能为空");
        Assert.isTrue(StringUtils.isNotBlank(printerDto.getQuantity()),"订单条数不能为空");
        printerDto.setPrinterName("Gprinter GP-1324D");
        int i1 = Integer.parseInt(printerDto.getQuantity());
        List<PrinterDto> list = new ArrayList<>();
        for (int i = 0; i < i1; i++) {
            PrinterDto printer = new PrinterDto();
            printer.setStoreName(printerDto.getStoreName());
            printer.setOrderCode(printerDto.getOrderCode());
            printer.setQuantity(printerDto.getQuantity()+"-"+(i+1));
            list.add(printer);
        }
        for (PrinterDto dto : list) {
            printerUtils.tscPrinter(dto);
        }
    }

    /**
     * RTM同步订单状态及信息
     * @param addOrderTimeRecordDto
     * @return
     */
    @Override
    public ResponseResult syncOrderTimeRecord(AddOrderTimeRecordDto addOrderTimeRecordDto) {
        QueryWrapper<TraceRtmOrderTimeRecord> rtmOrderQueryWrapper = new QueryWrapper();
        rtmOrderQueryWrapper.eq("order_code", addOrderTimeRecordDto.getOrderCode());
        List<TraceRtmOrderTimeRecord> rtmOrderList = this.list(rtmOrderQueryWrapper);
        TraceRtmOrderTimeRecord traceRtmOrderTimeRecord = new TraceRtmOrderTimeRecord();
        //不存在新增
        if (rtmOrderList.isEmpty()) {
            BeanCopier copier = BeanCopier.create(AddOrderTimeRecordDto.class, TraceRtmOrderTimeRecord.class, false);
            copier.copy(addOrderTimeRecordDto, traceRtmOrderTimeRecord, null);
            this.save(traceRtmOrderTimeRecord);
        } else {
            //存在更新
            if (StringUtils.isNotBlank(addOrderTimeRecordDto.getOrderConfirmationTime())) {
                traceRtmOrderTimeRecord.setOrderConfirmationTime(addOrderTimeRecordDto.getOrderConfirmationTime());
            }
            if (StringUtils.isNotBlank(addOrderTimeRecordDto.getOrderShipmentTime())) {
                traceRtmOrderTimeRecord.setOrderShipmentTime(addOrderTimeRecordDto.getOrderShipmentTime());
            }
            if (StringUtils.isNotBlank(addOrderTimeRecordDto.getOrderDeliveryTime())) {
                traceRtmOrderTimeRecord.setOrderDeliveryTime(addOrderTimeRecordDto.getOrderDeliveryTime());
            }
            if (StringUtils.isNotBlank(addOrderTimeRecordDto.getStoreName())) {
                traceRtmOrderTimeRecord.setStoreName(addOrderTimeRecordDto.getStoreName());
            }
            if (StringUtils.isNotBlank(addOrderTimeRecordDto.getQuantity())) {
                traceRtmOrderTimeRecord.setQuantity(addOrderTimeRecordDto.getQuantity());
            }
            if (StringUtils.isNotBlank(addOrderTimeRecordDto.getRelCode())) {
                traceRtmOrderTimeRecord.setRelCode(addOrderTimeRecordDto.getRelCode());
            }
            if (StringUtils.isNotBlank(addOrderTimeRecordDto.getSpCode())) {
                traceRtmOrderTimeRecord.setSpCode(addOrderTimeRecordDto.getSpCode());
            }
            if (StringUtils.isNotBlank(addOrderTimeRecordDto.getOrderCategory())) {
                traceRtmOrderTimeRecord.setOrderCategory(addOrderTimeRecordDto.getOrderCategory());
            }
            if (StringUtils.isNotBlank(addOrderTimeRecordDto.getCdcCode())) {
                traceRtmOrderTimeRecord.setCdcCode(addOrderTimeRecordDto.getCdcCode());
            }
            if (StringUtils.isNotBlank(addOrderTimeRecordDto.getOrderSource())) {
                traceRtmOrderTimeRecord.setOrderSource(addOrderTimeRecordDto.getOrderSource());
            }
            this.update(traceRtmOrderTimeRecord, rtmOrderQueryWrapper);
        }
        return ResponseResult.seccess();
    }


//    public static void main(String[] args) {
//        PrinterDto printerDto1 = new PrinterDto();
//        printerDto1.setOrderCode("W2202071641004495267");
//        printerDto1.setQuantity("10-1");
//        printerDto1.setStoreName("太原市隆祥聚汽修有限公司");
//        printerDto1.setPrinterName("Gprinter GP-1324D");
//        PrinterDto printerDto2 = new PrinterDto();
//        printerDto2.setOrderCode("W2202071641004495267");
//        printerDto2.setQuantity("10-2");
//        printerDto2.setStoreName("太原市隆祥聚汽修有限");
//        printerDto2.setPrinterName("Gprinter GP-1324D");
//        List<PrinterDto> list = new ArrayList<>();
//        list.add(printerDto1);
//        list.add(printerDto2);
//        for (PrinterDto printerDto : list) {
//            PrinterUtils.tscPrinter(printerDto);
//        }


//    }
}
