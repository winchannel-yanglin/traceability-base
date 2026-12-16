package com.winchannel.traceability.business.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.RtmOrderMasterDataDetailsMapper;
import com.winchannel.traceability.business.service.RtmOrderMasterDataDetailsService;
import com.winchannel.traceability.commons.domain.traceability.model.RtmOrderMasterDataDetails;
import org.springframework.stereotype.Service;

@Service
public class RtmOrderMasterDataDetailsServiceImpl extends ServiceImpl<RtmOrderMasterDataDetailsMapper, RtmOrderMasterDataDetails>  implements RtmOrderMasterDataDetailsService {
}
