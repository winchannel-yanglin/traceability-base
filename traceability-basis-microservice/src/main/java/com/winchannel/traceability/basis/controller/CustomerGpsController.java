package com.winchannel.traceability.basis.controller;

import com.winchannel.traceability.basis.service.CustomerGpsService;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.CustomerGpsDto;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectCustomerGpsListDto;
import com.winchannel.traceability.commons.domain.traceability.dto.UpdateCustomerGpsByIdDto;
import com.winchannel.traceability.commons.domain.traceability.vo.CustomerGpsCommonVo;
import com.winchannel.traceability.commons.domain.traceability.vo.SelectCustomerGpsListVo;
import com.winchannel.traceability.commons.domain.user.dto.UserBaseDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.JsonUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.util.List;


@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/customerGps")
@Api(tags = "门店仓库操作")
public class CustomerGpsController {

    @Autowired
    CustomerGpsService customerGpsService;


    /**
     * 查询列表
     *
     * @param selectCustomerGpsListDto
     * @return
     */
    @PostMapping(value = "/selectCustomerGpsList")
    public ResponseResult selectCustomerGpsList(@RequestBody SelectCustomerGpsListDto selectCustomerGpsListDto) {
        try {
            return this.customerGpsService.selectCustomerGpsList(selectCustomerGpsListDto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * 查看详情
     *
     * @param
     * @return
     */
    @PostMapping(value = "/selectCustomerGpsById/{id}")
    public ResponseResult selectCustomerGpsById(@PathVariable Integer id) {
        try {
            return new ResponseResult(this.customerGpsService.getById(id));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * 修改
     *
     * @param
     * @return
     */
    @PostMapping(value = "/updateCustomerGpsById")
    public ResponseResult updateCustomerGpsById(@RequestBody UpdateCustomerGpsByIdDto UpdateCustomerGpsByIdDto) {
        try {
            return this.customerGpsService.updateCustomerGpsById(UpdateCustomerGpsByIdDto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }
    // ----------------------------------------分割线 门店 -------------------------------------------
    /**
     *@description 
     *@params  新增门店
     *@return  
     *@author dyq
     *@date  2022/11/17
     */
    @ApiOperation(value = "新增门店", notes = "新增门店", produces = "application/json")
    @PostMapping(value = "/addRelCustomerinfoAndGps")
    public ResponseResult addRelCustomerinfoAndGps(@Validated @RequestBody CustomerGpsDto customerGpsDto) {
        customerGpsDto.setCustType(Constant.USER_TYPE.SUER_RETAILER);
        return customerGpsService.addCustomerinfoAndGps(customerGpsDto);
    }
    
    /**
     *@description  门店查询接口
     *@author dyq
     *@date  2022/11/18
     */
    @ApiOperation(value = "门店查询接口", notes = "门店查询接口", produces = "application/json",response = SelectCustomerGpsListVo.class)
    @PostMapping(value = "/selectRelCustomerGpsList")
    public ResponseResult selectRelCustomerGpsList(@RequestBody SelectCustomerGpsListDto selectCustomerGpsListDto) {
        selectCustomerGpsListDto.setCustType(Constant.USER_TYPE.SUER_RETAILER);
        return this.customerGpsService.selectRelOrSpCustomerGpsList(selectCustomerGpsListDto);
    }

    @ApiOperation(value = "服务商仓库删除接口", notes = "门服务商仓库删除接口", produces = "application/json")
    @PostMapping(value = "/deleteCustomerGpsById")
    public ResponseResult deleteCustomerGpsById(@RequestParam("id") Integer id) {
        log.info("==####删除服务商仓库入参，id:{}",id);
        try {
            return this.customerGpsService.deleteCustomerGpsById(id);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("==####服务商仓库删除异常，msg:{}",e.getMessage());
            return ResponseResult.error();
        }
    }


    @ApiOperation(value = "导入模板下载", notes = "导入模板下载", produces = "application/json")
    @PostMapping(value = "/downloadCustomerGpsFileTemplateFile")
    public void downloadCustomerGpsFileTemplateFile() {
        customerGpsService.downloadCustomerGpsFileTemplateFile(Constant.USER_TYPE.SUER_RETAILER);
    }


    @PostMapping(value = "/uploadRelCustomerinfoAndGps")
    public ResponseResult uploadRelCustomerinfoAndGps(@RequestParam("file") MultipartFile multipartFile) throws Exception {
        return this.customerGpsService.uploadRelCustomerinfoAndGps(multipartFile,Constant.USER_TYPE.SUER_RETAILER);
    }

    @ApiOperation(value = "门店详情接口信息",notes = "门店查询详情信息")
    @PostMapping(value = "/selectRelCustomerinfoAndGpsDetail/{id}")
    public ResponseResult<CustomerGpsCommonVo> selectRelCustomerinfoAndGpsDetail(@PathVariable @NotNull(message = "id不能为空") Integer id) {
       return customerGpsService.selectCustomerinfoAndGpsDetail(id);
    }

    @ApiOperation(value = "门店修改接口信息",notes = "门店修改接口信息")
    @PostMapping(value = "/updateRelCustomerinfoAndGps")
    public ResponseResult updateRelCustomerinfoAndGps(@RequestBody UpdateCustomerGpsByIdDto UpdateCustomerGpsByIdDto) {
        return customerGpsService.updateCustomerinfoAndGps(UpdateCustomerGpsByIdDto);
    }

    @ApiOperation(value = "门店删除坐标接口信息",notes = "门店删除坐标接口信息")
    @PostMapping(value = "/deleteRelCustomerinfoAndGps/{id}")
    public ResponseResult deleteRelCustomerinfoAndGps(@PathVariable(value = "id")Integer id ) {
        return ResponseResult.seccess(customerGpsService.removeById(id)) ;
    }
    // --------------------------------------分割线 服务商 -----------------------------------------------
    /**
     *@description
     *@params  新增服务商
     *@return
     *@author dyq
     *@date  2022/11/17
     */
    @ApiOperation(value = "新增服务商", notes = "新增服务商", produces = "application/json")
    @PostMapping(value = "/addSPCustomerinfoAndGps")
    public ResponseResult addSPCustomerinfoAndGps(@Validated @RequestBody CustomerGpsDto customerGpsDto) {
        log.info("==####新增服务商，addSPCustomerinfoAndGps：{}", JsonUtil.toJSONString(customerGpsDto));
        customerGpsDto.setCustType(Constant.USER_TYPE.SUER_SP);
        return customerGpsService.addCustomerinfoAndGps(customerGpsDto);
    }
    
    /**
     *@description 服务商查询接口
     *@author dyq
     *@date  2022/11/18
     */
    @ApiOperation(value = "服务商查询接口", notes = "服务商查询接口", produces = "application/json")
    @PostMapping(value = "/selectSPCustomerGpsList")
    public ResponseResult selectSPCustomerGpsList(@RequestBody SelectCustomerGpsListDto selectCustomerGpsListDto) {
        log.info("==####服务商查询接口，selectSPCustomerGpsList：{}", JsonUtil.toJSONString(selectCustomerGpsListDto));
        selectCustomerGpsListDto.setCustType(Constant.USER_TYPE.SUER_SP);
        return this.customerGpsService.selectRelOrSpCustomerGpsList(selectCustomerGpsListDto);
    }
    @ApiOperation(value = "服务商excel下载模板",notes = "服务商excel下载模板")
    @PostMapping(value = "/uploadSpCustomerinfoAndGps")
    public ResponseResult uploadSpCustomerinfoAndGps(@RequestParam("file") MultipartFile multipartFile) throws Exception {
       return this.customerGpsService.uploadSpCustomerinfoAndGps(multipartFile,Constant.USER_TYPE.SUER_SP);
    }

    @ApiOperation(value = "服务商详情接口信息",notes = "服务商详情接口信息")
    @PostMapping(value = "/selectSpCustomerinfoAndGpsDetail/{id}")
    public ResponseResult<CustomerGpsCommonVo> selectSpCustomerinfoAndGpsDetail(@PathVariable @NotNull(message = "id不能为空") Integer id) {
        log.info("==####服务商详情接口信息，selectSpCustomerinfoAndGpsDetail：{}", id);
        return customerGpsService.selectCustomerinfoAndGpsDetail(id);
    }


    @ApiOperation(value = "服务商修改接口信息",notes = "服务商修改接口信息")
    @PostMapping(value = "/updateSpCustomerinfoAndGps")
    public ResponseResult updateSpCustomerinfoAndGps(@RequestBody UpdateCustomerGpsByIdDto UpdateCustomerGpsByIdDto) {
        log.info("==####服务商修改接口信息，updateSpCustomerinfoAndGps入参：{}", JsonUtil.toJSONString(UpdateCustomerGpsByIdDto));
        return customerGpsService.updateCustomerinfoAndGps(UpdateCustomerGpsByIdDto);
    }

    @ApiOperation(value = "sp删除坐标接口信息",notes = "sp删除坐标接口信息")
    @PostMapping(value = "/deleteSpCustomerinfoAndGps/{id}")
    public ResponseResult deleteSpCustomerinfoAndGps(@PathVariable(value = "id")Integer id ) {
        return ResponseResult.seccess(customerGpsService.removeById(id)) ;
    }


    @ApiOperation(value = "根据地址查询经纬度信息",notes = "根据地址查询经纬度信息")
    @PostMapping(value = "/findGpsLonLanByaddress")
    public ResponseResult findGpsLonLanByaddress(@RequestBody SelectCustomerGpsListDto selectCustomerGpsListDto) {
        ResponseResult responseResult =  customerGpsService.findGpsLonLanByaddress(selectCustomerGpsListDto.getAddress());
        return responseResult;
    }


    @ApiOperation(value = "sp导入模板下载", notes = "sp导入模板下载", produces = "application/json")
    @PostMapping(value = "/downloadSpCustomerGpsFileTemplateFile")
    public void downloadSpCustomerGpsFileTemplateFile() {
        customerGpsService.downloadCustomerGpsFileTemplateFile(Constant.USER_TYPE.SUER_SP);
    }

    @ApiOperation(value = "新增账号信息，服务商账号、门店账号", notes = "新增账号信息，服务商账号、门店账号", produces = "application/json")
    @PostMapping(value = "/addUser")
    public ResponseResult addUser(@RequestBody List<UserBaseDto> userList) {
        return customerGpsService.addUser(userList);
    }

}
