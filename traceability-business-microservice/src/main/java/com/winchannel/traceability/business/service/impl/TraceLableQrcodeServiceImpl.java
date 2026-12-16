package com.winchannel.traceability.business.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.business.enums.TpMasterDataSyncTypeEnum;
import com.winchannel.traceability.business.feign.EmailService;
import com.winchannel.traceability.business.mapper.SpeGyTraceSftpAnalysisLogDetailMapper;
import com.winchannel.traceability.business.mapper.SpeGyTraceSftpAnalysisLogMapper;
import com.winchannel.traceability.business.mapper.TraceLableQrcodeMapper;
import com.winchannel.traceability.business.service.FileSystemService;
import com.winchannel.traceability.business.service.TraceLableQrcodeService;
import com.winchannel.traceability.business.util.*;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.messages.dto.SendEmailDto;
import com.winchannel.traceability.commons.domain.traceability.dto.LableQrcodeListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSftpAnalysisLog;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSftpAnalysisLogDetail;
import com.winchannel.traceability.commons.domain.traceability.model.TraceLableQrcode;
import com.winchannel.traceability.commons.domain.upload.dto.TraceLableQrcodeDto;
import com.winchannel.traceability.commons.domain.upload.dto.TraceLableQrcodeImportDto;
import com.winchannel.traceability.commons.domain.upload.vo.TraceLableQrcodeExport;
import com.winchannel.traceability.commons.domain.upload.vo.UploadErrorVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/8/1214:19
 */
@Service
@Slf4j
public class TraceLableQrcodeServiceImpl extends ServiceImpl<TraceLableQrcodeMapper,TraceLableQrcode> implements TraceLableQrcodeService {
    @Resource
    TraceLableQrcodeMapper traceLableQrcodeMapper;
    @Resource
    FileSystemService fileSystemService;

    @Value("${mailPath}")
    private String mailPath;
    @Value("${mailBackPath}")
    private String mailBackPath;
    @Value("${lableQrcodeSftpPath}")
    private String lableQrcodeSftpPath;
    @Value("${lableQrcodeSftpBackupsPath}")
    private String lableQrcodeSftpBackupsPath;
    @Value("${emailToUserErrorData}")
    private String emailToUserErrorData;
    @Resource
    EmailService emailService;
    @Autowired
    private SpeGyTraceSftpAnalysisLogMapper sftpAnalysisLogMapper;
    @Autowired
    private SpeGyTraceSftpAnalysisLogDetailMapper sftpAnalysisLogDetailMapper;



    @Override
    public ResponseResult selectLableQrcode(LableQrcodeListPageDto lableQrcodeListPageDto) {
        Integer pageNum=lableQrcodeListPageDto.getPageNum()==null?1:lableQrcodeListPageDto.getPageNum();
        Integer pageSize=lableQrcodeListPageDto.getPageSize()==null?20:lableQrcodeListPageDto.getPageSize();
        Page<TraceLableQrcode> page=new Page(pageNum,pageSize);
        QueryWrapper<TraceLableQrcode> qw = new QueryWrapper();
        if(StringUtil.isNotEmpty(lableQrcodeListPageDto.getLableCode())){
            qw.eq("lable_code",lableQrcodeListPageDto.getLableCode());
        }
        if(StringUtil.isNotEmpty(lableQrcodeListPageDto.getQrCode())){
            qw.eq("intercept_qr_code",lableQrcodeListPageDto.getQrCode());
        }
        qw.orderByDesc("id");
        Page pageInfo = baseMapper.selectPage(page, qw);
        return ResponseResult.seccess(pageInfo);
    }

    @Override
    @Transactional
    public ResponseResult uploadQr(MultipartFile multipartFile) throws IOException {
        List<String> errorList = new ArrayList();
        List<String> qrErrorList = new ArrayList();
        //解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<TraceLableQrcodeDto> row = EasyExcel.read(inputStream)
                .head(TraceLableQrcodeDto.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();
        if (row.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }
        AtomicInteger i = new AtomicInteger(2);
        row.forEach(x -> {
            if(StringUtils.isBlank(x.getLableCode())||"待建".equals(x.getLableCode())){
                errorList.add("第"+i+"行,的标签代码存在空值或者待建!");
            }
            if(StringUtils.isBlank(x.getQrCode())){
                errorList.add("第"+i+"行,的二维码存在空值!");
            }
            i.getAndIncrement();
        });
        if(!errorList.isEmpty()){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2071,errorList);
        }
        List<String> qrList = row.stream().map(TraceLableQrcodeDto::getQrCode).collect(Collectors.toList());
        qrList.forEach(qr->{
            QueryWrapper<TraceLableQrcode> qrQueryWrapper = new QueryWrapper();
            qrQueryWrapper.eq("qr_code",qr);
            List<TraceLableQrcode> list = baseMapper.selectList(qrQueryWrapper);
            if(!CollectionUtils.isEmpty(list)) {
                qrErrorList.add(qr);
            }
        });
        if (!qrErrorList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2060,qrErrorList);
        }
        row.forEach(x->{
            List<String> qrCodeList = Arrays.asList(x.getQrCode().split("!"));
            log.debug("QrCode"+x.getQrCode());

            //保存标签数据（插入前去重）
            QueryWrapper<TraceLableQrcode> qw = new QueryWrapper();
            qw.eq("lable_code", ObjectUtil.toString(x.getLableCode()));
            qw.eq("qr_code",ObjectUtil.toString(qrCodeList.get(3)));
            List<TraceLableQrcode> list = baseMapper.selectList(qw);
            if(!CollectionUtils.isEmpty(list)) {
                log.info("==####标签数据同步,lable_code:{},qr_code:{},数据库中已存在，直接过滤！",ObjectUtil.toString(x.getLableCode()),ObjectUtil.toString(qrCodeList.get(3)));
            }else{
                TraceLableQrcode cd= new TraceLableQrcode();
                cd.setLableCode(x.getLableCode());
                cd.setQrCode(x.getQrCode());
                cd.setDescribe(x.getDescribe());
                cd.setSpeed(x.getSpeed());
                cd.setPatternCode(x.getPatternCode());
                cd.setInterceptQrCode(qrCodeList.get(3));
                baseMapper.insert(cd);
            }
        });
        return ResponseResult.seccess();
    }

    @Override
    public void downloadQr() throws IOException {
        List<TraceLableQrcodeExport> exportList = new ArrayList<>();
        String fileName = "qrcode模板.xlsx";
        AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceLableQrcodeExport.class, exportList, fileName);
    }

    @Override
    public List<TraceLableQrcode> saveTraceLableQrcodeByCSV(List<Map<String, Object>> list) {
        List<TraceLableQrcode> traceLableQrcodeList = new ArrayList<>();
        ExecutorService fixedThreadPool = null;
        try {
            fixedThreadPool = Executors.newFixedThreadPool(1);

            fixedThreadPool.execute(new Runnable() {
                @Override
                public void run() {
                    if (list != null) {
                        for (Map<String, Object> m : list) {
                            String lableCode = m.get("lableCode").toString();
                            String qrCode = m.get("qrCode").toString();
                            String interceptQrCode = qrCode.split("=")[1].split("!")[3];
                            TraceLableQrcode traceLableQrcode = new TraceLableQrcode();
                            traceLableQrcode.setLableCode(lableCode);
                            traceLableQrcode.setQrCode(qrCode);
                            traceLableQrcode.setInterceptQrCode(interceptQrCode);
                            traceLableQrcodeMapper.insert(traceLableQrcode);
                            traceLableQrcodeList.add(traceLableQrcode);
                        }
                    }
                }
            });
        }catch (Exception e) {
            e.printStackTrace();
        }finally {
            fixedThreadPool.shutdown();
        }
        return traceLableQrcodeList;
    }

    @Override
    @Transactional
    public void downloadMail() throws Exception {
        long startTime = System.currentTimeMillis();
        Map<String, List<TraceLableQrcodeDto>> map =new HashMap();
        List<File> xlsx = fileSystemService.downloadFileList(mailPath, "xlsx", false);
        log.info("----------TraceLableQrcodeServiceImpl----------downloadMail----------xlsx number :"+xlsx.size());
        log.info("TraceLableQrcodeServiceImpl----------downloadMail----------xlsx number :  end " + (System.currentTimeMillis() - startTime) + " ms");
        ZipSecureFile.setMinInflateRatio(-1D);
        //组装数据
        for (int i = 0; i < xlsx.size(); i++) {
            File file = xlsx.get(i);
            MultipartFile multipartFile = FileUtil.fileToMultipartFile(file);
            String name = multipartFile.getOriginalFilename();
            log.info("==####downloadMail-标签数据同步，标签原文件名称，name:{}",name);
            InputStream inputStream = multipartFile.getInputStream();
            List<TraceLableQrcodeDto> row = EasyExcel.read(inputStream)
                    .head(TraceLableQrcodeDto.class)
                    // 设置sheet,默认读取第一个
                    .sheet()
                    // 设置标题所在行数
                    .headRowNumber(1)
                    .doReadSync();
            map.put(name,row);

            //TODO 标签解析同步 邮件上传附件进行备份
            fileSystemService.uploadFile((getlableQrcodeMailBackupsPath() + name).trim(),file);

        }
        log.info("----------TraceLableQrcodeServiceImpl----------downloadMail----------map :"+map.keySet());
        log.info("----------TraceLableQrcodeServiceImpl----------downloadMail----------map :  end " + (System.currentTimeMillis() - startTime) + " ms");
        //存入数据
        if(!map.isEmpty()){
            for (Map.Entry<String, List<TraceLableQrcodeDto>> entry :map.entrySet()){
                List<TraceLableQrcodeDto> value = entry.getValue();
                String fileName = entry.getKey();
                StringBuilder errorLableQrcode = new StringBuilder();
                if(CollectionUtils.isEmpty(value)){
                    continue;
                }

                //TODO 新增SFTP解析日志保存
                SpeGyTraceSftpAnalysisLog sftpAnalysisLog = new SpeGyTraceSftpAnalysisLog();
                sftpAnalysisLog.setId(JsonUtil.getUUID());
                sftpAnalysisLog.setFileName(fileName);
                sftpAnalysisLog.setAnalysisFileType(TpMasterDataSyncTypeEnum.SYNC_MAIL_LABLE_QRCODE.getText());
                sftpAnalysisLog.setCreatedTime(new Date());
                sftpAnalysisLog.setUpdatedTime(new Date());
                //保存解析日志记录
                sftpAnalysisLogMapper.insertOne(sftpAnalysisLog);
                List<SpeGyTraceSftpAnalysisLogDetail> sftpAnalysisLogDetailList = new ArrayList<>();
                //解析总条数
                int analysisTotalCount = value.size();
                //解析失败条数
                int failAnalysisCount = 0;
                //解析成功条数
                int successAnalysisCount = 0;

                Set<TraceLableQrcodeDto> traceLableQrcodeSet = new HashSet<>(value);
                String messageContent = "标签公司邮件附件上传-标签文件下载解析处理异常，文件【"+fileName+"】存在错误标签信息，错误标签信息如下：";
                for (TraceLableQrcodeDto lqr:traceLableQrcodeSet){

                    try{
                        List<String> qrCodeList = Arrays.asList(lqr.getQrCode().split("!"));
                        //TODO 标签主数据同步 优化（插入前去重）
                        QueryWrapper<TraceLableQrcode> qw = new QueryWrapper();
                        qw.eq("lable_code", ObjectUtil.toString(lqr.getLableCode()));
                        qw.eq("qr_code",ObjectUtil.toString(qrCodeList.get(3)));
                        List<TraceLableQrcode> list = baseMapper.selectList(qw);
                        if(!CollectionUtils.isEmpty(list)) {
                            log.info("==####downloadMail-标签数据同步,lable_code:{},qr_code:{},数据库中已存在，直接过滤！", ObjectUtil.toString(lqr.getLableCode()), ObjectUtil.toString(qrCodeList.get(3)));
                        }else{
                            TraceLableQrcode cd= new TraceLableQrcode();
                            cd.setLableCode(lqr.getLableCode());
                            cd.setQrCode(lqr.getQrCode());
                            cd.setDescribe(lqr.getDescribe());
                            cd.setSpeed(lqr.getSpeed());
                            cd.setPatternCode(lqr.getPatternCode());
                            cd.setInterceptQrCode(qrCodeList.get(3));
                            baseMapper.insert(cd);
                            successAnalysisCount =+ 1;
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
                        sftpAnalysisLogDetail.setAnalysisRecordInfo(JsonUtil.toJSONString(lqr));
                        sftpAnalysisLogDetailList.add(sftpAnalysisLogDetail);

                        log.error("==####标签公司邮件附件上传-标签文件下载解析处理异常，msg：{},{}",e.getMessage(),e);
                        if(StringUtils.isBlank(errorLableQrcode.toString())){
                            errorLableQrcode.append(lqr.getQrCode()+"等");
                        }

                    }
                }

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

                //TODO 存在异常标签，邮件提醒，一个文件只发一个邮件
                String content = messageContent + errorLableQrcode.toString();
                log.info("==####downloadMail-断点日志，汇总的解析异常标签信息，errorLableQrcode：{}",content);
                if(StringUtils.isNotBlank(errorLableQrcode.toString())){
                    errorMsgSend(content);
                    log.info("==####downloadMail-标签解析异常，邮件提醒发送成功，content：{}",content);
                }

            }
            //成功循环删除文件
            for (String key :map.keySet()){
                fileSystemService.deleteFile(mailPath+key);
            }
            log.info("----------TraceLableQrcodeServiceImpl----------downloadMail----------insert end :"+(System.currentTimeMillis() - startTime) + " ms");
        }
    }

    @Override
    public void downloadSftp() throws Exception {
        long startTime = System.currentTimeMillis();
        Map<String,List<Map<String, Object>>> map =new HashMap();
        //1.标签原文件下载
        List<File> xlsx = fileSystemService.downloadFileList(lableQrcodeSftpPath, "csv", false);
        log.info("----------TraceLableQrcodeServiceImpl----------downloadSftp----------csv number :"+xlsx.size());
        log.info("==####标签数据同步，TraceLableQrcodeServiceImpl----------downloadSftp----------insert start " + (System.currentTimeMillis() - startTime) + " ms");
        //组装数据
        //2.遍历文件、解析标签数据、标签数据入库
        for (int i = 0; i < xlsx.size(); i++) {
            File file = xlsx.get(i);
            MultipartFile multipartFile = FileUtil.fileToMultipartFile(file);
            String name = multipartFile.getOriginalFilename();
            log.info("==####downloadSftp-标签数据同步，标签原文件名称，name:{}",name);
            byte[] bate = multipartFile.getBytes();
            //2.1标签文件解析
            List<Map<String, Object>> rowList = CSVUtils.getlableQrcodeResource(bate);
//            map.put(name,row);
            //2.2解析后 备份原文件
            fileSystemService.uploadFile((getlableQrcodeSftpBackupsPath() + name).trim(),file);

            //TODO 新增SFTP解析日志保存
            SpeGyTraceSftpAnalysisLog sftpAnalysisLog = new SpeGyTraceSftpAnalysisLog();
            sftpAnalysisLog.setId(JsonUtil.getUUID());
            sftpAnalysisLog.setFileName(name);
            sftpAnalysisLog.setAnalysisFileType(TpMasterDataSyncTypeEnum.SYNC_SFTP_LABLE_QRCODE.getText());
            sftpAnalysisLog.setCreatedTime(new Date());
            sftpAnalysisLog.setUpdatedTime(new Date());
            //保存解析日志记录
            sftpAnalysisLogMapper.insertOne(sftpAnalysisLog);
            List<SpeGyTraceSftpAnalysisLogDetail> sftpAnalysisLogDetailList = new ArrayList<>();
            //解析总条数
            int analysisTotalCount = rowList.size();
            //解析失败条数
            int failAnalysisCount = 0;
            //解析成功条数
            int successAnalysisCount = 0;

            StringBuilder errorLableQrcode = new StringBuilder();
            String messageContent = "标签公司上传SFTP标签文件-标签解析处理异常，文件【"+name+"】存在错误标签信息，错误标签信息如下：";
            //2.3逐个文件标签数据插入
            for (Map<String, Object> lqr:rowList){

                try{
                    List<String> qrCodeList = Arrays.asList(lqr.get("qrCode").toString().split("!"));
                    //2.3.1保存标签数据（插入前去重）
                    QueryWrapper<TraceLableQrcode> qw = new QueryWrapper();
                    qw.eq("lable_code", ObjectUtil.toString(lqr.get("labelCode")));
                    qw.eq("qr_code",ObjectUtil.toString(lqr.get("qrCode")));
                    List<TraceLableQrcode> list = baseMapper.selectList(qw);
                    if(!CollectionUtils.isEmpty(list)) {
                        log.info("==####downloadSftp-标签数据同步,lable_code:{},qr_code:{},数据库中已存在，直接过滤！",ObjectUtil.toString(lqr.get("labelCode")),ObjectUtil.toString(lqr.get("qrCode")));
                    }else{
                        TraceLableQrcode cd= new TraceLableQrcode();
                        cd.setLableCode(lqr.get("labelCode").toString());
                        cd.setQrCode(lqr.get("qrCode").toString());
                        cd.setInterceptQrCode(qrCodeList.get(3));
                        baseMapper.insert(cd);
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
                    sftpAnalysisLogDetail.setAnalysisRecordInfo(JsonUtil.toJSONString(lqr));
                    sftpAnalysisLogDetailList.add(sftpAnalysisLogDetail);

                    log.error("==####SFTP标签文件下载解析处理异常，msg：{},{}",e.getMessage(),e);
                    if(StringUtils.isBlank(errorLableQrcode.toString())){
                        errorLableQrcode.append(ObjectUtil.toString(lqr.get("qrCode"))+"等");
                    }

                }
            }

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

            //TODO 存在异常标签，邮件提醒，一个文件只发一个邮件
            String content = messageContent + errorLableQrcode.toString();
            log.info("==####downloadSftp-断点日志，errorLableQrcode：{}",content);
            if(StringUtils.isNotBlank(errorLableQrcode.toString())){
                errorMsgSend(content);
                log.info("==####downloadSftp-标签解析异常，邮件提醒发送成功，content：{}",content);
            }

            //2.4数据入库后 删除原文件
            fileSystemService.deleteFile(lableQrcodeSftpPath + name);
        }

        log.info("==####标签数据同步，TraceLableQrcodeServiceImpl----------downloadSftp----------insert end :"+(System.currentTimeMillis() - startTime) + " ms");

//        log.info("----------TraceLableQrcodeServiceImpl----------downloadSftp----------map :"+map.keySet());
//        log.info("----------TraceLableQrcodeServiceImpl----------downloadSftp----------map :  end " + (System.currentTimeMillis() - startTime) + " ms");
        //存入数据
        /*if(!map.isEmpty()){
            for (Map.Entry<String, List<Map<String, Object>>> entry :map.entrySet()){
                List<Map<String, Object>> value = entry.getValue();
                for (Map<String, Object> lqr:value){
                    List<String> qrCodeList = Arrays.asList(lqr.get("qrCode").toString().split("!"));
                    TraceLableQrcode cd= new TraceLableQrcode();
                    cd.setLableCode(lqr.get("labelCode").toString());
                    cd.setQrCode(lqr.get("qrCode").toString());
                    cd.setInterceptQrCode(qrCodeList.get(3));
                    baseMapper.insert(cd);
                }
            }
            //成功循环删除文件
            for (String key :map.keySet()){
                fileSystemService.deleteFile(lableQrcodeSftpPath+key);
            }
            log.info("----------TraceLableQrcodeServiceImpl----------downloadSftp----------insert end :"+(System.currentTimeMillis() - startTime) + " ms");
        }*/
    }

    /**
     * QR与标签导入
     * @param list
     * @return
     */
    @Override
    public ResponseResult uploadTraceLableQrcode(List<TraceLableQrcodeImportDto> list) {
        //错误对象赋值
        StringBuilder errorMsg = null;
        List<UploadErrorVo> errorVoList = new ArrayList<>();
        //1.遍历数据校验
        for(int i = 0;i < list.size();i++){
            TraceLableQrcodeImportDto traceLableQrcodeImportDto = list.get(i);
            errorMsg = new StringBuilder("异常信息：");
            UploadErrorVo uploadErrorVo = new UploadErrorVo();
            //qr编码
            String qrCode = traceLableQrcodeImportDto.getQrCode();
            //标签编码
            String lableCode = traceLableQrcodeImportDto.getLableCode();

            //1.1 必填空值校验
            if(StringUtils.isBlank(qrCode) || StringUtils.isBlank(lableCode)){
                errorMsg.append("上传列项有空值！");
            }

            //1.2 数据库是否存在校验
            QueryWrapper<TraceLableQrcode> qw = new QueryWrapper();
            qw.eq("lable_code", lableCode);
            qw.eq("qr_code",qrCode);
            List<TraceLableQrcode> traceLableQrcodeList = baseMapper.selectList(qw);
            if(!CollectionUtils.isEmpty(traceLableQrcodeList)) {
                errorMsg.append(",qr编码["+qrCode+"]-标签编码["+lableCode+"]数据库中已存在！");
            }

            //1.3 qr编码格式校验
            String qr = UrlUtils.TruncateUrlPage(qrCode);
            List<String> qrCodeList = Arrays.asList(qr.split("!"));
            if(CollectionUtils.isEmpty(qrCodeList) || qrCodeList.size() != 5){
                errorMsg.append(",qr编码["+qrCode+"]格式不正确！");
            }
            //截取的qr编码
            String interceptQrCode = qrCodeList.get(3);

            //1.4 异常信息汇总
            if(!"异常信息：".equals(errorMsg.toString())){
                uploadErrorVo.setErrorMsg(errorMsg.toString());
                uploadErrorVo.setLine("第["+(i+2)+"]行数据有误 ");
                errorVoList.add(uploadErrorVo);
                continue;
            }

            //1.5 保存数据库
            TraceLableQrcode lableQrcode = this.buildData(traceLableQrcodeImportDto);
            lableQrcode.setInterceptQrCode(interceptQrCode);
            this.baseMapper.insert(lableQrcode);
        }

        //2.异常返回
        if(!CollectionUtils.isEmpty(errorVoList)){
            return  ResponseResult.error("表格的错误信息，无法导入",errorVoList);
        }
        return ResponseResult.seccess();
    }

    @Override
    public Set<String> getAllQrCodeList() {
        LambdaQueryWrapper<TraceLableQrcode> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TraceLableQrcode::getIsDeleted, 0);
        lqw.select(TraceLableQrcode::getInterceptQrCode);
        List<TraceLableQrcode> result = list(lqw);
        Set<String> qrCodeList = result.stream().map(TraceLableQrcode::getInterceptQrCode).collect(Collectors.toSet());
        return qrCodeList;
    }

    @Override
    public boolean existQrCode(String qrCode) {
        LambdaQueryWrapper<TraceLableQrcode> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TraceLableQrcode::getIsDeleted, 0);
        lqw.eq(TraceLableQrcode::getInterceptQrCode, qrCode);
        lqw.select(TraceLableQrcode::getInterceptQrCode);
        List<TraceLableQrcode> result = list(lqw);
        if (result != null && result.size()>0) {
            return true;
        }
        return false;
    }

    @Override
    public List<TraceLableQrcode> getByQrCode(String qrCode) {
        LambdaQueryWrapper<TraceLableQrcode> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TraceLableQrcode::getIsDeleted, 0);
        lqw.eq(TraceLableQrcode::getInterceptQrCode, qrCode);
        lqw.select(TraceLableQrcode::getInterceptQrCode, TraceLableQrcode::getLableCode);
        return list(lqw);
    }

    public String getlableQrcodeSftpBackupsPath() throws JsonProcessingException {
        //TODO 文件备份目录调整
        String nowDate = DateUtil.formatDate(new Date(), "yyyy-MM");
        String pathName = lableQrcodeSftpBackupsPath + nowDate + "/";
        log.info("==####downloadSftp-标签数据同步，文件备份目录，pathName:{}",pathName);
//        String pathName = lableQrcodeSftpBackupsPath;
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }

    /**
     * 获取当日 标签邮件上传解析备份目录
     * @return
     */
    public String getlableQrcodeMailBackupsPath() {
        String nowDate = DateUtil.formatDate(new Date(), "yyyy-MM");
        String pathName = mailBackPath + nowDate + "/";
        log.info("==####downloadMail-标签数据同步，文件备份目录，pathName:{}",pathName);
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }

    /**
     * 数据构建
     * @param traceLableQrcodeImportDto
     * @return
     */
    public TraceLableQrcode buildData(TraceLableQrcodeImportDto traceLableQrcodeImportDto) {
        TraceLableQrcode traceLableQrcode = new TraceLableQrcode();
        BeanUtil.copyProperties(traceLableQrcodeImportDto,traceLableQrcode);
        //创建人(默认取"user2020202020")
        traceLableQrcode.setCreatedBy("user2020202020");
        //创建时间
        traceLableQrcode.setCreatedTime(new Date());
        traceLableQrcode.setIsDeleted(0);
        traceLableQrcode.setVersion(0);
        return traceLableQrcode;
    }

    public static void main(String[] args) {
        String qrCode = "https://qr.goodyear.com.cn/qr?q=01!10!CHN!RvxiNRDkfdTPCuRMVvJlay!81E8D4";
        String qr = UrlUtils.TruncateUrlPage(qrCode);
        List<String> qrCodeList = Arrays.asList(qr.split("!"));
        if(CollectionUtils.isEmpty(qrCodeList) || qrCodeList.size() != 4){
            String qrs = qrCodeList.get(3);
            System.out.println(qrs);
            System.out.println(qrCodeList.size());
        }
    }

    /**
     * 异常邮件发送
     * @param messageContent
     */
    public void errorMsgSend(String messageContent){
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd HH:mm:ss";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        SendEmailDto sendEmailDto = new SendEmailDto();
        sendEmailDto.setMessageToUser(emailToUserErrorData);
        sendEmailDto.setMessageTitle("The QR and Label data format is wrong, and the attachment fails to read.");
        sendEmailDto.setMessageContent(format+","+messageContent);
        ResponseResult responseResult = emailService.sendEmailMessages(sendEmailDto);
        log.error("downloadMail error end Email:"+responseResult);
    }

}
