package com.winchannel.traceability.business.controller;

import com.winchannel.traceability.business.service.TraceMdmProductService;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceMdmProductListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmProduct;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * @Auther: 你的名字
 * @Date: 2021/06/19/14:31
 * @Description:
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/MdmProduct")
@Api(tags = "查询商品主数据")
public class TraceMdmProductController {

    @Autowired
    private TraceMdmProductService traceMdmProductService;

    @ApiOperation(value = "更新商品名称", notes = "更新商品名称", produces = "application/json")
    @PostMapping(value = "/updateSkuName")
    public ResponseResult updateSkuName(){
        try {
            traceMdmProductService.updateSkuName();
            return new ResponseResult("null");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 分页查询产品信息
     * @author ljs
     * @date 2021/9/8
     */
    @ApiOperation(value = "分页查询产品信息", notes = "分页查询产品信息", produces = "application/json")
    @PostMapping(value = "/traceMdmProductListPage")
    public ResponseResult traceMdmProductListPage(@RequestBody TraceMdmProductListPageDto traceMdmProductListPageDto) {
        try {
            return traceMdmProductService.traceMdmProductListPage(traceMdmProductListPageDto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 根据id获取产品详情
     * @author ljs
     * @date 2021/9/8
     */
    @ApiOperation(value = "根据id获取产品详情", notes = "根据id获取产品详情", produces = "application/json")
    @PostMapping(value = "/getTraceMdmProductListById/{id}")
    public ResponseResult getTraceMdmProductListById(@PathVariable Integer id) {
        try {
            TraceMdmProduct byId = traceMdmProductService.getById(id);
            return ResponseResult.seccess(byId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }




    /**
     * @throws
     * @Description: 编辑产品数据表
     * @author ljs
     * @date 2021/9/8
     */
    @ApiOperation(value = "编辑产品数据表", notes = "编辑产品数据表", produces = "application/json")
    @PostMapping(value = "/updateTraceMdmProduct")
    public ResponseResult updateTraceMdmProduct(@RequestBody TraceMdmProduct traceMdmProduct) {
        try {
            boolean update = traceMdmProductService.saveOrUpdate(traceMdmProduct);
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
    @ApiOperation(value = "新增产品数据表", notes = "新增产品数据表", produces = "application/json")
    @PostMapping(value = "/saveTraceMdmProduct")
    public ResponseResult saveTraceMdmProduct(@RequestBody TraceMdmProduct traceMdmProduct) {
        try {
            return this.traceMdmProductService.saveTraceMdmProduct(traceMdmProduct);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 逻辑删除产品
     * @throws
     * @author ljs
     * @date 2021/9/15
     */
    @ApiOperation(value=" 逻辑删除产品", notes=" 逻辑删除产品",produces = "application/json")
    @PostMapping(value = "/deletedTraceMdmProduct/{id}")
    public ResponseResult deletedTraceMdmProduct(@PathVariable Integer id){
        try {
            boolean b = traceMdmProductService.removeById(id);
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

}
