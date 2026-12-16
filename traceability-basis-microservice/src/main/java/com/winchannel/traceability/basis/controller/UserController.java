package com.winchannel.traceability.basis.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.winchannel.traceability.basis.constant.UserConstant;
import com.winchannel.traceability.basis.service.*;
import com.winchannel.traceability.basis.util.UniqueCode;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import com.winchannel.traceability.commons.domain.login.dto.CaculateDistanceDto;
import com.winchannel.traceability.commons.domain.traceability.dto.RetailerDto;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceCustomerInfoDto;
import com.winchannel.traceability.commons.domain.traceability.vo.TraceCustomerInfoVo;
import com.winchannel.traceability.commons.domain.user.dto.CustomerInfoDto;
import com.winchannel.traceability.commons.domain.user.dto.UserPasswordDto;
import com.winchannel.traceability.commons.domain.user.dto.UserRoleDto;
import com.winchannel.traceability.commons.domain.user.model.CustomerGps;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserPageVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.JsonUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 提供用户接口
 * @date 2021/4/269:19
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/user")
@Api(tags = "用户管理")
public class UserController {

    @Autowired
    UserService userService;
    @Autowired
    UserRoleService userRoleService;
    @Autowired
    CustomerGpsService customerGpsService;
    @Autowired
    CustomerInfoService customerInfoService;

    @Autowired
    LoginService loginService;
    /**
    * @Description: 创建用户接口
    * @throws
    * @author liuhaowen
    * @date 2021/4/26 9:22
    */
    @ApiOperation(value="创建或修改用户接口", notes="创建用户接口",produces = "application/json")
    @PostMapping(value = "/createOrUpdateUser")
    public ResponseResult createOrUpdateUser(@RequestBody User user){
        log.info("==####创建或修改用户接口，接口入参：{}",JsonUtil.toJSONString(user));
        try {
            User userByMobile = userService.getUserByMobile(user.getMobile());
            if(userByMobile!=null && !userByMobile.getMobile().equals(user.getMobile())){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_OK,Constant.MESSAGE.CODE_1006);
            }
            if (user.getId() == null){
                if(userByMobile!=null && userByMobile.getMobile().equals(user.getMobile())){
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_OK,Constant.MESSAGE.CODE_1006);
                }
            }
            if(user.getId()==null){
                user.setPassword(UserConstant.passWord); // 创建用户设置默认密码win123
                user.setCode(UniqueCode.retIncrCode("user"));
            }
//            userService.saveOrUpdate(user);
            if( (!StringUtils.isEmpty(user.getEmail())) && (!user.getEmail().contains("@"))){
                return userService.saveOrUpdateUserNew(user);
            }else{
                return userService.saveOrUpdateUser(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
    * @Description: 根据id获取用户信息
    * @throws
    * @author liuhaowen
    * @date 2021/4/26 9:26
    */
    @ApiOperation(value="根据id获取用户信息", notes="根据id获取用户信息",produces = "application/json")
    @PostMapping(value = "/getUserById/{id}")
    public ResponseResult getUserById(@PathVariable Integer id){
        try {
            User byId = userService.getById(id);
            return new ResponseResult(byId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 逻辑删除用户
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @ApiOperation(value="删除用户", notes="逻辑删除用户",produces = "application/json")
    @PostMapping(value = "/deletedUserById/{id}")
    public ResponseResult deletedUserById(@PathVariable Integer id){
        try {
            boolean b = userService.removeById(id);
            log.info("逻辑删除用户："+b);
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 分页查询用户
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @ApiOperation(value="分页查询用户", notes="分页查询用户",produces = "application/json")
    @PostMapping(value = "/getUserListPage")
    public ResponseResult getUserListPage(@RequestBody PageInfo pageInfo){
        try {
            Integer pageNum=pageInfo.getPageNum()==null?1:pageInfo.getPageNum();
            Integer pageSize=pageInfo.getPageSize()==null?20:pageInfo.getPageSize();
            Page<User> page=new Page(pageNum,pageSize);
            IPage<UserPageVo> userListPage = userService.getUserListPage(page, pageInfo.getQuery());
            return new ResponseResult(userListPage);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
    * @Description:  查询出全部数据（isDeleted=false）
    * @throws
    * @author liuhaowen
    * @date 2021/4/26 15:11
    */
    @ApiOperation(value="查询出全部数据", notes="查询出全部数据（不分页同时isDeleted=false）",produces = "application/json")
    @PostMapping(value = "/getUserList")
    public ResponseResult getUserList(){
        try {
            List<User> list = userService.list();
            return new ResponseResult(list);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }
    /**
    * @Description: 更新或保存用户角色
    * @throws
    * @author liuhaowen
    * @date 2021/4/29 11:06
    */
    @ApiOperation(value="更新或保存用户角色", notes="更新或保存用户角色",produces = "application/json")
    @PostMapping(value = "/saveOrUpdateUserRole")
    public ResponseResult saveOrUpdateUserRole(@RequestBody UserRoleDto userRoleDto){
        log.info("==####更新或保存用户角色，接口入参：{}",JsonUtil.toJSONString(userRoleDto));
        try {
            ResponseResult responseResult = userRoleService.saveUserRoleList(userRoleDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 根据code获取用户信息
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:26
     */
    @ApiOperation(value="根据code获取用户信息", notes="根据code获取用户信息",produces = "application/json")
    @PostMapping(value = "/getUserByCode/{code}")
    public ResponseResult getUserByCode(@PathVariable String code){
        try {
            User byId = userService.getUserByCode(code);
            return new ResponseResult(byId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 根据code获取用户信息
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:26
     */
    @ApiOperation(value="根据code获取用户信息", notes="根据code获取用户信息",produces = "application/json")
    @PostMapping(value = "/getUserByCustCode/{custCode}")
    public ResponseResult getUserByCustCode(@PathVariable String custCode){
        try {
            User byId = userService.getUserByCustCode(custCode);
            return new ResponseResult(byId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 用户更改密码
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:26
     */
    @ApiOperation(value="用户更改密码", notes="用户更改密码",produces = "application/json")
    @PostMapping(value = "/updateUserPassword")
    public ResponseResult updateUserPassword(@RequestBody UserPasswordDto userPasswordDto){
        // log.info("==####用户更改密码，入参：{}",JsonUtil.toJSONString(userPasswordDto));
        try {
            return userService.updateUserPassword(userPasswordDto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 根据customerGpsId获取gps信息
     * @throws
     * @author ljs
     * @date 2021/6/24
     */
    @ApiOperation(value="根据customerGpsId获取gps信息", notes="根据customerGpsId获取gps信息",produces = "application/json")
    @PostMapping(value = "/getBaseCustomerGpsById/{customerGpsId}")
    public ResponseResult getBaseCustomerGpsById(@PathVariable Integer customerGpsId){
        try {
            log.info("UserController-getBaseCustomerGpsById请求: "+customerGpsId);
            CustomerGps customerGps = customerGpsService.getBaseCustomerGpsById(customerGpsId);
            return new ResponseResult(customerGps);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 根据custCode获取信息
     * @throws
     * @author ljs
     * @date 2021/6/24
     */
    @ApiOperation(value="根据code获取用户信息", notes="根据code获取用户信息",produces = "application/json")
    @PostMapping(value = "/getCustomerInfoByCustCode/{custCode}")
    public ResponseResult getCustomerInfoByCustCode(@PathVariable String custCode){
        try {
            log.info("UserController-getCustomerInfoByCustCode: "+custCode);
            CustomerInfo customerInfo = customerInfoService.getCustomerInfoByCustCode(custCode);
            return new ResponseResult(customerInfo);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 根据custType获取列表信息
     * @throws
     * @author ljs
     * @date 2021/6/24
     */
    @ApiOperation(value="根据code获取用户信息", notes="根据code获取用户信息",produces = "application/json")
    @PostMapping(value = "/getCustomerInfoListPage")
    public ResponseResult getCustomerInfoListPage(@RequestBody CustomerInfoDto customerInfoDto){
        log.info("==####根据code获取用户信息，接口入参：{}",JsonUtil.toJSONString(customerInfoDto));
        try {
            log.info("UserController-getCustomerInfoListPage: "+customerInfoDto);
            ResponseResult responseResult=customerInfoService.getCustomerInfoListPage(customerInfoDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 根据ParentCode获取经销商对应门店信息
     * @throws
     * @author ljs
     * @date 2021/8/2
     */
    @ApiOperation(value="根据ParentCode获取经销商对应门店信息", notes="根据ParentCode获取经销商对应门店信息",produces = "application/json")
    @PostMapping(value = "/getCustomerInfoByParentCode/{custCode}")
    public ResponseResult getCustomerInfoByParentCode(@PathVariable("custCode") String custCode){
        try {
            log.info("UserController-getCustomerInfoByParentCode");
            List<CustomerInfo> list  = customerInfoService.getCustomerInfoByParentCode(custCode);
            return new ResponseResult(list);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    @ApiOperation(value="根据用户id获取用户角色列表", notes="根据用户id获取用户角色列表",produces = "application/json")
    @PostMapping(value = "/getUserRoleByUserId/{userId}")
    public ResponseResult getUserRoleByUserId(@PathVariable Integer userId){
        try {
            ResponseResult userRoleByUserId = userService.getUserRoleByUserId(userId);
            return userRoleByUserId;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    @ApiOperation(value="根据用户code获取用户角色列表", notes="根据用户code获取用户角色列表",produces = "application/json")
    @PostMapping(value = "/getUserRoleByUserCode/{userCode}")
    public ResponseResult getUserRoleByUserCode(@PathVariable String userCode){
        try {
            ResponseResult userRoleByUserId = userService.getUserRoleByUserCode(userCode);
            return userRoleByUserId;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 根据ParentCode获取经销商对应门店信息
     * @throws
     * @author ljs
     * @date 2021/8/17
     */
    @ApiOperation(value="根据rtmPlant获取sp信息", notes="根据rtmPlant获取sp信息",produces = "application/json")
    @PostMapping(value = "/getCustomerInfoByRtmPlant/{rtmPlant}")
    public ResponseResult getCustomerInfoByRtmPlant(@PathVariable("rtmPlant") String rtmPlant){
        try {
            log.info("UserController-getCustomerInfoByRtmPlant 请求: "+rtmPlant);
//            QueryWrapper<CustomerInfo> infoWrapperUser=new QueryWrapper();
//            infoWrapperUser.eq("rtm_plant",rtmPlant);
//            infoWrapperUser.eq("cust_type","SP");
//            List<CustomerInfo> list = customerInfoService.list(infoWrapperUser);
//            if(!list.isEmpty()){
//                CustomerInfo customerInfo = list.get(0);
//                return new ResponseResult(customerInfo);
//            }
//            return new ResponseResult();
            CustomerInfo customerInfo = customerInfoService.getSpDetailsByrtmPlant(rtmPlant);
            return new ResponseResult(customerInfo);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @ApiOperation(value="重置密码", notes="重置密码",produces = "application/json")
    @PostMapping(value = "/resetPassword/{code}")
    public ResponseResult resetPassword(@PathVariable String code){
        log.info("==####重置密码，接口入参：{}",code);
        try {
            User byId = userService.getUserByCode(code);
            byId.setPassword(UserConstant.passWord);
            userService.saveOrUpdate(byId);
            return new ResponseResult(byId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 根据custid获取用户信息
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:26
     */
    @ApiOperation(value="根据custid获取用户信息", notes="根据custid获取用户信息",produces = "application/json")
    @PostMapping(value = "/getUserByCustId/{id}")
    public ResponseResult getUserByCustId(@PathVariable Integer id){
        try {
            List<User> userByCustId = userService.getUserByCustId(id);
            return new ResponseResult(userByCustId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * 接收RTM推送的新注册门店
     * @param traceCustomerInfoDto
     * @return
     */
    @ApiOperation(value="接收RTM推送的新注册门店", notes="接收RTM推送的新注册门店",produces = "application/json")
    @PostMapping(value = "/receiveRtmPoiInfo")
    public ResponseResult receiveRtmPoiInfo(@RequestBody TraceCustomerInfoDto traceCustomerInfoDto){
        log.info("==####接收RTM推送的新注册门店接口请求参数,traceCustomerInfoDto：{}", JsonUtil.toJSONString(traceCustomerInfoDto));
        try {
            //数据为空直接返回
            if(traceCustomerInfoDto == null || CollectionUtils.isEmpty(traceCustomerInfoDto.getRtmOrderMasterDataList())){
                return ResponseResult.seccess();
            }
            Integer flag = traceCustomerInfoDto.getFlag();
            if(flag == null || 1 != traceCustomerInfoDto.getFlag()){
                return ResponseResult.error("请求标识错误！");
            }
            return userService.receiveRtmPoiInfo(traceCustomerInfoDto.getRtmOrderMasterDataList());
        } catch (Exception e) {
            e.printStackTrace();
            log.error("接收RTM推送的新注册门店异常，异常信息为:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * 根据sap用户编码获取GPS相关信息
     * @param caculateDistanceDto
     * @return
     */
    @ApiOperation(value="根据sap用户编码获取GPS相关信息", notes="根据sap用户编码获取GPS相关信息",produces = "application/json")
    @PostMapping(value = "/getCustomerGpsByCustCode")
    ResponseResult<CustomerGps> getCustomerGpsByCustCode(@RequestBody CaculateDistanceDto caculateDistanceDto){
        log.info("==####根据sap用户编码获取GPS相关信息,接口请求入参，caculateDistanceDto：{}", JsonUtil.toJSONString(caculateDistanceDto));
        try {
            ResponseResult<CustomerGps> responseResult = loginService.getCustomerGpsByCustCode(caculateDistanceDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("接收RTM推送的新注册门店异常，异常信息为:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    @ApiOperation(value="密码加密更新", notes="密码加密更新",produces = "application/json")
    @PostMapping(value = "/encryptPassword")
    public ResponseResult encryptPassword(){
        log.info("==####密码加密更新，start~");
        try {
            userService.encryptPassword();
            return ResponseResult.seccess();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

}
