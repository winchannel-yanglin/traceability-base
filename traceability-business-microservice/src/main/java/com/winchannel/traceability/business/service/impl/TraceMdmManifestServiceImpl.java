package com.winchannel.traceability.business.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.TraceMdmManifestMapper;
import com.winchannel.traceability.business.service.TraceMdmManifestService;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmManifest;
import org.springframework.stereotype.Service;

@Service
public class TraceMdmManifestServiceImpl extends ServiceImpl<TraceMdmManifestMapper, TraceMdmManifest> implements TraceMdmManifestService {
}
