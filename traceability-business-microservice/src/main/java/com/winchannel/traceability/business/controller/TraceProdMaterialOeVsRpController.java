package com.winchannel.traceability.business.controller;

import com.winchannel.traceability.business.service.TraceProdMaterialOeVsRpService;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceProdMaterialOeVsRpListPage;
import com.winchannel.traceability.commons.domain.traceability.model.TraceProdMaterialOevsrp;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * OE和RP关系菜单
 * ljs
 * 2021/9/13
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/oeVsRp")
@Api(tags = "OE和RP关系菜单")
public class TraceProdMaterialOeVsRpController {

    @Autowired
    TraceProdMaterialOeVsRpService traceProdMaterialOevsrpService;


    /**
     * @throws
     * @Description: 分页查询OE和RP关系菜单
     * @author ljs
     * @date 2021/9/13
     */
    @ApiOperation(value = "分页查询OE和RP关系菜单", notes = "分页查询OE和RP关系菜单", produces = "application/json")
    @PostMapping(value = "/traceProdMaterialOeVsRpListPage")
    public ResponseResult traceProdMaterialOeVsRpListPage(@RequestBody TraceProdMaterialOeVsRpListPage traceProdMaterialOeVsRpListPage) {
        try {
            return this.traceProdMaterialOevsrpService.traceMdmSeriesListPage(traceProdMaterialOeVsRpListPage);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("traceProdMaterialOeVsRpListPage error :{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 根据id获取OE和RP关系
     * @author ljs
     * @date 2021/9/13
     */
    @ApiOperation(value = "根据id获取OE和RP关系", notes = "根据id获取OE和RP关系", produces = "application/json")
    @PostMapping(value = "/getTraceProdMaterialOeVsRpById/{id}")
    public ResponseResult getTraceProdMaterialOeVsRpById(@PathVariable Integer id) {
        try {
            TraceProdMaterialOevsrp byId = this.traceProdMaterialOevsrpService.getById(id);
            return ResponseResult.seccess(byId);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("getTraceProdMaterialOeVsRpById error :{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 编辑OE和RP关系
     * @author ljs
     * @date 2021/9/13
     */
    @ApiOperation(value = "编辑OE和RP关系", notes = "编辑OE和RP关系", produces = "application/json")
    @PostMapping(value = "/updateTraceProdMaterialOeVsRp")
    public ResponseResult updateTraceProdMaterialOeVsRp(@RequestBody TraceProdMaterialOevsrp traceProdMaterialOevsrp) {
        try {
            boolean update = this.traceProdMaterialOevsrpService.saveOrUpdate(traceProdMaterialOevsrp);
            return ResponseResult.seccess(update);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("updateTraceProdMaterialOeVsRp error :{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 新增OE和RP关系
     * @author ljs
     * @date 2021/9/13
     */
    @ApiOperation(value = "新增OE和RP关系", notes = "新增OE和RP关系", produces = "application/json")
    @PostMapping(value = "/saveTraceProdMaterialOeVsRp")
    public ResponseResult saveTraceProdMaterialOeVsRp(@RequestBody TraceProdMaterialOevsrp traceProdMaterialOevsrp) {
        try {
            return this.traceProdMaterialOevsrpService.saveTraceProdMaterialOeVsRp(traceProdMaterialOevsrp);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("saveTraceProdMaterialOeVsRp error :{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 逻辑删除OE和RP关系
     * @throws
     * @author ljs
     * @date 2021/9/15
     */
    @ApiOperation(value=" 逻辑删除OE和RP关系", notes=" 逻辑删除OE和RP关系",produces = "application/json")
    @PostMapping(value = "/deletedTraceProdMaterialOeVsRp/{id}")
    public ResponseResult deletedTraceProdMaterialOeVsRp(@PathVariable Integer id){
        try {
            boolean b = traceProdMaterialOevsrpService.removeById(id);
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("deletedTraceProdMaterialOeVsRp error :{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }



    @ApiOperation(value = "导入OE和RP关系", notes = "导入OE和RP关系", produces = "application/json")
    @PostMapping(value = "/importTraceProdMaterialOeVsRpFile")
    public ResponseResult importTraceProdMaterialOeVsRpFile(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return traceProdMaterialOevsrpService.importTraceProdMaterialOeVsRpFile(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("importTraceProdMaterialOeVsRpFile error :{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "导入OE和RP关系模板下载", notes = "导入OE和RP关系模板下载", produces = "application/json")
    @PostMapping(value = "/downloadTraceProdMaterialOeVsRpFileTemplate")
    public void downloadTraceProdMaterialOeVsRpFileTemplateFile() {
        traceProdMaterialOevsrpService.downloadTraceProdMaterialOeVsRpFileTemplateFile();

    }
}
