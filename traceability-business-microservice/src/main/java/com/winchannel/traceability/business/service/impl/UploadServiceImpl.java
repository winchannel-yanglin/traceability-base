package com.winchannel.traceability.business.service.impl;

import com.alibaba.excel.EasyExcel;
import com.winchannel.traceability.business.enums.TemplateTypeEnum;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.AlibabaExcelUtils;
import com.winchannel.traceability.business.util.JsonUtil;
import com.winchannel.traceability.business.util.RequestHolder;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.upload.dto.*;
import com.winchannel.traceability.commons.domain.upload.vo.CustomerinfoGpsUploadErrorVo;
import com.winchannel.traceability.commons.domain.upload.vo.UploadErrorVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class UploadServiceImpl implements UploadService {

    @Autowired
    TraceLablePatternService traceLablePatternService;

    @Autowired
    TraceLableQrcodeService traceLableQrcodeService;

    @Autowired
    TraceMdmProductService traceMdmProductService;

    @Autowired
    TraceMdmSeriesService traceMdmSeriesService;

    @Autowired
    TraceProdMaterialOeVsRpService traceProdMaterialOeVsRpService;

    @Autowired
    TraceMdmQrCodeHashService traceMdmQrCodeHashService;

    @Autowired
    TraceProdMaterialService traceProdMaterialService;

    /**
     * 模板下载
     * 标签管理：1
     * QR与标签管理：2
     * 物料管理：3
     * 花纹管理：4
     * OE和RP关系：5
     * 二维码主数据：6
     * 条形码主数据：7
     * @param templateType 模板类型
     */
    @Override
    public void downloadFileTemplateFile(String templateType) {
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        if(TemplateTypeEnum.TEMPLATE_TYPE_1.getCode().equals(templateType)){
            //标签导入模板
            String fileName = TemplateTypeEnum.TEMPLATE_TYPE_1.getText() + "_" + dateTimeStr + ".xlsx";
            try {
                List<TraceLablePatternUploadDto> templateFileList = new ArrayList<>();
                AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceLablePatternUploadDto.class, templateFileList, fileName);
            } catch (IOException e) {
                log.error("==####下载标签导入模板异常，{}",e.getMessage(),e);
                e.printStackTrace();
            }

        }else if(TemplateTypeEnum.TEMPLATE_TYPE_2.getCode().equals(templateType)){
            //QR与标签导入模板
            String fileName = TemplateTypeEnum.TEMPLATE_TYPE_2.getText() + "_" + dateTimeStr + ".xlsx";
            try {
                List<TraceLableQrcodeUploadDto> templateFileList = new ArrayList<>();
                AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceLableQrcodeUploadDto.class, templateFileList, fileName);
            } catch (IOException e) {
                log.error("==####下载QR与标签导入模板异常，{}",e.getMessage(),e);
                e.printStackTrace();
            }

        }else if(TemplateTypeEnum.TEMPLATE_TYPE_3.getCode().equals(templateType)){
            //物料导入模板
            String fileName = TemplateTypeEnum.TEMPLATE_TYPE_3.getText() + "_" + dateTimeStr + ".xlsx";
            try {
                List<TraceMdmProductUploadDto> templateFileList = new ArrayList<>();
                AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceMdmProductUploadDto.class, templateFileList, fileName);
            } catch (IOException e) {
                log.error("==####下载物料导入模板异常，{}",e.getMessage(),e);
                e.printStackTrace();
            }

        }else if(TemplateTypeEnum.TEMPLATE_TYPE_4.getCode().equals(templateType)){
            //花纹导入模板
            String fileName = TemplateTypeEnum.TEMPLATE_TYPE_4.getText() + "_" + dateTimeStr + ".xlsx";
            try {
                List<TraceMdmSeriesUploadDto> templateFileList = new ArrayList<>();
                AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceMdmSeriesUploadDto.class, templateFileList, fileName);
            } catch (IOException e) {
                log.error("==####下载花纹导入模板异常，{}",e.getMessage(),e);
                e.printStackTrace();
            }

        }else if(TemplateTypeEnum.TEMPLATE_TYPE_5.getCode().equals(templateType)){
            //OE和RP关系导入模板
            String fileName = TemplateTypeEnum.TEMPLATE_TYPE_5.getText() + "_" + dateTimeStr + ".xlsx";
            try {
                List<TraceProdMaterialOevsrpUploadDto> templateFileList = new ArrayList<>();
                AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceProdMaterialOevsrpUploadDto.class, templateFileList, fileName);
            } catch (IOException e) {
                log.error("==####下载OE和RP关系导入模板异常，{}",e.getMessage(),e);
                e.printStackTrace();
            }

        }else if(TemplateTypeEnum.TEMPLATE_TYPE_6.getCode().equals(templateType)){
            //二维码主数据导入模板
            String fileName = TemplateTypeEnum.TEMPLATE_TYPE_6.getText() + "_" + dateTimeStr + ".xlsx";
            try {
                List<TraceMdmQrCodeHashUploadDto> templateFileList = new ArrayList<>();
                AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceMdmQrCodeHashUploadDto.class, templateFileList, fileName);
            } catch (IOException e) {
                log.error("==####下载二维码主数据导入模板异常，{}",e.getMessage(),e);
                e.printStackTrace();
            }

        }else if(TemplateTypeEnum.TEMPLATE_TYPE_7.getCode().equals(templateType)){
            //条形码主数据导入模板
            String fileName = TemplateTypeEnum.TEMPLATE_TYPE_7.getText() + "_" + dateTimeStr + ".xlsx";
            try {
                List<TraceProdMaterialUploadDto> templateFileList = new ArrayList<>();
                AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceProdMaterialUploadDto.class, templateFileList, fileName);
            } catch (IOException e) {
                log.error("==####下载条形码主数据导入模板异常，{}",e.getMessage(),e);
                e.printStackTrace();
            }

        }
    }

    /**
     * 标签导入
     * @param multipartFile
     * @return
     */
    @Override
    public ResponseResult uploadTraceLablePattern(MultipartFile multipartFile) throws IOException {
        //1.解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<TraceLablePatternImportDto> list = EasyExcel.read(inputStream)
                .head(TraceLablePatternImportDto.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();

        log.info("==####【标签导入】断点日志，导入的标签数据list:{}", JsonUtil.toJSONString(list));

        //2.上传文件内容空值判断
        if (list.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }

        //3.遍历校验、上传数据保存数据库
        return traceLablePatternService.uploadTraceLablePattern(list);
    }

    /**
     * QR与标签导入
     * @param multipartFile
     * @return
     */
    @Override
    public ResponseResult uploadTraceLableQrcode(MultipartFile multipartFile) throws IOException {
        //1.解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<TraceLableQrcodeImportDto> list = EasyExcel.read(inputStream)
                .head(TraceLableQrcodeImportDto.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();

        //2.上传文件内容空值判断
        if (list.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }

        //3.遍历校验、上传数据保存数据库
        return traceLableQrcodeService.uploadTraceLableQrcode(list);
    }

    /**
     * 物料导入
     * @param multipartFile
     * @return
     */
    @Override
    public ResponseResult uploadTraceMdmProduct(MultipartFile multipartFile) throws IOException {
        //1.解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<TraceMdmProductImportDto> list = EasyExcel.read(inputStream)
                .head(TraceMdmProductImportDto.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();

        //2.上传文件内容空值判断
        if (list.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }

        //3.遍历校验、上传数据保存数据库
        return traceMdmProductService.uploadTraceMdmProduct(list);
    }

    /**
     * 花纹导入
     * @param multipartFile
     * @return
     */
    @Override
    public ResponseResult uploadTraceMdmSeries(MultipartFile multipartFile) throws IOException {
        //1.解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<TraceMdmSeriesImportDto> list = EasyExcel.read(inputStream)
                .head(TraceMdmSeriesImportDto.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();

        //2.上传文件内容空值判断
        if (list.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }

        //3.遍历校验、上传数据保存数据库
        return traceMdmSeriesService.uploadTraceMdmSeries(list);
    }

    /**
     * OE和RP关系导入
     * @param multipartFile
     * @return
     */
    @Override
    public ResponseResult uploadTraceProdMaterialOevsrp(MultipartFile multipartFile) throws IOException {
        //1.解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<TraceProdMaterialOevsrpImportDto> list = EasyExcel.read(inputStream)
                .head(TraceProdMaterialOevsrpImportDto.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();

        //2.上传文件内容空值判断
        if (list.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }

        //3.遍历校验、上传数据保存数据库
        return traceProdMaterialOeVsRpService.uploadTraceProdMaterialOevsrp(list);
    }

    /**
     * 二维码主数据导入
     * @param multipartFile
     * @return
     */
    @Override
    public ResponseResult uploadTraceMdmQrCodeHash(MultipartFile multipartFile) throws IOException {
        //1.解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<TraceMdmQrCodeHashImportDto> list = EasyExcel.read(inputStream)
                .head(TraceMdmQrCodeHashImportDto.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();

        //2.上传文件内容空值判断
        if (list.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }

        //3.遍历校验、上传数据保存数据库
        return traceMdmQrCodeHashService.uploadTraceMdmQrCodeHash(list);
    }

    /**
     * 条形码主数据导入
     * @param multipartFile
     * @return
     */
    @Override
    public ResponseResult uploadTraceProdMaterial(MultipartFile multipartFile) throws IOException {
        //1.解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<TraceProdMaterialImportDto> list = EasyExcel.read(inputStream)
                .head(TraceProdMaterialImportDto.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();

        //2.上传文件内容空值判断
        if (list.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }

        //3.遍历校验、上传数据保存数据库
        return traceProdMaterialService.uploadTraceProdMaterial(list);
    }

    /**
     * 标签导入模板下载
     */
    @Override
    public void downloadTraceLablePatternTemplateFile() {
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        //标签导入模板
        String fileName = TemplateTypeEnum.TEMPLATE_TYPE_1.getText() + "_" + dateTimeStr + ".xlsx";
        try {
            List<TraceLablePatternUploadDto> templateFileList = new ArrayList<>();
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceLablePatternUploadDto.class, templateFileList, fileName);
        } catch (IOException e) {
            log.error("==####下载标签导入模板异常，{}",e.getMessage(),e);
            e.printStackTrace();
        }
    }

    /**
     * QR与标签导入模板
     */
    @Override
    public void downloadTraceLableQrcodeTemplateFile() {
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        //QR与标签导入模板
        String fileName = TemplateTypeEnum.TEMPLATE_TYPE_2.getText() + "_" + dateTimeStr + ".xlsx";
        try {
            List<TraceLableQrcodeUploadDto> templateFileList = new ArrayList<>();
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceLableQrcodeUploadDto.class, templateFileList, fileName);
        } catch (IOException e) {
            log.error("==####下载QR与标签导入模板异常，{}",e.getMessage(),e);
            e.printStackTrace();
        }
    }

    /**
     * 物料导入模板
     */
    @Override
    public void downloadTraceMdmProductTemplateFile() {
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        //物料导入模板
        String fileName = TemplateTypeEnum.TEMPLATE_TYPE_3.getText() + "_" + dateTimeStr + ".xlsx";
        try {
            List<TraceMdmProductUploadDto> templateFileList = new ArrayList<>();
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceMdmProductUploadDto.class, templateFileList, fileName);
        } catch (IOException e) {
            log.error("==####下载物料导入模板异常，{}",e.getMessage(),e);
            e.printStackTrace();
        }
    }

    /**
     * 花纹导入模板
     */
    @Override
    public void downloadTraceMdmSeriesTemplateFile() {
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        //花纹导入模板
        String fileName = TemplateTypeEnum.TEMPLATE_TYPE_4.getText() + "_" + dateTimeStr + ".xlsx";
        try {
            List<TraceMdmSeriesUploadDto> templateFileList = new ArrayList<>();
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceMdmSeriesUploadDto.class, templateFileList, fileName);
        } catch (IOException e) {
            log.error("==####下载花纹导入模板异常，{}",e.getMessage(),e);
            e.printStackTrace();
        }
    }

    /**
     * OE和RP关系导入模板
     */
    @Override
    public void downloadTraceProdMaterialOevsrpTemplateFile() {
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        //OE和RP关系导入模板
        String fileName = TemplateTypeEnum.TEMPLATE_TYPE_5.getText() + "_" + dateTimeStr + ".xlsx";
        try {
            List<TraceProdMaterialOevsrpUploadDto> templateFileList = new ArrayList<>();
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceProdMaterialOevsrpUploadDto.class, templateFileList, fileName);
        } catch (IOException e) {
            log.error("==####下载OE和RP关系导入模板异常，{}",e.getMessage(),e);
            e.printStackTrace();
        }
    }

    /**
     * 二维码主数据导入模板
     */
    @Override
    public void downloadTraceMdmQrCodeHashTemplateFile() {
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        //二维码主数据导入模板
        String fileName = TemplateTypeEnum.TEMPLATE_TYPE_6.getText() + "_" + dateTimeStr + ".xlsx";
        try {
            List<TraceMdmQrCodeHashUploadDto> templateFileList = new ArrayList<>();
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceMdmQrCodeHashUploadDto.class, templateFileList, fileName);
        } catch (IOException e) {
            log.error("==####下载二维码主数据导入模板异常，{}",e.getMessage(),e);
            e.printStackTrace();
        }
    }

    /**
     * 条形码主数据导入模板
     */
    @Override
    public void downloadTraceProdMaterialTemplateFile() {
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        //条形码主数据导入模板
        String fileName = TemplateTypeEnum.TEMPLATE_TYPE_7.getText() + "_" + dateTimeStr + ".xlsx";
        try {
            List<TraceProdMaterialUploadDto> templateFileList = new ArrayList<>();
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceProdMaterialUploadDto.class, templateFileList, fileName);
        } catch (IOException e) {
            log.error("==####下载条形码主数据导入模板异常，{}",e.getMessage(),e);
            e.printStackTrace();
        }
    }
}
