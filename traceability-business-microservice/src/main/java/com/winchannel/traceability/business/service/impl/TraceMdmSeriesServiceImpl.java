package com.winchannel.traceability.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.business.feign.EmailService;
import com.winchannel.traceability.business.mapper.TraceLableQrcodeMapper;
import com.winchannel.traceability.business.mapper.TraceMdmSeriesMapper;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.JsonUtil;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.messages.dto.SendEmailDto;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceMdmSeriesListPage;
import com.winchannel.traceability.commons.domain.traceability.model.*;
import com.winchannel.traceability.commons.domain.upload.dto.TraceMdmProductImportDto;
import com.winchannel.traceability.commons.domain.upload.dto.TraceMdmSeriesImportDto;
import com.winchannel.traceability.commons.domain.upload.vo.UploadErrorVo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/2017:34
 */
@Service
@Slf4j
public class TraceMdmSeriesServiceImpl  extends ServiceImpl<TraceMdmSeriesMapper, TraceMdmSeries> implements TraceMdmSeriesService {

    @Resource
    TraceMdmQrCodeService traceMdmQrCodeService;

    @Resource
    TraceMdmSeriesService traceMdmSeriesService;

    @Resource
    TraceMdmProductService traceMdmProductService;

    @Resource
    TraceProdMaterialOeVsRpService traceProdMaterialOeVsRpService;

    @Resource
    TraceLableQrcodeService traceLableQrcodeService;

    @Resource
    TraceLablePatternService traceLablePatternService;

    @Autowired
    TraceLableQrcodeMapper traceLableQrcodeMapper;

    @Resource
    EmailService emailService;

    @Value("${emailToUser}")
    private String emailToUser;


    @Override
    public String getForwardUrl(String q)  {
        SendEmailDto sendEmailDto= new SendEmailDto();
        sendEmailDto.setMessageTitle(Constant.EMAILTITLE);
        sendEmailDto.setMessageToUser(emailToUser);

        String qrCode=this.splitQrCode(q);
        String sku=null;

        TraceMdmQrCode traceMdmQrCode = traceMdmQrCodeService.selectByQrCode(qrCode);

        if(traceMdmQrCode ==null){
            List<TraceLableQrcode> lableQrCodeList = traceLableQrcodeMapper.getTraceLableQrCodeList("", qrCode);
            log.info("==####getForwardUrl-查询到的标签数据，traceLableQrCode:{}", JsonUtil.toJSONString(lableQrCodeList));
            if(CollectionUtils.isEmpty(lableQrCodeList)){
                return Constant.GOODYEARURL;
            }
            QueryWrapper<TraceLablePattern> pattern = new QueryWrapper<>();
            pattern.eq("lable_code",lableQrCodeList.get(0).getLableCode());
            pattern.orderByDesc("id");
            List<TraceLablePattern> patternList = traceLablePatternService.list(pattern);
            if(patternList.size()==0){
                return Constant.GOODYEARURL;
            }
            sku=patternList.get(0).getTireSapCode();

        }else{
            sku=traceMdmQrCode.getSkuCode();
        }
//        if(StringUtil.isEmpty(traceMdmQrCode.getSkuCode())){
//            // 没查到SKU逻辑处理
//            sendEmailDto.setMessageContent("qrCode: "+qrCode+ "\n"+" content"+ ": URL doesn’t exist for SKU");
//            emailService.sendEmailMessages(sendEmailDto);
//            return Constant.GOODYEARURL;
//        }
        QueryWrapper<TraceProdMaterialOevsrp> oeAndRp = new QueryWrapper<>();
        oeAndRp.eq("sap_oe_code", sku);
        oeAndRp.orderByDesc("id");
        List<TraceProdMaterialOevsrp> list = traceProdMaterialOeVsRpService.list(oeAndRp);
        QueryWrapper<TraceMdmProduct> qwp = new QueryWrapper<>();
        if(list.size()==0){
            qwp.eq("prod_code", sku);
        }else{
            qwp.eq("prod_code", list.get(0).getRpCode());

        }
        List<TraceMdmProduct> prodData = traceMdmProductService.list(qwp);
        if(prodData.size()==0){
            sendEmailDto.setMessageContent("qrCode: "+qrCode+ "\n"+" content"+ ": URL doesn’t exist for SKU");
            emailService.sendEmailMessages(sendEmailDto);
            return Constant.GOODYEARURL;
        }
        String prodSeries = prodData.get(0).getProdSeries();
        QueryWrapper<TraceMdmSeries> qws = new QueryWrapper<>();
        qws.eq("series_Code", prodSeries);
        qws.orderByDesc("id");
        List<TraceMdmSeries> seriesData = traceMdmSeriesService.list(qws);
        if(seriesData.size()==0){
            sendEmailDto.setMessageContent("qrCode: "+qrCode+ "\n"+"SKU: "+prodSeries+"\n"+"description:" +prodData.get(0).getProdName()+"\n"+ "content"+ ": URL doesn’t exist for pattern");
            emailService.sendEmailMessages(sendEmailDto);
            return Constant.GOODYEARURL;
        }

        return seriesData.get(0).getSeriesUrl();
    }

    @Override
    public ResponseResult traceMdmSeriesListPage(TraceMdmSeriesListPage traceMdmSeriesListPage) {
        Integer pageNum = traceMdmSeriesListPage.getPageNum() == null ? 1 : traceMdmSeriesListPage.getPageNum();
        Integer pageSize = traceMdmSeriesListPage.getPageSize() == null ? 20 : traceMdmSeriesListPage.getPageSize();
        Page<TraceMdmSeries> page = new Page(pageNum, pageSize);
        QueryWrapper<TraceMdmSeries> traceMdmProduct = new QueryWrapper();
        if (StringUtils.isNotBlank(traceMdmSeriesListPage.getSeriesCode())) {
            traceMdmProduct.eq("series_code",traceMdmSeriesListPage.getSeriesCode());
        }
        if (StringUtils.isNotBlank(traceMdmSeriesListPage.getSeriesUrl())) {
            traceMdmProduct.eq("series_url",traceMdmSeriesListPage.getSeriesUrl());
        }
        traceMdmProduct.orderByDesc("id");
        Page<TraceMdmSeries> traceMdmSeriesPage = this.baseMapper.selectPage(page, traceMdmProduct);
        return ResponseResult.seccess(traceMdmSeriesPage);
    }

    @Override
    public ResponseResult saveTraceMdmProduct(TraceMdmSeries traceMdmSeries) {
        QueryWrapper traceMdmSeriesQw = new QueryWrapper();
        traceMdmSeriesQw.eq("series_code", traceMdmSeries.getSeriesCode());
        TraceMdmSeries one = this.baseMapper.selectOne(traceMdmSeriesQw);
        if (!Objects.isNull(one)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2083);
        }
        this.baseMapper.insert(traceMdmSeries);
        return ResponseResult.seccess();
    }

    /**
     * 花纹导入
     * @param list
     * @return
     */
    @Override
    public ResponseResult uploadTraceMdmSeries(List<TraceMdmSeriesImportDto> list) {
        //错误对象赋值
        StringBuilder errorMsg = null;
        List<UploadErrorVo> errorVoList = new ArrayList<>();
        //1.遍历数据校验
        for(int i = 0;i < list.size();i++){
            TraceMdmSeriesImportDto traceMdmSeriesImportDto = list.get(i);
            errorMsg = new StringBuilder("异常信息：");
            UploadErrorVo uploadErrorVo = new UploadErrorVo();
            //花纹Code
            String seriesCode = traceMdmSeriesImportDto.getSeriesCode();
            //花纹名称
            String seriesName = traceMdmSeriesImportDto.getSeriesName();
            //花纹跳转地址
            String seriesUrl = traceMdmSeriesImportDto.getSeriesUrl();

            //1.1 必填空值校验
            if(StringUtils.isBlank(seriesCode) || StringUtils.isBlank(seriesName)
                    || StringUtils.isBlank(seriesUrl)){
                errorMsg.append("上传列项有空值！");
            }

            //1.2 数据库是否存在校验
            QueryWrapper<TraceMdmSeries> qw = new QueryWrapper();
            qw.eq("series_code", seriesCode);
            qw.eq("series_name",seriesName);
            List<TraceMdmSeries> traceMdmSeriesList = baseMapper.selectList(qw);
            if(!CollectionUtils.isEmpty(traceMdmSeriesList)){
                errorMsg.append(",花纹编码["+seriesCode+"]-花纹名称["+seriesName+"]数据库中已存在！");
            }

            //1.3 异常信息汇总
            if(!"异常信息：".equals(errorMsg.toString())){
                uploadErrorVo.setErrorMsg(errorMsg.toString());
                uploadErrorVo.setLine("第["+(i+2)+"]行数据有误 ");
                errorVoList.add(uploadErrorVo);
                continue;
            }

            //1.4 保存数据库
            TraceMdmSeries mdmSeries = this.buildData(traceMdmSeriesImportDto);
            baseMapper.insert(mdmSeries);
        }

        //2.异常返回
        if(!CollectionUtils.isEmpty(errorVoList)){
            return  ResponseResult.error("表格的错误信息，无法导入",errorVoList);
        }
        return ResponseResult.seccess();
    }


    /**
     * @Description: 截取qrCode返回
     * @throws
     * @author liuhaowen
     * @date 2021/7/22 11:07
     */
    public String splitQrCode(String qrCodeStr){
        String[] splitQrCode = qrCodeStr.split("!");
        if(splitQrCode.length !=5){
            return Constant.MESSAGE.CODE_2012;
        }
        return splitQrCode[3];
    }

    /**
     * 数据构建
     * @param traceMdmSeriesImportDto
     * @return
     */
    public TraceMdmSeries buildData(TraceMdmSeriesImportDto traceMdmSeriesImportDto) {
        TraceMdmSeries traceMdmSeries = new TraceMdmSeries();
        BeanUtil.copyProperties(traceMdmSeriesImportDto,traceMdmSeries);
        //创建人(默认取"user2020202020")
        traceMdmSeries.setCreatedBy("user2020202020");
        //创建时间
        traceMdmSeries.setCreatedTime(new Date());
        traceMdmSeries.setIsDeleted(0);
        traceMdmSeries.setVersion(0);
        return traceMdmSeries;
    }

}
