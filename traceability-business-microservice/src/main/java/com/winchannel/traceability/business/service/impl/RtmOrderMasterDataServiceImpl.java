package com.winchannel.traceability.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.RtmOrderMasterDataMapper;
import com.winchannel.traceability.business.service.RtmOrderMasterDataDetailsService;
import com.winchannel.traceability.business.service.RtmOrderMasterDataService;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.SaveRtmOrderMasterDataDto;
import com.winchannel.traceability.commons.domain.traceability.model.RtmOrderMasterData;
import com.winchannel.traceability.commons.domain.traceability.model.RtmOrderMasterDataDetails;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import net.sf.cglib.beans.BeanCopier;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
@Slf4j
public class RtmOrderMasterDataServiceImpl extends ServiceImpl<RtmOrderMasterDataMapper, RtmOrderMasterData>  implements RtmOrderMasterDataService {

    @Resource
    RtmOrderMasterDataDetailsService rtmOrderMasterDataDetailsService;

    @Override
    @Transactional
    public ResponseResult saveRtmOrderMasterData(SaveRtmOrderMasterDataDto saveRtmOrderMasterDataDto) {
        log.info("=================RtmOrderMasterDataServiceImpl====== saveRtmOrderMasterData star  " +saveRtmOrderMasterDataDto);

        QueryWrapper<RtmOrderMasterData> rtmOrderMasterDataQueryWrapper = new QueryWrapper();
        rtmOrderMasterDataQueryWrapper.in("order_no", saveRtmOrderMasterDataDto.getOrderNo());
        List<RtmOrderMasterData> rtmOrderMasterDataList = this.baseMapper.selectList(rtmOrderMasterDataQueryWrapper);
        log.info("=================RtmOrderMasterDataServiceImpl====== saveRtmOrderMasterData    rtmOrderMasterDataList : " +rtmOrderMasterDataList.size());
        if(CollectionUtils.isEmpty(rtmOrderMasterDataList)){
            RtmOrderMasterData rtmOrderMasterData = new RtmOrderMasterData();
            BeanCopier copier = BeanCopier.create(SaveRtmOrderMasterDataDto.class, RtmOrderMasterData.class, false);
            copier.copy(saveRtmOrderMasterDataDto, rtmOrderMasterData, null);
            if(saveRtmOrderMasterDataDto.getSinotransPlantFlag()!= null && saveRtmOrderMasterDataDto.getSinotransPlantFlag()==1){
                rtmOrderMasterData.setSource(Constant.SOURCE.CDC_RDC_LINK);
            }else{
                if(saveRtmOrderMasterDataDto.getSinotransPlantFlag() == null){
                    log.info("RtmOrderMasterDataServiceImpl====== saveRtmOrderMasterData参数异常sinotransPlantFlag参数为空");
                    return ResponseResult.error("sinotransPlantFlag参数不能为空");
                }
                rtmOrderMasterData.setSource(Constant.SOURCE.WAREHOUSE_LINK);
            }
            this.baseMapper.insert(rtmOrderMasterData);
            for (RtmOrderMasterDataDetails rtmOrderMasterDataDetails : saveRtmOrderMasterDataDto.getRtmOrderMasterDataList()) {
                rtmOrderMasterDataDetails.setOrderNo(saveRtmOrderMasterDataDto.getOrderNo());
                rtmOrderMasterDataDetails.setGyDoNumber(saveRtmOrderMasterDataDto.getGyDoNumber());
                rtmOrderMasterDataDetailsService.save(rtmOrderMasterDataDetails);
            }
        }
        return ResponseResult.seccess();
    }
}
