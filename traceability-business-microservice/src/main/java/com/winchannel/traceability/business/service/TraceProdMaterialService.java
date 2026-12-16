package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.file.dto.UploadFileBatchDto;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceProdMaterialListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceProdMaterial;
import com.winchannel.traceability.commons.domain.upload.dto.TraceProdMaterialImportDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/6/179:25
 */
public interface TraceProdMaterialService extends IService<TraceProdMaterial> {

    ResponseResult saveTraceProdMaterialForCSV(List<Map<String,Object>> list);

    ResponseResult selectTraceProdMaterialByBrCode(String brCode);

    ResponseResult selectTraceProdMaterialByBrCodeList(List<String> brCode);

    void sysnProdMaterial(UploadFileBatchDto uploadFileBatchDto);

    void sysnProdMaterialFile(UploadFileBatchDto uploadFileBatchDto) throws Exception;

    void testFile(MultipartFile multipartFile) throws Exception;

    void saveProdectData();

    ResponseResult traceProdMaterialListPage(TraceProdMaterialListPageDto traceProdMaterialListPageDto);

    List<TraceProdMaterial> syncProdMaterialBySftp(List<Map<String,Object>> list,String fileName);

    ResponseResult importProdMateriaFile(MultipartFile multipartFile)throws Exception;

    void downloadProdMaterialFileTemplateFile();

    ResponseResult uploadTraceProdMaterial(List<TraceProdMaterialImportDto> list);

    List<TraceProdMaterial> getAllBarcode();

    List<TraceProdMaterial> getByBarcode(String barcode);
}
