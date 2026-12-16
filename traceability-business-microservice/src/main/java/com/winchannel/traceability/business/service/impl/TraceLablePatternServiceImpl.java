package com.winchannel.traceability.business.service.impl;


import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.business.enums.TpMasterDataSyncTypeEnum;
import com.winchannel.traceability.business.mapper.SpeGyTraceSftpAnalysisLogDetailMapper;
import com.winchannel.traceability.business.mapper.SpeGyTraceSftpAnalysisLogMapper;
import com.winchannel.traceability.business.mapper.TraceLablePatternMapper;
import com.winchannel.traceability.business.service.FileSystemService;
import com.winchannel.traceability.business.service.TraceLablePatternService;
import com.winchannel.traceability.business.util.*;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.traceability.dto.LablePatternListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSftpAnalysisLog;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSftpAnalysisLogDetail;
import com.winchannel.traceability.commons.domain.traceability.model.TraceLablePattern;
import com.winchannel.traceability.commons.domain.upload.dto.TraceLablePatternDto;
import com.winchannel.traceability.commons.domain.upload.dto.TraceLablePatternImportDto;
import com.winchannel.traceability.commons.domain.upload.vo.TraceLablePatternExport;
import com.winchannel.traceability.commons.domain.upload.vo.UploadErrorVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import net.sf.cglib.beans.BeanCopier;
import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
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
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author liuhaowen
 * @since 2021-08-11
 */
@Service
@Slf4j
public class TraceLablePatternServiceImpl extends ServiceImpl<TraceLablePatternMapper, TraceLablePattern> implements TraceLablePatternService {
    @Resource
    TraceLablePatternMapper traceLablePatternMapper;

    @Resource
    FileSystemService fileSystemService;

    @Value("${lablePatternSftpPath}")
    private String lablePatternSftpPath;
    @Value("${lablePatternSftpBackupsPath}")
    private String lablePatternSftpBackupsPath;

    @Autowired
    private SpeGyTraceSftpAnalysisLogMapper sftpAnalysisLogMapper;
    @Autowired
    private SpeGyTraceSftpAnalysisLogDetailMapper sftpAnalysisLogDetailMapper;

    @Override
    public ResponseResult selectLablePatter(LablePatternListPageDto lablePatternListPageDto) {
        Integer pageNum=lablePatternListPageDto.getPageNum()==null?1:lablePatternListPageDto.getPageNum();
        Integer pageSize=lablePatternListPageDto.getPageSize()==null?20:lablePatternListPageDto.getPageSize();
        Page<TraceLablePattern> page=new Page(pageNum,pageSize);
        QueryWrapper<TraceLablePattern> qw = new QueryWrapper();
        if (StringUtil.isNotEmpty(lablePatternListPageDto.getLableCode())) {
            qw.eq("lable_code", lablePatternListPageDto.getLableCode());
        }
        qw.orderByDesc("id");
        Page pageInfo = baseMapper.selectPage(page, qw);
        return ResponseResult.seccess(pageInfo);
    }

    @Override
    public ResponseResult importLablePatter(List<ArrayList<String>> row) {
        return null;
    }

    @Override
    public ResponseResult uploadPat(MultipartFile multipartFile) throws IOException {
        List<String> errorList = new ArrayList();
        List<String> lableCodeErrorList = new ArrayList();
        //解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<TraceLablePatternDto> row = EasyExcel.read(inputStream)
                .head(TraceLablePatternDto.class)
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
            if(StringUtils.isBlank(x.getLableCode())){
                errorList.add("第"+i+"行");
            }
            i.getAndIncrement();
        });
        if(!errorList.isEmpty()){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2071,errorList);
        }
        List<String> lableCodeList = row.stream().map(TraceLablePatternDto::getLableCode).collect(Collectors.toList());
        lableCodeList.forEach(x->{
            QueryWrapper patQueryWrapper = new QueryWrapper();
            patQueryWrapper.eq("lable_code", x);
            patQueryWrapper.orderByDesc("id");
            List<TraceLablePattern> patternList = baseMapper.selectList(patQueryWrapper);
            if(!CollectionUtils.isEmpty(patternList)){
                lableCodeErrorList.add(x);
            }
        });
        if (!lableCodeErrorList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2060,lableCodeErrorList);
        }
        row.forEach(x -> {
            TraceLablePattern cd= new TraceLablePattern();
            BeanCopier copier = BeanCopier.create(TraceLablePatternDto.class, TraceLablePattern.class, false);
            copier.copy(x, cd, null);
            baseMapper.insert(cd);
        });
        return ResponseResult.seccess();
    }

    @Override
    public void downloadPat() throws IOException {
        List<TraceLablePatternExport> exportList = new ArrayList<>();
        String fileName = "pattern模板.xlsx";
        AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceLablePatternExport.class, exportList, fileName);
    }

    @Override
    public List<TraceLablePattern> saveTraceLablePatternByCSV(List<Map<String, Object>> list) {
        List<TraceLablePattern> lablePatternList = new ArrayList<>();
        ExecutorService fixedThreadPool = null;
        try {
            fixedThreadPool = Executors.newFixedThreadPool(1);

            fixedThreadPool.execute(new Runnable() {
                @Override
                public void run() {
                    if (list != null) {
                        for (Map<String, Object> m : list) {
                            String tireSapCode = m.get("tireSapCode").toString();
                            String lableCode = m.get("lableCode").toString();

                            //TODO 标签主数据导入优化 新增去重校验
                            QueryWrapper<TraceLablePattern> qw = new QueryWrapper();
                            qw.eq("lable_code", lableCode);
                            qw.eq("tire_sap_code",tireSapCode);
                            List<TraceLablePattern> list = traceLablePatternMapper.selectList(qw);
                            if(!CollectionUtils.isEmpty(list)){
                                log.info("==####标签主数据导入优化，新增去重校验，lable_code：{}，tire_sap_code：{}已存在，直接跳过！",lableCode,tireSapCode);
                                continue;
                            }

                            TraceLablePattern traceLablePattern = new TraceLablePattern();
                            traceLablePattern.setLableCode(lableCode);
                            traceLablePattern.setTireSapCode(tireSapCode);
                            traceLablePatternMapper.insert(traceLablePattern);
                            lablePatternList.add(traceLablePattern);
                        }
                    }
                }
            });
        }catch (Exception e) {
            e.printStackTrace();
        }finally {
            fixedThreadPool.shutdown();
        }

        return lablePatternList;
    }

    @Override
    public ResponseResult saveLablePatter(TraceLablePattern traceLablePattern) {
        if(StringUtils.isBlank(traceLablePattern.getLableCode())){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2071);
        }
        if(StringUtils.isBlank(traceLablePattern.getTireSapCode())){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2087);
        }
        this.traceLablePatternMapper.insert(traceLablePattern);
        return new ResponseResult().seccess();
    }

    @Override
    public void downloadSftp() throws Exception {
        long startTime = System.currentTimeMillis();
        Map<String,List<Map<String, Object>>> map =new HashMap();
        List<File> xlsx = fileSystemService.downloadFileList(lablePatternSftpPath, "csv", false);
        log.info("----------TraceLablePatternServiceImpl----------downloadSftp----------csv number :"+xlsx.size());
        log.info("----------TraceLablePatternServiceImpl----------downloadSftp----------csv number :  end " + (System.currentTimeMillis() - startTime) + " ms");
        //组装数据
        for (int i = 0; i < xlsx.size(); i++) {
            File file = xlsx.get(i);
            MultipartFile multipartFile = FileUtil.fileToMultipartFile(file);
            String name = multipartFile.getOriginalFilename();
            byte[] bate = multipartFile.getBytes();
            List<Map<String, Object>> row = CSVUtils.getLablePatternResource(bate);
            map.put(name,row);
            log.info("==####downloadSftp-标签主数据同步，文件解析后备份源文件~");
            fileSystemService.uploadFile((getLablePatternSftpBackupsPath() + name).trim(),file);
        }
        log.info("----------TraceLablePatternServiceImpl----------downloadSftp----------map :"+map.keySet());
        log.info("----------TraceLablePatternServiceImpl----------downloadSftp----------map :  end " + (System.currentTimeMillis() - startTime) + " ms");
        //存入数据
        if(!map.isEmpty()){
            //TODO 标签主数据优化 新增去重校验
            for (Map.Entry<String, List<Map<String, Object>>> entry :map.entrySet()){
                Set<TraceLablePattern> traceLablePatternSet = new HashSet<>();
                List<Map<String, Object>> value = entry.getValue();
                String fileName = entry.getKey();

                //TODO 新增SFTP解析日志保存
                SpeGyTraceSftpAnalysisLog sftpAnalysisLog = new SpeGyTraceSftpAnalysisLog();
                sftpAnalysisLog.setId(JsonUtil.getUUID());
                sftpAnalysisLog.setFileName(fileName);
                sftpAnalysisLog.setAnalysisFileType(TpMasterDataSyncTypeEnum.SYNC_SFTP_LABLE_PATTERN.getText());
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

                //遍历存入set 自动去重
                for (Map<String, Object> lqr:value){
                    TraceLablePattern cd= new TraceLablePattern();
                    cd.setLableCode(ObjectUtils.toString(lqr.get("labelCode")));
                    cd.setTireSapCode(ObjectUtils.toString(lqr.get("material")));
//                    baseMapper.insert(cd);
                    traceLablePatternSet.add(cd);
                }

                //标签主数据遍历插入
                log.info("==####downloadSftp-标签主数据同步，文件个数，fileSize：{}，SFTP文件共解析数量条数，size：{}",xlsx.size(),traceLablePatternSet.size());
                if(!CollectionUtils.isEmpty(traceLablePatternSet)){
                    for(TraceLablePattern traceLablePattern : traceLablePatternSet){
                        try{
                            QueryWrapper<TraceLablePattern> qw = new QueryWrapper();
                            qw.eq("lable_code", traceLablePattern.getLableCode());
                            qw.eq("tire_sap_code",traceLablePattern.getTireSapCode());
                            List<TraceLablePattern> list = baseMapper.selectList(qw);
                            if(CollectionUtils.isEmpty(list)){
                                baseMapper.insert(traceLablePattern);
                                successAnalysisCount += 1;
                            }
                        }catch (Exception e){
                            log.error("==####downloadSftp-标签主数据同步，处理异常，msg：{},{}",e.getMessage(),e);
                            //解析失败条数累加
                            failAnalysisCount += 1;
                            sftpAnalysisLog.setIsExistErrorData("1");
                            //汇总解析失败明细
                            SpeGyTraceSftpAnalysisLogDetail sftpAnalysisLogDetail = new SpeGyTraceSftpAnalysisLogDetail();
                            sftpAnalysisLogDetail.setSftpAnalysisId(sftpAnalysisLog.getId());
                            sftpAnalysisLogDetail.setRowNum(failAnalysisCount);
                            sftpAnalysisLogDetail.setCreatedTime(new Date());
                            sftpAnalysisLogDetail.setAnalysisRecordInfo(JsonUtil.toJSONString(traceLablePattern));
                            sftpAnalysisLogDetailList.add(sftpAnalysisLogDetail);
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

            }

            //成功循环删除文件
            for (String key :map.keySet()){
                fileSystemService.deleteFile(lablePatternSftpPath+key);
            }
            log.info("----------TraceLablePatternServiceImpl----------downloadSftp----------insert end :"+(System.currentTimeMillis() - startTime) + " ms");
        }
    }

    /**
     * 标签导入
     * @param list
     * @return
     */
    @Override
    @Transactional
    public ResponseResult uploadTraceLablePattern(List<TraceLablePatternImportDto> list) {
        //错误对象赋值
        StringBuilder errorMsg = null;
        List<UploadErrorVo> errorVoList = new ArrayList<>();
        //1.遍历数据校验
        for(int i = 0;i < list.size();i++){
            TraceLablePatternImportDto traceLablePatternImportDto = list.get(i);
            errorMsg = new StringBuilder("异常信息：");
            UploadErrorVo uploadErrorVo = new UploadErrorVo();
            //标签编码
            String lableCode = traceLablePatternImportDto.getLableCode();
            //轮胎SAP编码
            String tireSapCode = traceLablePatternImportDto.getTireSapCode();

            //1.1 必填空值校验
            if(StringUtils.isBlank(lableCode) || StringUtils.isBlank(tireSapCode)){
                errorMsg.append("上传列项有空值！");
            }

            //1.2 数据库是否存在校验
            QueryWrapper<TraceLablePattern> qw = new QueryWrapper();
            qw.eq("lable_code", lableCode);
            qw.eq("tire_sap_code",tireSapCode);
            List<TraceLablePattern> traceLablePatternList = baseMapper.selectList(qw);
            if(!CollectionUtils.isEmpty(traceLablePatternList)){
                errorMsg.append(",标签编码["+lableCode+"]-轮胎SAP编码["+tireSapCode+"]数据库中已存在！");
            }

            //1.3 异常信息汇总
            if(!"异常信息：".equals(errorMsg.toString())){
                uploadErrorVo.setErrorMsg(errorMsg.toString());
                uploadErrorVo.setLine("第["+(i+2)+"]行数据有误 ");
                errorVoList.add(uploadErrorVo);
                continue;
            }

            //1.4 保存数据库
            TraceLablePattern lablePattern = this.buildData(traceLablePatternImportDto);
            baseMapper.insert(lablePattern);
        }

        //2.异常返回
        if(!CollectionUtils.isEmpty(errorVoList)){
            return  ResponseResult.error("表格的错误信息，无法导入",errorVoList);
        }
        return ResponseResult.seccess();
    }

    @Override
    public List<TraceLablePattern> getBySapCode(String sapCode) {
        LambdaQueryWrapper<TraceLablePattern> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TraceLablePattern::getIsDeleted, 0);
        lqw.eq(TraceLablePattern::getTireSapCode, sapCode);
        lqw.select(TraceLablePattern::getTireSapCode, TraceLablePattern::getLableCode);
        return list(lqw);
    }

    public String getLablePatternSftpBackupsPath() throws JsonProcessingException {
        //TODO 文件备份目录调整
        String nowDate = DateUtil.formatDate(new Date(), "yyyy-MM");
        String pathName = lablePatternSftpBackupsPath + nowDate + "/";
        log.info("==####downloadSftp-标签主数据同步，文件备份目录，pathName:{}",pathName);
//        String pathName = lablePatternSftpBackupsPath;
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }

    /**
     * 数据构建
     * @param traceLablePatternImportDto
     * @return
     */
    public TraceLablePattern buildData(TraceLablePatternImportDto traceLablePatternImportDto) {
        TraceLablePattern traceLablePattern = new TraceLablePattern();
        BeanUtil.copyProperties(traceLablePatternImportDto,traceLablePattern);
        //创建人(默认取"user2020202020")
        traceLablePattern.setCreatedBy("user2020202020");
        //创建时间
        traceLablePattern.setCreatedTime(new Date());
        traceLablePattern.setIsDeleted(0);
        traceLablePattern.setVersion(0);
        return traceLablePattern;

    }


}
