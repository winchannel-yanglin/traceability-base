package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceProdMaterialOeVsRpListPage;
import com.winchannel.traceability.commons.domain.traceability.model.TraceProdMaterialOevsrp;
import com.winchannel.traceability.commons.domain.upload.dto.TraceLableQrcodeImportDto;
import com.winchannel.traceability.commons.domain.upload.dto.TraceProdMaterialOevsrpImportDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface TraceProdMaterialOeVsRpService extends IService<TraceProdMaterialOevsrp> {
    ResponseResult traceMdmSeriesListPage(TraceProdMaterialOeVsRpListPage traceProdMaterialOeVsRpListPage);

    ResponseResult saveTraceProdMaterialOeVsRp(TraceProdMaterialOevsrp traceProdMaterialOevsrp);

    ResponseResult importTraceProdMaterialOeVsRpFile(MultipartFile multipartFile) throws Exception;

    void downloadTraceProdMaterialOeVsRpFileTemplateFile();

    ResponseResult uploadTraceProdMaterialOevsrp(List<TraceProdMaterialOevsrpImportDto> list);
}
