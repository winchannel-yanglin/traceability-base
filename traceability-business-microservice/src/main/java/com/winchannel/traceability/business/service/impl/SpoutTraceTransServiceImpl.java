package com.winchannel.traceability.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.feign.UserInfoService;
import com.winchannel.traceability.business.mapper.SpoutTraceTransMapper;
import com.winchannel.traceability.business.service.ISpoutTraceTransService;
import com.winchannel.traceability.business.util.AlibabaExcelUtils;
import com.winchannel.traceability.business.util.RequestHolder;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.traceability.dto.SpoutTraceTransDTO;
import com.winchannel.traceability.commons.domain.traceability.model.SpoutTraceTrans;
import com.winchannel.traceability.commons.domain.upload.vo.SpoutDataExport;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author dyq
 * @since 2023-02-10
 */
@Service
@Slf4j
public class SpoutTraceTransServiceImpl extends ServiceImpl<SpoutTraceTransMapper, SpoutTraceTrans> implements ISpoutTraceTransService {
    @Resource
    private SpoutTraceTransMapper spoutTraceTransMapper;
    @Resource
    private UserInfoService userInfoService;



    @Override
    public ResponseResult listPage(SpoutTraceTransDTO spoutTraceTransDTO) {
        log.info("listPage service params:{}",spoutTraceTransDTO);
        UserUtilVo currentUserData = UserUtil.getCurrentUserData();
        User user = currentUserData.getUser();
        String createSpcode = null;
        if(Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())){
            log.info("listPage user is admin :{}",user);
        }else{
            CustomerInfo customerInfo = currentUserData.getCustomerInfo();
            createSpcode = customerInfo.getCustCode();
        }
        Integer pageNum = spoutTraceTransDTO.getPageNum() != null && spoutTraceTransDTO.getPageNum()>0 ? spoutTraceTransDTO.getPageNum() : 1;
        Integer pageSize = spoutTraceTransDTO.getPageSize()!= null ? spoutTraceTransDTO.getPageSize() : 10;
        IPage<SpoutTraceTrans> page = new Page<SpoutTraceTrans>();
        page.setCurrent(pageNum);
        page.setSize(pageSize);
        LambdaQueryWrapper<SpoutTraceTrans> queryWrapper = Wrappers.<SpoutTraceTrans>lambdaQuery();
        convertListParam(spoutTraceTransDTO, queryWrapper);
        if(createSpcode != null){
            queryWrapper.eq(SpoutTraceTrans::getCreateSp, createSpcode);
        }
        queryWrapper.orderByDesc(SpoutTraceTrans::getCreatedTime);
        IPage<SpoutTraceTrans> pageResult = spoutTraceTransMapper.selectPage(page, queryWrapper);
        return ResponseResult.success(pageResult);
    }
    /**
     * 参数赋值
     * @param spoutTraceTransDTO
     * @param queryWrapper
     */
    void convertListParam(SpoutTraceTransDTO spoutTraceTransDTO, LambdaQueryWrapper<SpoutTraceTrans> queryWrapper) {
        queryWrapper.eq(SpoutTraceTrans::getIsDeleted,Constant.IS_DELETED.NOT_DELETED);
        if(!StringUtils.isEmpty(spoutTraceTransDTO.getSkuCode())){
            queryWrapper.eq(SpoutTraceTrans::getSkuCode,spoutTraceTransDTO.getSkuCode());
        }
        if(!StringUtils.isEmpty(spoutTraceTransDTO.getGyDoNumber())){
            queryWrapper.eq(SpoutTraceTrans::getGyDoNumber,spoutTraceTransDTO.getGyDoNumber());
        }
        if(!StringUtils.isEmpty(spoutTraceTransDTO.getGyDoNumber())){
            queryWrapper.eq(SpoutTraceTrans::getGyDoNumber,spoutTraceTransDTO.getGyDoNumber());
        }
        if(!StringUtils.isEmpty(spoutTraceTransDTO.getBeadBarcode())){
            queryWrapper.eq(SpoutTraceTrans::getBeadBarcode,spoutTraceTransDTO.getBeadBarcode());
        }
        if(!StringUtils.isEmpty(spoutTraceTransDTO.getQrCode())){
            queryWrapper.eq(SpoutTraceTrans::getQrCode,spoutTraceTransDTO.getQrCode());
        }
        if(!StringUtils.isEmpty(spoutTraceTransDTO.getCreateSp())){
            queryWrapper.eq(SpoutTraceTrans::getCreateSp,spoutTraceTransDTO.getCreateSp());
        }
        if(!StringUtils.isEmpty(spoutTraceTransDTO.getCreateSpname())){
            queryWrapper.like(SpoutTraceTrans::getCreateSpname,spoutTraceTransDTO.getCreateSpname());
        }
        if(!StringUtils.isEmpty(spoutTraceTransDTO.getTimeStampStart())){
            queryWrapper.apply("LEFT(time_stamp, 10) >= {0}",spoutTraceTransDTO.getTimeStampStart());
        }
        if(!StringUtils.isEmpty(spoutTraceTransDTO.getTimeStampEnd())){
            queryWrapper.apply("LEFT(time_stamp, 10) <= {0}",spoutTraceTransDTO.getTimeStampEnd());
        }
    }

    @Override
    public void downloadSpoutTraceData(SpoutTraceTransDTO spoutTraceTransDTO) {
        log.info("downloadSpoutTraceData service params:{}",spoutTraceTransDTO);
        UserUtilVo currentUserData = UserUtil.getCurrentUserData();
        User user = currentUserData.getUser();
        String createSpcode = null;
        if(Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())){
            log.info("listPage user is admin :{}",user);
        }else{
            CustomerInfo customerInfo = currentUserData.getCustomerInfo();
            createSpcode = customerInfo.getCustCode();
        }
        LambdaQueryWrapper<SpoutTraceTrans> queryWrapper = Wrappers.<SpoutTraceTrans>lambdaQuery();
        convertListParam(spoutTraceTransDTO, queryWrapper);
        if(createSpcode != null){
            queryWrapper.eq(SpoutTraceTrans::getCreateSp, createSpcode);
        }
        queryWrapper.orderByDesc(SpoutTraceTrans::getCreatedTime);
        List<SpoutTraceTrans> spoutTraceTransList = spoutTraceTransMapper.selectList(queryWrapper);
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        long startTime = System.currentTimeMillis();
        List<SpoutDataExport> exportList = new ArrayList<>();
        if(!CollectionUtils.isEmpty(spoutTraceTransList)){
            exportList = BeanUtil.copyList(spoutTraceTransList, SpoutDataExport.class);
        }
        String fileName = "服务商转库记录"+"_"+format+".xlsx";
        log.info("=================downloadSpoutTraceData====== for ==== end Total " + (System.currentTimeMillis() - startTime) + " ms");
        try {
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), SpoutDataExport.class, exportList, fileName);
        } catch (IOException e) {
            log.error("downloadSpoutTraceData export error :{}",e);
        }
        log.info("=================downloadSpoutTraceData======exportExcel end Total " + (System.currentTimeMillis() - startTime) + " ms");
    }


}
