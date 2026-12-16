package com.winchannel.traceability.business.controller;

import com.winchannel.traceability.business.service.TraceMdmSeriesService;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceMdmSeriesListPage;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmSeries;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author ljs
 * @Title:
 * @Package
 * @Description: 查询花纹信息
 * @date 2021/9/15
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/traceMdmSeries")
@Api(tags = "查询花纹信息")
public class TraceMdmSeriesListController {
    @Resource
    TraceMdmSeriesService traceMdmSeriesService;

    /**
     * @throws
     * @Description: 分页查询产品对应花纹信息
     * @author ljs
     * @date 2021/9/8
     */
    @ApiOperation(value = "分页查询产品对应花纹信息", notes = "分页查询产品对应花纹信息", produces = "application/json")
    @PostMapping(value = "/traceMdmSeriesListPage")
    public ResponseResult traceMdmSeriesListPage(@RequestBody TraceMdmSeriesListPage traceMdmSeriesListPage) {
        try {
            return traceMdmSeriesService.traceMdmSeriesListPage(traceMdmSeriesListPage);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @throws
     * @Description: 根据id获取花纹详情
     * @author ljs
     * @date 2021/9/8
     */
    @ApiOperation(value = "根据id获取花纹详情", notes = "根据id获取花纹详情", produces = "application/json")
    @PostMapping(value = "/getTraceMdmSeriesById/{id}")
    public ResponseResult getTraceMdmSeriesById(@PathVariable Integer id) {
        try {
            TraceMdmSeries byId = traceMdmSeriesService.getById(id);
            return ResponseResult.seccess(byId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 编辑花纹信息
     * @author ljs
     * @date 2021/9/8
     */
    @ApiOperation(value = "编辑花纹信息", notes = "编辑花纹信息", produces = "application/json")
    @PostMapping(value = "/updateTraceMdmSeries")
    public ResponseResult updateTraceMdmSeries(@RequestBody TraceMdmSeries traceMdmSeries) {
        try {
            boolean update = traceMdmSeriesService.saveOrUpdate(traceMdmSeries);
            return ResponseResult.seccess(update);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @throws
     * @Description: 新增产品数据表
     * @author ljs
     * @date 2021/9/8
     */
    @ApiOperation(value = "新增花纹信息", notes = "新增花纹信息", produces = "application/json")
    @PostMapping(value = "/saveTraceMdmSeries")
    public ResponseResult saveTraceMdmSeries(@RequestBody TraceMdmSeries traceMdmSeries) {
        try {
            return this.traceMdmSeriesService.saveTraceMdmProduct(traceMdmSeries);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 逻辑删除花纹信息
     * @throws
     * @author ljs
     * @date 2021/9/15
     */
    @ApiOperation(value=" 逻辑删除花纹信息", notes=" 逻辑删除花纹信息",produces = "application/json")
    @PostMapping(value = "/deletedTraceMdmSeries/{id}")
    public ResponseResult deletedTraceMdmSeries(@PathVariable Integer id){
        try {
            boolean b = traceMdmSeriesService.removeById(id);
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }
}
