package com.winchannel.traceability.business.service.impl;


import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.business.enums.TpMasterDataSyncTypeEnum;
import com.winchannel.traceability.business.feign.FileService;
import com.winchannel.traceability.business.mapper.SpeGyTraceSftpAnalysisLogDetailMapper;
import com.winchannel.traceability.business.mapper.SpeGyTraceSftpAnalysisLogMapper;
import com.winchannel.traceability.business.mapper.TraceMdmProductMapper;
import com.winchannel.traceability.business.mapper.TraceProdMaterialMapper;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.*;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.file.dto.UploadFileBatchDto;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceProdMaterialListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.*;
import com.winchannel.traceability.commons.domain.upload.dto.TraceProdMaterialImportDto;
import com.winchannel.traceability.commons.domain.upload.vo.ErrorDataExport;
import com.winchannel.traceability.commons.domain.upload.vo.TraceProdMaterialTemplateExport;
import com.winchannel.traceability.commons.domain.upload.vo.UploadErrorVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;


/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/6/179:26
 */
@Service
@Slf4j
public class TraceProdMaterialServiceImpl extends ServiceImpl<TraceProdMaterialMapper, TraceProdMaterial> implements TraceProdMaterialService {

    @Autowired
    TraceMdmProductService traceMdmProductService;

    @Resource
    TraceProdMaterialMapper traceProdMaterialMapper;

    @Resource
    FileSystemService fileSystemService;

    @Resource
    FileService fileService;

    @Resource
    TraceMdmProductMapper traceMdmProductMapper;

    @Resource
    TraceProdMaterialOeVsRpService traceProdMaterialOeVsRpService;

    //四位数字
    public static final String NUMBER_PATTERN="^\\d{4}$";

    @Value("${barCodeBackPath}")
    private String barCodeBackPath;

    @Value("${traceMdmImportFileLogPath}")
    private String traceMdmImportFileLogPath;

    @Resource
    private TraceMdmImportFileLogService traceMdmImportFileLogService;
    @Autowired
    private SpeGyTraceSftpAnalysisLogMapper sftpAnalysisLogMapper;
    @Autowired
    private SpeGyTraceSftpAnalysisLogDetailMapper sftpAnalysisLogDetailMapper;

    @Override
    public ResponseResult saveTraceProdMaterialForCSV(List<Map<String, Object>> list) {

        ExecutorService fixedThreadPool = null;
        try {
            List<TraceProdMaterial> listMaterial = new ArrayList<TraceProdMaterial>();

            fixedThreadPool = Executors.newFixedThreadPool(1);
            Set<String> set = new HashSet<String>();

            fixedThreadPool.execute(new Runnable() {
                @Override
                public void run() {
                    if (list != null) {
                        for (Map<String, Object> m : list) {
                            String tireSerialNo = m.get("tireSerialNo").toString();
                            String materialNo = m.get("materialNo").toString();
                            String productionWeek = m.get("productionWeek").toString();
                            TraceProdMaterial traceProdMaterial = new TraceProdMaterial();
                            traceProdMaterial.setMaterialNo(materialNo);
                            traceProdMaterial.setProductionWeek(productionWeek);
                            traceProdMaterial.setTireSerialNo(tireSerialNo);
                            listMaterial.add(traceProdMaterial);
                            baseMapper.insert(traceProdMaterial);
                            set.add(materialNo);
                        }
                    }
                    for (String s : set) {
                        QueryWrapper<TraceMdmProduct> queryWrapper = new QueryWrapper();
                        queryWrapper.eq("ext_code", s);
                        TraceMdmProduct traceMdmProductOne = traceMdmProductService.getOne(queryWrapper);

                        if (traceMdmProductOne == null) {
                            TraceMdmProduct traceMdmProduct = new TraceMdmProduct();
                            traceMdmProduct.setProdCode(s);
                            traceMdmProduct.setExtCode(s);
                            traceMdmProduct.setState(Constant.USER_STATUS.EFFECT);
                            traceMdmProductService.save(traceMdmProduct);
                        }
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error("保存失败");
        }finally {
            fixedThreadPool.shutdown();
        }

        return ResponseResult.seccess();
    }

    @Override
    public ResponseResult selectTraceProdMaterialByBrCode(String brCode) {
        long startTime = System.currentTimeMillis();
        QueryWrapper qwByBrCode = new QueryWrapper();
        qwByBrCode.eq("tire_serial_no", brCode);
        List<TraceProdMaterial> list = this.baseMapper.selectList(qwByBrCode);
        log.info("TraceProdMaterialServiceImpl-selectTraceProdMaterialByBrCode 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (list.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
        }
        List<TraceProdMaterial> list_ = list.stream().sorted(Comparator.comparing(TraceProdMaterial::getId).reversed()).collect(Collectors.toList());
        TraceProdMaterial traceProdMaterial = list_.get(0);
        QueryWrapper OeVsRpQueryWrapper = new QueryWrapper();
        //用brCode的主数据sku去查oeVsRp确定是否降级
        OeVsRpQueryWrapper.eq("sap_oe_code", traceProdMaterial.getMaterialNo());
        List<TraceProdMaterialOevsrp> oeVsRpList = this.traceProdMaterialOeVsRpService.list(OeVsRpQueryWrapper);
        if(oeVsRpList.isEmpty()){
            log.info("TraceProdMaterialServiceImpl-selectTraceProdMaterialByBrCode oeVsRpList is  null traceProdMaterial:"+traceProdMaterial);
            return new ResponseResult(traceProdMaterial);
        }
        log.info("TraceProdMaterialServiceImpl-selectTraceProdMaterialByBrCode oeVsRpList is not null:"+oeVsRpList);
        //通过ID倒序取最新的
        List<TraceProdMaterialOevsrp> orVsRpBean = oeVsRpList.stream().sorted(Comparator.comparing(TraceProdMaterialOevsrp::getId).reversed()).collect(Collectors.toList());
        TraceProdMaterialOevsrp traceProdMaterialOevsrp = orVsRpBean.get(0);
        //替换brCode主数据的sku
        traceProdMaterial.setMaterialNo(traceProdMaterialOevsrp.getRpCode());
        log.info("TraceProdMaterialServiceImpl-selectTraceProdMaterialByBrCode oeVsRpList is not null traceProdMaterial:"+traceProdMaterial);
        return new ResponseResult(traceProdMaterial);

    }

    @Override
    public ResponseResult selectTraceProdMaterialByBrCodeList(List<String> brCode) {
        long startTime = System.currentTimeMillis();
        QueryWrapper qwByBrCode = new QueryWrapper();
        qwByBrCode.in("tire_serial_no", brCode);
        List<TraceProdMaterial> traceProdMaterialList = this.baseMapper.selectList(qwByBrCode);
        log.info("TraceProdMaterialServiceImpl-selectTraceProdMaterialByBrCode 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (traceProdMaterialList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
        }
        //根据ID排序并且去重安把ID最大的拿出来
        List<TraceProdMaterial> tpMaterial = traceProdMaterialList.stream().sorted(Comparator.comparing(TraceProdMaterial::getId).reversed()).filter(distinctByField(item -> item.getTireSerialNo())).collect(Collectors.toList());
        //转换所有的sku去查询降级
        List<String> materialNoList = tpMaterial.stream().map(TraceProdMaterial::getMaterialNo).collect(Collectors.toList());
        //用brCode的主数据sku去查oeVsRp确定是否降级
        QueryWrapper OeVsRpQueryWrapper = new QueryWrapper();
        OeVsRpQueryWrapper.in("sap_oe_code", materialNoList);
        List<TraceProdMaterialOevsrp> oeVsRpList = this.traceProdMaterialOeVsRpService.list(OeVsRpQueryWrapper);
        if (oeVsRpList.isEmpty()) {
            log.info("TTraceProdMaterialServiceImpl-selectTraceProdMaterialByBrCodeList oeVsRpList is  null tpMaterial:" + tpMaterial);
            return new ResponseResult(tpMaterial);
        }
        log.info("TraceProdMaterialServiceImpl-selectTraceProdMaterialByBrCodeList oeVsRpList is not null oeVsRpList:" + oeVsRpList);
        //查询的oeVsRp数据根据ID倒序并去重
        List<TraceProdMaterialOevsrp> oeVsRpList_ = oeVsRpList.stream().sorted(Comparator.comparing(TraceProdMaterialOevsrp::getId).reversed()).filter(distinctByField(item -> item.getSapOeCode())).collect(Collectors.toList());
        log.info("TraceProdMaterialServiceImpl-selectTraceProdMaterialByBrCodeList oeVsRpList is not null oeVsRpList_:" + oeVsRpList_);
        //循环主数据的brCode和orVsRp对比把降级的sku拿出来
        for (int i = 0; i < tpMaterial.size(); i++) {
            TraceProdMaterial traceProdMaterial = tpMaterial.get(i);
            for (int j = 0; j < oeVsRpList_.size(); j++) {
                TraceProdMaterialOevsrp traceProdMaterialOevsrp = oeVsRpList_.get(j);
                if (traceProdMaterial.getMaterialNo().equals(traceProdMaterialOevsrp.getSapOeCode())) {
                    traceProdMaterial.setMaterialNo(traceProdMaterialOevsrp.getRpCode());
                }
            }
        }
        log.info("TraceProdMaterialServiceImpl-selectTraceProdMaterialByBrCodeList oeVsRpList is not null tpMaterial:" + tpMaterial);
        return new ResponseResult(tpMaterial);

    }

    /**
     * 根据对象中某个属性去重
     * @param fieldExtractor
     * @param <T>
     * @return
     */
    static <T> Predicate<T> distinctByField(Function<? super T, ?> fieldExtractor) {
        Map<Object, Boolean> map = new HashMap<>();
        return t -> map.putIfAbsent(fieldExtractor.apply(t), Boolean.TRUE) == null;
    }

    @Override
    @CacheEvict(value = "traceProdMaterialList")
    public void sysnProdMaterial(UploadFileBatchDto uploadFileBatchDto) {
        ResponseResult responseResult = fileService.downloadFileList(uploadFileBatchDto);
        List<String> filePathList = (List<String>) responseResult.getData();
        log.info("!!!!######filePathList=" + filePathList.toString());
        List<TraceProdMaterial> traceProdMaterialList = new ArrayList<>();
        java.io.File file = null;
        if (filePathList != null && filePathList.size() > 0) {
            for (String filePath : filePathList) {
                file = new File(filePath);
                traceProdMaterialList = TxtUtil.dataTransmission(file);
            }
            int batchSize = 200;
            int total = traceProdMaterialList.size();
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
                    List<TraceProdMaterial> traceProdMaterials = traceProdMaterialList.subList(start, end);
                    traceProdMaterialMapper.insertBatch(traceProdMaterials);

                }
                file.delete();
            }

    }

    @Override
    @CacheEvict(value = "traceProdMaterialList")
    public void sysnProdMaterialFile(UploadFileBatchDto uploadFileBatchDto) throws Exception {
        List<TraceProdMaterial> traceProdMaterialList = new ArrayList<>();
        List<File> files = fileSystemService.downloadFileList(uploadFileBatchDto.getFolderPath(), uploadFileBatchDto.getSuffix(),uploadFileBatchDto.isDeleted() );
        if (files != null && files.size() > 0) {
            for (File file : files) {
                traceProdMaterialList = TxtUtil.dataTransmission(file);
                String name = file.getName();
                fileSystemService.uploadFile((getBarCodeBackPath()+name).trim(), file);

                //TODO 新增SFTP解析日志保存
                SpeGyTraceSftpAnalysisLog sftpAnalysisLog = new SpeGyTraceSftpAnalysisLog();
                sftpAnalysisLog.setId(JsonUtil.getUUID());
                sftpAnalysisLog.setFileName(name);
                sftpAnalysisLog.setAnalysisFileType(TpMasterDataSyncTypeEnum.SYNC_SFTP_BARCODE_SOURCE_2.getText());
                sftpAnalysisLog.setCreatedTime(new Date());
                sftpAnalysisLog.setUpdatedTime(new Date());
                //保存解析日志记录
                sftpAnalysisLogMapper.insertOne(sftpAnalysisLog);
                List<SpeGyTraceSftpAnalysisLogDetail> sftpAnalysisLogDetailList = new ArrayList<>();
                //解析总条数
                int analysisTotalCount = traceProdMaterialList.size();
                //解析失败条数
                int failAnalysisCount = 0;
                //解析成功条数
                int successAnalysisCount = 0;

                //TODO 条形码主数据自动去重
                Set<TraceProdMaterial> prodMaterialSet = new HashSet<>();
                if(!CollectionUtils.isEmpty(traceProdMaterialList)){
                    for(TraceProdMaterial traceProdMaterial : traceProdMaterialList){
                        try{
                            QueryWrapper<TraceProdMaterial> qwMaterial = new QueryWrapper<>();
                            qwMaterial.eq("tire_serial_no",traceProdMaterial.getTireSerialNo());
                            qwMaterial.eq("material_no",traceProdMaterial.getMaterialNo());
                            List<TraceProdMaterial> prodMaterialList = traceProdMaterialMapper.selectList(qwMaterial);
                            if(CollectionUtils.isEmpty(prodMaterialList)){
                                prodMaterialSet.add(traceProdMaterial);
                                successAnalysisCount += 1;
                            }
                        }catch (Exception e){
                            //解析失败条数累加
                            failAnalysisCount += 1;
                            sftpAnalysisLog.setIsExistErrorData("1");
                            //汇总解析失败明细
                            SpeGyTraceSftpAnalysisLogDetail sftpAnalysisLogDetail = new SpeGyTraceSftpAnalysisLogDetail();
                            sftpAnalysisLogDetail.setSftpAnalysisId(sftpAnalysisLog.getId());
                            sftpAnalysisLogDetail.setRowNum(failAnalysisCount);
                            sftpAnalysisLogDetail.setCreatedTime(new Date());
                            sftpAnalysisLogDetail.setAnalysisRecordInfo(JsonUtil.toJSONString(traceProdMaterial));
                            sftpAnalysisLogDetailList.add(sftpAnalysisLogDetail);
                        }

                    }
                }

                if(CollectionUtils.isEmpty(prodMaterialSet)){
                    //更新SFTP解析日志
                    sftpAnalysisLog.setUpdatedTime(new Date());
                    sftpAnalysisLog.setTotalAnalysisCount(analysisTotalCount);
                    sftpAnalysisLog.setFailAnalysisCount(failAnalysisCount);
                    sftpAnalysisLog.setSuccessAnalysisCount(successAnalysisCount);
                    sftpAnalysisLogMapper.updateSftpAnalysisLogById(sftpAnalysisLog);

                    //解析失败明细保存
                    if(!CollectionUtils.isEmpty(sftpAnalysisLogDetailList)){
                        sftpAnalysisLogDetailMapper.insertBatch(sftpAnalysisLogDetailList);
                    }
                    return;
                }else{
                    traceProdMaterialList = new ArrayList<>(prodMaterialSet);
                    //更新SFTP解析日志
                    sftpAnalysisLog.setUpdatedTime(new Date());
                    sftpAnalysisLog.setTotalAnalysisCount(analysisTotalCount);
                    sftpAnalysisLog.setFailAnalysisCount(failAnalysisCount);
                    sftpAnalysisLog.setSuccessAnalysisCount(successAnalysisCount);
                    sftpAnalysisLogMapper.updateSftpAnalysisLogById(sftpAnalysisLog);

                    //解析失败明细保存
                    if(!CollectionUtils.isEmpty(sftpAnalysisLogDetailList)){
                        sftpAnalysisLogDetailMapper.insertBatch(sftpAnalysisLogDetailList);
                    }
                }

                int batchSize = 200;
                int total = traceProdMaterialList.size();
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
                        List<TraceProdMaterial> traceProdMaterials = traceProdMaterialList.subList(start, end);
                        for (TraceProdMaterial traceProdMaterial : traceProdMaterials) {
                            traceProdMaterial.setCreatedTime(new Date());
                            traceProdMaterial.setSource(2);
                        }

                        traceProdMaterialMapper.insertBatch(traceProdMaterials);
                    }
                }
            }


    }

    @Override
    @CacheEvict(value = "traceProdMaterialList")
    public void testFile(MultipartFile multipartFile) throws Exception {
        File file = FileUtil.multipartFileToFile(multipartFile);
        List<TraceProdMaterial> traceProdMaterialList = TxtUtil.dataTransmission(file);
        int batchSize = 200;
        int total = traceProdMaterialList.size();
        int page = total / batchSize;
        if (total % batchSize != 0) {
            page += 1;
        }
            log.info("____________________+=======================同步开始");
            for (int i = 0; i < page; i++) {
                int start = i * batchSize;
                int end = (i + 1) * batchSize;
                if (end > total) {
                    end = total;
                }
                List<TraceProdMaterial> traceProdMaterials = traceProdMaterialList.subList(start, end);
                for (TraceProdMaterial traceProdMaterial : traceProdMaterials) {
                    traceProdMaterial.setCreatedTime(new Date());
                    traceProdMaterial.setSource(2);
                }
                traceProdMaterialMapper.insertBatch(traceProdMaterials);
            }
//            log.info("____________________+=======================同步开始");
//        for (TraceProdMaterial traceProdMaterial : traceProdMaterialList) {
//            traceProdMaterial.setCreatedTime(new Date());
//            traceProdMaterial.setSource(2);
//            traceProdMaterialMapper.insert(traceProdMaterial);
//        }
            log.info("____________________+=======================同步结束");

    }


    @Override
    public void saveProdectData() {

        List<TraceProdMaterial> traceProdMaterials = baseMapper.selectMaterialNo();
        for (TraceProdMaterial traceProdMaterial : traceProdMaterials) {
            QueryWrapper<TraceMdmProduct> qwByBrCode = new QueryWrapper();
            qwByBrCode.in("prod_code", traceProdMaterial.getMaterialNo());
            List<TraceMdmProduct> list = traceMdmProductService.list(qwByBrCode);
            if(list.size()==0){
                TraceMdmProduct product=new TraceMdmProduct();
                product.setProdCode(traceProdMaterial.getMaterialNo());
                product.setExtCode(traceProdMaterial.getMaterialNo());
                product.setProdName("暂无");
                product.setIsDeleted(0);
                product.setVersion(0);
                traceMdmProductService.save(product);
            }
        }

    }

    @Override
    @Cacheable(value = "traceProdMaterialList")
    public ResponseResult traceProdMaterialListPage(TraceProdMaterialListPageDto traceProdMaterialListPageDto) {
        Integer pageNum = traceProdMaterialListPageDto.getPageNum() == null ? 1 : traceProdMaterialListPageDto.getPageNum();
        Integer pageSize = traceProdMaterialListPageDto.getPageSize() == null ? 20 : traceProdMaterialListPageDto.getPageSize();
        Page<TraceProdMaterial> page = new Page<>(pageNum, pageSize);
        QueryWrapper<TraceProdMaterial> traceProdMaterialQueryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(traceProdMaterialListPageDto.getBrCode())) {
            traceProdMaterialQueryWrapper.eq("tire_serial_no",traceProdMaterialListPageDto.getBrCode());
        }
        if (StringUtils.isNotBlank(traceProdMaterialListPageDto.getMaterialNo())) {
            traceProdMaterialQueryWrapper.eq("material_no",traceProdMaterialListPageDto.getMaterialNo());
        }
        //四千万数据共用时大概在15秒左右
        long start = System.currentTimeMillis();
        traceProdMaterialQueryWrapper.eq("is_deleted",Constant.IS_DELETED.NOT_DELETED);//自定义sql需要加删除字段值
        Integer totalCount = this.traceProdMaterialMapper.selectALLCount(traceProdMaterialQueryWrapper);
        long end = System.currentTimeMillis();
        log.info("查询条形码数量所用时间为:{}",end-start);
        //Page<TraceProdMaterial> traceProdMaterialPage = this.baseMapper.selectPage(page, traceProdMaterial);
        //Integer totalCount = this.baseMapper.selectCount(traceProdMaterial);
        traceProdMaterialQueryWrapper.orderByDesc("id");
        long finalTime = System.currentTimeMillis();
        log.info("查询条形码数据所用时间为:{}",finalTime-end);
        int offset = (pageNum - 1) * pageSize;
        traceProdMaterialQueryWrapper.last("offset "+offset+" ROWS FETCH NEXT "+pageSize+" ROWS ONLY;");
        List<TraceProdMaterial> traceProdMaterialList = traceProdMaterialMapper.selectListByWrapper(traceProdMaterialQueryWrapper);

        //组装分页对象
        page.setRecords(traceProdMaterialList);
        page.setTotal(totalCount);
        return ResponseResult.seccess(page);
    }

    @Override
    public List<TraceProdMaterial> syncProdMaterialBySftp(List<Map<String, Object>> list,String fileName) {
        List<TraceProdMaterial> traceProdMaterialList = new ArrayList<>();
        if (list != null) {
            //TODO 新增SFTP解析日志保存-条形码主数据
            SpeGyTraceSftpAnalysisLog sftpAnalysisLog = new SpeGyTraceSftpAnalysisLog();
            sftpAnalysisLog.setId(JsonUtil.getUUID());
            sftpAnalysisLog.setFileName(fileName);
            sftpAnalysisLog.setAnalysisFileType(TpMasterDataSyncTypeEnum.SYNC_SFTP_BARCODE_SOURCE_1.getText());
            sftpAnalysisLog.setCreatedTime(new Date());
            sftpAnalysisLog.setUpdatedTime(new Date());
            //保存解析日志记录
            sftpAnalysisLogMapper.insertOne(sftpAnalysisLog);
            List<SpeGyTraceSftpAnalysisLogDetail> sftpAnalysisLogDetailList = new ArrayList<>();
            //解析总条数
            int analysisTotalCount = list.size();
            //解析失败条数
            int failAnalysisCount = 0;
            //解析成功条数
            int successAnalysisCount = 0;

            //TODO 新增SFTP解析日志保存-产品物流主数据
            SpeGyTraceSftpAnalysisLog sftpAnalysisProductLog = new SpeGyTraceSftpAnalysisLog();
            sftpAnalysisProductLog.setId(JsonUtil.getUUID());
            sftpAnalysisProductLog.setFileName(fileName);
            sftpAnalysisProductLog.setAnalysisFileType(TpMasterDataSyncTypeEnum.SYNC_SFTP_MDM_PRODUCT.getText());
            sftpAnalysisProductLog.setCreatedTime(new Date());
            sftpAnalysisProductLog.setUpdatedTime(new Date());
            //保存解析日志记录
            sftpAnalysisLogMapper.insertOne(sftpAnalysisProductLog);
            List<SpeGyTraceSftpAnalysisLogDetail> sftpAnalysisProductLogDetailList = new ArrayList<>();
            //解析总条数
            int analysisProductTotalCount = list.size();
            //解析失败条数
            int failAnalysisProductCount = 0;
            //解析成功条数
            int successAnalysisProductCount = 0;

            for (Map<String, Object> m : list) {
                String created = ObjectUtil.toString(m.get("createdTime"));
                String materialNo = ObjectUtil.toString(m.get("materialNo"));
                String batch = ObjectUtil.toString(m.get("batch"));
                String prodName = ObjectUtil.toString(m.get("prodName"));
                String tireSerialNo = ObjectUtil.toString(m.get("tireSerialNo"));
                String productionWeek = ObjectUtil.toString(m.get("productionWeek"));

                //条形码主数据存储
                try{
//                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
//                            Date createdTime = sdf.parse(created);

                    //TODO 条形码主数据新增去重
                    QueryWrapper<TraceProdMaterial> qwMaterial = new QueryWrapper<>();
                    qwMaterial.eq("tire_serial_no",tireSerialNo);
                    qwMaterial.eq("material_no",materialNo);
                    List<TraceProdMaterial> prodMaterialList = traceProdMaterialMapper.selectList(qwMaterial);
                    if(CollectionUtils.isEmpty(prodMaterialList)){
                        TraceProdMaterial traceProdMaterial = new TraceProdMaterial();
                        traceProdMaterial.setTireSerialNo(tireSerialNo);
                        traceProdMaterial.setMaterialNo(materialNo);
                        traceProdMaterial.setProductionWeek(productionWeek);
                        traceProdMaterial.setCreatedTime(new Date());
                        traceProdMaterial.setSource(1);
                        traceProdMaterialMapper.insert(traceProdMaterial);
                        traceProdMaterialList.add(traceProdMaterial);
                        successAnalysisCount += 1;
                    }else{
                        log.info("==####syncProdMaterialBySftp-条形码主数据同步，tire_serial_no：{}，material_no：{}已存在，直接过滤不处理！",tireSerialNo,materialNo);
                    }

                }catch (Exception e){
                    log.error("==####syncProdMaterialBySftp-条形码主数据同步，处理异常，msg：{},{}",e.getMessage(),e);
                    //解析失败条数累加
                    failAnalysisCount += 1;
                    sftpAnalysisLog.setIsExistErrorData("1");
                    //汇总解析失败明细
                    SpeGyTraceSftpAnalysisLogDetail sftpAnalysisLogDetail = new SpeGyTraceSftpAnalysisLogDetail();
                    sftpAnalysisLogDetail.setSftpAnalysisId(sftpAnalysisLog.getId());
                    sftpAnalysisLogDetail.setRowNum(failAnalysisCount);
                    sftpAnalysisLogDetail.setCreatedTime(new Date());
                    sftpAnalysisLogDetail.setAnalysisRecordInfo(JsonUtil.toJSONString(m));
                    sftpAnalysisLogDetailList.add(sftpAnalysisLogDetail);
                }

                //产品物料主数据存储
                try{
                    QueryWrapper<TraceMdmProduct> qw = new QueryWrapper<>();
                    qw.eq("prod_code",materialNo);
                    List<TraceMdmProduct> traceMdmProductList = traceMdmProductMapper.selectList(qw);
                    if (CollectionUtils.isEmpty(traceMdmProductList)){
                        TraceMdmProduct mdmProduct = new TraceMdmProduct();
                        mdmProduct.setProdCode(materialNo);
                        mdmProduct.setProdName(prodName);
                        //EXT编码
                        mdmProduct.setExtCode(materialNo);
                        //创建时间
                        mdmProduct.setCreatedTime(new Date());
                        //状态
                        mdmProduct.setState(1);
                        mdmProduct.setIsDeleted(0);
                        mdmProduct.setVersion(0);
                        traceMdmProductMapper.insert(mdmProduct);
                        successAnalysisProductCount += 1;
                    }else {
                        TraceMdmProduct mdmProduct = new TraceMdmProduct();
                        mdmProduct.setProdCode(materialNo);
                        mdmProduct.setExtCode(materialNo);
                        mdmProduct.setProdName(prodName);
                        UpdateWrapper<TraceMdmProduct> uw = new UpdateWrapper<>();
                        uw.eq("prod_code",materialNo);
                        traceMdmProductMapper.update(mdmProduct,uw);
                    }
                }catch (Exception e){
                    log.error("==####syncProdMaterialBySftp-物料主数据表同步，处理异常，msg：{},{}",e.getMessage(),e);
                    //解析失败条数累加
                    failAnalysisProductCount += 1;
                    sftpAnalysisProductLog.setIsExistErrorData("1");
                    //汇总解析失败明细
                    SpeGyTraceSftpAnalysisLogDetail sftpAnalysisProductLogDetail = new SpeGyTraceSftpAnalysisLogDetail();
                    sftpAnalysisProductLogDetail.setSftpAnalysisId(sftpAnalysisProductLog.getId());
                    sftpAnalysisProductLogDetail.setRowNum(failAnalysisProductCount);
                    sftpAnalysisProductLogDetail.setCreatedTime(new Date());
                    sftpAnalysisProductLogDetail.setAnalysisRecordInfo(JsonUtil.toJSONString(m));
                    sftpAnalysisProductLogDetailList.add(sftpAnalysisProductLogDetail);
                }

            }

            //更新SFTP解析日志-条形码主数据
            sftpAnalysisLog.setUpdatedTime(new Date());
            sftpAnalysisLog.setTotalAnalysisCount(analysisTotalCount);
            sftpAnalysisLog.setFailAnalysisCount(failAnalysisCount);
            sftpAnalysisLog.setSuccessAnalysisCount(successAnalysisCount);
            sftpAnalysisLogMapper.updateSftpAnalysisLogById(sftpAnalysisLog);

            //解析失败明细保存
            if(!CollectionUtils.isEmpty(sftpAnalysisLogDetailList)){
                sftpAnalysisLogDetailMapper.insertBatch(sftpAnalysisLogDetailList);
            }

            //更新SFTP解析日志-物料产品主数据
            sftpAnalysisProductLog.setUpdatedTime(new Date());
            sftpAnalysisProductLog.setTotalAnalysisCount(analysisProductTotalCount);
            sftpAnalysisProductLog.setFailAnalysisCount(failAnalysisProductCount);
            sftpAnalysisProductLog.setSuccessAnalysisCount(successAnalysisProductCount);
            sftpAnalysisLogMapper.updateSftpAnalysisLogById(sftpAnalysisProductLog);

            //解析失败明细保存
            if(!CollectionUtils.isEmpty(sftpAnalysisProductLogDetailList)){
                sftpAnalysisLogDetailMapper.insertBatch(sftpAnalysisProductLogDetailList);
            }

        }
        return traceProdMaterialList;
    }

    public String getBarCodeBackPath(){
        Date date = new Date();
        SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat cf = new SimpleDateFormat("yyyy-MM");
        String mf = sf.format(date);
        String s = cf.format(date);
//        String pathName = barCodeBackPath+ "/" + s + "/"+ mf + "/"  ;
        //TODO 主数据备份目录同意调整为 /path/yyyy-MM
        String pathName = barCodeBackPath + s + "/";
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }

    @Override
    public ResponseResult importProdMateriaFile(MultipartFile multipartFile) throws Exception {
        log.info("导入条形码数据传入的参数为：{}",multipartFile);
        //获取用户名
        String userName = null;
        try {
            userName = UserUtil.getUserData().getUser().getName();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        //文件校验
        String originalFilename = multipartFile.getOriginalFilename();
        List<String> fileTypeList = Arrays.asList("xlsx", "csv","xls");
        String fileType = originalFilename.substring(originalFilename.lastIndexOf(".")+1);
        if(!fileTypeList.contains(fileType)){
            return  ResponseResult.error("上传文件类型("+fileType+")不支持，仅支持["+fileTypeList.toString()+"]");
        }
        List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
        List<TraceProdMaterial> traceProdMaterialList = new ArrayList<>();
        List<ErrorDataExport>  checkErrorDataList = new LinkedList<>();
        //打印信息
        for (int i = 0; i < row.size(); i++) {
            List<String> cell = row.get(i);
            if(cell.size()<3){
                ErrorDataExport errorDataExport = new ErrorDataExport();
                errorDataExport.setUniqueSign(UUID.randomUUID().toString().replaceAll("-",""));
                errorDataExport.setErrorMsg("行数为["+(i+1)+"]的数据项有空值，请检查");
                checkErrorDataList.add(errorDataExport);
                continue;
            }
            String tireSerialNo = cell.get(0);// 条码编码
            String materialNo = cell.get(1);//物料编码
            String productionWeek = cell.get(2);//出厂时间
            //String source = cell.get(3); //数据来源  1：进口轮胎 2：国产轮胎
            if(org.springframework.util.StringUtils.isEmpty(tireSerialNo) ||
                    org.springframework.util.StringUtils.isEmpty(materialNo) ||
                    org.springframework.util.StringUtils.isEmpty(productionWeek)){
                if(!org.springframework.util.StringUtils.isEmpty(tireSerialNo)){
                    ErrorDataExport errorDataExport = new ErrorDataExport();
                    errorDataExport.setUniqueSign(tireSerialNo);
                    errorDataExport.setErrorMsg("行数为["+(i+1)+"]且条形编码（"+tireSerialNo+"）的数据项有空值，请检查");
                    checkErrorDataList.add(errorDataExport);
                }else{
                    ErrorDataExport errorDataExport = new ErrorDataExport();
                    errorDataExport.setUniqueSign(UUID.randomUUID().toString().replaceAll("-",""));
                    errorDataExport.setErrorMsg("改行["+(i+1)+"]的数据项有空值，请检查");
                    checkErrorDataList.add(errorDataExport);
                }
                continue;
            }
            //校验重复数据
            long count = traceProdMaterialList.stream().filter(traceProdMaterial -> StringUtils.equals(traceProdMaterial.getTireSerialNo(), tireSerialNo)).count();
            if(count >0){
                ErrorDataExport errorDataExport = new ErrorDataExport();
                errorDataExport.setUniqueSign(tireSerialNo);
                errorDataExport.setErrorMsg("条形码重复且重复的条形编码为：("+tireSerialNo+")");
                checkErrorDataList.add(errorDataExport);
                continue;
            }
            TraceProdMaterial traceProdMaterial = new TraceProdMaterial();
                traceProdMaterial.setTireSerialNo(tireSerialNo);
                traceProdMaterial.setMaterialNo(materialNo);
                traceProdMaterial.setProductionWeek(productionWeek);
            traceProdMaterialList.add(traceProdMaterial);
        }
        if(!checkErrorDataList.isEmpty()){
            //采用返回下载的方式
            String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss"));
            String fileName = "条形码错误数据统计"+"_"+dateTimeStr+".xlsx";
            try {
                AlibabaExcelUtils.MergeExportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), ErrorDataExport.class, checkErrorDataList, fileName);
            } catch (IOException e) {
                log.info("数据导出异常，{}",e.getMessage());
                e.printStackTrace();
                return ResponseResult.error("导入数据错误",checkErrorDataList);
            }
            // 上传备份文件
            File fileData = FileUtil.multipartFileToFile(multipartFile);
            //上传内容不能为空
            String serverFileName = UUID.randomUUID().toString().replaceAll("-","")+originalFilename;
            fileSystemService.uploadFile(traceMdmImportFileLogPath+serverFileName,fileData);
            //导入成功则进行保存日志记录信息
            saveImportLog(userName, originalFilename,serverFileName, traceProdMaterialList,2);
            return ResponseResult.error("导入数据错误",checkErrorDataList); // 代码仍然执行因此返回但是前端是流（该代码不做实际数据返回）
        }
        if(CollectionUtils.isEmpty(traceProdMaterialList)){
            return ResponseResult.error("导入数据不能为空");
        }
        log.info("导入条形码数据解析的数量为：{}",traceProdMaterialList);
        int batchSize = 200;
        int total = traceProdMaterialList.size();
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
            List<TraceProdMaterial> traceProdMaterials = traceProdMaterialList.subList(start, end);
            for (TraceProdMaterial traceProdMaterial : traceProdMaterials) {
                traceProdMaterial.setCreatedTime(new Date());
                traceProdMaterial.setSource(null);
            }

            traceProdMaterialMapper.insertBatch(traceProdMaterials);
        }
        // 上传备份文件
        File fileData = FileUtil.multipartFileToFile(multipartFile);
        //上传内容不能为空
        String serverFileName = UUID.randomUUID().toString().replaceAll("-","")+originalFilename;
        fileSystemService.uploadFile(traceMdmImportFileLogPath+serverFileName,fileData);
        //导入成功则进行保存日志记录信息
        saveImportLog(userName, originalFilename,serverFileName,traceProdMaterialList,1);
        return ResponseResult.seccess();
    }

    /**
     * 保存日志文件
     * @param userName
     * @param originalFilename
     * @param traceProdMaterialList
     * @param type 1：成功；2失败
     */
    private  void saveImportLog(String userName, String originalFilename,String serverFileName,  List<TraceProdMaterial> traceProdMaterialList, int type) {
        TraceMdmImportFileLog traceMdmImportFileLog = new TraceMdmImportFileLog();
        if(type ==1){
            traceMdmImportFileLog.setFileDataNum(traceProdMaterialList.size());
            traceMdmImportFileLog.setFileImportStatus(Constant.IMPORTFILE.FILE_STATUS_SUCCESS);
        }else{
            traceMdmImportFileLog.setFileDataNum(0);
            traceMdmImportFileLog.setFileImportStatus(Constant.IMPORTFILE.FILE_STATUS_FAIL);
        }
        traceMdmImportFileLog.setFileImportTime(new Date());
        traceMdmImportFileLog.setFileOrginalName(originalFilename);
        traceMdmImportFileLog.setFileServerName(serverFileName);
        traceMdmImportFileLog.setFileType(Constant.IMPORTFILE.FILE_TYPE_BRCODE);
        traceMdmImportFileLog.setCreatedBy(userName);
        traceMdmImportFileLog.setCreatedTime(new Date());
        traceMdmImportFileLog.setUpdatedBy(userName);
        traceMdmImportFileLog.setUpdatedTime(new Date());
        traceMdmImportFileLogService.save(traceMdmImportFileLog);
    }

    @Override
    public void downloadProdMaterialFileTemplateFile() {
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss"));
        String fileName = "条形码数据模板"+"_"+dateTimeStr+".xlsx";
        try {
            List<TraceProdMaterialTemplateExport> templateFileList = new ArrayList<>();
            AlibabaExcelUtils.MergeExportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceProdMaterialTemplateExport.class, templateFileList, fileName);
        } catch (IOException e) {
            log.info("数据导出异常，{}",e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 条形码主数据导入
     * @param list
     * @return
     */
    @Override
    public ResponseResult uploadTraceProdMaterial(List<TraceProdMaterialImportDto> list) {
        //错误对象赋值
        StringBuilder errorMsg = null;
        List<UploadErrorVo> errorVoList = new ArrayList<>();
        //1.遍历数据校验
        for(int i = 0;i < list.size();i++){
            TraceProdMaterialImportDto traceProdMaterialImportDto = list.get(i);
            errorMsg = new StringBuilder("异常信息：");
            UploadErrorVo uploadErrorVo = new UploadErrorVo();
            //物料编码
            String tireSerialNo = traceProdMaterialImportDto.getTireSerialNo();
            //版本
            String materialNo = traceProdMaterialImportDto.getMaterialNo();
            //出厂时间
            String productionWeek = traceProdMaterialImportDto.getProductionWeek();

            //1.1 必填空值校验
            if(StringUtils.isBlank(tireSerialNo) || StringUtils.isBlank(materialNo)
                    || StringUtils.isBlank(productionWeek)){
                errorMsg.append("上传列项有空值！");
            }

            //1.2 出厂时间 格式校验
            if(!productionWeek.matches(NUMBER_PATTERN)){
                errorMsg.append(",出厂时间[" + productionWeek + "]格式不正确，示例格式为0520");
            }

            //1.3 数据库是否存在校验
            QueryWrapper<TraceProdMaterial> qw = new QueryWrapper();
            qw.eq("tire_serial_no", tireSerialNo);
            qw.eq("material_no",materialNo);
            List<TraceProdMaterial> traceProdMaterialList = baseMapper.selectList(qw);
            if(!CollectionUtils.isEmpty(traceProdMaterialList)){
                errorMsg.append(",条形编码[" + tireSerialNo + "]-物料编码[" + materialNo + "]数据库中已存在！");
            }

            //1.4 异常信息汇总
            if(!"异常信息：".equals(errorMsg.toString())){
                uploadErrorVo.setErrorMsg(errorMsg.toString());
                uploadErrorVo.setLine("第["+(i+2)+"]行数据有误 ");
                errorVoList.add(uploadErrorVo);
                continue;
            }

            //1.5 保存数据库
            TraceProdMaterial prodMaterial = this.buildData(traceProdMaterialImportDto);
            this.baseMapper.insert(prodMaterial);
        }

        //2.异常返回
        if(!CollectionUtils.isEmpty(errorVoList)){
            return  ResponseResult.error("表格的错误信息，无法导入",errorVoList);
        }
        return ResponseResult.seccess();
    }

    @Override
    public List<TraceProdMaterial> getAllBarcode() {
        LambdaQueryWrapper<TraceProdMaterial> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TraceProdMaterial::getIsDeleted, 0);
        lqw.select(TraceProdMaterial::getTireSerialNo, TraceProdMaterial::getMaterialNo);
        return list(lqw);
    }

    @Override
    public List<TraceProdMaterial> getByBarcode(String barcode) {
        LambdaQueryWrapper<TraceProdMaterial> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TraceProdMaterial::getIsDeleted, 0);
        lqw.eq(TraceProdMaterial::getTireSerialNo, barcode);
        lqw.select(TraceProdMaterial::getTireSerialNo, TraceProdMaterial::getMaterialNo);
        return list(lqw);
    }

    /**
     * 数据构建
     * @param traceProdMaterialImportDto
     * @return
     */
    public TraceProdMaterial buildData(TraceProdMaterialImportDto traceProdMaterialImportDto) {
        TraceProdMaterial traceProdMaterial = new TraceProdMaterial();
        BeanUtil.copyProperties(traceProdMaterialImportDto,traceProdMaterial);
        //创建人(默认取"user2020202020")
        traceProdMaterial.setCreatedBy("user2020202020");
        //创建时间
        traceProdMaterial.setCreatedTime(new Date());
        traceProdMaterial.setIsDeleted(0);
        traceProdMaterial.setVersion(0);
        traceProdMaterial.setSource(4);
        return traceProdMaterial;
    }

    /*public static void main(String[] args) {
        File file = new File("E:\\报销\\PLD_TIREFLOW_PRD_45215221_20211125060010.txt");
        List<TraceProdMaterial> traceProdMaterialList = TxtUtil.dataTransmission(file);
        System.out.println(traceProdMaterialList.size());
    }*/

}
