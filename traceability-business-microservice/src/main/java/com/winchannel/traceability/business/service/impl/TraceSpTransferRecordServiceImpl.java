package com.winchannel.traceability.business.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.TraceSpTransferRecordMapper;
import com.winchannel.traceability.business.service.TraceSpTransferRecordService;
import com.winchannel.traceability.business.service.TraceTransService;
import com.winchannel.traceability.business.util.AlibabaExcelUtils;
import com.winchannel.traceability.business.util.HttpClientUtils;
import com.winchannel.traceability.business.util.RequestHolder;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.AddOrderTimeRecordDto;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceSpTransferRecordPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceProdMaterial;
import com.winchannel.traceability.commons.domain.traceability.model.TraceRtmOrderTimeRecord;
import com.winchannel.traceability.commons.domain.traceability.model.TraceSpTransferRecord;
import com.winchannel.traceability.commons.domain.upload.vo.TraceSpTransferRecordExport;
import com.winchannel.traceability.commons.domain.upload.vo.TraceSpTransferRecordImportExport;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import net.sf.cglib.beans.BeanCopier;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TraceSpTransferRecordServiceImpl extends ServiceImpl<TraceSpTransferRecordMapper, TraceSpTransferRecord> implements TraceSpTransferRecordService {
    @Autowired
    TraceTransService traceTransService;

    @Override
    public ResponseResult RefreshTraceSpTransferRecord(String refreshType) {
        log.info("TraceSpTransferRecordServiceImpl-refreshTraceSpTransferRecord--refreshType： " + refreshType);
        //获取服务商转库数据
        List<TraceSpTransferRecord> traceSpTransferRecordList = traceTransService.getTraceSpTransferRecord(refreshType,null);
        for (TraceSpTransferRecord traceSpTransferRecord : traceSpTransferRecordList) {
            QueryWrapper<TraceSpTransferRecord> selectQw = new QueryWrapper();
            selectQw.eq("gy_do_number", traceSpTransferRecord.getGyDoNumber());
            TraceSpTransferRecord traceSpTransferRecordBean = this.baseMapper.selectOne(selectQw);
            if (Objects.isNull(traceSpTransferRecordBean)) {
                traceSpTransferRecord.setMaintenanceTime(new Date().toString());
                this.baseMapper.insert(traceSpTransferRecord);
            } else {
                TraceSpTransferRecord updateTraceSpTransferRecord = new TraceSpTransferRecord();
                //发货服务商
                updateTraceSpTransferRecord.setSpOutCustName(traceSpTransferRecord.getSpOutCustName());
                //SAP发货数量
                updateTraceSpTransferRecord.setQrOutSkuNum(traceSpTransferRecord.getQrOutSkuNum());
                //扫码发货数量
                updateTraceSpTransferRecord.setSpOutSkuNum(traceSpTransferRecord.getSpOutSkuNum());
                //扫码完成标识
                updateTraceSpTransferRecord.setScanCodeFlag(Constant.SCANCODEFLAG.SCANCODEFLAGNO);
                if (updateTraceSpTransferRecord.getQrOutSkuNum().equals(updateTraceSpTransferRecord.getSpOutSkuNum())) {
                    updateTraceSpTransferRecord.setScanCodeFlag(Constant.SCANCODEFLAG.SCANCODEFLAGYES);
                }
                //收货时间
                updateTraceSpTransferRecord.setInTimeStamp(traceSpTransferRecord.getInTimeStamp());
                //收货服务商
                updateTraceSpTransferRecord.setInCustName(traceSpTransferRecord.getInCustName());
                //收货数量
                updateTraceSpTransferRecord.setSpInSkuNum(traceSpTransferRecord.getSpInSkuNum());
                //维护时间
                traceSpTransferRecord.setMaintenanceTime(new Date().toString());
                //维护方式
                updateTraceSpTransferRecord.setUpdatedType(Constant.UPDATETYPE.UPDATETYPEONE);
                this.baseMapper.update(updateTraceSpTransferRecord, selectQw);
            }
        }
        return ResponseResult.seccess();
    }

    @Override
    public ResponseResult TraceSpTransferRecordPage(TraceSpTransferRecordPageDto traceSpTransferRecordPageDto) {
        Integer pageNum = traceSpTransferRecordPageDto.getPageNum() == null ? 1 : traceSpTransferRecordPageDto.getPageNum();
        Integer pageSize = traceSpTransferRecordPageDto.getPageSize() == null ? 20 : traceSpTransferRecordPageDto.getPageSize();
        Page<TraceSpTransferRecord> page = new Page(pageNum, pageSize);
        QueryWrapper<TraceSpTransferRecord> qw = this.traceSpTransferRecordQueryWrapper(traceSpTransferRecordPageDto);
        Page<TraceSpTransferRecord> traceSpTransferRecordPage = this.baseMapper.selectPage(page, qw);
        return ResponseResult.seccess(traceSpTransferRecordPage);
    }

    @Override
    public void downloadTraceSpTransferRecord(TraceSpTransferRecordPageDto traceSpTransferRecordPageDto) {
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        long startTime = System.currentTimeMillis();
        List<TraceSpTransferRecordExport> exportList = new ArrayList<>();
        QueryWrapper<TraceSpTransferRecord> qw = this.traceSpTransferRecordQueryWrapper(traceSpTransferRecordPageDto);
        List<TraceSpTransferRecord> traceSpTransferRecords = this.baseMapper.selectList(qw);
        String fileName = "服务商转库报表查询导出" + "_" + format + ".xlsx";
        try {
            traceSpTransferRecords.stream().forEach(x -> {
                TraceSpTransferRecordExport traceSpTransferRecordExport = new TraceSpTransferRecordExport();
                BeanCopier copier = BeanCopier.create(TraceSpTransferRecord.class, TraceSpTransferRecordExport.class, false);
                copier.copy(x, traceSpTransferRecordExport, null);
                exportList.add(traceSpTransferRecordExport);
            });
            log.info("=================downloadTraceSpTransferRecord====== for ==== end Total " + (System.currentTimeMillis() - startTime) + " ms");
            AlibabaExcelUtils.MergeExportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceSpTransferRecordExport.class, exportList, fileName);
            log.info("=================downloadTraceSpTransferRecord======exportExcel end Total " + (System.currentTimeMillis() - startTime) + " ms");
        } catch (IOException e) {
            log.error("TraceSpTransferRecordServiceImpl-downloadTraceSpTransferRecord  error:" + e);
        }
    }

    @Override
    public void downloadTraceSpTransferRecordTemplate() throws IOException {
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        List<TraceSpTransferRecordImportExport> exportList = new ArrayList<>();
        String fileName = "服务商转库报表查询导出" + "_" + format + ".xlsx";
        AlibabaExcelUtils.MergeExportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceSpTransferRecordImportExport.class, exportList, fileName);

    }


    public QueryWrapper<TraceSpTransferRecord> traceSpTransferRecordQueryWrapper(TraceSpTransferRecordPageDto traceSpTransferRecordPageDto) {
        QueryWrapper<TraceSpTransferRecord> qw = new QueryWrapper();
        qw.orderByDesc("id");
        if (StringUtils.isNotBlank(traceSpTransferRecordPageDto.getTimeStamp())) {
            qw.eq("time_stamp", traceSpTransferRecordPageDto.getTimeStamp());
        }
        if (StringUtils.isNotBlank(traceSpTransferRecordPageDto.getOutRtmPlant())) {
            qw.like("out_rtm_plant", traceSpTransferRecordPageDto.getOutRtmPlant());
        }
        if (StringUtils.isNotBlank(traceSpTransferRecordPageDto.getSpOutCustName())) {
            qw.like("sp_out_cust_name", traceSpTransferRecordPageDto.getSpOutCustName());
        }
        if (StringUtils.isNotBlank(traceSpTransferRecordPageDto.getGyDoNumber())) {
            qw.like("gy_do_number", traceSpTransferRecordPageDto.getGyDoNumber());
        }
        if (StringUtils.isNotBlank(traceSpTransferRecordPageDto.getSkuCode())) {
            qw.like("sku_code", traceSpTransferRecordPageDto.getSkuCode());
        }
        if (StringUtils.isNotBlank(traceSpTransferRecordPageDto.getSkuName())) {
            qw.like("sku_name", traceSpTransferRecordPageDto.getSkuName());
        }
        if (StringUtils.isNotBlank(traceSpTransferRecordPageDto.getScanCodeFlag())) {
            qw.like("scan_code_flag", traceSpTransferRecordPageDto.getScanCodeFlag());
        }
        if (StringUtils.isNotBlank(traceSpTransferRecordPageDto.getInTimeStamp())) {
            qw.eq("in_time_stamp", traceSpTransferRecordPageDto.getInTimeStamp());
        }
        if (StringUtils.isNotBlank(traceSpTransferRecordPageDto.getInRtmPlant())) {
            qw.like("in_rtm_plant", traceSpTransferRecordPageDto.getInRtmPlant());
        }
        if (StringUtils.isNotBlank(traceSpTransferRecordPageDto.getInCustName())) {
            qw.like("in_cust_name", traceSpTransferRecordPageDto.getInCustName());
        }
        if (StringUtils.isNotBlank(traceSpTransferRecordPageDto.getMaintenanceTime())) {
            qw.eq("maintenance_time", traceSpTransferRecordPageDto.getMaintenanceTime());
        }
        if (StringUtils.isNotBlank(traceSpTransferRecordPageDto.getUpdatedType())) {
            qw.eq("updated_type", traceSpTransferRecordPageDto.getUpdatedType());
        }
        return qw;
    }

    @Override
    public ResponseResult ImportTraceSpTransferRecordTemplate(MultipartFile multipartFile) throws IOException {
        //解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<TraceSpTransferRecordImportExport> row = EasyExcel.read(inputStream)
                .head(TraceSpTransferRecordImportExport.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();
        if (row.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }
        //导入信息补全汇总集合
        List<TraceSpTransferRecord> traceSpTransferRecordListAll = new ArrayList<>();
        List<String> gyDoNumberList = row.stream().map(TraceSpTransferRecordImportExport::getGyDoNumber).collect(Collectors.toList());
        int batchSize = 500;
        int total = gyDoNumberList.size();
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
            List<String> strings = gyDoNumberList.subList(start, end);
            //导入信息补全
            List<TraceSpTransferRecord> traceSpTransferRecordList = traceTransService.getTraceSpTransferRecord(Constant.REFRESHFLAG.REFRESHFLAGSAMEDAY, strings);
            traceSpTransferRecordListAll.addAll(traceSpTransferRecordList);
        }
        //系统查询出的补全信息(单号+sku的map)
        LinkedHashMap<String, TraceSpTransferRecord> traceSpTransferRecordMap = traceSpTransferRecordListAll.stream().collect(Collectors.toMap(x -> x.getGyDoNumber() + "_" + x.getSkuCode(), Function.identity(), (key1, key2) -> key2, LinkedHashMap::new));
        for (TraceSpTransferRecordImportExport traceSpTransferRecordImportExport : row) {
            String key = traceSpTransferRecordImportExport.getGyDoNumber() + "_" + traceSpTransferRecordImportExport.getSkuCode();
            //拿到对应补全信息
            TraceSpTransferRecord traceSpTransferRecord_ = traceSpTransferRecordMap.get(key);
            QueryWrapper<TraceSpTransferRecord> qw = new QueryWrapper();
            qw.eq("sku_code", traceSpTransferRecordImportExport.getSkuCode());
            qw.eq("gy_do_number", traceSpTransferRecordImportExport.getGyDoNumber());
            TraceSpTransferRecord traceSpTransferRecord = this.baseMapper.selectOne(qw);
            //插入
            if (Objects.isNull(traceSpTransferRecord)) {
                //拿到补全数据
                if (!Objects.isNull(traceSpTransferRecord_)) {
                    //扫码完成标识
                    traceSpTransferRecord_.setScanCodeFlag(Constant.SCANCODEFLAG.SCANCODEFLAGNO);
                    if (traceSpTransferRecord_.getQrOutSkuNum().equals(traceSpTransferRecord_.getSpOutSkuNum())) {
                        traceSpTransferRecord_.setScanCodeFlag(Constant.SCANCODEFLAG.SCANCODEFLAGYES);
                    }
                    //维护时间
                    traceSpTransferRecord_.setMaintenanceTime(new Date().toString());
                    //维护方式
                    traceSpTransferRecord_.setUpdatedType(Constant.UPDATETYPE.UPDATETYPETWO);
                    this.baseMapper.insert(traceSpTransferRecord_);
                } else {
                    //无补全数据
                    TraceSpTransferRecord traceSpTransferRecordBean = new TraceSpTransferRecord();
                    org.springframework.cglib.beans.BeanCopier copier1 = org.springframework.cglib.beans.BeanCopier.create(TraceSpTransferRecordImportExport.class, TraceSpTransferRecord.class, false);
                    copier1.copy(traceSpTransferRecordImportExport, traceSpTransferRecordBean, null);
                    //扫码完成标识
                    traceSpTransferRecordBean.setScanCodeFlag(Constant.SCANCODEFLAG.SCANCODEFLAGNO);
                    if (traceSpTransferRecordBean.getQrOutSkuNum().equals(traceSpTransferRecordBean.getSpOutSkuNum())) {
                        traceSpTransferRecordBean.setScanCodeFlag(Constant.SCANCODEFLAG.SCANCODEFLAGYES);
                    }
                    //维护时间
                    traceSpTransferRecordBean.setMaintenanceTime(new Date().toString());
                    //维护方式
                    traceSpTransferRecordBean.setUpdatedType(Constant.UPDATETYPE.UPDATETYPETWO);
                    this.baseMapper.insert(traceSpTransferRecordBean);
                }
            } else {
                //修改
                if (!Objects.isNull(traceSpTransferRecord_)) {
                    //拿到补全数据
                    TraceSpTransferRecord updateTraceSpTransferRecordBean = new TraceSpTransferRecord();
                    org.springframework.cglib.beans.BeanCopier copier1 = org.springframework.cglib.beans.BeanCopier.create(TraceSpTransferRecordImportExport.class, TraceSpTransferRecord.class, false);
                    copier1.copy(traceSpTransferRecordImportExport, updateTraceSpTransferRecordBean, null);
                    updateTraceSpTransferRecordBean.setId(traceSpTransferRecord.getId());
                    //发货服务商
                    updateTraceSpTransferRecordBean.setSpOutCustName(traceSpTransferRecord_.getSpOutCustName());
                    //SAP发货数量
                    updateTraceSpTransferRecordBean.setQrOutSkuNum(traceSpTransferRecord_.getQrOutSkuNum());
                    if(!"0".equals(traceSpTransferRecord_.getQrOutSkuNum())){
                        updateTraceSpTransferRecordBean.setQrOutSkuNum(traceSpTransferRecordImportExport.getQrOutSkuNum());
                    }
                    //扫码发货数量
                    updateTraceSpTransferRecordBean.setSpOutSkuNum(traceSpTransferRecord_.getSpOutSkuNum());
                    //扫码完成标识
                    updateTraceSpTransferRecordBean.setScanCodeFlag(Constant.SCANCODEFLAG.SCANCODEFLAGNO);
                    if (updateTraceSpTransferRecordBean.getQrOutSkuNum().equals(updateTraceSpTransferRecordBean.getSpOutSkuNum())) {
                        updateTraceSpTransferRecordBean.setScanCodeFlag(Constant.SCANCODEFLAG.SCANCODEFLAGYES);
                    }
                    //收货时间
                    updateTraceSpTransferRecordBean.setInTimeStamp(traceSpTransferRecord_.getInTimeStamp());
                    //收货服务商
                    updateTraceSpTransferRecordBean.setInCustName(traceSpTransferRecord_.getInCustName());
                    //收货数量
                    updateTraceSpTransferRecordBean.setSpInSkuNum(traceSpTransferRecord_.getSpInSkuNum());
                    //维护时间
                    traceSpTransferRecord.setMaintenanceTime(new Date().toString());
                    //维护方式
                    updateTraceSpTransferRecordBean.setUpdatedType(Constant.UPDATETYPE.UPDATETYPETWO);
                    this.baseMapper.updateById(updateTraceSpTransferRecordBean);
                } else {
                    //无补全数据
                    traceSpTransferRecord.setQrOutSkuNum(traceSpTransferRecordImportExport.getQrOutSkuNum());
                    this.baseMapper.updateById(traceSpTransferRecord);
                }
            }
        }
        return ResponseResult.seccess();
    }
}
