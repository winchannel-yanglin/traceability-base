package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.LableQrcodeListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceLableQrcode;
import com.winchannel.traceability.commons.domain.upload.dto.TraceLableQrcodeImportDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author liuhaowen
 * @since 2021-08-11
 */
public interface TraceLableQrcodeService extends IService<TraceLableQrcode> {
    ResponseResult selectLableQrcode(LableQrcodeListPageDto lableQrcodeListPageDto);

    ResponseResult uploadQr(MultipartFile multipartFile) throws IOException;

    void downloadQr() throws IOException;

    List<TraceLableQrcode> saveTraceLableQrcodeByCSV(List<Map<String,Object>> list);

    void downloadMail() throws Exception;

    void downloadSftp() throws Exception;

    ResponseResult uploadTraceLableQrcode(List<TraceLableQrcodeImportDto> list);

    Set<String> getAllQrCodeList();

    boolean existQrCode(String qrCode);

    List<TraceLableQrcode> getByQrCode(String qrCode);
}
