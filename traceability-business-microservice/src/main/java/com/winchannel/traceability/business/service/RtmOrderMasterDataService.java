package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.SaveRtmOrderMasterDataDto;
import com.winchannel.traceability.commons.domain.traceability.model.RtmOrderMasterData;
import com.winchannel.traceability.commons.response.ResponseResult;

public interface RtmOrderMasterDataService extends IService<RtmOrderMasterData> {
    ResponseResult saveRtmOrderMasterData(SaveRtmOrderMasterDataDto saveRtmOrderMasterDataDto);
}
