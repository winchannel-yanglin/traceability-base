package com.winchannel.traceability.business.service;

import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface UploadService {

    public void downloadFileTemplateFile(String templateType);

    ResponseResult uploadTraceLablePattern(MultipartFile multipartFile) throws IOException;

    ResponseResult uploadTraceLableQrcode(MultipartFile multipartFile) throws IOException;

    ResponseResult uploadTraceMdmProduct(MultipartFile multipartFile) throws IOException;

    ResponseResult uploadTraceMdmSeries(MultipartFile multipartFile) throws IOException;

    ResponseResult uploadTraceProdMaterialOevsrp(MultipartFile multipartFile) throws IOException;

    ResponseResult uploadTraceMdmQrCodeHash(MultipartFile multipartFile) throws IOException;

    ResponseResult uploadTraceProdMaterial(MultipartFile multipartFile) throws IOException;

    public void downloadTraceLablePatternTemplateFile();

    public void downloadTraceLableQrcodeTemplateFile();

    public void downloadTraceMdmProductTemplateFile();

    public void downloadTraceMdmSeriesTemplateFile();

    public void downloadTraceProdMaterialOevsrpTemplateFile();

    public void downloadTraceMdmQrCodeHashTemplateFile();

    public void downloadTraceProdMaterialTemplateFile();
}
