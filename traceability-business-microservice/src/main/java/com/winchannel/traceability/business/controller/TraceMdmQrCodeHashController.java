package com.winchannel.traceability.business.controller;

import com.winchannel.traceability.business.service.TraceMdmQrCodeHashService;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceMdmQrCodeHashListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCodeHash;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/qrCodeHash")
@Api(tags = "二维码主数据维护")
public class TraceMdmQrCodeHashController {
    @Autowired
    TraceMdmQrCodeHashService traceMdmQrCodeHashService;

    /**
     * @throws
     * @Description: 分页查询标签、花纹、SKU
     * @author ljs
     * @date 2021/8/24
     */
    @ApiOperation(value = "分页查询二维码,SKU", notes = "分页查询二维码,SKU", produces = "application/json")
    @PostMapping(value = "/traceMdmQrCodeHashListPage")
    public ResponseResult traceMdmQrCodeHashListPage(@RequestBody TraceMdmQrCodeHashListPageDto traceMdmQrCodeHashListPageDto) {
        try {
            return traceMdmQrCodeHashService.traceMdmQrCodeHashListPage(traceMdmQrCodeHashListPageDto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 根据id获取二维码详情
     * @author ljs
     * @date 2021/8/24
     */
    @ApiOperation(value = "根据id获取二维码详情", notes = "根据id获取二维码详情", produces = "application/json")
    @PostMapping(value = "/getTraceMdmQrCodeHashById/{id}")
    public ResponseResult getTraceMdmQrCodeHashById(@PathVariable Integer id) {
        try {
            TraceMdmQrCodeHash byId = traceMdmQrCodeHashService.getById(id);
            return ResponseResult.seccess(byId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 编辑二维码
     * @author ljs
     * @date 2021/8/24
     */
    @ApiOperation(value = "编辑二维码", notes = "编辑二维码", produces = "application/json")
    @PostMapping(value = "/updateTraceMdmQrCodeHash")
    public ResponseResult updateTraceMdmQrCodeHash(@RequestBody TraceMdmQrCodeHash traceMdmQrCodeHash) {
        try {
            boolean update = traceMdmQrCodeHashService.saveOrUpdate(traceMdmQrCodeHash);
            return ResponseResult.seccess(update);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }
    @ApiOperation(value = "导入二维码主数据", notes = "导入二维码主数据", produces = "application/json")
    @PostMapping(value = "/importTraceMdmQrCodeFile")
    public ResponseResult importTraceMdmQrCodeFile(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return traceMdmQrCodeHashService.importTraceMdmQrCodeFile(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "导入二维码主数据模板下载", notes = "导入二维码主数据模板下载", produces = "application/json")
    @PostMapping(value = "/downloadTraceMdmQrCodeFileTemplate")
    public void downloadTraceProdMaterialOeVsRpFileTemplateFile() {
        traceMdmQrCodeHashService.downloadTraceMdmQrCodeFileTemplateFile();

    }

}
