package com.winchannel.traceability.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.business.mapper.TraceProdMaterialOeVsRpMapper;
import com.winchannel.traceability.business.service.FileSystemService;
import com.winchannel.traceability.business.service.TraceMdmImportFileLogService;
import com.winchannel.traceability.business.service.TraceProdMaterialOeVsRpService;
import com.winchannel.traceability.business.util.*;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceProdMaterialOeVsRpListPage;
import com.winchannel.traceability.commons.domain.traceability.model.TraceLableQrcode;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmImportFileLog;
import com.winchannel.traceability.commons.domain.traceability.model.TraceProdMaterialOevsrp;
import com.winchannel.traceability.commons.domain.upload.dto.TraceLableQrcodeImportDto;
import com.winchannel.traceability.commons.domain.upload.dto.TraceProdMaterialOevsrpImportDto;
import com.winchannel.traceability.commons.domain.upload.vo.ErrorDataExport;
import com.winchannel.traceability.commons.domain.upload.vo.TraceProdMaterialOeVsRpTemplateExport;
import com.winchannel.traceability.commons.domain.upload.vo.UploadErrorVo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Slf4j
public class TraceProdMaterialOeVsRpServiceImpl extends ServiceImpl<TraceProdMaterialOeVsRpMapper, TraceProdMaterialOevsrp> implements TraceProdMaterialOeVsRpService {

    @Resource
    private TraceProdMaterialOeVsRpMapper traceProdMaterialOeVsRpMapper;
    @Value("${traceMdmImportFileLogPath}")
    private String traceMdmImportFileLogPath;

    @Resource
    private TraceMdmImportFileLogService traceMdmImportFileLogService;
    @Resource
    FileSystemService fileSystemService;

    @Override
    public ResponseResult traceMdmSeriesListPage(TraceProdMaterialOeVsRpListPage traceProdMaterialOeVsRpListPage) {
        Integer pageNum = traceProdMaterialOeVsRpListPage.getPageNum() == null ? 1 : traceProdMaterialOeVsRpListPage.getPageNum();
        Integer pageSize = traceProdMaterialOeVsRpListPage.getPageSize() == null ? 20 : traceProdMaterialOeVsRpListPage.getPageSize();
        Page<TraceProdMaterialOevsrp> page = new Page(pageNum, pageSize);
        QueryWrapper<TraceProdMaterialOevsrp> traceMdmProduct = new QueryWrapper();
        if (StringUtils.isNotBlank(traceProdMaterialOeVsRpListPage.getRpCode())) {
            traceMdmProduct.eq("rp_code",traceProdMaterialOeVsRpListPage.getRpCode());
        }
        if (StringUtils.isNotBlank(traceProdMaterialOeVsRpListPage.getSapOeCode())) {
            traceMdmProduct.eq("sap_oe_code",traceProdMaterialOeVsRpListPage.getSapOeCode());
        }
        traceMdmProduct.orderByDesc("id");
        Page<TraceProdMaterialOevsrp> traceProdMaterialOevsrpPage = this.baseMapper.selectPage(page, traceMdmProduct);
        return ResponseResult.seccess(traceProdMaterialOevsrpPage);
    }

    @Override
    public ResponseResult saveTraceProdMaterialOeVsRp(TraceProdMaterialOevsrp traceProdMaterialOevsrp) {
        QueryWrapper traceProdMaterialOeVsRpQw = new QueryWrapper();
        traceProdMaterialOeVsRpQw.eq("sap_oe_code", traceProdMaterialOevsrp.getSapOeCode());
        TraceProdMaterialOevsrp traceProdMaterialOevsrp1 = this.baseMapper.selectOne(traceProdMaterialOeVsRpQw);
        if (!Objects.isNull(traceProdMaterialOevsrp1)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2084);
        }
        this.baseMapper.insert(traceProdMaterialOevsrp);
        return ResponseResult.seccess();
    }

    @Override
    public ResponseResult importTraceProdMaterialOeVsRpFile(MultipartFile multipartFile) throws Exception {
        log.info("导入OE和RP关系传入的参数为：{}",multipartFile);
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
        List<TraceProdMaterialOevsrp> traceProdMaterialOevsrpList = new ArrayList<>();
        List<ErrorDataExport>  checkErrorDataList = new LinkedList<>();

        //打印信息
        for (int i = 0; i < row.size(); i++) {
            List<String> cell = row.get(i);
            if(cell.size()<2){
                ErrorDataExport errorDataExport = new ErrorDataExport();
                errorDataExport.setUniqueSign(UUID.randomUUID().toString().replaceAll("-",""));
                errorDataExport.setErrorMsg("行数为["+(i+1)+"]的数据项有空值，请检查");
                checkErrorDataList.add(errorDataExport);
                continue;
            }
            String sapOeCode = cell.get(0);// sapOeCode
            String rpCode = cell.get(1);// rpCode;
            //数据库中校验
            TraceProdMaterialOevsrp traceProdMaterialOevsrpExit = this.baseMapper.selectOne(Wrappers.<TraceProdMaterialOevsrp>lambdaQuery().eq(TraceProdMaterialOevsrp::getSapOeCode, sapOeCode));
            if(!Objects.isNull(traceProdMaterialOevsrpExit)){
                ErrorDataExport errorDataExport = new ErrorDataExport();
                errorDataExport.setUniqueSign(sapOeCode);
                errorDataExport.setErrorMsg("SAP OE code在数据库中已经存在（请删除）且SAP OE code为：("+sapOeCode+")");
                checkErrorDataList.add(errorDataExport);
                continue;
            }
            //校验重复数据
            long count = traceProdMaterialOevsrpList.stream().filter(oevsrp -> StringUtils.equals(oevsrp.getSapOeCode(), sapOeCode)).count();
            if(count >0){
                ErrorDataExport errorDataExport = new ErrorDataExport();
                errorDataExport.setUniqueSign(sapOeCode);
                errorDataExport.setErrorMsg("SAP OE code重复(只保留一个)且重复的SAP OE code为：("+sapOeCode+")");
                checkErrorDataList.add(errorDataExport);
                continue;
            }
            TraceProdMaterialOevsrp traceProdMaterialOevsrp = new TraceProdMaterialOevsrp();
                traceProdMaterialOevsrp.setSapOeCode(sapOeCode);
                traceProdMaterialOevsrp.setRpCode(rpCode);
            traceProdMaterialOevsrpList.add(traceProdMaterialOevsrp);
        }
        if(!checkErrorDataList.isEmpty()){
            //采用返回下载的方式
            String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss"));
            String fileName = "OE和RP关系错误数据统计"+"_"+dateTimeStr+".xlsx";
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
            saveImportLog(userName, originalFilename,serverFileName, traceProdMaterialOevsrpList,2);
            return ResponseResult.error("导入数据错误",checkErrorDataList); // 代码仍然执行因此返回但是前端是流（该代码不做实际数据返回）
        }
        if(CollectionUtils.isEmpty(traceProdMaterialOevsrpList)){
            return ResponseResult.error("导入数据不能为空");
        }
        log.info("导入OE和RP关系数据解析的数量为：{}",traceProdMaterialOevsrpList.size());
        int batchSize = 200;
        int total = traceProdMaterialOevsrpList.size();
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
            List<TraceProdMaterialOevsrp> traceProdMaterialOevsrps = traceProdMaterialOevsrpList.subList(start, end);
            for (TraceProdMaterialOevsrp traceProdMaterial : traceProdMaterialOevsrps) {
                traceProdMaterial.setCreatedTime(new Date());
            }
            traceProdMaterialOeVsRpMapper.insertBatch(traceProdMaterialOevsrps);
        }
        // 上传备份文件
        File fileData = FileUtil.multipartFileToFile(multipartFile);
        //上传内容不能为空
        String serverFileName = UUID.randomUUID().toString().replaceAll("-","")+originalFilename;
        fileSystemService.uploadFile(traceMdmImportFileLogPath+serverFileName,fileData);
        //导入成功则进行保存日志记录信息
        saveImportLog(userName, originalFilename,serverFileName, traceProdMaterialOevsrpList,1);
        return ResponseResult.seccess();
    }

    /**
     * 保存日志文件
     * @param userName
     * @param originalFilename
     * @param traceProdMaterialOevsrpList
     * @param type 1：成功；2失败
     */
    private  void saveImportLog(String userName, String originalFilename, String serverFileName , List<TraceProdMaterialOevsrp> traceProdMaterialOevsrpList, int type) {
        TraceMdmImportFileLog traceMdmImportFileLog = new TraceMdmImportFileLog();
        if(type ==1){
            traceMdmImportFileLog.setFileDataNum(traceProdMaterialOevsrpList.size());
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
        traceMdmImportFileLog.setFileType(Constant.IMPORTFILE.FILE_TYPE_OERP);
        traceMdmImportFileLog.setCreatedBy(userName);
        traceMdmImportFileLog.setCreatedTime(new Date());
        traceMdmImportFileLog.setUpdatedBy(userName);
        traceMdmImportFileLog.setUpdatedTime(new Date());
        traceMdmImportFileLogService.save(traceMdmImportFileLog);
    }

    @Override
    public void downloadTraceProdMaterialOeVsRpFileTemplateFile() {
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss"));
        String fileName = "OE和RP关系模板"+"_"+dateTimeStr+".xlsx";
        try {
            List<TraceProdMaterialOeVsRpTemplateExport> templateFileList = new ArrayList<>();
            AlibabaExcelUtils.MergeExportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), TraceProdMaterialOeVsRpTemplateExport.class, templateFileList, fileName);
        } catch (IOException e) {
            log.info("数据导出异常，{}",e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * OE和RP关系导入
     * @param list
     * @return
     */
    @Override
    public ResponseResult uploadTraceProdMaterialOevsrp(List<TraceProdMaterialOevsrpImportDto> list) {
        //错误对象赋值
        StringBuilder errorMsg = null;
        List<UploadErrorVo> errorVoList = new ArrayList<>();
        //1.遍历数据校验
        for(int i = 0;i < list.size();i++){
            TraceProdMaterialOevsrpImportDto traceProdMaterialOevsrpImportDto = list.get(i);
            errorMsg = new StringBuilder("异常信息：");
            UploadErrorVo uploadErrorVo = new UploadErrorVo();
            //SAP OE code
            String sapOeCode = traceProdMaterialOevsrpImportDto.getSapOeCode();
            //RP code
            String rpCode = traceProdMaterialOevsrpImportDto.getRpCode();

            //1.1 必填空值校验
            if(StringUtils.isBlank(sapOeCode) || StringUtils.isBlank(rpCode)){
                errorMsg.append("上传列项有空值！");
            }

            //1.2 数据库是否存在校验
            QueryWrapper<TraceProdMaterialOevsrp> qw = new QueryWrapper();
            qw.eq("sap_oe_code", sapOeCode);
            qw.eq("rp_code",rpCode);
            List<TraceProdMaterialOevsrp> traceProdMaterialOevsrpList = baseMapper.selectList(qw);
            if(!CollectionUtils.isEmpty(traceProdMaterialOevsrpList)){
                errorMsg.append(",SAP OE code[" + sapOeCode + "]-RP code[" + rpCode + "]数据库中已存在！");
            }

            //1.3 异常信息汇总
            if(!"异常信息：".equals(errorMsg.toString())){
                uploadErrorVo.setErrorMsg(errorMsg.toString());
                uploadErrorVo.setLine("第["+(i+2)+"]行数据有误 ");
                errorVoList.add(uploadErrorVo);
                continue;
            }

            //1.5 保存数据库
            TraceProdMaterialOevsrp prodMaterialOevsrp = this.buildData(traceProdMaterialOevsrpImportDto);
            this.baseMapper.insert(prodMaterialOevsrp);
        }

        //2.异常返回
        if(!CollectionUtils.isEmpty(errorVoList)){
            return  ResponseResult.error("表格的错误信息，无法导入",errorVoList);
        }
        return ResponseResult.seccess();
    }

    /**
     * 数据构建
     * @param traceProdMaterialOevsrpImportDto
     * @return
     */
    public TraceProdMaterialOevsrp buildData(TraceProdMaterialOevsrpImportDto traceProdMaterialOevsrpImportDto) {
        TraceProdMaterialOevsrp traceProdMaterialOevsrp = new TraceProdMaterialOevsrp();
        BeanUtil.copyProperties(traceProdMaterialOevsrpImportDto,traceProdMaterialOevsrp);
        //创建人(默认取"user2020202020")
        traceProdMaterialOevsrp.setCreatedBy("user2020202020");
        //创建时间
        traceProdMaterialOevsrp.setCreatedTime(new Date());
        traceProdMaterialOevsrp.setIsDeleted(0);
        traceProdMaterialOevsrp.setVersion(0);
        return traceProdMaterialOevsrp;
    }
}
