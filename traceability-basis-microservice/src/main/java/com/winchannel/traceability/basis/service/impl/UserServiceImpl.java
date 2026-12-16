package com.winchannel.traceability.basis.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.basis.constant.UserConstant;
import com.winchannel.traceability.basis.mapper.UserMapper;
import com.winchannel.traceability.basis.service.*;
import com.winchannel.traceability.basis.util.LocationUtils;
import com.winchannel.traceability.basis.util.UniqueCode;
import com.winchannel.traceability.basis.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.base.model.Base;
import com.winchannel.traceability.commons.domain.traceability.vo.TraceCustomerInfoVo;
import com.winchannel.traceability.commons.domain.user.dto.UserMasterDto;
import com.winchannel.traceability.commons.domain.user.dto.UserPasswordDto;
import com.winchannel.traceability.commons.domain.user.model.CustomerGps;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.Role;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserPageVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.JsonUtil;
import com.winchannel.traceability.commons.util.PasswordUtils;
import com.winchannel.traceability.commons.util.TypeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: user表service实现
 * @date 2021/4/269:18
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    RoleService roleService;

    @Autowired
    UserRoleService userRoleService;

    @Autowired
    CustomerInfoService customerInfoService;

    @Autowired
    StringRedisTemplate stringRedisTemplate;

    @Autowired
    CustomerGpsService customerGpsService;

    //RTM同步的门店信息创建人默认为 管理员
    private static final String createdBy = "user2020202020";
    private static final String updatedBy = "user2020202020";
    
    

    @Resource
    RestTemplate restTemplate;

    @Value("${synchronizationUser.url}")
    public String synchronizationUserUrl;

    @Override
    public User getUserByMobile(String mobile) {
        QueryWrapper<User> queryWrapper=new QueryWrapper();
        queryWrapper.eq("mobile",mobile);
        queryWrapper.eq("is_deleted", Constant.IS_DELETED.NOT_DELETED);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public IPage<UserPageVo> getUserListPage(Page page, String query) throws JsonProcessingException {
        User userData = UserUtil.getUserData().getUser();
        List<String> userDataPermission = getUserDataPermission(userData);
        IPage<UserPageVo> userListPage = baseMapper.getUserListPage(page, query, TypeUtil.listToString(userDataPermission));
        //IPage<UserPageVo> userListPage = baseMapper.getUserListPage(page, query, TypeUtil.listToString(UserUtil.getUserData().getUserDataPermission()));
        List<UserPageVo> records = userListPage.getRecords();
        for (UserPageVo record : records) {

            String code = record.getCode();
            List<Role> userRoleList = roleService.getUserRoleList(code);
            StringBuffer sbCode = new StringBuffer();
            StringBuffer sbName = new StringBuffer();
            if(userRoleList!=null&&userRoleList.size()>0){
                userRoleList.stream().forEach(s -> {
                    sbCode.append(s.getCode()).append(",");
                    sbName.append(s.getName()).append(",");
                });
                sbCode.deleteCharAt(sbCode.length()-1);
                sbName.deleteCharAt(sbName.length()-1);
                if(sbCode.length()>0)record.setRoleCode(sbCode.toString());
                if(sbName.length()>0)record.setRoleName(sbName.toString());
            }

        }

        return userListPage;
    }
    /**
     *@description 这个方法已改所有的使用该方法的引用都需要改：
     * 重要重要重要
     *@params
     *@return  
     *@author dyq
     *@date  2023/3/13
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

    @Override
    public User getUserByCode(String code) {
        QueryWrapper<User> queryWrapper=new QueryWrapper();
        queryWrapper.eq("code",code);
        queryWrapper.eq("is_deleted", Constant.IS_DELETED.NOT_DELETED);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public User getUserByCustCode(String custCode) {
        QueryWrapper<CustomerInfo> queryWrapper=new QueryWrapper();
        queryWrapper.eq("cust_code",custCode);
        queryWrapper.eq("is_deleted", Constant.IS_DELETED.NOT_DELETED);
        CustomerInfo customerInfo = customerInfoService.getOne(queryWrapper);


        QueryWrapper<User> queryWrapperUser=new QueryWrapper();
        queryWrapperUser.eq("cust_id",customerInfo.getId());
        queryWrapperUser.eq("is_deleted", Constant.IS_DELETED.NOT_DELETED);
        return baseMapper.selectOne(queryWrapperUser);
    }

    @Override
    public ResponseResult updateUserPassword(UserPasswordDto userPasswordDto) throws JsonProcessingException {

        User user = UserUtil.getUserData().getUser();
        String s = stringRedisTemplate.opsForValue().get(Constant.USER_CODE + user.getCode());
        /*if(!userPasswordDto.getOldPassword().equals(user.getPassword())){
           return ResponseResult.error(Constant.MESSAGE.CODE_1003);
        }*/
        //TODO 密码调整，账号密码使用SHA-256加密生成
        if(!PasswordUtils.match(userPasswordDto.getOldPassword(),user.getPassword())){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1005,Constant.MESSAGE.CODE_10051);
        }
        User userUpdate = baseMapper.selectById(user.getId());
        userUpdate.setPassword(PasswordUtils.encrypt(userPasswordDto.getNewPassword()));
        int i = baseMapper.updateById(userUpdate);
        if(i==1){
            if(!StringUtil.isEmpty(s)){
                Map<String,Object> mapTypes = JSON.parseObject(s);
                stringRedisTemplate.delete(Constant.USER_TOKEN + mapTypes.get("token").toString());
                stringRedisTemplate.delete(Constant.USER_CODE+user.getCode());
            }
            return ResponseResult.seccess();
        }
        return ResponseResult.error();
    }

    /**
    * @Description: 根据用户id获取用户角色列表
    * @throws
    * @author liuhaowen
    * @date 2021/8/4 17:09
    */
    @Override
    public ResponseResult getUserRoleByUserId(Integer userId) {
        User user = baseMapper.selectById(userId);
        List<Role> userRoleList = roleService.getUserRoleList(user.getCode());
        List<String> roleAuthList=new ArrayList<>();
        if(userRoleList!=null){
            for (Role role : userRoleList) {
                roleAuthList.add(role.getCode());
            }
        }
        List<Role> list = roleService.list();
        if(list!=null){
            for (Role role : list) {
                role.setHasAuth(roleAuthList.contains(role.getCode()));
            }
        }

        return ResponseResult.seccess(list);
    }

    @Override
    public ResponseResult getUserRoleByUserCode(String userCode) {
        List<Role> userRoleList = roleService.getUserRoleList(userCode);
        List<String> roleAuthList=new ArrayList<>();
        for (Role role : userRoleList) {
            roleAuthList.add(role.getCode());
        }
        Map<String,Object> retMap=new HashMap<>();
        retMap.put("roleCodeList",roleAuthList);
        return ResponseResult.seccess(retMap);
    }

    @Override
    public void synchronizationUserTiming() {
        List<UserMasterDto> userMasterDto = new ArrayList<>();
        this.synchronizationUser(userMasterDto);
    }

    @Override
    public ResponseResult saveOrUpdateUser(User user) {
        try {
            if(user.getId()!=null){
                if(user.getCustId()!=null){
                    CustomerInfo byId = customerInfoService.getById(user.getCustId());
                    byId.setCustName(user.getName());
                    byId.setCustType(user.getType());
                    boolean b = customerInfoService.updateById(byId);
                    baseMapper.updateById(user);
                }

            }else{
                CustomerInfo customerInfo = new CustomerInfo();
                customerInfo.setExtCode(user.getCode());
                customerInfo.setCustCode(user.getCode());
                customerInfo.setCustName(user.getName());
                customerInfo.setCustType(user.getType());
                customerInfo.setState(Constant.USER_STATUS.EFFECT);
                boolean save = customerInfoService.save(customerInfo);
                CustomerInfo customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(user.getCode());
                user.setCustId(customerInfoByCustCode.getId());
                this.baseMapper.insert(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.MES_FAIL);
        }

        return ResponseResult.seccess();
    }

    @Override
    public List<User> getUserByCustId(Integer custId) {
        QueryWrapper<User> queryWrapperUser=new QueryWrapper();
        queryWrapperUser.eq("cust_id",custId);
        List<User> users = baseMapper.selectList(queryWrapperUser);
        return users;
    }

    @Override
    public ResponseResult synchronizationUser(List<UserMasterDto> userMasterDto) {
        if (userMasterDto.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.MES_FAIL);
        }
        userMasterDto.forEach(x -> {
            String SAP_CODE = x.getCustCode();
            String POI_NAME = x.getCustName();
            String MOBILE = x.getMobile();
            String POI_TYPE = x.getCustType();
            String parent = x.getParent();
            String warehouseName = x.getFactoryName(); // 仓库名称
            String warehouseAddress = x.getFactoryAddress();  // 仓库地址
            String rtmPlant = x.getRtmPlant();//SP和 SHIPTOcode关系
            //同步user和info表
            CustomerInfo customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(SAP_CODE);
            if (Objects.isNull(customerInfoByCustCode)) {
                CustomerInfo customerInfo = new CustomerInfo();
                customerInfo.setCustCode(SAP_CODE);
                customerInfo.setExtCode(SAP_CODE);
                customerInfo.setCustType(POI_TYPE);
                customerInfo.setState(1);
                customerInfo.setCustName(POI_NAME);
                customerInfo.setParentCode(parent);
                customerInfo.setRtmPlant(rtmPlant);
                customerInfoService.save(customerInfo);
                customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(SAP_CODE);
            }
            QueryWrapper userQueryWrapper = new QueryWrapper();
            userQueryWrapper.in("mobile", MOBILE);
            User userBean = this.baseMapper.selectOne(userQueryWrapper);
            if(Objects.isNull(userBean)){
                User users = new User();
                users.setMobile(MOBILE);
                users.setCode(UniqueCode.retIncrCode("user"));
                users.setPassword(UserConstant.passWord);
                users.setStatus(1);
                users.setName(POI_NAME);
                users.setSex(1);
                users.setCustId(customerInfoByCustCode.getId());
                users.setType(POI_TYPE);
                this.baseMapper.insert(users);
            }
            QueryWrapper gpsQueryWrapper = new QueryWrapper();
            gpsQueryWrapper.in("factory_address", warehouseAddress);
            gpsQueryWrapper.in("factory_name", warehouseName);
            CustomerGps one = customerGpsService.getOne(gpsQueryWrapper);
            //同步gps表
            if(Objects.isNull(one)){
                CustomerGps customerGps = new CustomerGps();
                String forObject = restTemplate.getForObject(synchronizationUserUrl + warehouseAddress, String.class);
                Map<String, Object> mapTypes = JSON.parseObject(forObject);
                if (mapTypes.get("status").equals("1")) {
                    JSONObject pois = ((JSONObject) mapTypes).getJSONArray("pois").getJSONObject(0);
                    log.info(pois.getString("location"));
                    customerGps.setGpsLat(pois.getString("location").split(",")[1]);
                    customerGps.setGpsLon(pois.getString("location").split(",")[0]);
                } else {
                    customerGps.setGpsLat(null);
                    customerGps.setGpsLon(null);
                }
                customerGps.setCustId(customerInfoByCustCode.getId());
                customerGps.setFactoryName(warehouseName);
                customerGpsService.save(customerGps);
            }
        });
        return ResponseResult.seccess();
    }
    @Override
    public ResponseResult saveOrUpdateUserNew(User user) {
        log.info("saveOrUpdateUserNew service params:{}",user);
        if (user.getId() != null) {
            if (user.getCustId() != null) {
                // 只更改用户的信息
               /* CustomerInfo byId = customerInfoService.getById(user.getCustId());
                byId.setCustName(user.getName());
                byId.setCustType(user.getType());
                customerInfoService.updateById(byId);*/
                User userExist = baseMapper.selectById(user.getId());
                userExist.setType(user.getType());
                userExist.setUpdatedTime(new Date());
                //修改不做任何处理
                baseMapper.updateById(userExist);
            }
        } else {
            //暂时使用email代替服务商的信息
            String custCode = user.getEmail();
            List<CustomerInfo> customerInfoList = customerInfoService.list(Wrappers.<CustomerInfo>lambdaQuery().eq(CustomerInfo::getCustCode, custCode).orderByDesc(Base::getCreatedTime));
            if(!CollectionUtils.isEmpty(customerInfoList)){
                log.info("customerInfoList:{}",customerInfoList);
                CustomerInfo customerInfoExist = customerInfoList.get(0);
                Integer custId = customerInfoExist.getId();
                user.setCustId(custId);
                user.setType(customerInfoExist.getCustType());
                user.setName(customerInfoExist.getCustName());
                user.setCreatedTime(new Date());
                user.setUpdatedTime(new Date());
                this.baseMapper.insert(user);
            }else{
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, "服务商信息不存在，需检查");
            }

        }
        return ResponseResult.seccess();
    }

    /**
     * 接收RTM推送的新注册门店
     * @param syncPoiInfoList
     * @return
     */
    @Override
    public ResponseResult receiveRtmPoiInfo(List<TraceCustomerInfoVo> syncPoiInfoList) {
        //遍历接收
        for(TraceCustomerInfoVo traceCustomerInfoVo : syncPoiInfoList){
            //1.判断门店信息是否存在，存在则更新门店信息，不存在则插入门店、用户、门店经纬度信息
            CustomerInfo customerInfo = customerInfoService.getCustomerInfoByCustCode(traceCustomerInfoVo.getCustCode());
            if(customerInfo == null){
                //1.1 保存门店信息
                CustomerInfo newCustomerInfo = this.buildCustomerInfo(traceCustomerInfoVo);
                customerInfoService.save(newCustomerInfo);
                //1.2 保存用户信息
                User user = this.buildUser(traceCustomerInfoVo, newCustomerInfo.getId());
                baseMapper.insert(user);
                //1.3 保存门店经纬度信息
                CustomerGps customerGps = buildCustomerGps(traceCustomerInfoVo, newCustomerInfo.getId());
                customerGpsService.save(customerGps);
            }else{
                //1.1 更新门店信息(门店切换服务商/门店类型改变才进行更新)
                if(!customerInfo.getRelType().equalsIgnoreCase(traceCustomerInfoVo.getRelType())
                || !customerInfo.getParentCode().equals(traceCustomerInfoVo.getParentCode())){
                    //门店类型
                    customerInfo.setRelType(traceCustomerInfoVo.getRelType());
                    //门店上级编码（服务商编码）
                    customerInfo.setParentCode(traceCustomerInfoVo.getParentCode());
                    customerInfo.setUpdatedBy(updatedBy);
                    customerInfo.setUpdatedTime(new Date());
                    customerInfoService.updateById(customerInfo);
                }
            }
        }
        return ResponseResult.seccess();
    }

    /**
     * 密码加密更新
     */
    @Override
    public void encryptPassword() {
        QueryWrapper<User> queryWrapper=new QueryWrapper();
        queryWrapper.ne("password",UserConstant.sourcePassWord);
        List<User> userList = baseMapper.selectList(queryWrapper);
        if(!CollectionUtils.isEmpty(userList)){
            for(User user : userList){
                user.setPassword(PasswordUtils.encrypt(user.getPassword()));
                user.setUpdatedTime(new Date());
                baseMapper.updateById(user);
            }
        }
    }

    /**
     * 构建门店信息
     * @param traceCustomerInfoVo
     * @return
     */
    public CustomerInfo buildCustomerInfo(TraceCustomerInfoVo traceCustomerInfoVo){
        CustomerInfo customerInfo = new CustomerInfo();
        BeanUtil.copyProperties(traceCustomerInfoVo,customerInfo);
        customerInfo.setCreatedTime(new Date());
        customerInfo.setCreatedBy(createdBy);
        customerInfo.setIsDeleted(0);
        customerInfo.setVersion(54);
        return customerInfo;
    }

    /**
     * 构建用户信息
     * @param traceCustomerInfoVo
     * @param custId 门店id
     * @return
     */
    public User buildUser(TraceCustomerInfoVo traceCustomerInfoVo,Integer custId){
        User user = new User();
        BeanUtil.copyProperties(traceCustomerInfoVo,user);
        //门店id
        user.setCustId(custId);
        //用户名称（门店名称）
        user.setName(traceCustomerInfoVo.getCustName());
        user.setSex(1);
        //用户类型
        user.setType("REL");
        //用户密码默认为 goodyear1234567
        user.setPassword(UserConstant.passWord);
        user.setStatus(1);
        user.setCreatedBy(createdBy);
        user.setCreatedTime(new Date());
        user.setIsDeleted(0);
        user.setVersion(54);
        user.setIsUploadLogs("0");
        return user;
    }

    /**
     *
     * @param traceCustomerInfoVo
     * @param custId 门店id
     * @return
     */
    public CustomerGps buildCustomerGps(TraceCustomerInfoVo traceCustomerInfoVo,Integer custId){
        CustomerGps customerGps =  new CustomerGps();
        customerGps.setCustId(custId);
        customerGps.setCreatedBy(createdBy);
        customerGps.setCreatedTime(new Date());
        customerGps.setIsDeleted(0);
        customerGps.setVersion(54);
        //仓库名称（门店名称）
        customerGps.setFactoryName(traceCustomerInfoVo.getCustName());
        //仓库地址（门店地址）
        customerGps.setFactoryAddress(traceCustomerInfoVo.getAddress());
        //仓库类型：1:主仓；2分仓：门店默认主仓
        customerGps.setFactoryType("1");
        //仓库权限类型：1:出入库；2：出库：3入库，仓库 默认1
        customerGps.setPermissionType("1");
        //获取门店经纬度
        if(StringUtils.isNoneBlank(traceCustomerInfoVo.getAddress())){
            Map<String, String> map = LocationUtils.obtainGpsLatAndGpsLonByAddress2(traceCustomerInfoVo.getAddress());
            log.info("==####接收RTM推送的新注册门店,门店地址:{},获取到的经纬度:{}",traceCustomerInfoVo.getAddress(), JsonUtil.toJSONString(map));
            if(!map.isEmpty()){
                customerGps.setGpsLat(map.get("gpsLat"));
                customerGps.setGpsLon(map.get("gpsLon"));
            }
        }
        return customerGps;
    }

//    public static void main(String[] args) {
//        String address = "北京市昌平区回南路10号院17号楼1层104";
//        Map<String, String> map = LocationUtils.obtainGpsLatAndGpsLonByAddress2(address);
//        if(!map.isEmpty()){
//            System.out.println(map.get("gpsLat"));
//            System.out.println(map.get("gpsLon"));
//        }
//    }

}
