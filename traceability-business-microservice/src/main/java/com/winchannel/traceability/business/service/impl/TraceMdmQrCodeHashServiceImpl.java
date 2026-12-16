package com.winchannel.traceability.business.service.impl;


import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.business.mapper.SpeGyTraceSyncQrcodeRecMapper;
import com.winchannel.traceability.business.mapper.TraceMdmQrCodeHashMapper;
import com.winchannel.traceability.business.service.FileSystemService;
import com.winchannel.traceability.business.service.TraceMdmImportFileLogService;
import com.winchannel.traceability.business.service.TraceMdmQrCodeHashService;
import com.winchannel.traceability.business.service.TraceMdmQrCodeService;
import com.winchannel.traceability.business.util.*;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceMdmQrCodeHashListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSyncQrcodeRec;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmImportFileLog;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCodeHash;
import com.winchannel.traceability.commons.domain.upload.dto.TraceMdmQrCodeHashDto;
import com.winchannel.traceability.commons.domain.upload.dto.TraceMdmQrCodeHashImportDto;
import com.winchannel.traceability.commons.domain.upload.vo.ErrorDataExport;
import com.winchannel.traceability.commons.domain.upload.vo.TraceQrCodeHashTemplateExport;
import com.winchannel.traceability.commons.domain.upload.vo.UploadErrorVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
@Service
@Slf4j
public class TraceMdmQrCodeHashServiceImpl extends ServiceImpl<TraceMdmQrCodeHashMapper, TraceMdmQrCodeHash> implements TraceMdmQrCodeHashService {

    @Resource
    private SpeGyTraceSyncQrcodeRecMapper speGyTraceSyncQrcodeRecMapper;
    @Resource
    private TraceMdmQrCodeHashMapper traceMdmQrCodeHashMapper;
    @Resource
    private TraceMdmQrCodeService traceMdmQrCodeService;
    @Resource
    private TraceMdmImportFileLogService traceMdmImportFileLogService;
    @Resource
    private FileSystemService fileSystemService;

    @Value("${traceMdmImportFileLogPath}")
    private String traceMdmImportFileLogPath;


    /** 单批处理条数：一次加载 + 逐条查库，5 万条约 1~2 分钟 */
    private static final int SYNC_REC_BATCH_SIZE = 50000;
    /** 单次任务最多循环批次数，防止异常时无限循环（20 批 = 100 万条） */
    private static final int SYNC_REC_MAX_ROUNDS = 20;

    @Override
    public void syncRecData() {
        int total = 0;
        for (int round = 1; round <= SYNC_REC_MAX_ROUNDS; round++) {
            int handled = syncRecDataOnce(SYNC_REC_BATCH_SIZE);
            total += handled;
            log.info("==####syncRecData 第{}批完成，本批{}条，累计{}条", round, handled, total);
            // 本批不足一批，说明差集已取完
            if (handled < SYNC_REC_BATCH_SIZE) {
                break;
            }
        }
    }

    /**
     * 处理一批待同步的二维码主数据。
     * <p>改造说明：原实现一次性拉全量差集（生产实测 87 万条），并用
     * {@code ArrayList.contains} + {@code stream().filter().count()} 做去重，
     * 复杂度 O(n²)（约 7.6×10^11 次比较），会把调度线程卡死十几小时且一条都不入库。
     * 这里改为「SQL 分批 + HashSet 去重」，复杂度降为 O(n)。</p>
     *
     * @param limit 本批最多取多少条
     * @return 本批从库里取到的条数
     */
    private int syncRecDataOnce(int limit) {
        long startTime = System.currentTimeMillis();
        List<SpeGyTraceSyncQrcodeRec> speGyTraceSyncQrcodeRecList_ = speGyTraceSyncQrcodeRecMapper.queryRecData(limit);
        log.info("=========================time=" + (System.currentTimeMillis() - startTime) + ", size=" + speGyTraceSyncQrcodeRecList_.size());
        if (CollectionUtils.isEmpty(speGyTraceSyncQrcodeRecList_)) {
            return 0;
        }
        List<SpeGyTraceSyncQrcodeRec> speGyTraceSyncQrcodeRecList = speGyTraceSyncQrcodeRecList_.stream().sorted(Comparator.comparing(SpeGyTraceSyncQrcodeRec::getId).reversed()).collect(Collectors.toList());
        // 去重改 HashSet（O(1)），替换原 ArrayList.contains + stream().filter().count() 的 O(n²) 写法
        Set<String> qrCodeSet = new HashSet<>(Math.max(16, speGyTraceSyncQrcodeRecList.size() * 2));
        List<TraceMdmQrCodeHash> traceMdmQrCodeHashList = new ArrayList<>();
        for (SpeGyTraceSyncQrcodeRec speGyTraceSyncQrcodeRec : speGyTraceSyncQrcodeRecList) {

            //同一批二维码主数据重复的直接去重
            if (!qrCodeSet.add(speGyTraceSyncQrcodeRec.getQrcode())) {
                continue;
            }

            TraceMdmQrCodeHash traceMdmQrCodeHash = new TraceMdmQrCodeHash();
            traceMdmQrCodeHash.setVersion(speGyTraceSyncQrcodeRec.getVersion());
            traceMdmQrCodeHash.setSaleCountry(speGyTraceSyncQrcodeRec.getSale_country());
            traceMdmQrCodeHash.setQrCode(speGyTraceSyncQrcodeRec.getQrcode());
            traceMdmQrCodeHash.setHash(speGyTraceSyncQrcodeRec.getHash());
            traceMdmQrCodeHash.setCreatedTime(new Date());
            traceMdmQrCodeHash.setUpdatedTime(new Date());
            List<TraceMdmQrCodeHash> mdmQrCodeHashes = traceMdmQrCodeHashMapper.getByQrCode(speGyTraceSyncQrcodeRec.getQrcode());

            if (CollectionUtils.isEmpty(mdmQrCodeHashes)) {
                traceMdmQrCodeHashList.add(traceMdmQrCodeHash);
            } else {
                TraceMdmQrCodeHash traceMdmQrCodeHash1 = mdmQrCodeHashes.get(0);
                // 用 StringUtils.equals 避免 HASH/VERSION 为 null 时 NPE
                if (!StringUtils.equals(traceMdmQrCodeHash1.getHash(), traceMdmQrCodeHash.getHash())
                        || !StringUtils.equals(traceMdmQrCodeHash1.getVersion(), traceMdmQrCodeHash.getVersion())) {
                    traceMdmQrCodeHash1.setHash(traceMdmQrCodeHash.getHash());
                    traceMdmQrCodeHash1.setVersion(traceMdmQrCodeHash.getVersion());
                    traceMdmQrCodeHash1.setUpdatedTime(new Date());
                    traceMdmQrCodeHashMapper.updateById(traceMdmQrCodeHash1);
                }
            }
        }
        int batchSize = 100;
        int total = traceMdmQrCodeHashList.size();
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
            List<TraceMdmQrCodeHash> traceMdmQrCodeHashes = traceMdmQrCodeHashList.subList(start, end);
            traceMdmQrCodeHashMapper.insertBatch(traceMdmQrCodeHashes);
        }
        // 原实现把 errorList 全量 JSON 化打进日志（87 万个二维码），会写出几百 MB 日志，改为只打数量
        log.info("==####断点日志-syncRecData，同步SAP二维码主数据，本批取数:{}条，待插入:{}条", speGyTraceSyncQrcodeRecList.size(), total);
        return speGyTraceSyncQrcodeRecList.size();
    }

    @Override
    public ResponseResult uploadQrCodeHash(MultipartFile multipartFile) throws IOException {
        List<String> errorList = new ArrayList();
        List<TraceMdmQrCodeHash> qrCodeHashList = new ArrayList();
        //解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<TraceMdmQrCodeHashDto> row = EasyExcel.read(inputStream)
                .head(TraceMdmQrCodeHashDto.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();
        if (row.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }
        AtomicInteger i = new AtomicInteger(2);
        row.forEach(x->{
            String qr = UrlUtils.TruncateUrlPage(x.getQrCode());
            List<String> qrCodeList = Arrays.asList(qr.split("!"));
            QueryWrapper hashQueryWrapper = new QueryWrapper();
            hashQueryWrapper.eq("qr_code", qrCodeList.get(3));
            TraceMdmQrCodeHash traceMdmQrCodeHash = this.baseMapper.selectOne(hashQueryWrapper);
            if(Objects.isNull(traceMdmQrCodeHash)){
                errorList.add("第"+i+"行数据不存在!");
            }else{
                traceMdmQrCodeHash.setSkuCode(String.valueOf(x.getSkuCode()));
                qrCodeHashList.add(traceMdmQrCodeHash);
            }
            i.getAndIncrement();
        });
        if(!errorList.isEmpty()){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2028,errorList);
        }
        qrCodeHashList.forEach(x->{
            TraceMdmQrCodeHash updateTraceMdmQrCodeHash = new TraceMdmQrCodeHash();
            QueryWrapper updateQueryWrapper = new QueryWrapper();
            updateQueryWrapper.eq("hash_id", x.getHashId());
            updateTraceMdmQrCodeHash.setSkuCode(x.getSkuCode());
            this.baseMapper.update(updateTraceMdmQrCodeHash,updateQueryWrapper);
        });
        return new ResponseResult();
    }

    @Override
    public ResponseResult traceMdmQrCodeHashListPage(TraceMdmQrCodeHashListPageDto traceMdmQrCodeHashListPageDto) {
        Integer pageNum=traceMdmQrCodeHashListPageDto.getPageNum()==null?1:traceMdmQrCodeHashListPageDto.getPageNum();
        Integer pageSize=traceMdmQrCodeHashListPageDto.getPageSize()==null?20:traceMdmQrCodeHashListPageDto.getPageSize();
        Page<TraceMdmQrCodeHash> page=new Page(pageNum,pageSize);
        QueryWrapper<TraceMdmQrCodeHash> qw = new QueryWrapper();
        if (StringUtils.isNotBlank(traceMdmQrCodeHashListPageDto.getQrCode())) {
            qw.eq("qr_code", traceMdmQrCodeHashListPageDto.getQrCode());
        }
        qw.orderByDesc("hash_id");
        Page<TraceMdmQrCodeHash> traceMdmQrCodeHashPage = this.baseMapper.selectPage(page, qw);
        return ResponseResult.seccess(traceMdmQrCodeHashPage);
    }

    @Override
    public ResponseResult importTraceMdmQrCodeFile(MultipartFile multipartFile) throws Exception {
        log.info("导入二维码主数据传入的参数为：{}",multipartFile);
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
        List<TraceMdmQrCodeHash> traceMdmQrCodeHashList = new ArrayList<>();
        List<ErrorDataExport>  checkErrorDataList = new LinkedList<>();
        // Map<String,Object> checkErrorDataList = new ConcurrentHashMap<>();
        //打印信息
        for (int i = 0; i < row.size(); i++) {

            List<String> cell = row.get(i);
            if(cell.size()<4){
                ErrorDataExport errorDataExport = new ErrorDataExport();
                //checkErrorDataList.put(UUID.randomUUID().toString().replaceAll("-",""),"行数为["+(i+1)+"]的数据项有空值，请检查");
                errorDataExport.setUniqueSign(UUID.randomUUID().toString().replaceAll("-",""));
                errorDataExport.setErrorMsg("行数为["+(i+1)+"]的数据项有空值，请检查");
                checkErrorDataList.add(errorDataExport);
                continue;
            }
            String country = cell.get(0);// 国别
            String version = cell.get(1);// 版本
            String qrCode = cell.get(2);// 二维码
            String hash = cell.get(3); // hash值
           /* String urlQrCode = cell.get(3);//fullQrcode 全量二维码数据，需进行数据切分
            List<String> qrCodeList = checkUrlQrcode(checkErrorDataList, urlQrCode);
            if (qrCodeList == null) continue;*/
            //数据库中校验
            List<TraceMdmQrCodeHash> traceMdmQrCodeHashExitList = this.baseMapper.selectList(Wrappers.<TraceMdmQrCodeHash>lambdaQuery().eq(TraceMdmQrCodeHash::getQrCode, qrCode));
            if(!CollectionUtils.isEmpty(traceMdmQrCodeHashExitList)){
                //checkErrorDataList.put(urlQrCode,"qr code在数据库中已经存在且qr code为：("+urlQrCode+")");
                ErrorDataExport errorDataExport = new ErrorDataExport();
                errorDataExport.setUniqueSign(qrCode);
                errorDataExport.setErrorMsg("qr code在数据库中已经存在且qr code为：("+qrCode+")");
                checkErrorDataList.add(errorDataExport);
                continue;
            }
            //校验重复数据
            long count = traceMdmQrCodeHashList.stream().filter(qrCodeHash -> StringUtils.equals(qrCodeHash.getQrCode(), qrCode)).count();
            if(count >0){
                // checkErrorDataList.put(urlQrCode,"qr code重复且重复的qr code为：("+qrCodeList.get(3)+")");
                ErrorDataExport errorDataExport = new ErrorDataExport();
                errorDataExport.setUniqueSign(qrCode);
                errorDataExport.setErrorMsg("qr code重复(只保留一个)且重复的qr code为：("+qrCode+")");
                checkErrorDataList.add(errorDataExport);
                continue;
            }
            TraceMdmQrCodeHash traceMdmQrCodeHash = new TraceMdmQrCodeHash();
                traceMdmQrCodeHash.setVersion(version);
                traceMdmQrCodeHash.setSaleCountry(country);
                traceMdmQrCodeHash.setQrCode(qrCode);
                traceMdmQrCodeHash.setHash(hash);
                traceMdmQrCodeHash.setCreatedTime(new Date());
                traceMdmQrCodeHash.setUpdatedTime(new Date());
            traceMdmQrCodeHashList.add(traceMdmQrCodeHash);
        }
        if(!checkErrorDataList.isEmpty()){
            //采用返回下载的方式
            String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss"));
            String fileName = "错误二维码数据统计"+"_"+dateTimeStr+".xlsx";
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
            //保存失败日志信息
            saveImportLog(userName, originalFilename,serverFileName, traceMdmQrCodeHashList,2);
            return ResponseResult.error("导入数据错误",checkErrorDataList); // 代码仍然执行因此返回但是前端是流（该代码不做实际数据返回）
        }
        if(CollectionUtils.isEmpty(traceMdmQrCodeHashList)){
            return ResponseResult.error("导入数据不能为空");
        }
        log.info("导入二维码主数据解析的数量为：{}",traceMdmQrCodeHashList.size());
        int batchSize = 200;
        int total = traceMdmQrCodeHashList.size();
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
            List<TraceMdmQrCodeHash> traceMdmQrCodeHashes = traceMdmQrCodeHashList.subList(start, end);
            for (TraceMdmQrCodeHash traceMdmQrCodeHash : traceMdmQrCodeHashList) {
                traceMdmQrCodeHash.setCreatedTime(new Date());
            }
            traceMdmQrCodeHashMapper.insertBatch(traceMdmQrCodeHashes);
        }
        // 上传备份文件
        File fileData = FileUtil.multipartFileToFile(multipartFile);
        //上传内容不能为空
        String serverFileName = UUID.randomUUID().toString().replaceAll("-","")+originalFilename;
        fileSystemService.uploadFile(traceMdmImportFileLogPath+serverFileName,fileData);
        //导入成功则进行保存日志记录信息
        saveImportLog(userName, originalFilename,serverFileName, traceMdmQrCodeHashList,1);
        return ResponseResult.seccess();
    }

    /**
     * 保存日志文件
     * @param userName
     * @param originalFilename
     * @param traceMdmQrCodeHashList
     * @param type 1：成功；2失败
     */
    private  void saveImportLog(String userName, String originalFilename, String serverFileName , List<TraceMdmQrCodeHash> traceMdmQrCodeHashList,int type) {
        TraceMdmImportFileLog traceMdmImportFileLog = new TraceMdmImportFileLog();
        if(type ==1){
            traceMdmImportFileLog.setFileDataNum(traceMdmQrCodeHashList.size());
            traceMdmImportFileLog.setFileImportStatus(Constant.IMPORTFILE.FILE_STATUS_SUCCESS);
            traceMdmImportFileLog.setFileOrginalName(originalFilename);
            traceMdmImportFileLog.setFileServerName(serverFileName);
        }else{
            traceMdmImportFileLog.setFileDataNum(0);
            traceMdmImportFileLog.setFileImportStatus(Constant.IMPORTFILE.FILE_STATUS_FAIL);
            traceMdmImportFileLog.setFileOrginalName(originalFilename);
            traceMdmImportFileLog.setFileServerName(serverFileName);
        }
        traceMdmImportFileLog.setFileImportTime(new Date());
        traceMdmImportFileLog.setFileType(Constant.IMPORTFILE.FILE_TYPE_QRCODE);
        traceMdmImportFileLog.setCreatedBy(userName);
        traceMdmImportFileLog.setCreatedTime(new Date());
        traceMdmImportFileLog.setUpdatedBy(userName);
        traceMdmImportFileLog.setUpdatedTime(new Date());
        traceMdmImportFileLogService.save(traceMdmImportFileLog);
    }

    List<String> checkUrlQrcode(List<ErrorDataExport> checkErrorDataList, String urlQrCode) {
        if (!UrlUtils.getCheckUrl(urlQrCode)) {
            ErrorDataExport errorDataExport = new ErrorDataExport();
            errorDataExport.setUniqueSign(urlQrCode);
            errorDataExport.setErrorMsg("二维码（"+urlQrCode+"）数据格式不对请检查");
            checkErrorDataList.add(errorDataExport);
            //checkErrorDataList.put(urlQrCode,"二维码（"+urlQrCode+"）数据格式不对请检查");
            return null;
        }
        String qrCode = UrlUtils.TruncateUrlPage(urlQrCode);
        //开始校验二维码
        List<String> qrCodeList = Arrays.asList(qrCode.split("!"));
        if (qrCodeList.size() < 5) {
            ErrorDataExport errorDataExport = new ErrorDataExport();
            //checkErrorDataList.put(urlQrCode,"二维码（"+urlQrCode+"）数据不对请检查");
            errorDataExport.setUniqueSign(urlQrCode);
            errorDataExport.setErrorMsg("二维码（"+urlQrCode+"）数据不对请检查");
            checkErrorDataList.add(errorDataExport);
            return null;
        }
        return qrCodeList;
    }

    @Override
    public void downloadTraceMdmQrCodeFileTemplateFile() {
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss"));
        String fileName = "二维码数据模板"+"_"+dateTimeStr+".xlsx";
        try {
            List<TraceQrCodeHashTemplateExport> templateFileList = new ArrayList<>();
            AlibabaExcelUtils.MergeExportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceQrCodeHashTemplateExport.class, templateFileList, fileName);
        } catch (IOException e) {
            log.info("数据导出异常，{}",e.getMessage());
            e.printStackTrace();
        }


    }

    /**
     * 二维码主数据导入
     * @param list
     * @return
     */
    @Override
    public ResponseResult uploadTraceMdmQrCodeHash(List<TraceMdmQrCodeHashImportDto> list) {
        //错误对象赋值
        StringBuilder errorMsg = null;
        List<UploadErrorVo> errorVoList = new ArrayList<>();
        //1.遍历数据校验
        for(int i = 0;i < list.size();i++){
            TraceMdmQrCodeHashImportDto traceMdmQrCodeHashImportDto = list.get(i);
            errorMsg = new StringBuilder("异常信息：");
            UploadErrorVo uploadErrorVo = new UploadErrorVo();
            //版本
            String version = traceMdmQrCodeHashImportDto.getVersion();
            //销售国
            String saleCountry = traceMdmQrCodeHashImportDto.getSaleCountry();
            //二维码
            String qrCode = traceMdmQrCodeHashImportDto.getQrCode();
            //hash码
            String hash = traceMdmQrCodeHashImportDto.getHash();

            //1.1 必填空值校验
            if(StringUtils.isBlank(version) || StringUtils.isBlank(saleCountry)
            || StringUtils.isBlank(qrCode) || StringUtils.isBlank(hash)){
                errorMsg.append("上传列项有空值！");
            }

            //1.2 数据库是否存在校验
            QueryWrapper<TraceMdmQrCodeHash> qw = new QueryWrapper();
            qw.eq("qr_code", qrCode);
            List<TraceMdmQrCodeHash> traceMdmQrCodeHashList = baseMapper.selectList(qw);
            if(!CollectionUtils.isEmpty(traceMdmQrCodeHashList)){
                errorMsg.append(",二维码[" + qrCode + "]数据库中已存在！");
            }

            //1.3 异常信息汇总
            if(!"异常信息：".equals(errorMsg.toString())){
                uploadErrorVo.setErrorMsg(errorMsg.toString());
                uploadErrorVo.setLine("第["+(i+2)+"]行数据有误 ");
                errorVoList.add(uploadErrorVo);
                continue;
            }

            //1.5 保存数据库
            TraceMdmQrCodeHash mdmQrCodeHash = this.buildData(traceMdmQrCodeHashImportDto);
            this.baseMapper.insert(mdmQrCodeHash);
        }

        //2.异常返回
        if(!CollectionUtils.isEmpty(errorVoList)){
            return  ResponseResult.error("表格的错误信息，无法导入",errorVoList);
        }
        return ResponseResult.seccess();
    }

    @Override
    public List<TraceMdmQrCodeHash> getByQrCode(String qrCode) {
        LambdaQueryWrapper<TraceMdmQrCodeHash> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TraceMdmQrCodeHash::getQrCode, qrCode);
        lqw.select(TraceMdmQrCodeHash::getHashId);
        return list(lqw);
    }

    /**
     * 数据构建
     * @param traceMdmQrCodeHashImportDto
     * @return
     */
    public TraceMdmQrCodeHash buildData(TraceMdmQrCodeHashImportDto traceMdmQrCodeHashImportDto) {
        TraceMdmQrCodeHash traceMdmQrCodeHash = new TraceMdmQrCodeHash();
        BeanUtil.copyProperties(traceMdmQrCodeHashImportDto,traceMdmQrCodeHash);
        //创建人(默认取"user2020202020")
        traceMdmQrCodeHash.setCreatedBy("user2020202020");
        //创建时间
        traceMdmQrCodeHash.setCreatedTime(new Date());
        return traceMdmQrCodeHash;
    }
}
