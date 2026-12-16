package com.winchannel.traceability.basis.controller;

import com.winchannel.traceability.commons.domain.login.dto.*;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.basis.service.LoginService;
import com.winchannel.traceability.commons.util.JsonUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 登录，退出，修改密码接口
 * @date 2021/4/2611:08
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/auth")
@Api(tags = "登录登出接口")
public class LoginController {

    @Autowired
    LoginService loginService;

    /**
     * @throws
     * @Description: 用户登录服务，并返回用户信息
     * @author liuhaowen
     * @date 2021/4/26 15:55
     */
    @ApiOperation(value = "用户登录服务，并返回用户信息", notes = "用户登录服务，并返回用户信息", produces = "application/json")
    @PostMapping(value = "/userLogin")
    public ResponseResult userLogin(@RequestBody LoginDto loginDto) {
        log.info("==####用户登录，入参：{}", JsonUtil.toJSONString(loginDto));
        try {
            ResponseResult responseResult = loginService.userLogin(loginDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @throws
     * @Description: 用户登录服务，并返回用户信息
     * @author liuhaowen
     * @date 2021/4/26 15:55
     */
    @ApiOperation(value = "用户登出服务，并返回用户信息", notes = "用户登出服务，并返回用户信息", produces = "application/json")
    @PostMapping(value = "/userLoginOut")
    public ResponseResult userLoginOut(@RequestBody LoginOutDto loginOutDto) {
        log.info("==####用户登出服务，入参：{}", JsonUtil.toJSONString(loginOutDto));
        try {
            ResponseResult responseResult = loginService.userLoginOut(loginOutDto.getCode());
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 用户登录服务，并返回用户信息
     * @author liuhaowen
     * @date 2021/4/26 15:55
     */
    @ApiOperation(value = "B2B请求模拟登录", notes = "B2B请求模拟登录", produces = "application/json")
    @PostMapping(value = "/loginForB2B/{custCode}")
    public ResponseResult loginForB2B(@PathVariable String custCode) {
        try {
            ResponseResult responseResult = loginService.loginForB2B(custCode);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 用户登录服务，并返回用户信息
     * @author liuhaowen
     * @date 2021/4/26 15:55
     */
    @ApiOperation(value = "B2B请求返回token", notes = "B2B请求返回token", produces = "application/json")
    @PostMapping(value = "/loginForB2BRetToken")
    public ResponseResult loginForB2BRetToken(@RequestBody LoginForB2BDto loginForB2BDto) {
        try {
            ResponseResult responseResult = loginService.loginForB2B(loginForB2BDto.getCustCode());
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @throws
     * @Description: 用户登录服务，并返回用户信息
     * @author liuhaowen
     * @date 2021/4/26 15:55
     */
    @ApiOperation(value = "B2B请求计算距离", notes = "B2B请求计算距离", produces = "application/json")
    @PostMapping(value = "/caculateDistance")
    public ResponseResult caculateDistance(@RequestBody CaculateDistanceDto caculateDistanceDto) {
        log.info("==####B2B请求计算距离，caculateDistance入参：{}",JsonUtil.toJSONString(caculateDistanceDto));
        try {
            ResponseResult responseResult = loginService.caculateDistance(caculateDistanceDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 定位时效性
     * @author ljs
     * @date 2021/9/8
     */
    @ApiOperation(value = "定位时效性", notes = "定位时效性", produces = "application/json")
    @PostMapping(value = "/positioningTimeliness")
    public ResponseResult positioningTimeliness(@RequestBody PositioningTimelinessDto positioningTimelinessDto) {
        try {
            ResponseResult responseResult = loginService.positioningTimeliness(positioningTimelinessDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     *@description 
     *@params   计算距离新接口支持多仓
     *@return  
     *@author dyq
     *@date  2022/12/8
     */
    @ApiOperation(value = "B2B请求计算距离", notes = "B2B请求计算距离", produces = "application/json")
    @PostMapping(value = "/caculateDistanceNew")
    public ResponseResult caculateDistanceNew(@RequestBody CaculateDistanceDto caculateDistanceDto) {
        log.info("==####B2B请求计算距离，caculateDistanceNew入参：{}",JsonUtil.toJSONString(caculateDistanceDto));
        ResponseResult responseResult = loginService.caculateDistancenew(caculateDistanceDto);
        return responseResult;
    }


    /**
     *@description 
     *@params  定位时效性新接口key使用新的方式
     *@return  
     *@author dyq
     *@date  2022/12/8
     */
    @ApiOperation(value = "定位时效性", notes = "定位时效性", produces = "application/json")
    @PostMapping(value = "/positioningTimelinessNew")
    public ResponseResult positioningTimelinessNew(@RequestBody PositioningTimelinessDto positioningTimelinessDto) {
        log.info("==####定位时效性，positioningTimelinessNew入参：{}",JsonUtil.toJSONString(positioningTimelinessDto));
         ResponseResult responseResult = loginService.positioningTimelinessNew(positioningTimelinessDto);
         return  responseResult;
    }








}
