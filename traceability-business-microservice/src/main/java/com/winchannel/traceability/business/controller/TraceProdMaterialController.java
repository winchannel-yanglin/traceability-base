package com.winchannel.traceability.business.controller;

import com.winchannel.traceability.business.service.TraceProdMaterialService;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceProdMaterialListPageDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author ljs
 * @Title:
 * @Package
 * @Description: 条形码主数据
 * @date 2021/9/14
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/traceProdMaterial")
@Api(tags = "条形码主数据")
public class TraceProdMaterialController {

    @Autowired
    TraceProdMaterialService traceProdMaterialService;

    /**
     * @throws
     * @Description: 分页查询条形码主数据
     * @author ljs
     * @date 2021/9/14
     */
    @ApiOperation(value = "分页查询条形码主数据", notes = "分页查询条形码主数据", produces = "application/json")
    @PostMapping(value = "/traceProdMaterialListPage")
    public ResponseResult traceProdMaterialListPage(@RequestBody TraceProdMaterialListPageDto traceProdMaterialListPageDto) {
        try {
            return traceProdMaterialService.traceProdMaterialListPage(traceProdMaterialListPageDto);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("traceProdMaterialListPage error :{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "导入条形码主数据", notes = "导入条形码主数据", produces = "application/json")
    @PostMapping(value = "/importProdMateriaFile")
    public ResponseResult importProdMateriaFile(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return traceProdMaterialService.importProdMateriaFile(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("importProdMateriaFile error :{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "导入条形码主数据模板下载", notes = "导入条形码主数据模板下载", produces = "application/json")
    @PostMapping(value = "/downloadProdMaterialFileTemplate")
    public void downloadTraceProdMaterialOeVsRpFileTemplateFile() {
        traceProdMaterialService.downloadProdMaterialFileTemplateFile();

    }
}
