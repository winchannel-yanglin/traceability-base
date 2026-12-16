package com.winchannel.traceability.business.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceMdmQrCodeHashListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCodeHash;
import com.winchannel.traceability.commons.domain.upload.dto.TraceMdmQrCodeHashImportDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
public interface TraceMdmQrCodeHashService extends IService<TraceMdmQrCodeHash> {
    void syncRecData();

    ResponseResult uploadQrCodeHash(MultipartFile multipartFile) throws IOException;

    ResponseResult traceMdmQrCodeHashListPage(TraceMdmQrCodeHashListPageDto traceMdmQrCodeHashListPageDto);

    ResponseResult importTraceMdmQrCodeFile (MultipartFile multipartFile) throws Exception;

    void downloadTraceMdmQrCodeFileTemplateFile();

    ResponseResult uploadTraceMdmQrCodeHash(List<TraceMdmQrCodeHashImportDto> list);

    List<TraceMdmQrCodeHash> getByQrCode(String qrCode);
}
