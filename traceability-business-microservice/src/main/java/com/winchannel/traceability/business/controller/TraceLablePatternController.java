package com.winchannel.traceability.business.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.winchannel.traceability.business.service.TraceLablePatternService;
import com.winchannel.traceability.business.service.TraceLableQrcodeService;
import com.winchannel.traceability.business.util.ExcelUtils;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import com.winchannel.traceability.commons.domain.traceability.dto.LablePatternListPageDto;
import com.winchannel.traceability.commons.domain.traceability.dto.LableQrcodeListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceLablePattern;
import com.winchannel.traceability.commons.domain.traceability.model.TraceLableQrcode;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmProduct;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author liuhaowen
 * @since 2021-08-11
 */
@Slf4j
@RestController
@RequestMapping("/api/traceability/lablePattern")
@Api(tags = "标签、花纹导入")
public class TraceLablePatternController {

    @Autowired
    TraceLablePatternService traceLablePatternService;

    @Autowired
    TraceLableQrcodeService traceLableQrcodeService;

    /**
     * @Description: 分页查询标签、花纹、SKU
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @ApiOperation(value="分页查询标签、花纹、SKU", notes="分页查询标签、花纹、SKU",produces = "application/json")
    @PostMapping(value = "/lablePatternListPage")
    public ResponseResult lablePatternListPage(@RequestBody LablePatternListPageDto lablePatternListPageDto){
        try {
            ResponseResult responseResult = traceLablePatternService.selectLablePatter(lablePatternListPageDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 分页查询标签、QRCode
     * @throws
     * @author liuhaowen
     * @date 2021/8/12 17:47
     */
    @ApiOperation(value="分页查询标签、QRCode", notes="分页查询标签、QRCode",produces = "application/json")
    @PostMapping(value = "/lableQrcodeListPage")
    public ResponseResult lableQrcodeListPage(@RequestBody LableQrcodeListPageDto lableQrcodeListPageDto){
        try {
            ResponseResult responseResult = traceLableQrcodeService.selectLableQrcode(lableQrcodeListPageDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 编辑标签_花纹
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @ApiOperation(value="修改标签_花纹", notes="编辑标签_花纹",produces = "application/json")
    @PostMapping(value = "/updateTraceLablePattern")
    public ResponseResult updateTraceLablePattern(@RequestBody TraceLablePattern traceLablePattern){
        try {
            boolean update = traceLablePatternService.saveOrUpdate(traceLablePattern);
            return ResponseResult.seccess(update);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 编辑标签_QrCode
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @ApiOperation(value="修改标签_QrCode", notes="编辑标签_QrCode",produces = "application/json")
    @PostMapping(value = "/updateTraceLableQrcode")
    public ResponseResult updateTraceLableQrcode(@RequestBody TraceLableQrcode traceLableQrcode){
        try {
            boolean update = traceLableQrcodeService.saveOrUpdate(traceLableQrcode);
            return ResponseResult.seccess(update);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
    * @Description: 根据id获取标签_花纹
    * @throws
    * @author liuhaowen
    * @date 2021/8/16 16:33
    */
    @ApiOperation(value="根据id获取标签_花纹", notes="根据id获取标签_花纹",produces = "application/json")
    @PostMapping(value = "/getTraceLablePatternById/{id}")
    public ResponseResult getTraceLablePatternById(@PathVariable Integer id){
        try {
            TraceLablePattern byId = traceLablePatternService.getById(id);
            return ResponseResult.seccess(byId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 根据id获取标签_花纹
     * @throws
     * @author liuhaowen
     * @date 2021/8/16 16:33
     */
    @ApiOperation(value="根据id获取标签_QrCode", notes="根据id获取标签_QrCode",produces = "application/json")
    @PostMapping(value = "/getTraceLableQrcodeById/{id}")
    public ResponseResult getTraceLableQrcodeById(@PathVariable Integer id){
        try {
            TraceLableQrcode byId = traceLableQrcodeService.getById(id);
            return ResponseResult.seccess(byId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
    * @Description: 导入标签_花纹数据
    * @throws
    * @author liuhaowen
    * @date 2021/8/16 16:38
    */
    @ApiOperation(value="导入标签_花纹数据", notes="导入标签_花纹数据",produces = "application/json")
    @PostMapping(value = "/uploadTraceLablePattern")
    public ResponseResult uploadTraceLablePattern(@RequestParam("file") MultipartFile multipartFile) {
        try {
            //解析excel文件
            List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);

            return ResponseResult.seccess();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 新增标签管理
     * @author ljs
     * @date 2021/10/12
     */
    @ApiOperation(value = "新增标签管理", notes = "新增标签管理", produces = "application/json")
    @PostMapping(value = "/saveLablePatter")
    public ResponseResult saveLablePatter(@RequestBody TraceLablePattern traceLablePattern) {
        try {
            return this.traceLablePatternService.saveLablePatter(traceLablePattern);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }
}
