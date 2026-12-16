package com.winchannel.traceability.business.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.ExcelUtils;
import com.winchannel.traceability.business.util.UrlUtils;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCode;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCodeHash;
import com.winchannel.traceability.commons.domain.traceability.model.TraceProdMaterial;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.*;


@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/upload")
@Api(tags = "上传下载")
public class UploadController {
    @Autowired
    TraceLablePatternService traceLablePatternService;
    @Autowired
    TraceLableQrcodeService traceLableQrcodeService;
    @Autowired
    TraceMdmQrCodeHashService traceMdmQrCodeHashService;
    @Autowired
    TraceMdmQrCodeService traceMdmQrCodeService;
    @Autowired
    TraceProdMaterialService traceProdMaterialService;
    @Autowired
    TraceMdmProductService traceMdmProductService;
    @Autowired
    TraceMdmQrCodeService iTraceMdmQrCodeService;
    @Autowired
    TraceTransService traceTransService;
    @Autowired
    TraceMdmOperationRecordService traceMdmOperationRecordService;
    @Resource
    ISpoutTraceTransService iSpoutTraceTransService;

    @Autowired
    UploadService uploadService;
    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadQrCodeHash")
    public ResponseResult uploadQrCodeHash(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return traceMdmQrCodeHashService.uploadQrCodeHash(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 后台数据统计导出
     * @author ljs
     * @date 2021/8/25
     */
    @PostMapping(value = "/downloadDataStatistics")
    @ApiOperation(value = "后台数据统计导出", notes = "后台数据统计导出", produces = "application/json")
    public void downloadDataStatistics(@Validated @RequestBody DataStatisticsDto dataStatisticsDto) {
        try {
            iTraceMdmQrCodeService.downloadDataStatistics(dataStatisticsDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * @throws
     * @Description: 后台数据统计导出(仓库)
     * @author ljs
     * @date 2021/12/27
     */
    @PostMapping(value = "/downloadCdcDataStatistics")
    @ApiOperation(value = "后台数据统计导出(仓库)", notes = "后台数据统计导出(仓库)", produces = "application/json")
    public void downloadCdcDataStatistics(@Validated @RequestBody CdcDataStatisticsDto cdcDataStatisticsDto) {
        try {
            iTraceMdmQrCodeService.downloadCdcDataStatistics(cdcDataStatisticsDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    /**
     * @throws
     * @Description: 后台数据统计导出(服务商)
     * @author ljs
     * @date 2022/1/11
     */
    @PostMapping(value = "/downloadSpDataStatistics")
    @ApiOperation(value = "后台数据统计导出(服务商)", notes = "后台数据统计导出", produces = "application/json")
    public void downloadSpDataStatistics(@Validated @RequestBody DataStatisticsDto dataStatisticsDto) {
        try {
            iTraceMdmQrCodeService.downloadSpDataStatistics(dataStatisticsDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * @throws
     * @Description: 后台数据统计导出(服务商)
     * @author ljs
     * @date 2022/3/8
     */
    @PostMapping(value = "/downloadTraceMdmOperationRecord")
    @ApiOperation(value = "服务商扫码出库过程记录汇总(服务商)", notes = "服务商扫码出库过程记录汇总(服务商)", produces = "application/json")
    public void downloadTraceMdmOperationRecordList(@Validated @RequestBody GetSelectTraceMdmOperationRecordDto getSelectTraceMdmOperationRecordDto) {
        try {
            traceMdmOperationRecordService.downloadTraceMdmOperationRecordList(getSelectTraceMdmOperationRecordDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * @throws
     * @Description: 长尾后台数据统计导出
     * @author ljs
     * @date 2022/7/18
     */
    @PostMapping(value = "/downloadLongTailDataStatistics")
    @ApiOperation(value = "长尾后台数据统计导出", notes = "长尾后台数据统计导出", produces = "application/json")
    public void downloadLongTailDataStatistics(@Validated @RequestBody DataStatisticsDto dataStatisticsDto) {
        try {
            iTraceMdmQrCodeService.downloadLongTailDataStatistics(dataStatisticsDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 售后订单退货统计导出
     * @param afterSaleReturnOrderDto
     */
    @PostMapping(value = "/downloadAfterSaleReturnOrder")
    @ApiOperation(value = "售后订单退货统计导出", notes = "售后订单退货统计导出", produces = "application/json")
    public void downloadAfterSaleReturnOrder(@Validated @RequestBody AfterSaleReturnOrderDto afterSaleReturnOrderDto) {
        try {
            iTraceMdmQrCodeService.downloadAfterSaleReturnOrder(afterSaleReturnOrderDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadPat")
    public ResponseResult uploadPat(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return traceLablePatternService.uploadPat(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @return
     * @Description 下载模板
     * @Param
     **/
    @PostMapping(value = "/downloadPat")
    public void downloadPat() {
        try {
             traceLablePatternService.downloadPat();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadQr")
    public ResponseResult uploadQr(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return traceLableQrcodeService.uploadQr(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @return
     * @Description 下载模板
     * @Param
     **/
    @PostMapping(value = "/downloadQr")
    public void downloadQr() {
        try {
            traceLableQrcodeService.downloadQr();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadTraceMdmQrCode")
    @Transactional
    public ResponseResult uploadTraceMdmQrCode(@RequestParam("file") MultipartFile multipartFile) {
        Map<String, Object> map = new HashMap<>(16);
        //解析excel文件
        List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
        //打印信息
        for (int i = 0; i < row.size(); i++) {
            List<String> cell = row.get(i);
            String brCode = cell.get(0);//条形码
            String qrCode = cell.get(1);//二维码
            String gy_do_number = cell.get(2);//货单
            String grouping_qr_code = cell.get(3);//中外运货单
            String sku_code = cell.get(4).substring(0, 6);//sku
            String qr = UrlUtils.TruncateUrlPage(qrCode);
            List<String> qrCodeList = Arrays.asList(qr.split("!"));
            //版本
            String VERSION = qrCodeList.get(0);
            //国家
            String SALE_COUNTRY = qrCodeList.get(2);
            //二维码
            String QR_CODE = qrCodeList.get(3);
            //hash值
            String HASH = qrCodeList.get(4);
            QueryWrapper updateQueryWrapper = new QueryWrapper();
            updateQueryWrapper.eq("tire_serial_no", brCode);
            TraceProdMaterial one = traceProdMaterialService.getOne(updateQueryWrapper);
            if (Objects.isNull(one)) {
                TraceProdMaterial saveTraceProdMaterial = new TraceProdMaterial();
                saveTraceProdMaterial.setTireSerialNo(brCode);
                saveTraceProdMaterial.setMaterialNo(sku_code);
                saveTraceProdMaterial.setProductionWeek("2022");
                traceProdMaterialService.save(saveTraceProdMaterial);
            }
            QueryWrapper hashQueryWrapper = new QueryWrapper();
            hashQueryWrapper.eq("qr_code", QR_CODE);
            TraceMdmQrCodeHash oneHash = traceMdmQrCodeHashService.getOne(hashQueryWrapper);
            if (Objects.isNull(oneHash)) {
                TraceMdmQrCodeHash saveTraceMdmQrCodeHash = new TraceMdmQrCodeHash();
                saveTraceMdmQrCodeHash.setVersion(VERSION);
                saveTraceMdmQrCodeHash.setSaleCountry(SALE_COUNTRY);
                saveTraceMdmQrCodeHash.setQrCode(QR_CODE);
                saveTraceMdmQrCodeHash.setHash(HASH);
                saveTraceMdmQrCodeHash.setSkuCode(sku_code);
                saveTraceMdmQrCodeHash.setCreateDate(String.valueOf(new Date().getTime()));
                traceMdmQrCodeHashService.save(saveTraceMdmQrCodeHash);
            }//else{
//                QueryWrapper  uQueryWrapper = new QueryWrapper();
//                uQueryWrapper.eq("hash_id", oneHash.getHashId());
//                TraceMdmQrCodeHash updateTraceMdmQrCodeHash = new TraceMdmQrCodeHash();
//                updateTraceMdmQrCodeHash.setSkuCode(sku_code);
//                traceMdmQrCodeHashService.update(updateTraceMdmQrCodeHash,uQueryWrapper);
//            }
            QueryWrapper qrCodeQueryWrapper = new QueryWrapper();
            qrCodeQueryWrapper.eq("qr_code", QR_CODE);
            qrCodeQueryWrapper.eq("bead_barcode", brCode);
            TraceMdmQrCode oneQrCode = traceMdmQrCodeService.getOne(qrCodeQueryWrapper);
            if (Objects.isNull(oneQrCode)) {
                TraceMdmQrCode saveTraceMdmQrCode = new TraceMdmQrCode();
                saveTraceMdmQrCode.setBeadBarcode(brCode);
                saveTraceMdmQrCode.setQrCode(QR_CODE);
                saveTraceMdmQrCode.setReplacementQrCode(QR_CODE);
                saveTraceMdmQrCode.setGyDoNumber(gy_do_number);
                saveTraceMdmQrCode.setGroupingQrCode(grouping_qr_code);
                saveTraceMdmQrCode.setSapMaterialNumber(sku_code);
                saveTraceMdmQrCode.setTimestamp(String.valueOf(new Date().getTime()));
                saveTraceMdmQrCode.setTimeZone("UTC+8");
                saveTraceMdmQrCode.setSource(Constant.SOURCE.CDC_RDC_LINK);
                saveTraceMdmQrCode.setSkuCode(sku_code);
                traceMdmQrCodeService.save(saveTraceMdmQrCode);
            }else{
                log.info("没存入的"+"QR_CODE :"+QR_CODE+"-------"+"bead_barcode :"+brCode);
            }
        }
        return ResponseResult.seccess();
    }
//
//
//    /**
//     * @return
//     * @Description 上传CSV
//     * @Param file
//     **/
//    @PostMapping(value = "/uploadTraceMdmHash")
//    @Transactional
//    public ResponseResult uploadTraceMdmHash(@RequestParam("file") MultipartFile multipartFile) {
//        Map<String, Object> map = new HashMap<>(16);
//        //解析excel文件
//        List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
//        //打印信息
//        for (int i = 0; i < row.size(); i++) {
//            List<String> cell = row.get(i);
//            String qrCode = cell.get(0);//二维码
//            String sku_code = cell.get(1);//sku
//            String qr = UrlUtils.TruncateUrlPage(qrCode);
//            List<String> qrCodeList = Arrays.asList(qr.split("!"));
//            //版本
//            String VERSION = qrCodeList.get(0);
//            //国家
//            String SALE_COUNTRY = qrCodeList.get(2);
//            //二维码
//            String QR_CODE = qrCodeList.get(3);
//            //hash值
//            String HASH = qrCodeList.get(4);
//            QueryWrapper hashQueryWrapper = new QueryWrapper();
//            hashQueryWrapper.eq("qr_code", QR_CODE);
//            TraceMdmQrCodeHash oneHash = traceMdmQrCodeHashService.getOne(hashQueryWrapper);
//            if (Objects.isNull(oneHash)) {
//                TraceMdmQrCodeHash saveTraceMdmQrCodeHash = new TraceMdmQrCodeHash();
//                saveTraceMdmQrCodeHash.setVersion(VERSION);
//                saveTraceMdmQrCodeHash.setSaleCountry(SALE_COUNTRY);
//                saveTraceMdmQrCodeHash.setQrCode(QR_CODE);
//                saveTraceMdmQrCodeHash.setHash(HASH);
//                saveTraceMdmQrCodeHash.setSkuCode(sku_code);
//                saveTraceMdmQrCodeHash.setCreateDate(String.valueOf(new Date().getTime()));
//                traceMdmQrCodeHashService.save(saveTraceMdmQrCodeHash);
//            } else {
//                QueryWrapper uQueryWrapper = new QueryWrapper();
//                uQueryWrapper.eq("hash_id", oneHash.getHashId());
//                TraceMdmQrCodeHash updateTraceMdmQrCodeHash = new TraceMdmQrCodeHash();
//                updateTraceMdmQrCodeHash.setSkuCode(sku_code);
//                traceMdmQrCodeHashService.update(updateTraceMdmQrCodeHash, uQueryWrapper);
//            }
//        }
//        return ResponseResult.seccess();
//    }
//
//
//    /**
//     * @return
//     * @Description 上传CSV
//     * @Param file
//     **/
//    @PostMapping(value = "/uploadTraceMdmMateria")
//    @Transactional
//    public ResponseResult uploadTraceMdmMateria(@RequestParam("file") MultipartFile multipartFile) {
//        Map<String, Object> map = new HashMap<>(16);
//        //解析excel文件
//        List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
//        //打印信息
//        for (int i = 0; i < row.size(); i++) {
//            List<String> cell = row.get(i);
//            String brCode = cell.get(0);//条形码
//            String sku_code = cell.get(1).substring(0, 6);//sku
//            String prodName = cell.get(2);//产品名称
//            QueryWrapper updateQueryWrapper = new QueryWrapper();
//            updateQueryWrapper.eq("tire_serial_no", brCode);
//            TraceProdMaterial one = traceProdMaterialService.getOne(updateQueryWrapper);
//            if (Objects.isNull(one)) {
//                TraceProdMaterial saveTraceProdMaterial = new TraceProdMaterial();
//                saveTraceProdMaterial.setTireSerialNo(brCode);
//                saveTraceProdMaterial.setMaterialNo(sku_code);
//                saveTraceProdMaterial.setProductionWeek("2023");
//                traceProdMaterialService.save(saveTraceProdMaterial);
//            }
//            QueryWrapper productQueryWrapper = new QueryWrapper();
//            productQueryWrapper.eq("prod_code", sku_code);
//            TraceMdmProduct one1 = traceMdmProductService.getOne(productQueryWrapper);
//            if (Objects.isNull(one1)) {
//                TraceMdmProduct saveTraceMdmProduct = new TraceMdmProduct();
//                saveTraceMdmProduct.setProdCode(sku_code);
//                saveTraceMdmProduct.setExtCode(sku_code);
//                saveTraceMdmProduct.setProdName(prodName);
//                traceMdmProductService.save(saveTraceMdmProduct);
//            }
//        }
//        return ResponseResult.seccess();
//    }

//
//    /**
//     * @return
//     * @Description 上传CSV
//     * @Param file
//     **/
//    @PostMapping(value = "/saveQrCode")
//    @Transactional
//    public ResponseResult saveQrCode(@RequestParam("file") MultipartFile multipartFile) {
//        Map<String, Object> map = new HashMap<>(16);
//        //解析excel文件
//        List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
//        //打印信息
//        for (int i = 0; i < row.size(); i++) {
//            List<String> cell = row.get(i);
//            String brCode = cell.get(0);//条形码
//            String qrCode = cell.get(1);//二维码
//            String gy_do_number = cell.get(2);//货单
//            String grouping_qr_code = cell.get(3);//中外运货单
//            String sku_code = cell.get(4).substring(0, 6);//sku
//            String qr = UrlUtils.TruncateUrlPage(qrCode);
//            List<String> qrCodeList = Arrays.asList(qr.split("!"));
//            //版本
//            String VERSION = qrCodeList.get(0);
//            //国家
//            String SALE_COUNTRY = qrCodeList.get(2);
//            //二维码
//            String QR_CODE = qrCodeList.get(3);
//            //hash值
//            String HASH = qrCodeList.get(4);
//            QueryWrapper qrCodeQueryWrapper = new QueryWrapper();
//            qrCodeQueryWrapper.eq("qr_code", QR_CODE);
//            qrCodeQueryWrapper.eq("bead_barcode", brCode);
//            TraceMdmQrCode oneQrCode = traceMdmQrCodeService.getOne(qrCodeQueryWrapper);
//            if (Objects.isNull(oneQrCode)) {
//                TraceMdmQrCode saveTraceMdmQrCode = new TraceMdmQrCode();
//                saveTraceMdmQrCode.setBeadBarcode(brCode);
//                saveTraceMdmQrCode.setQrCode(QR_CODE);
//                saveTraceMdmQrCode.setReplacementQrCode(QR_CODE);
//                saveTraceMdmQrCode.setGyDoNumber(gy_do_number);
//                saveTraceMdmQrCode.setGroupingQrCode(grouping_qr_code);
//                saveTraceMdmQrCode.setSapMaterialNumber(sku_code);
//                saveTraceMdmQrCode.setTimestamp(String.valueOf(new Date().getTime()));
//                saveTraceMdmQrCode.setTimeZone("UTC+8");
//                saveTraceMdmQrCode.setSource(Constant.SOURCE.CDC_RDC_LINK);
//                saveTraceMdmQrCode.setSkuCode(sku_code);
//                traceMdmQrCodeService.save(saveTraceMdmQrCode);
//            }
//        }
//        return ResponseResult.seccess();
//    }

    @PostMapping(value = "/downloadSpoutTraceData")
    @ApiOperation(value = "sp转库记录信息下载导出", notes = "sp转库记录信息下载导出", produces = "application/json")
    public void downloadSpoutTraceData(@Validated @RequestBody SpoutTraceTransDTO spoutTraceTransDTO) {
        try {
            iSpoutTraceTransService.downloadSpoutTraceData(spoutTraceTransDTO);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @PostMapping(value = "/downloadMoreSpcdcData")
    @ApiOperation(value = "多仓信息下载导出", notes = "多仓信息下载导出", produces = "application/json")
    public void downloadMoreSpcdcData(@Validated @RequestBody GetSpcdcOutStaticDto getSpcdcOutStaticDto) {
        traceTransService.downloadMoreSpcdcData(getSpcdcOutStaticDto);
    }

    /**
     * 导入模板下载通用接口（通过传入模板类型区分）
     * 标签管理：1
     * QR与标签管理：2
     * 物料管理：3
     * 花纹管理：4
     * OE和RP关系：5
     * 二维码主数据：6
     * 条形码主数据：7
     * @param templateType 模板类型
     */
    @ApiOperation(value = "导入模板下载", notes = "导入模板下载", produces = "application/json")
    @PostMapping(value = "/downloadFileTemplateFile1")
    public void downloadFileTemplateFile1(@RequestParam(value = "templateType")String templateType){
        log.info("==####下载导入模板,入参templateType:{}",templateType);
        try {
            this.uploadService.downloadFileTemplateFile(templateType);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("==####下载导入模板异常，msg:{}",e.getMessage());
            ResponseResult.error();
        }
    }

    @ApiOperation(value = "标签导入模板下载", notes = "标签导入模板下载", produces = "application/json")
    @PostMapping(value = "/downloadTraceLablePatternTemplateFile")
    public void downloadTraceLablePatternTemplateFile(){
        log.info("==####下载标签导入模板！");
        try {
            this.uploadService.downloadTraceLablePatternTemplateFile();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("==####下载导入模板异常，msg:{}",e.getMessage());
            ResponseResult.error();
        }
    }

    @ApiOperation(value = "标签导入", notes = "标签导入", produces = "application/json")
    @PostMapping(value = "/uploadTraceLablePattern")
    public ResponseResult uploadTraceLablePattern(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return uploadService.uploadTraceLablePattern(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            log.info("==####标签导入异常，msg:{}",e.getMessage());
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "QR与标签导入模板下载", notes = "QR与标签导入模板下载", produces = "application/json")
    @PostMapping(value = "/downloadTraceLableQrcodeTemplateFile")
    public void downloadTraceLableQrcodeTemplateFile(){
        log.info("==####下载QR与标签导入模板！");
        try {
            this.uploadService.downloadTraceLableQrcodeTemplateFile();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("==####下载QR与标签导入模板异常，msg:{}",e.getMessage());
            ResponseResult.error();
        }
    }

    @ApiOperation(value = "QR与标签导入", notes = "QR与标签导入", produces = "application/json")
    @PostMapping(value = "/uploadTraceLableQrcode")
    public ResponseResult uploadTraceLableQrcode(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return uploadService.uploadTraceLableQrcode(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            log.info("==####QR与标签导入异常，msg:{}",e.getMessage());
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "物料导入模板下载", notes = "物料导入模板下载", produces = "application/json")
    @PostMapping(value = "/downloadTraceMdmProductTemplateFile")
    public void downloadTraceMdmProductTemplateFile(){
        log.info("==####下载物料导入模板！");
        try {
            this.uploadService.downloadTraceMdmProductTemplateFile();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("==####下载物料导入模板异常，msg:{}",e.getMessage());
            ResponseResult.error();
        }
    }

    @ApiOperation(value = "物料导入", notes = "物料导入", produces = "application/json")
    @PostMapping(value = "/uploadTraceMdmProduct")
    public ResponseResult uploadTraceMdmProduct(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return uploadService.uploadTraceMdmProduct(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            log.info("==####物料导入异常，msg:{}",e.getMessage());
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "花纹导入模板下载", notes = "花纹导入模板下载", produces = "application/json")
    @PostMapping(value = "/downloadTraceMdmSeriesTemplateFile")
    public void downloadTraceMdmSeriesTemplateFile(){
        log.info("==####下载花纹导入模板！");
        try {
            this.uploadService.downloadTraceMdmSeriesTemplateFile();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("==####下载花纹导入模板异常，msg:{}",e.getMessage());
            ResponseResult.error();
        }
    }

    @ApiOperation(value = "花纹导入", notes = "花纹导入", produces = "application/json")
    @PostMapping(value = "/uploadTraceMdmSeries")
    public ResponseResult uploadTraceMdmSeries(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return uploadService.uploadTraceMdmSeries(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            log.info("==####花纹导入异常，msg:{}",e.getMessage());
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "OE和RP关系导入模板下载", notes = "OE和RP关系导入模板下载", produces = "application/json")
    @PostMapping(value = "/downloadTraceProdMaterialOevsrpTemplateFile")
    public void downloadTraceProdMaterialOevsrpTemplateFile(){
        log.info("==####下载OE和RP关系导入模板！");
        try {
            this.uploadService.downloadTraceProdMaterialOevsrpTemplateFile();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("==####下载OE和RP关系导入模板异常，msg:{}",e.getMessage());
            ResponseResult.error();
        }
    }

    @ApiOperation(value = "OE和RP关系导入", notes = "OE和RP关系导入", produces = "application/json")
    @PostMapping(value = "/uploadTraceProdMaterialOevsrp")
    public ResponseResult uploadTraceProdMaterialOevsrp(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return uploadService.uploadTraceProdMaterialOevsrp(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            log.info("==####OE和RP关系导入异常，msg:{}",e.getMessage());
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "二维码主数据导入模板下载", notes = "二维码主数据导入模板下载", produces = "application/json")
    @PostMapping(value = "/downloadTraceMdmQrCodeHashTemplateFile")
    public void downloadTraceMdmQrCodeHashTemplateFile(){
        log.info("==####下载二维码主数据导入模板！");
        try {
            this.uploadService.downloadTraceMdmQrCodeHashTemplateFile();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("==####下载二维码主数据导入模板异常，msg:{}",e.getMessage());
            ResponseResult.error();
        }
    }

    @ApiOperation(value = "二维码主数据导入", notes = "二维码主数据导入", produces = "application/json")
    @PostMapping(value = "/uploadTraceMdmQrCodeHash")
    public ResponseResult uploadTraceMdmQrCodeHash(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return uploadService.uploadTraceMdmQrCodeHash(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            log.info("==####二维码主数据导入，msg:{}",e.getMessage());
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "条形码主数据导入模板下载", notes = "条形码主数据导入模板下载", produces = "application/json")
    @PostMapping(value = "/downloadTraceProdMaterialTemplateFile")
    public void downloadTraceProdMaterialTemplateFile(){
        log.info("==####条形码主数据导入模板！");
        try {
            this.uploadService.downloadTraceProdMaterialTemplateFile();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("==####条形码主数据导入模板异常，msg:{}",e.getMessage());
            ResponseResult.error();
        }
    }

    @ApiOperation(value = "条形码主数据导入", notes = "条形码主数据导入", produces = "application/json")
    @PostMapping(value = "/uploadTraceProdMaterial")
    public ResponseResult uploadTraceProdMaterial(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return uploadService.uploadTraceProdMaterial(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            log.info("==####条形码主数据导入，msg:{}",e.getMessage());
            return ResponseResult.error();
        }
    }


}
