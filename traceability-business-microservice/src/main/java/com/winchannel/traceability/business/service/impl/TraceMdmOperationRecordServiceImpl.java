package com.winchannel.traceability.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.business.mapper.TraceMdmOperationRecordMapper;
import com.winchannel.traceability.business.service.FileSystemService;
import com.winchannel.traceability.business.service.OrderNoRecordService;
import com.winchannel.traceability.business.service.TraceMdmOperationRecordService;
import com.winchannel.traceability.business.util.AlibabaExcelUtils;
import com.winchannel.traceability.business.util.RequestHolder;
import com.winchannel.traceability.business.util.TxtUtil;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.file.dto.UploadFileBatchDto;
import com.winchannel.traceability.commons.domain.traceability.dto.GetSelectTraceMdmOperationRecordDto;
import com.winchannel.traceability.commons.domain.traceability.model.*;
import com.winchannel.traceability.commons.domain.traceability.vo.GetSelectTraceMdmOperationRecordListVo;
import com.winchannel.traceability.commons.domain.traceability.vo.TraceMdmOperationRecordVo;
import com.winchannel.traceability.commons.domain.upload.vo.TraceMdmOperationRecordExport;
import com.winchannel.traceability.commons.domain.upload.vo.TraceMdmOperationRecordsExport;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.TypeUtil;
import lombok.extern.slf4j.Slf4j;
import net.sf.cglib.beans.BeanCopier;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
public class TraceMdmOperationRecordServiceImpl extends ServiceImpl<TraceMdmOperationRecordMapper, TraceMdmOperationRecord> implements TraceMdmOperationRecordService {
    @Autowired
    OrderNoRecordService orderNoRecordService;


    @Resource
    FileSystemService fileSystemService;


    @Value("${spOutLogPath}")
    private String spOutLogPath;
    @Value("${backupsSpOutLogPath}")
    private String backupsSpOutLogPath;


    @Override
    public ResponseResult getSelectTraceMdmOperationRecord(GetSelectTraceMdmOperationRecordDto getSelectTraceMdmOperationRecordDto, String pageType) throws JsonProcessingException {
        Page<TraceMdmOperationRecord> page = new Page(getSelectTraceMdmOperationRecordDto.getPageNum(), getSelectTraceMdmOperationRecordDto.getPageSize());
        QueryWrapper<TraceMdmOperationRecord> selectQw = new QueryWrapper();
        UserUtilVo userData = UserUtil.getUserData();
        User user = userData.getUser();
        if (!Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())) {
            selectQw.in("sp_code", userData.getUserDataPermission());
        }
        if (StringUtils.isNotBlank(getSelectTraceMdmOperationRecordDto.getOrderNo())) {
            selectQw.eq("order_no", getSelectTraceMdmOperationRecordDto.getOrderNo());
        }
        if (StringUtils.isNotBlank(getSelectTraceMdmOperationRecordDto.getScanCodeFlag())) {
            QueryWrapper<OrderNoRecord> selectOrderNoRecordServiceQw = new QueryWrapper();
            selectOrderNoRecordServiceQw.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
            List<OrderNoRecord> orderNoList = orderNoRecordService.list(selectOrderNoRecordServiceQw);
            List<String> collect = orderNoList.stream().map(OrderNoRecord::getOrderNo).collect(Collectors.toList());
            selectQw.notIn("order_no", collect);
        }
        if (StringUtils.isNotBlank(getSelectTraceMdmOperationRecordDto.getSuccessFlag())) {
            selectQw.eq("success_flag", getSelectTraceMdmOperationRecordDto.getSuccessFlag());
        }
        selectQw.orderByDesc("success_flag", "id");
        Page<TraceMdmOperationRecord> page1 = new Page();
        if (Constant.PAGETYPE.PAGETYPE_YES.equals(pageType)) {
            page1 = this.page(page, selectQw);
        } else {
            List<TraceMdmOperationRecord> list = this.list(selectQw);
            page1.setRecords(list);
        }
        return ResponseResult.seccess(page1);
    }


    @Override
    public void downloadTraceMdmOperationRecord(GetSelectTraceMdmOperationRecordDto getSelectTraceMdmOperationRecordDto) throws JsonProcessingException {
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        long startTime = System.currentTimeMillis();
        List<TraceMdmOperationRecordExport> exportList = new ArrayList<>();
        ResponseResult selectTraceMdmOperationRecord = this.getSelectTraceMdmOperationRecord(getSelectTraceMdmOperationRecordDto, Constant.PAGETYPE.PAGETYPE_NO);
        String fileName = "服务商扫码出库过程记录" + "_" + format + ".xlsx";
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Page<TraceMdmOperationRecord> traceMdmOperationRecord = (Page<TraceMdmOperationRecord>) selectTraceMdmOperationRecord.getData();
            traceMdmOperationRecord.getRecords().stream().forEach(x -> {
                TraceMdmOperationRecordExport traceMdmOperationRecordExport = new TraceMdmOperationRecordExport();
                BeanCopier copier = BeanCopier.create(TraceMdmOperationRecord.class, TraceMdmOperationRecordExport.class, false);
                copier.copy(x, traceMdmOperationRecordExport, null);
                if (Constant.SUCCESSFLAG.SUCCESSFLAGONE.equals(traceMdmOperationRecordExport.getSuccessFlag())) {
                    traceMdmOperationRecordExport.setSuccessFlag("Y");
                } else {
                    traceMdmOperationRecordExport.setSuccessFlag("N");
                }
                exportList.add(traceMdmOperationRecordExport);
            });
            log.info("=================downloadTraceMdmOperationRecord====== for ==== end Total " + (System.currentTimeMillis() - startTime) + " ms");
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceMdmOperationRecordExport.class, exportList, fileName);
            log.info("=================downloadTraceMdmOperationRecord======exportExcel end Total " + (System.currentTimeMillis() - startTime) + " ms");
        } catch (IOException e) {
            log.error("TraceMdmQrCodeServiceImpl-downloadTraceMdmOperationRecord  error:" + e);
        }

    }


    @Override
    @Transactional
    public void sysnTraceMdmOperationRecordFile() throws Exception {
        UploadFileBatchDto uploadFileBatchDto = new UploadFileBatchDto();
        uploadFileBatchDto.setDeleted(true);
        uploadFileBatchDto.setFolderPath("/" + spOutLogPath + "/");
        uploadFileBatchDto.setSuffix("txt");
        List<TraceMdmOperationRecord> traceMdmOperationRecord = new ArrayList<>();
        List<File> files = fileSystemService.downloadFileList(uploadFileBatchDto.getFolderPath(), uploadFileBatchDto.getSuffix(), uploadFileBatchDto.isDeleted());
        if (files != null && files.size() > 0) {
            for (File file : files) {
                traceMdmOperationRecord = TxtUtil.dataTraceMdmOperationRecord(file);
                String name = file.getName();
                List<String> nameList = Arrays.asList(name.split("_"));
                String usercode = nameList.get(0);
                String spcode = nameList.get(1);
                String spname = nameList.get(2);
                fileSystemService.uploadFile((getTraceMdmOperationRecordBackupsSpOutLogPath(spname) + name).trim(), file);
                for (TraceMdmOperationRecord mdmOperationRecord : traceMdmOperationRecord) {
                    QueryWrapper<TraceMdmOperationRecord> selectQw = new QueryWrapper();
                    //二维码查询
                    if (StringUtils.isNotBlank(mdmOperationRecord.getQrCode())) {
                        if (Constant.SUCCESSFLAG.SUCCESSFLAGONE.equals(mdmOperationRecord.getSuccessFlag())) {
                            List<String> qrCodeList = Arrays.asList(mdmOperationRecord.getQrCode().split("!"));
                            mdmOperationRecord.setInterceptQrCode(qrCodeList.get(3));
                            selectQw.eq("intercept_qr_code", qrCodeList.get(3));
                        } else {
                            selectQw.eq("qr_code", mdmOperationRecord.getQrCode());
                        }
                    } else {
                        //条形码查询
                        selectQw.eq("bead_barcode", mdmOperationRecord.getBeadBarcode());
                    }
                    selectQw.eq("order_no", mdmOperationRecord.getOrderNo());
                    selectQw.eq("fail_describe", mdmOperationRecord.getFailDescribe());
                    List<TraceMdmOperationRecord> traceMdmOperationRecords = this.baseMapper.selectList(selectQw);
                    if (traceMdmOperationRecords.isEmpty()) {
                        mdmOperationRecord.setSpCode(spcode);
                        mdmOperationRecord.setSpName(spname);
                        mdmOperationRecord.setCreatedBy(usercode);
                        this.save(mdmOperationRecord);
                    }
                }
            }
        }
    }

    public String getTraceMdmOperationRecordBackupsSpOutLogPath(String userName) throws JsonProcessingException {
        String pathName = backupsSpOutLogPath + "/" + userName + "/";
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }


    @Override
    public ResponseResult getSelectTraceMdmOperationRecordList(GetSelectTraceMdmOperationRecordDto getSelectTraceMdmOperationRecordDto, String pageType) throws JsonProcessingException {
        long startTime = System.currentTimeMillis();
        GetSelectTraceMdmOperationRecordListVo getSelectTraceMdmOperationRecordListVo = new GetSelectTraceMdmOperationRecordListVo();
        Integer offset = null;
        Integer size = null;
        String spCodeList = null;
        List<String> stringList = new ArrayList<>();
        UserUtilVo userData = UserUtil.getUserData();
        User user = userData.getUser();
        if (!Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())) {
            spCodeList = TypeUtil.listToString(userData.getUserDataPermission());
        }
        if (StringUtils.isNotBlank(getSelectTraceMdmOperationRecordDto.getScanCodeFlag())) {
            QueryWrapper<OrderNoRecord> selectOrderNoRecordServiceQw = new QueryWrapper();
            selectOrderNoRecordServiceQw.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
            List<OrderNoRecord> orderNoList = orderNoRecordService.list(selectOrderNoRecordServiceQw);
            stringList = orderNoList.stream().map(OrderNoRecord::getOrderNo).collect(Collectors.toList());
        }
        log.info("=================getTraceMdmOperationRecordListCount====== star Total " + (System.currentTimeMillis() - startTime) + " ms");
        List<TraceMdmOperationRecordVo> traceMdmOperationRecordListCount = baseMapper.getTraceMdmOperationRecordListCount(getSelectTraceMdmOperationRecordDto, spCodeList,stringList);
        int integer = traceMdmOperationRecordListCount.size();
        log.info("=================getTraceMdmOperationRecordListCount====== end Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (Constant.PAGETYPE.PAGETYPE_YES.equalsIgnoreCase(pageType)) {
            offset = (getSelectTraceMdmOperationRecordDto.getPageNum() - 1) * getSelectTraceMdmOperationRecordDto.getPageSize();
            size = getSelectTraceMdmOperationRecordDto.getPageSize();
            //总页数
            Integer totalPage = (integer + size - 1) / size;
            getSelectTraceMdmOperationRecordListVo.setPages(totalPage);
        }
        log.info("=================getSelectTraceMdmOperationRecordList====== star Total " + (System.currentTimeMillis() - startTime) + " ms");
        List<TraceMdmOperationRecordVo> list = baseMapper.getTraceMdmOperationRecordList(getSelectTraceMdmOperationRecordDto, offset, size, spCodeList,stringList);
        log.info("=================getSelectTraceMdmOperationRecordList====== end Total " + (System.currentTimeMillis() - startTime) + " ms");
        getSelectTraceMdmOperationRecordListVo.setPageNum(getSelectTraceMdmOperationRecordDto.getPageNum());
        getSelectTraceMdmOperationRecordListVo.setPageSize(getSelectTraceMdmOperationRecordDto.getPageSize());
        getSelectTraceMdmOperationRecordListVo.setTotal(integer);
        getSelectTraceMdmOperationRecordListVo.setList(list);
        getSelectTraceMdmOperationRecordListVo.setSize(list.size());
        log.info("=================getSelectTraceMdmOperationRecordList====  end Total " + (System.currentTimeMillis() - startTime) + " ms");
        return new ResponseResult(getSelectTraceMdmOperationRecordListVo);
    }

    @Override
    public void downloadTraceMdmOperationRecordList(GetSelectTraceMdmOperationRecordDto getSelectTraceMdmOperationRecordDto) throws JsonProcessingException {
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        long startTime = System.currentTimeMillis();
        List<TraceMdmOperationRecordsExport> exportList = new ArrayList<>();
        ResponseResult selectTraceMdmOperationRecord = this.getSelectTraceMdmOperationRecordList(getSelectTraceMdmOperationRecordDto, Constant.PAGETYPE.PAGETYPE_NO);
        String fileName = "服务商扫码出库过程汇总记录" + "_" + format + ".xlsx";
        try {
            GetSelectTraceMdmOperationRecordListVo data = (GetSelectTraceMdmOperationRecordListVo) selectTraceMdmOperationRecord.getData();
            data.getList().stream().forEach(x -> {
                TraceMdmOperationRecordsExport traceMdmOperationRecordsExport = new TraceMdmOperationRecordsExport();
                BeanCopier copier = BeanCopier.create(TraceMdmOperationRecordVo.class, TraceMdmOperationRecordsExport.class, false);
                copier.copy(x, traceMdmOperationRecordsExport, null);
                exportList.add(traceMdmOperationRecordsExport);
            });
            log.info("=================downloadTraceMdmOperationRecordList====== for ==== end Total " + (System.currentTimeMillis() - startTime) + " ms");
            AlibabaExcelUtils.MergeExportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceMdmOperationRecordsExport.class, exportList, fileName);
            log.info("=================downloadTraceMdmOperationRecordList======exportExcel end Total " + (System.currentTimeMillis() - startTime) + " ms");
        } catch (IOException e) {
            log.error("TraceMdmQrCodeServiceImpl-downloadTraceMdmOperationRecordList  error:" + e);
        }
    }

}
