package com.winchannel.traceability.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.business.mapper.TraceMdmQrCodeMapper;
import com.winchannel.traceability.business.mapper.TransDataStatisticsMapper;
import com.winchannel.traceability.business.service.TransDataStatisticsService;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.DataStatisticsDto;
import com.winchannel.traceability.commons.domain.traceability.model.TransDataStatistics;
import com.winchannel.traceability.commons.domain.traceability.vo.DataStatisticsVo;
import com.winchannel.traceability.commons.domain.traceability.vo.GetDataStatisticsVo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.TypeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * @Auther: 你的名字
 * @Date: 2021/11/05/16:23
 * @Description:
 */
@Service
@Slf4j
public class TransDataStatisticsServiceImpl extends ServiceImpl<TransDataStatisticsMapper, TransDataStatistics> implements TransDataStatisticsService {
    @Resource
    TraceMdmQrCodeMapper traceMdmQrCodeMapper;
    @Resource
    TransDataStatisticsMapper transDataStatisticsMapper;


    @Override
    public void insertData() {
        List<DataStatisticsVo> dataStatistics = traceMdmQrCodeMapper.getDataStatistics();
        if (dataStatistics != null && dataStatistics.size() > 0){
            for (DataStatisticsVo dataStatistic : dataStatistics) {
                TransDataStatistics transDataStatistics = new TransDataStatistics();
                BeanUtils.copyProperties(dataStatistic,transDataStatistics);
//                transDataStatistics.setSapMaterialNumber(dataStatistic.getSapMaterialNumber());
//                transDataStatistics.setGyDoNumber(dataStatistic.getGyDoNumber());
//                transDataStatistics.setBeadBarcode(dataStatistic.getBeadBarcode());
//                transDataStatistics.setQrCode(dataStatistic.getQrCode());
//                transDataStatistics.setGroupingQrCode(dataStatistic.getGroupingQrCode());
//                transDataStatistics.setCdcOutFactoryName(dataStatistic.getCdcOutFactoryName());
//                transDataStatistics.setCdcOutGpsLat(dataStatistic.getCdcOutGpsLat());
//                transDataStatistics.setCdcOutGpsLon(dataStatistic.getCdcOutGpsLon());
//                transDataStatistics.setSpInFactoryName(dataStatistic.getSpInFactoryName());
//                transDataStatistics.setSpInGpsLat(dataStatistic.getSpInGpsLat());
//                transDataStatistics.setSpInGpsLon(dataStatistic.getSpInGpsLon());
//                transDataStatistics.setSpOutFactoryName(dataStatistic.getSpOutFactoryName());
//                transDataStatistics.setSpOutGpsLat(dataStatistic.getSpOutGpsLat());
//                transDataStatistics.setSpOutGpsLon(dataStatistic.getSpOutGpsLon());
//                transDataStatistics.setSpCode(dataStatistic.getSpCode());
//                transDataStatistics.setSpName(dataStatistic.getSpName());
//                transDataStatistics.setSpInboundTime(dataStatistic.getSpInboundTime());
//                transDataStatistics.setSpOutboundTime(dataStatistic.getSpOutboundTime());
//                transDataStatistics.setOrderNo(dataStatistic.getOrderNo());
//                transDataStatistics.setRtlInFactoryName(dataStatistic.getRtlInFactoryName());
//                transDataStatistics.setRtlInGpsLat(dataStatistic.getRtlInGpsLat());
//                transDataStatistics.setRtlInGpsLon(dataStatistic.getRtlInGpsLon());
//                transDataStatistics.setRtlOutFactoryName(dataStatistic.getRtlOutFactoryName());
//                transDataStatistics.setRtlOutGpsLat(dataStatistic.getRtlOutGpsLat());
//                transDataStatistics.setRtlOutGpsLon(dataStatistic.getRtlOutGpsLon());
//                transDataStatistics.setCustName(dataStatistic.getCustName());
//                transDataStatistics.setRetailInboundTime(dataStatistic.getRetailInboundTime());
//                transDataStatistics.setRetailOutboundTime(dataStatistic.getRetailOutboundTime());
//                transDataStatistics.setCompleteFlag(dataStatistic.getCompleteFlag());
//                transDataStatistics.setIntegralFlag(dataStatistic.getIntegralFlag());
//                transDataStatistics.setProductionWeek(dataStatistic.getProductionWeek());
                transDataStatistics.setCreatedTime(new Date());
                transDataStatisticsMapper.insert(transDataStatistics);
            }
        }
    }

    @Override
    public void insertByTime() {
        long startTime = System.currentTimeMillis();
        List<DataStatisticsVo> dataStatisticsVoList = traceMdmQrCodeMapper.getDataStatisticsByTime();
        log.info("=================getDataStatistics======DataStatisticsVo star Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (dataStatisticsVoList != null && dataStatisticsVoList.size() > 0){
            for (DataStatisticsVo dataStatisticsVo : dataStatisticsVoList) {
                TransDataStatistics transDataStatistics = new TransDataStatistics();
                BeanUtils.copyProperties(dataStatisticsVo,transDataStatistics);
                transDataStatistics.setCreatedTime(new Date());
                QueryWrapper<TransDataStatistics> qw = new QueryWrapper<>();
                qw.eq("qr_code",transDataStatistics.getQrCode());
                TransDataStatistics statistics = transDataStatisticsMapper.selectOne(qw);
                if (statistics == null) {
                    transDataStatisticsMapper.insert(transDataStatistics);
                }else {
                    UpdateWrapper<TransDataStatistics> uw = new UpdateWrapper<>();
                    uw.eq("qr_code",transDataStatistics.getQrCode());
                    transDataStatisticsMapper.update(transDataStatistics,uw);
                }
            }
        }
        log.info("=================getDataStatistics======DataStatisticsVo end Total " + (System.currentTimeMillis() - startTime) + " ms");
    }

    @Override
    public ResponseResult getDataStatistics(DataStatisticsDto dataStatisticsDto,String pageType) throws JsonProcessingException {
        long startTime = System.currentTimeMillis();
        log.info("TraceMdmQrCodeServiceImpl-getDataStatistics 请求： " + dataStatisticsDto);
        GetDataStatisticsVo getDataStatisticsVo = new GetDataStatisticsVo();
        Integer offset=null;
        Integer size=null;
//        Page<DataStatisticsVo> page=new Page<>(dataStatisticsDto.getPageNum(),dataStatisticsDto.getPageSize());
        String spCodeList =null;
        UserUtilVo userData = UserUtil.getUserData();
        User user = userData.getUser();
        if(!Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())){
            spCodeList = TypeUtil.listToString(userData.getUserDataPermission());
        }
        if (StringUtils.isNotBlank(dataStatisticsDto.getSpName())) {
            dataStatisticsDto.setSpName(dataStatisticsDto.getSpName() + "%");
        }
        Integer integer = baseMapper.getDataStatisticsCount(dataStatisticsDto,spCodeList);
        if(Constant.PAGETYPE.PAGETYPE_YES.equalsIgnoreCase(pageType)){
            offset = (dataStatisticsDto.getPageNum() - 1) * dataStatisticsDto.getPageSize();
            size = dataStatisticsDto.getPageSize();
            //总页数
            Integer totalPage = (integer + size -1) / size;
            getDataStatisticsVo.setPages(totalPage);
        }
        log.info("=================getDataStatistics======DataStatisticsVo star Total " + (System.currentTimeMillis() - startTime) + " ms");
        List<DataStatisticsVo> list = transDataStatisticsMapper.getDataStatistics(dataStatisticsDto,spCodeList, offset, size );
        log.info("=================getDataStatistics======DataStatisticsVo end Total " + (System.currentTimeMillis() - startTime) + " ms");
        getDataStatisticsVo.setPageNum(dataStatisticsDto.getPageNum());
        getDataStatisticsVo.setPageSize(dataStatisticsDto.getPageSize());
        getDataStatisticsVo.setTotal(integer);
        getDataStatisticsVo.setList(list);
        getDataStatisticsVo.setSize(list.size());
        log.info("=================getDataStatistics======getDataStatisticsVo end Total " + (System.currentTimeMillis() - startTime) + " ms");
        return new ResponseResult(getDataStatisticsVo);
    }


}
