package com.winchannel.traceability.basis.service.impl;

import cn.hutool.json.JSONObject;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.basis.util.DistanceMeterUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.app.vo.AppVo;
import com.winchannel.traceability.commons.domain.login.dto.CaculateDistanceDto;
import com.winchannel.traceability.commons.domain.login.dto.LoginDto;
import com.winchannel.traceability.commons.domain.login.dto.PositioningTimelinessDto;
import com.winchannel.traceability.commons.domain.user.model.*;
import com.winchannel.traceability.commons.helper.JwtHelper;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.basis.service.*;
import com.winchannel.traceability.commons.util.PasswordUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 用户登录退出
 * @date 2021/4/2615:46
 */
@Service
@Slf4j
public class LoginServiceImpl implements LoginService {


    @Autowired
    UserService userService;
    @Autowired
    RoleService roleService;
    @Autowired
    UserRoleService userRoleService;
    @Autowired
    RoleMenuService roleMenuService;
    @Autowired
    MenuService menuService;
    @Autowired
    CustomerInfoService customerInfoService;
    @Autowired
    CustomerGpsService customerGpsService;

    @Autowired
    StringRedisTemplate stringRedisTemplate;
    @Autowired
    AppService appService;

    /**
     * 关联、替换
     */
    private static final List<String> functionModuleList = Arrays.asList("1","2");

    /**
    * @Description: 用户登录
     * 1、验证手机号密码
     * 2、验证通过查询redis 如果有值，直接返回，不在查询数据库（防止疯狂调用登录接口）
     * 3、查询用户数据、角色数据、菜单数据
     * 4、保存token和用户基础数据到redis
    * @throws
    * @author liuhaowen
    * @date 2021/4/28 11:09
    */
    @Override
    public ResponseResult userLogin(LoginDto loginDto) {
        Map<String,Object> retData=new HashMap<String,Object>();
        Map<String,String> tokenMap=new HashMap<String,String>();
        String mobile= loginDto.getMobile();
        String passWord= loginDto.getPassword();
        if(StringUtil.isEmpty(mobile)){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1004,Constant.MESSAGE.CODE_1004);
        }
        if(StringUtil.isEmpty(passWord)){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1005,Constant.MESSAGE.CODE_1005);
        }

        User userData = this.getUserData(mobile);
        if(userData==null){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1004,Constant.MESSAGE.CODE_2006);
        }
        /*if(!userData.getPassword().equals(passWord)){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1005,Constant.MESSAGE.CODE_10051);
        }*/
        if (loginDto.isPwdEncryptedVerify()) {
            if(!PasswordUtils.match(passWord,userData.getPassword())){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1005,Constant.MESSAGE.CODE_10051);
            }
        } else {
            if(!userData.getPassword().equals(passWord)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1005,Constant.MESSAGE.CODE_10051);
            }
        }
        String token = JwtHelper.createToken(userData);
        retData.put("user",userData);
        retData.put("token",token);
        // 把token存入redis，有效期和jwt保持一致
        List<Role> userRoleList = getRoleByUserCode(userData.getCode());
        retData.put("role",userRoleList); // 用户角色集合
        List<Menu> userMenuList= getUserMenuByRoleList(userRoleList);// 用户角色集合
        List<Menu> menusList = machingUserMenuList(userMenuList); // 加工用户菜单权限
        retData.put("menu",userMenuList); // 全部菜单，hasAuth区分是否有此条菜单权限
        retData.put("customer",getCustomerInfo(userData.getCustId())); // 仓库信息
        AppVo AppVo = appService.getAppVersion(loginDto.getLastVersion());
        retData.put("appVersion",AppVo); //获取app版本信息
        List<String> userDataPermission = getUserDataPermission(userData);
        retData.put("userDataPermission",userDataPermission);
        this.saveUserLastLoginAndTokenToRedis(userData,token,retData);
        tokenMap.put("token",token);
        retData.put("isUploadLogs",userData.getIsUploadLogs());
        return new ResponseResult(retData);
    }

    /**
    * @Description: 获取用户数据权限（暂时默认SP看自己和下属门店，CDC和REL看自己数据）
     *  后期改造思路，把权限放到角色上，角色上可配置数据权限，可指定CDC，REL，门店数据
     *  初始用户没有配角色，默认只看自己，无数据和菜单权限
     *  需要什么权限，后台管理员给用户配置
    * @throws
    * @author liuhaowen
    * @date 2021/8/3 16:51
    */
    public List<String> getUserDataPermission(User user){
        List<String> retList=new ArrayList<String>();
        CustomerInfo customerInfo = customerInfoService.getById(user.getCustId());
        retList.add(customerInfo.getCustCode());

        if(user.getType().equals(Constant.USER_TYPE.SUER_SP)){
            QueryWrapper<CustomerInfo> queryWrapper=new QueryWrapper<CustomerInfo>();
            queryWrapper.eq("parent_code",customerInfo.getCustCode());
            List<CustomerInfo> list = customerInfoService.list(queryWrapper);
            for (CustomerInfo info : list) {
                retList.add(info.getCustCode());
            }
        }
        if(user.getType().equals(Constant.USER_TYPE.USER_ADMIN)
        ||user.getType().equals(Constant.USER_TYPE.USER_FINANCE)|| user.getType().equals(Constant.USER_TYPE.USER_PRICING)){
            List<CustomerInfo> list = customerInfoService.list();
            for (CustomerInfo info : list) {
                retList.add(info.getCustCode());
            }
        }
        return retList;
    }
    /**
    * @Description: 获取用户所属仓库信息
    * @throws
    * @author liuhaowen
    * @date 2021/5/26 16:26
    */
    public CustomerInfo getCustomerInfo(Integer custId){
        CustomerInfo customer = customerInfoService.getById(custId);
        QueryWrapper<CustomerGps> queryWrapper=new QueryWrapper<CustomerGps>();
        queryWrapper.eq("cust_id",custId);
        List<CustomerGps> list = customerGpsService.list(queryWrapper);
        customer.setFactoryData(list);
        return customer;
    }

    /**
    * @Description: 根据手机号获取用户信息
    * @throws
    * @author liuhaowen
    * @date 2021/4/26 20:38
    */
    public User getUserData(String mobile){
        QueryWrapper<User> queryWrapper=new QueryWrapper();
        queryWrapper.eq("mobile",mobile);
        queryWrapper.eq("is_deleted",Constant.IS_DELETED.NOT_DELETED);
        User user = userService.getOne(queryWrapper);
        return user;
    }

    /**
     * @Description: 根据用户code查询用户角色
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 21:04
     */
    public List<Role> getRoleByUserCode(String userCode){
        // 根据用户code查询用户角色中间表，得到用户角色
        QueryWrapper<UserRole> queryWrapper=new QueryWrapper();
        queryWrapper.eq("user_code",userCode);
        queryWrapper.eq("status",Constant.USER_STATUS.EFFECT);
        List<UserRole> list = userRoleService.list(queryWrapper);

        List<String> roleCodeList=new ArrayList<>();
        for (UserRole userRole : list) {
            roleCodeList.add(userRole.getRoleCode());
        }
        // 查询角色
        List<Role> roleList = new ArrayList<>();
        if(roleCodeList.size()>0){
            // 构造查询角色条件
            QueryWrapper<Role> queryRoleWrapper=new QueryWrapper();
            queryRoleWrapper.in("code",roleCodeList);
            roleList= roleService.list(queryRoleWrapper);
        }
        return roleList;
    }

    /**
     * @Description: 根据角色(数组)获取用户菜单
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 21:04
     */
    public List<Menu> getUserMenuByRoleList(List<Role> roleList){
        if(roleList==null || roleList.size()==0){
            return new ArrayList<Menu>();
        }
        // 构造角色code集合
        List<String> roleCodeList=new ArrayList<>();
        for (Role role : roleList) {
            roleCodeList.add(role.getCode());
        }
        // 查询角色菜单中间表
        QueryWrapper<RoleMenu> queryRoleMenuWrapper=new QueryWrapper();
        queryRoleMenuWrapper.in("role_code",roleCodeList);
        queryRoleMenuWrapper.eq("status",Constant.USER_STATUS.EFFECT);
        List<RoleMenu> roleMenuList = roleMenuService.list(queryRoleMenuWrapper);
        if(roleMenuList==null|| roleMenuList.size()==0){
            return new ArrayList<Menu>();
        }
        // 查询菜单表，获取用户菜单
        List<String> menuListParam=new ArrayList<>();
        for (RoleMenu roleMenu : roleMenuList) {
            menuListParam.add(roleMenu.getMenuCode());
        }
        QueryWrapper<Menu> queryMenuWrapper=new QueryWrapper();
        queryMenuWrapper.in("code",menuListParam);
        List<Menu> menuList = menuService.list(queryMenuWrapper);
        return menuList;
    }

    /**
    * @Description: 给是否有子节点，用户是否有菜单权限字段赋值
    * @throws
    * @author liuhaowen
    * @date 2021/4/28 11:00
    */
    public List<Menu> machingUserMenuList(List<Menu> userMenuList){
        List<String> userMenuCodeList = new ArrayList<>();
        for (Menu menu : userMenuList) {
            userMenuCodeList.add(menu.getCode());
        }
        List<Menu> muenList = menuService.getMuenList();
        for (Menu menu : muenList) {
            String menuCode = menu.getCode();
            menu.setHasAuth(userMenuCodeList.contains(menuCode));
        }
        return muenList;
    }


    /**
    * @Description: 更新用户最后登录时间和刷新redis
    * @throws
    * @author liuhaowen
    * @date 2021/4/28 15:09
    */
    public void saveUserLastLoginAndTokenToRedis(User user,String token,Map<String,Object> retData){
        // 现存redis在更新登录时间
        stringRedisTemplate.opsForValue().set(Constant.USER_TOKEN+token,user.getCode(),JwtHelper.EXPIRATION_ONE_HOUR, TimeUnit.SECONDS);
        stringRedisTemplate.opsForValue().set(Constant.USER_CODE+user.getCode(),new JSONObject(retData).toString(),JwtHelper.EXPIRATION_ONE_HOUR, TimeUnit.SECONDS);
        user.setLastLoginTime(new Date());
        userService.updateById(user); // 更新最后登录时间
    }

    /**
     * 用户退出
     * @param userCode
     * @return
     */
    @Override
    public ResponseResult userLoginOut(String userCode) {

        try {
            User userByMobile = userService.getUserByMobile(userCode);
            String s = stringRedisTemplate.opsForValue().get(Constant.USER_CODE + userByMobile.getCode());
            if(!StringUtil.isEmpty(s)){
                Map<String,Object> mapTypes = JSON.parseObject(s);
                stringRedisTemplate.delete(Constant.USER_TOKEN + mapTypes.get("token").toString());
                stringRedisTemplate.delete(Constant.USER_CODE+userCode);
            }
            if(Objects.nonNull(userByMobile) ){
                //删除缓存的仓库信息
                Integer custId = userByMobile.getCustId();
                CustomerInfo customerInfo = customerInfoService.getById(custId);
                if(Objects.nonNull(customerInfo)){
                    stringRedisTemplate.delete(Constant.POSITIONING_TIMELINESS + customerInfo.getCustCode()+":"+userByMobile.getMobile());
                }
            }
            return new ResponseResult();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
    * @Description: B2B模拟登录
    * @throws
    * @author liuhaowen
    * @date 2021/6/8 16:02
    */
    @Override
    public ResponseResult loginForB2B(String code) {
        QueryWrapper<CustomerInfo> queryWrapper=new QueryWrapper();
        queryWrapper.eq("cust_code",code);
        CustomerInfo customerInfo = customerInfoService.getOne(queryWrapper);
        QueryWrapper<User> userQueryWrapper=new QueryWrapper();
        userQueryWrapper.eq("cust_id",customerInfo.getId());
        User user = userService.getOne(userQueryWrapper);
        if(user==null){
            return new ResponseResult(Constant.RESULT.FALSE,BusinessCode.CODE_2006,null,Constant.MESSAGE.CODE_2006);
        }
        String userData = stringRedisTemplate.opsForValue().get(Constant.USER_CODE + user.getCode());
        if(!StringUtil.isEmpty(userData)){
            return new ResponseResult(userData);
        }

        LoginDto loginDto =new LoginDto();
        loginDto.setMobile(user.getMobile());
        loginDto.setPassword(user.getPassword());
        loginDto.setPwdEncryptedVerify(false);
        return this.userLogin(loginDto);
    }

    /**
    * @Description: 计算仓库位置
    * @throws
    * @author liuhaowen
    * @date 2021/8/4 17:09
    */
    @Override
    public ResponseResult caculateDistance(CaculateDistanceDto caculateDistanceDto) {
        log.info("计算仓库位置传入的参数为：{}",caculateDistanceDto);
        Map<String ,Integer> retMap =new HashMap<>();
        String custCode = caculateDistanceDto.getCustCode();
        double lonFrom = Double.parseDouble(caculateDistanceDto.getGpsLon());
        double latFrom = Double.parseDouble(caculateDistanceDto.getGpsLat());
        CustomerInfo customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(custCode);
        if(Objects.isNull(customerInfoByCustCode)){
            return ResponseResult.error("您所在地区还未开通此功能");
        }
        QueryWrapper<CustomerGps> queryWrapper=new QueryWrapper<CustomerGps>();
        queryWrapper.eq("cust_id",customerInfoByCustCode.getId());
        List<CustomerGps> list = customerGpsService.list(queryWrapper);
        if(list.size()==0){
            return ResponseResult.error("您所在地区还未开通此功能");
        }
        for (CustomerGps customerGps : list) {
            double lonTo = Double.parseDouble(customerGps.getGpsLon());
            double latTo = Double.parseDouble(customerGps.getGpsLat());
            double distanceMeter = DistanceMeterUtil.getDistanceMeter(lonFrom, latFrom, lonTo, latTo);
            if(distanceMeter <= Constant.DISTANCELIMIT){
                //缓存定位时效性
                stringRedisTemplate.opsForValue().set(Constant.POSITIONING_TIMELINESS+caculateDistanceDto.getCustCode(),customerGps.getId().toString(),JwtHelper.EXPIRATION_ONE_HOUR, TimeUnit.SECONDS);
                retMap.put("warehouseId",customerGps.getId());
                return ResponseResult.seccess(retMap);
            }
        }
        return ResponseResult.error("不在仓库范围之内！");
    }

    @Override
    public ResponseResult positioningTimeliness(PositioningTimelinessDto positioningTimelinessDto) {
        Map<String ,String> retMap =new HashMap<>();
        String warehouseId = stringRedisTemplate.opsForValue().get(Constant.POSITIONING_TIMELINESS + positioningTimelinessDto.getCustCode());
        if(StringUtils.isNotBlank(warehouseId)){
            retMap.put("warehouseId",warehouseId);
            return ResponseResult.seccess(retMap);
        }
        return  ResponseResult.error("无缓存定位信息!");
    }


    @Override
    public ResponseResult caculateDistancenew(CaculateDistanceDto caculateDistanceDto) {
        log.info("caculateDistancenew params：{}",caculateDistanceDto);
        Map<String ,Integer> retMap =new HashMap<>();
        String mobile = caculateDistanceDto.getMobile();
        String custCode = caculateDistanceDto.getCustCode();
        double lonFrom = Double.parseDouble(caculateDistanceDto.getGpsLon());
        double latFrom = Double.parseDouble(caculateDistanceDto.getGpsLat());
        CustomerInfo customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(custCode);
        if(Objects.isNull(customerInfoByCustCode)){
            return ResponseResult.error("您所在地区还未开通此功能");
        }
        QueryWrapper<CustomerGps> queryWrapper=new QueryWrapper<CustomerGps>();
        queryWrapper.eq("cust_id",customerInfoByCustCode.getId());
        List<CustomerGps> list = customerGpsService.list(queryWrapper);
        if(list.size()==0){
            return ResponseResult.error("您所在地区还未开通此功能");
        }
        for (CustomerGps customerGps : list) {
            double lonTo = Double.parseDouble(customerGps.getGpsLon());
            double latTo = Double.parseDouble(customerGps.getGpsLat());
            double distanceMeter = DistanceMeterUtil.getDistanceMeter(lonFrom, latFrom, lonTo, latTo);
            if(distanceMeter <= Constant.DISTANCELIMIT){

                //TODO 新增仓库关联、替换开关校验，判断服务商是否被授权打开关联、替换功能
                log.info("==####B2B计算仓库距离逻辑调整，新增仓库关联、替换开关校验，判断服务商是否被授权打开关联、替换功能，custType：{}，functionModule：{}",customerInfoByCustCode.getCustType(),caculateDistanceDto.getFunctionModule());
                if(Constant.USER_TYPE.SUER_SP.equalsIgnoreCase(customerInfoByCustCode.getCustType()) && functionModuleList.contains(caculateDistanceDto.getFunctionModule())){
                    //服务商关联功能校验开关
                    if("1".equals(caculateDistanceDto.getFunctionModule()) && "2".equals(customerGps.getIsAllowRelevance())){
                        return ResponseResult.error("您所在的仓库位置无此权限！");
                    }
                    //服务商替换功能校验开关
                    if("2".equals(caculateDistanceDto.getFunctionModule()) && "2".equals(customerGps.getIsAllowReplace())){
                        return ResponseResult.error("您所在的仓库位置无此权限！");
                    }
                }

                //缓存定位时效性
                stringRedisTemplate.opsForValue().set(Constant.POSITIONING_TIMELINESS+caculateDistanceDto.getCustCode()+":"+mobile,customerGps.getId().toString(),JwtHelper.EXPIRATION_ONE_HOUR, TimeUnit.SECONDS);
                retMap.put("warehouseId",customerGps.getId());
                return ResponseResult.seccess(retMap);
            }
        }
        return ResponseResult.error("不在仓库范围之内！");
    }

    @Override
    public ResponseResult positioningTimelinessNew(PositioningTimelinessDto positioningTimelinessDto) {
        log.info("positioningTimelinessNew params：{}",positioningTimelinessDto);

        String custCode = positioningTimelinessDto.getCustCode();
        CustomerInfo customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(custCode);
        if(Objects.isNull(customerInfoByCustCode)){
            return ResponseResult.error("无缓存定位信息!");
        }

        //TODO 定位缓存查询逻辑调整，服务商角色关联、替换功能，不取缓存定位仓库，需要实时去查，其他功能逻辑不变
        log.info("==####定位缓存查询逻辑调整，服务商角色关联、替换功能，不取缓存定位仓库，custType：{}，functionModule：{}",customerInfoByCustCode.getCustType(),positioningTimelinessDto.getFunctionModule());
        if(Constant.USER_TYPE.SUER_SP.equalsIgnoreCase(customerInfoByCustCode.getCustType()) && functionModuleList.contains(positioningTimelinessDto.getFunctionModule())){
            return  ResponseResult.error("无缓存定位信息!");
        }

        Map<String ,String> retMap =new HashMap<>();
        String warehouseId = stringRedisTemplate.opsForValue().get(Constant.POSITIONING_TIMELINESS + positioningTimelinessDto.getCustCode()+":"+positioningTimelinessDto.getMobile());
        if(StringUtils.isNotBlank(warehouseId)){
            retMap.put("warehouseId",warehouseId);
            return ResponseResult.seccess(retMap);
        }
        return  ResponseResult.error("无缓存定位信息!");
    }

    /**
     * 根据sap用户编码获取GPS相关信息
     * @param caculateDistanceDto
     * @return
     */
    @Override
    public ResponseResult<CustomerGps> getCustomerGpsByCustCode(CaculateDistanceDto caculateDistanceDto) {
        CustomerGps gpsInfo = new CustomerGps();
//        String mobile = caculateDistanceDto.getMobile();
        //sap用户编码
        String custCode = caculateDistanceDto.getCustCode();
        double lonFrom = Double.parseDouble(caculateDistanceDto.getGpsLon());
        double latFrom = Double.parseDouble(caculateDistanceDto.getGpsLat());
        CustomerInfo customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(custCode);
        if(Objects.isNull(customerInfoByCustCode)){
            return ResponseResult.error("您所在地区还未开通此功能");
        }
        QueryWrapper<CustomerGps> queryWrapper=new QueryWrapper<CustomerGps>();
        queryWrapper.eq("cust_id",customerInfoByCustCode.getId());
        List<CustomerGps> list = customerGpsService.list(queryWrapper);
        if(list.size()==0){
            return ResponseResult.error("您所在地区还未开通此功能");
        }
        for (CustomerGps customerGps : list) {
            double lonTo = Double.parseDouble(customerGps.getGpsLon());
            double latTo = Double.parseDouble(customerGps.getGpsLat());
            double distanceMeter = DistanceMeterUtil.getDistanceMeter(lonFrom, latFrom, lonTo, latTo);
            if(distanceMeter <= Constant.DISTANCELIMIT){
                //缓存定位时效性
//                stringRedisTemplate.opsForValue().set(Constant.POSITIONING_TIMELINESS+caculateDistanceDto.getCustCode()+":"+mobile,customerGps.getId().toString(),JwtHelper.EXPIRATION_ONE_HOUR, TimeUnit.SECONDS);
                BeanUtils.copyProperties(customerGps,gpsInfo);
                return ResponseResult.seccess(gpsInfo);
            }
        }
        return ResponseResult.error("不在仓库范围之内！");
    }
}
