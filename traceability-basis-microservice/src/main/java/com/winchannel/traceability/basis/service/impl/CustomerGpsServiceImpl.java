package com.winchannel.traceability.basis.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.basis.mapper.CustomerGpsMapper;
import com.winchannel.traceability.basis.mapper.UserMapper;
import com.winchannel.traceability.basis.service.CustomerGpsService;
import com.winchannel.traceability.basis.service.CustomerInfoService;
import com.winchannel.traceability.basis.util.AlibabaExcelUtils;
import com.winchannel.traceability.basis.util.LocationUtils;
import com.winchannel.traceability.basis.util.RequestHolder;
import com.winchannel.traceability.basis.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.traceability.dto.CustomerGpsDto;
import com.winchannel.traceability.commons.domain.traceability.dto.CustomerGpsTemplateExportDto;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectCustomerGpsListDto;
import com.winchannel.traceability.commons.domain.traceability.dto.UpdateCustomerGpsByIdDto;
import com.winchannel.traceability.commons.domain.traceability.model.BaseCustomerGps;
import com.winchannel.traceability.commons.domain.traceability.vo.CustomerGpsCommonVo;
import com.winchannel.traceability.commons.domain.traceability.vo.SelectCustomerGpsListVo;
import com.winchannel.traceability.commons.domain.upload.dto.GpsUploadDto;
import com.winchannel.traceability.commons.domain.upload.dto.RelCustomerinfoGpsUploadDto;
import com.winchannel.traceability.commons.domain.upload.dto.SpCustomerinfoGpsUploadDto;
import com.winchannel.traceability.commons.domain.upload.vo.CustomerinfoGpsUploadErrorVo;
import com.winchannel.traceability.commons.domain.upload.vo.GpsUploadExport;
import com.winchannel.traceability.commons.domain.user.dto.UserBaseDto;
import com.winchannel.traceability.commons.domain.user.model.CustomerGps;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.TypeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/5/1217:04
 */
@Service
@Slf4j
public class CustomerGpsServiceImpl extends ServiceImpl<CustomerGpsMapper, CustomerGps> implements CustomerGpsService {
    @Autowired
    CustomerInfoService customerInfoService;
    @Autowired
    private UserMapper userMapper;
    //private String regex = "^[a-zA-Z0-9]+$";
    private String regex = "^[0-9]+$";
    private Pattern pattern = Pattern.compile(regex);

    @Override
    public CustomerGps getBaseCustomerGpsById(Integer customerGpsId) {
        log.info("CustomerGpsServiceImpl-getBaseCustomerGpsById 请求: " + customerGpsId);
        return this.baseMapper.selectById(customerGpsId);
    }

    @Override
    @Transactional
    public ResponseResult uploadQGps(MultipartFile multipartFile) throws IOException {
        List<String> custCodeList = new ArrayList<>();
        List<CustomerGps> baseCustomerGpsList = new ArrayList<>();
        List<CustomerGps> baseCustomerGpsList_map = new ArrayList<>();
        Map<String, List<CustomerGps>> baseCustomerGpsMap = new HashMap();
        //解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<GpsUploadDto> row = EasyExcel.read(inputStream)
                .head(GpsUploadDto.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();
        if (row.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }
        for (GpsUploadDto gpsUpload : row) {
            CustomerGps baseCustomerGps = new CustomerGps();
            //门店编码
            String custCode = gpsUpload.getSapCode().toString();
            //门店名称
            //String custName = gpsUpload.getCustName();
            //仓库名称
            String factoryName = gpsUpload.getFactoryName();
            //仓库坐标
            String gp = gpsUpload.getGps();
            List<String> gpList = Arrays.stream(gp.split(",")).collect(Collectors.toList());
            baseCustomerGps.setGpsLon(gpList.get(0));
            baseCustomerGps.setGpsLat(gpList.get(1));
            baseCustomerGps.setFactoryName(factoryName);
            custCodeList.add(gpsUpload.getSapCode().toString());
            if (!baseCustomerGpsMap.keySet().contains(custCode)) {
                baseCustomerGpsList_map = new ArrayList<>();
            }
            baseCustomerGpsList_map.add(baseCustomerGps);
            baseCustomerGpsMap.put(custCode, baseCustomerGpsList_map);
        }
        QueryWrapper infoQueryWrapper = new QueryWrapper();
        infoQueryWrapper.in("cust_code", custCodeList);
        List<CustomerInfo> infoList = this.customerInfoService.list(infoQueryWrapper);
        if (infoList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2061);
        }
        //取出查询的custCode
        List<String> getCustCodeList = infoList.stream().map(CustomerInfo::getCustCode).distinct().collect(Collectors.toList());
        //对比传入和查询的内容是否一致
        List<String> brError = custCodeList.stream().filter(item -> !getCustCodeList.contains(item)).collect(Collectors.toList());
        if (!brError.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2061, brError);
        }
        Map<String, Integer> infoMap = infoList.stream().collect(Collectors.toMap(x -> x.getCustCode(), x -> x.getId()));
        for (String key : baseCustomerGpsMap.keySet()) {
            List<CustomerGps> customerGps = baseCustomerGpsMap.get(key);
            customerGps.forEach(x -> {
                x.setCustId(infoMap.get(key));
                baseCustomerGpsList.add(x);
            });
        }
        List<Integer> custIdList = baseCustomerGpsList.stream().map(CustomerGps::getCustId).collect(Collectors.toList());
        List<String> gpsLonList = baseCustomerGpsList.stream().map(CustomerGps::getGpsLon).collect(Collectors.toList());
        List<String> gpsLatList = baseCustomerGpsList.stream().map(CustomerGps::getGpsLat).collect(Collectors.toList());
        List<String> factoryNameList = baseCustomerGpsList.stream().map(CustomerGps::getFactoryName).collect(Collectors.toList());
        QueryWrapper gpsQueryWrapper = new QueryWrapper();
        gpsQueryWrapper.in("cust_id", custIdList);
        gpsQueryWrapper.in("gps_lon", gpsLonList);
        gpsQueryWrapper.in("gps_lat", gpsLatList);
        gpsQueryWrapper.in("factory_name", factoryNameList);
        List<CustomerGps> list = this.list(gpsQueryWrapper);
        if (!list.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2060);
        }
        //入库
        this.customerGpsInsertBatch(baseCustomerGpsList);
        return new ResponseResult();
    }

    @Override
    public void downloadGps() throws IOException {
        List<GpsUploadExport> exportList = new ArrayList<>();
        String fileName = "gps模板.xlsx";
        AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), GpsUploadExport.class, exportList, fileName);
    }


    @Override
    public ResponseResult selectCustomerGpsList(SelectCustomerGpsListDto selectCustomerGpsListDto) throws JsonProcessingException {
        log.info("CustomerGpsServiceImpl-selectCustomerGpsList 请求: " + selectCustomerGpsListDto);
        PageHelper.startPage(selectCustomerGpsListDto.getPageNum(), selectCustomerGpsListDto.getPageSize());
        if (StringUtils.isNotBlank(selectCustomerGpsListDto.getFactoryName())) {
            selectCustomerGpsListDto.setFactoryName(selectCustomerGpsListDto.getFactoryName() + "%");
        }
        List<SelectCustomerGpsListVo> list = this.baseMapper.selectCustomerGpsList(selectCustomerGpsListDto, TypeUtil.listToString(UserUtil.getUserData().getUserDataPermission()));
        return new ResponseResult(new PageInfo(list));
    }

    @Override
    @Transactional
    public ResponseResult updateCustomerGpsById(UpdateCustomerGpsByIdDto UpdateCustomerGpsByIdDto) throws JsonProcessingException {
        log.info("CustomerGpsServiceImpl-updateCustomerGpsById 请求: " + UpdateCustomerGpsByIdDto);
        CustomerGps customerGps = new CustomerGps();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        QueryWrapper gpsQueryWrapper = new QueryWrapper();
        gpsQueryWrapper.in("id", UpdateCustomerGpsByIdDto.getId());
        CustomerGps gpsOne = this.getOne(gpsQueryWrapper);
        if (Objects.isNull(gpsOne)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2019);
        }
        QueryWrapper infoQueryWrapper = new QueryWrapper();
        infoQueryWrapper.in("id", gpsOne.getCustId());
        CustomerInfo infoOne = this.customerInfoService.getOne(infoQueryWrapper);
        if (Objects.isNull(infoOne)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2063);
        }
        if (!infoOne.getCustCode().equals(userCustCode)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2064);
        }
        List<String> gpList = Arrays.stream(UpdateCustomerGpsByIdDto.getGps().split(",")).collect(Collectors.toList());
        customerGps.setId(UpdateCustomerGpsByIdDto.getId());
        customerGps.setGpsLon(gpList.get(0));
        customerGps.setGpsLat(gpList.get(1));
        this.updateById(customerGps);
        return new ResponseResult();
    }



    public synchronized void customerGpsInsertBatch(List<CustomerGps> customerGpsList) {
        int batchSize = 100;
        int total = customerGpsList.size();
        int page = total / batchSize;
        if (total % batchSize != 0) {
            page += 1;
        }
            for (int i = 0; i < page; i++) {
                int start = i * batchSize;
                int end = (i + 1) * batchSize;
                if (end > total) {
                    end = total;
                }
                List<CustomerGps> customerGps = customerGpsList.subList(start, end);
                this.baseMapper.customerGpsInsertBatch(customerGps);
            }

    }

    @Override
    @Transactional
    public ResponseResult addCustomerinfoAndGps(CustomerGpsDto customerGpsDto) {
        log.info("save user addCustomerinfoAndGps params:{}",customerGpsDto);
        String custCode = customerGpsDto.getCustCode();
        //校验字符合法性
        Matcher matcher = pattern.matcher(custCode);
        if(!matcher.matches()){
            return ResponseResult.error("SAPcode只能输入数字");
        }
        //新增CustomerInfo 信息
        CustomerInfo customerInfoInsert  = new CustomerInfo();
        //服务商不做仙子
        if(Constant.USER_TYPE.SUER_SP.equalsIgnoreCase(customerGpsDto.getCustType())){
            CustomerInfo customerInfo = customerInfoService.getCustomerInfoByCustCode(custCode);
            if(!Objects.isNull(customerInfo)){
                BeanUtils.copyProperties(customerInfo,customerInfoInsert);
                customerGpsDto.setId(customerInfo.getId());
            }
            //判断仓库类型，若新增分仓，主仓必须存在（且主仓只能一个）
            if(Constant.FACTORY_TYPE.TYPE_TWO.equalsIgnoreCase(customerGpsDto.getFactoryType())){
                List<BaseCustomerGps>  customerGpsList =  this.baseMapper.selectGpsList(customerGpsDto.getCustCode(),customerGpsDto.getCustType(),Constant.FACTORY_TYPE.TYPE_ONE);
                if(CollectionUtils.isEmpty(customerGpsList)){
                    return ResponseResult.error("主仓不存在，请先添加主仓信息");
                }
            }else if(Constant.FACTORY_TYPE.TYPE_ONE.equalsIgnoreCase(customerGpsDto.getFactoryType())){
                List<BaseCustomerGps>  customerGpsList =  this.baseMapper.selectGpsList(customerGpsDto.getCustCode(),customerGpsDto.getCustType(),Constant.FACTORY_TYPE.TYPE_ONE);
                if(!CollectionUtils.isEmpty(customerGpsList)){
                    return ResponseResult.error("主仓已存在，只能添加分仓信息");
                }
            }
        }else{
            // 判断custCode 如果存在提示已存在
            CustomerInfo customerInfo = customerInfoService.getCustomerInfoByCustCode(custCode);
            if(!Objects.isNull(customerInfo)){
                return ResponseResult.error("SAPCode有误，SAPCode信息已存在");
            }
        }
        UserUtilVo userData = UserUtil.getCurrentUserData();
        Assert.notNull(userData,"用户信息为空");
        customerInfoInsert.setCustCode(custCode);
        customerInfoInsert.setCustName(customerGpsDto.getCustName());
        customerInfoInsert.setCustType(customerGpsDto.getCustType());
        customerInfoInsert.setExtCode(custCode);
        customerInfoInsert.setState(1);
        //如果是门店则进行父级赋值(服务商不进行赋值)
        if(Constant.USER_TYPE.SUER_RETAILER.equalsIgnoreCase(customerGpsDto.getCustType())){
            List<CustomerInfo> list = customerInfoService.list(Wrappers.<CustomerInfo>lambdaQuery()
                    .eq(CustomerInfo::getCustCode, customerGpsDto.getParentCode())
                    .eq(CustomerInfo::getCustType, Constant.USER_TYPE.SUER_SP));
            if(CollectionUtils.isEmpty(list)){
                 return ResponseResult.error("服务商SAPCode有误，服务商SAPCode不存在");
            }
            customerInfoInsert.setParentCode(customerGpsDto.getParentCode());
        }
        customerInfoInsert.setVersion(1);
        customerInfoInsert.setRtmPlant(null);
        customerInfoInsert.setCreatedBy(userData.getUser().getCode());
        customerInfoInsert.setCreatedTime(new Date());
        customerInfoInsert.setUpdatedBy(userData.getUser().getCode());
        customerInfoInsert.setUpdatedTime(new Date());
        //门店类型单独添加
        customerInfoInsert.setRelType(customerGpsDto.getRelType());
        if(customerGpsDto.getId()!= null){
            customerInfoInsert.setId(customerGpsDto.getId());
            customerInfoService.updateById(customerInfoInsert);
        }else{
            customerInfoService.save(customerInfoInsert);
        }
        //获取customer的id
        String factoryAddress = customerGpsDto.getFactoryAddress();
        //如果传入的经纬度为空则根据地址进行查询经纬度信息
        if(StringUtil.isEmpty(customerGpsDto.getGpsLat()) || StringUtil.isEmpty(customerGpsDto.getGpsLon())){
            //通过地址获取经纬度
            Map<String, String> map = LocationUtils.obtainGpsLatAndGpsLonByAddress2(factoryAddress);
            if(map!= null ){
                customerGpsDto.setGpsLat(map.get("gpsLat"));
                customerGpsDto.setGpsLon(map.get("gpsLon"));
            }else{
                customerGpsDto.setGpsLat("");
                customerGpsDto.setGpsLon("");
            }
        }
        CustomerGps customerGps = BeanUtil.convert(customerGpsDto, CustomerGps.class);
            customerGps.setCustId(customerInfoInsert.getId());
            if(StringUtil.isEmpty(customerGpsDto.getFactoryName())){
                customerGps.setFactoryName(customerGpsDto.getCustName());
            }
            customerGps.setFactoryAddress(factoryAddress);
        this.save(customerGps);
        return ResponseResult.seccess();
    }

    @Override
    public ResponseResult deleteCustomerGpsById(Integer id) {
        UserUtilVo userData = UserUtil.getCurrentUserData();
        Assert.notNull(userData,"用户信息获取失败");
        User user = userData.getUser();
        String code = user.getCode();
        CustomerGps customerGps = new CustomerGps();
        customerGps.setId(id);
        customerGps.setUpdatedBy(code);
        customerGps.setUpdatedTime(new Date());
        this.baseMapper.deleteCustomerGpsById(customerGps);
        return ResponseResult.seccess();
    }

    @Override
    public void downloadCustomerGpsFileTemplateFile(String userType) {
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        if(Constant.USER_TYPE.SUER_RETAILER.equalsIgnoreCase(userType)){
            String fileName = "门店导入模板"+"_"+dateTimeStr+".xlsx";
            try {
                List<CustomerGpsTemplateExportDto> templateFileList = new ArrayList<>();
                AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), CustomerGpsTemplateExportDto.class, templateFileList, fileName);
            } catch (IOException e) {
                log.error("数据导出异常，{}",e.getMessage(),e);
                e.printStackTrace();
            }
        }else if(Constant.USER_TYPE.SUER_SP.equalsIgnoreCase(userType)){
            String fileName = "服务商导入模板"+"_"+dateTimeStr+".xlsx";
            try {
                List<SpCustomerinfoGpsUploadDto> templateFileList = new ArrayList<>();
                AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), SpCustomerinfoGpsUploadDto.class, templateFileList, fileName);
            } catch (IOException e) {
                log.error("数据导出异常，{}",e.getMessage(),e);
                e.printStackTrace();
            }
        }else{
            return;
        }

    }

    @Override
    public ResponseResult selectRelOrSpCustomerGpsList(SelectCustomerGpsListDto selectCustomerGpsListDto) {
        log.info("selectRelOrSpCustomerGpsList  params:{}: ", selectCustomerGpsListDto);
        //PageHelper.startPage(selectCustomerGpsListDto.getPageNum(), selectCustomerGpsListDto.getPageSize());
        //判断用户类型
        UserUtilVo userData = UserUtil.getCurrentUserData();
        Assert.notNull(userData,"用户信息获取失败");
        User user = userData.getUser();
        List<String> custCodeList = null;
        //参考登陆的权限集合方式getUserDataPermission
        if(user.getType().equals(Constant.USER_TYPE.USER_ADMIN)
                ||user.getType().equals(Constant.USER_TYPE.USER_FINANCE)|| user.getType().equals(Constant.USER_TYPE.USER_PRICING)){
           //管理员 查询所有的门店信息、服务商信息
            if(Constant.USER_TYPE.SUER_SP.equalsIgnoreCase(selectCustomerGpsListDto.getCustType())){
                //查询所有服务商
                //custCodeList = customerInfoService.selectList(Constant.USER_TYPE.SUER_SP);
            }else if(Constant.USER_TYPE.SUER_RETAILER.equalsIgnoreCase(selectCustomerGpsListDto.getCustType())){
                // 查询所有门店
                //custCodeList = customerInfoService.selectList(Constant.USER_TYPE.SUER_RETAILER);
            }else{
                return ResponseResult.error("类型错误");
            }
        }else if(user.getType().equals(Constant.USER_TYPE.SUER_SP)){
            //获取当前的用户custCode
            String custCode = userData.getCustomerInfo().getCustCode();
            if(Constant.USER_TYPE.SUER_SP.equalsIgnoreCase(selectCustomerGpsListDto.getCustType())){
                //自己
                custCodeList =new ArrayList<>();
                custCodeList.add(custCode);
            }else if(Constant.USER_TYPE.SUER_RETAILER.equalsIgnoreCase(selectCustomerGpsListDto.getCustType())){
                // 当前服务商下的门店信息
                List<CustomerInfo> list = customerInfoService.list(Wrappers.<CustomerInfo>lambdaQuery().eq(CustomerInfo::getParentCode,custCode));
                custCodeList = list.stream().map(CustomerInfo::getCustCode).collect(Collectors.toList());
            }else{
                return ResponseResult.error("类型错误");
            }
        }else{
            //其他返回空
            return  new ResponseResult(new PageInfo());
        }
        if (StringUtils.isNotBlank(selectCustomerGpsListDto.getFactoryName())) {
            selectCustomerGpsListDto.setFactoryName("%" + selectCustomerGpsListDto.getFactoryName() + "%");
        }
        if (StringUtils.isNotBlank(selectCustomerGpsListDto.getCustName())) {
            selectCustomerGpsListDto.setCustName("%" + selectCustomerGpsListDto.getCustName() + "%");
        }
        //分页对象参数
        IPage<SelectCustomerGpsListVo> page  = new Page<>(selectCustomerGpsListDto.getPageNum(),selectCustomerGpsListDto.getPageSize());

        IPage<SelectCustomerGpsListVo> resultPage = this.baseMapper.selectRelOrSpCustomerGpsList(page, selectCustomerGpsListDto, custCodeList);

        return new ResponseResult(resultPage);
    }

    @Override
    @Transactional
    public ResponseResult uploadRelCustomerinfoAndGps(MultipartFile multipartFile, String Type) throws IOException {
        //服务商custCode集合
        Set<String> custCodeList = new HashSet<>();
        List<CustomerGps> baseCustomerGpsList_map = new ArrayList<>();
        Map<String, List<CustomerGps>> baseCustomerGpsMap = new HashMap<>();
        Map<String,CustomerInfo> insertCustomerinfoMap = new HashMap<>();
        List<CustomerinfoGpsUploadErrorVo> error = new ArrayList<>();
        //解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<RelCustomerinfoGpsUploadDto> row = EasyExcel.read(inputStream)
                .head(RelCustomerinfoGpsUploadDto.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();
        if (row.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }
        //错误对象赋值
        String errorMsg = null;
        for (int i = 0; i < row.size(); i++) {
            RelCustomerinfoGpsUploadDto gpsUpload = row.get(i);
            errorMsg = null;
            CustomerinfoGpsUploadErrorVo uploadErrorVo = null;
            CustomerGps baseCustomerGps = new CustomerGps();
            //门店编码
            String custCode = gpsUpload.getSapCode();
            //门店名称
            String custName = gpsUpload.getCustName();
            // 门店类型
            String relType = gpsUpload.getRelType();
            //仓库名称
            //String factoryName = gpsUpload.getFactoryName();
            //門店坐标
            String gp = gpsUpload.getGps();
            //门店所属服务商
            String parentCode = gpsUpload.getParentCode();
            if(StringUtil.isEmpty(parentCode) || StringUtil.isEmpty(custCode) || StringUtil.isEmpty(custName) || StringUtil.isEmpty(gp) || StringUtil.isEmpty(relType)){
                errorMsg = errorMsg +"上传列项有空值";
            }
            //获取经纬度
            List<String> gpList = Arrays.stream(gp.split(",")).collect(Collectors.toList());
            //校验值custCode
            Matcher matcher = pattern.matcher(custCode);
            if(!matcher.matches()){
                errorMsg = errorMsg +",门店编码["+custCode+"]只能输入数字";
            }
            //查询服务商信息
            List<CustomerInfo> existCustomerList = this.customerInfoService.list(Wrappers.<CustomerInfo>lambdaQuery().eq(CustomerInfo::getCustCode,parentCode));
            if(CollectionUtils.isEmpty(existCustomerList)){
                errorMsg = errorMsg +",服务商["+parentCode+"]不存在";
            }
            //校验如果custCode存在不让导入
            List<CustomerInfo> customerInfoExistList = customerInfoService.list(Wrappers.<CustomerInfo>lambdaQuery().eq(CustomerInfo::getCustCode, custCode));
            if(!CollectionUtils.isEmpty(customerInfoExistList)){
                errorMsg = errorMsg +",门店编码["+custCode+"]在数据库中已存在";
            }
            //设置经纬度信息
            try {
                baseCustomerGps.setGpsLon(gpList.get(0));
                baseCustomerGps.setGpsLat(gpList.get(1));
            } catch (Exception e) {
                errorMsg = errorMsg +"["+gp+"]经纬度格式（经度，维度）有误";
            }
            if(errorMsg != null){
                uploadErrorVo = BeanUtil.convert(gpsUpload, CustomerinfoGpsUploadErrorVo.class);
                uploadErrorVo.setErrorMsg(errorMsg);
                uploadErrorVo.setLine("第["+(i+1)+"]行数据有误 ");
                error.add(uploadErrorVo);
                continue;
            }
            baseCustomerGps.setFactoryName(custName);
            baseCustomerGps.setFactoryAddress(custName);
            custCodeList.add(gpsUpload.getSapCode());
            if (!baseCustomerGpsMap.keySet().contains(custCode)) {
                baseCustomerGpsList_map = new ArrayList<>();
            }
            baseCustomerGpsList_map.add(baseCustomerGps);
            baseCustomerGpsMap.put(custCode, baseCustomerGpsList_map);
            //设置customerinfo数据
            CustomerInfo customerInfo  = new CustomerInfo();
                customerInfo.setParentCode(parentCode);
                customerInfo.setExtCode(custCode);
                customerInfo.setCustType(Constant.USER_TYPE.SUER_RETAILER);
                customerInfo.setCustName(custName);
                customerInfo.setCustCode(custCode);
                customerInfo.setRelType(relType);
                customerInfo.setCreatedTime(new Date());
                customerInfo.setUpdatedTime(new Date());
            insertCustomerinfoMap.put(custCode,customerInfo);
        }
        //传入数据
        for (Map.Entry<String, CustomerInfo> stringCustomerInfoEntry : insertCustomerinfoMap.entrySet()) {
            CustomerInfo customerInfo = stringCustomerInfoEntry.getValue();
            Integer customerId = null;
            List<CustomerInfo> customerInfoList = customerInfoService.list(Wrappers.<CustomerInfo>lambdaQuery().eq(CustomerInfo::getCustCode,customerInfo.getCustCode()));
            if(CollectionUtils.isEmpty(customerInfoList)){
                //保存数据
                customerInfoService.save(customerInfo);
                customerId = customerInfo.getId();
            }else{
                customerId = customerInfoList.get(0).getId();
            }
            String custCode = stringCustomerInfoEntry.getKey();
            List<CustomerGps> customerGps = baseCustomerGpsMap.get(custCode);
            // 插入经纬度信息
            for (CustomerGps customerGp : customerGps) {
                customerGp.setCustId(customerId);
                customerGp.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            }
            // 插入经纬度信息
            this.baseMapper.customerGpsInsertBatch(customerGps);
        }
        if(!CollectionUtils.isEmpty(error)){
            return  ResponseResult.error("表格的错误信息，无法导入",error);
        }
        return new ResponseResult();
    }

    @Transactional
    @Override
    public ResponseResult uploadSpCustomerinfoAndGps(MultipartFile multipartFile, String Type) throws IOException {
        //服务商custCode集合
        List<CustomerGps> baseCustomerGpsList = new ArrayList<>();
        List<CustomerGps> baseCustomerGpsList_map = new ArrayList<>();
        Map<String, List<CustomerGps>> baseCustomerGpsMap = new HashMap<>();
        Map<String,CustomerInfo> insertCustomerinfoMap = new HashMap<>();
        List<CustomerinfoGpsUploadErrorVo> error = new ArrayList<>();
        //解析excel文件
        InputStream inputStream = multipartFile.getInputStream();
        List<SpCustomerinfoGpsUploadDto> row = EasyExcel.read(inputStream)
                .head(SpCustomerinfoGpsUploadDto.class)
                // 设置sheet,默认读取第一个
                .sheet()
                // 设置标题所在行数
                .headRowNumber(1)
                .doReadSync();
        if (row.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2062);
        }
        //错误对象赋值
        String errorMsg = null;
        CustomerinfoGpsUploadErrorVo uploadErrorVo = null;
        for (SpCustomerinfoGpsUploadDto gpsUpload : row) {
            errorMsg = null;
            uploadErrorVo = null;
            CustomerGps baseCustomerGps = new CustomerGps();
            //服务商编码
            String custCode = gpsUpload.getSapCode();
            //服务商名称
            String custName = gpsUpload.getCustName();
            //仓库名称
            String factoryName = gpsUpload.getFactoryName();
            //仓库坐标
            String gp = gpsUpload.getGps();
            //服务商地址
            String factoryAddress = gpsUpload.getFactoryAddress();
            //获取经纬度
            List<String> gpList = Arrays.stream(gp.split(",")).collect(Collectors.toList());
            if(StringUtil.isEmpty(factoryAddress) || StringUtil.isEmpty(custCode) || StringUtil.isEmpty(custName) || StringUtil.isEmpty(gp)){
                errorMsg = errorMsg +"上传列项有空值";
            }
            //设置经纬度信息
            try {
                baseCustomerGps.setGpsLon(gpList.get(0));
                baseCustomerGps.setGpsLat(gpList.get(1));
            } catch (Exception e) {
                errorMsg = errorMsg +"["+gp+"]经纬度格式有误";
            }
            if(errorMsg != null){
                uploadErrorVo = BeanUtil.convert(gpsUpload, CustomerinfoGpsUploadErrorVo.class);
                error.add(uploadErrorVo);
                continue;
            }
            baseCustomerGps.setFactoryName(factoryName);
            baseCustomerGps.setFactoryAddress(factoryAddress);

            if (!baseCustomerGpsMap.keySet().contains(custCode)) {
                baseCustomerGpsList_map = new ArrayList<>();
            }
            baseCustomerGpsList_map.add(baseCustomerGps);
            baseCustomerGpsMap.put(custCode, baseCustomerGpsList_map);
            //设置customerinfo数据
            CustomerInfo customerInfo  = new CustomerInfo();
            customerInfo.setParentCode(null);
            customerInfo.setExtCode(custCode);
            customerInfo.setCustType(Constant.USER_TYPE.SUER_SP);
            customerInfo.setCustName(custName);
            customerInfo.setCustCode(custCode);
            insertCustomerinfoMap.put(custCode,customerInfo);
        }
        //传入数据
        for (Map.Entry<String, CustomerInfo> stringCustomerInfoEntry : insertCustomerinfoMap.entrySet()) {
            CustomerInfo customerInfo = stringCustomerInfoEntry.getValue();
            Integer customerId = null;
            List<CustomerInfo> customerInfoList = customerInfoService.list(Wrappers.<CustomerInfo>lambdaQuery().eq(CustomerInfo::getCustCode,customerInfo.getCustCode()));
            if(CollectionUtils.isEmpty(customerInfoList)){
                //保存数据
                customerInfoService.save(customerInfo);
                customerId = customerInfo.getId();
            }else{
                customerId = customerInfoList.get(0).getId();
            }
            String custCode = stringCustomerInfoEntry.getKey();
            List<CustomerGps> customerGps = baseCustomerGpsMap.get(custCode);
            // 插入经纬度信息
            for (CustomerGps customerGp : customerGps) {
                customerGp.setCustId(customerId);
            }
            this.saveBatch(customerGps);
        }
        if(error.size()>0){
            return  ResponseResult.error(JSON.toJSONString(error));
        }
        return new ResponseResult();
    }

    @Override
    public ResponseResult<CustomerGpsCommonVo> selectCustomerinfoAndGpsDetail(Integer id) {
        CustomerGps customerGps = this.getById(id);
        if(customerGps == null){
            return ResponseResult.error("id有误，信息不存在");
        }
        Integer custId = customerGps.getCustId();
        CustomerInfo customerInfo = customerInfoService.getById(custId);
        if(customerInfo == null){
            return ResponseResult.error("id有误，信息不存在");
        }
        CustomerGpsCommonVo customerGpsCommonVo = CustomerGpsCommonVo.builder().build();
        BeanUtils.copyProperties(customerGps,customerGpsCommonVo);
        BeanUtils.copyProperties(customerInfo,customerGpsCommonVo);
        customerGpsCommonVo.setId(customerGps.getId());

        return ResponseResult.success(customerGpsCommonVo);
    }

    @Override
    @Transactional
    public ResponseResult updateCustomerinfoAndGps(UpdateCustomerGpsByIdDto updateCustomerGpsByIdDto) {
        log.info("updateCustomerinfoAndGps params:{}",updateCustomerGpsByIdDto);
        UserUtilVo userData = UserUtil.getCurrentUserData();
        Integer id = updateCustomerGpsByIdDto.getId();
        CustomerGps customerGps = this.getById(id);
        Integer custId = customerGps.getCustId();
        BeanUtils.copyProperties(updateCustomerGpsByIdDto,customerGps);
        this.updateById(customerGps);
        CustomerInfo customerInfo = customerInfoService.getById(custId);
        customerInfo.setCustName(updateCustomerGpsByIdDto.getCustName());
        customerInfo.setRelType(updateCustomerGpsByIdDto.getRelType());
        customerInfo.setParentCode(updateCustomerGpsByIdDto.getParentCode());
        customerInfoService.updateById(customerInfo);
        return ResponseResult.success("ok");
    }

    @Override
    public ResponseResult findGpsLonLanByaddress(String address) {
        log.info("findGpsLonLanByaddress params:{}",address);
        Map<String, String> map = LocationUtils.obtainGpsLatAndGpsLonByAddress2(address);
        if(map != null){
            return ResponseResult.success(map);
        }else{
            Map<String,String> resultMap = new  HashMap<>(2);
            resultMap.put("gpsLon","");
            resultMap.put("gpsLat","");
            return ResponseResult.success(resultMap);
        }

    }

    @Override
    public ResponseResult addUser(List<UserBaseDto> userList) {
        log.info("adduser params:{}",userList);
        if(!CollectionUtils.isEmpty(userList)){
            //处理数据，并将创建好的数据与创建失败的数据返回
            String errorMsg = null;
            String successMsg = null;

            for (UserBaseDto userBaseDto : userList) {
                String mobile = userBaseDto.getMobile();
                if(org.springframework.util.StringUtils.isEmpty(mobile)){
                    errorMsg = errorMsg +"手机号不能为空;";
                }

                String custCode = userBaseDto.getCustCode();
                if(org.springframework.util.StringUtils.isEmpty(custCode)){
                    errorMsg = errorMsg+ "手机号为：{"+userBaseDto.getMobile()+"}custCode不能为空;";
                    continue;
                }
                //查询基本信息
                CustomerInfo customerInfo = customerInfoService.getOne(Wrappers.<CustomerInfo>lambdaQuery().eq(CustomerInfo::getCustCode, custCode));
                if(customerInfo == null){
                    errorMsg = errorMsg + "手机号为：{"+userBaseDto.getMobile()+"}custCode有误，不存在;";
                    continue;
                }
                //通过手机号查询，有则进行修改没有则进行新增
                User user = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getMobile, mobile));
                if(user!= null){
                    errorMsg = errorMsg+ "手机号：{"+mobile+"}已存在";
                    continue;
                }else{
                    SimpleDateFormat concurrentDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
                    Date currentDate = new Date();
                    String format = concurrentDateFormat.format(currentDate);
                    User userInsert = new User();
                    BeanUtils.copyProperties(userBaseDto,userInsert);
                    String code = "user"+format;
                    userInsert.setCode(code);
                    userInsert.setCustId(customerInfo.getId());
                    userInsert.setName(customerInfo.getCustName());
                    userInsert.setType(customerInfo.getCustType());
                    userInsert.setStatus(1);
                    userInsert.setSex(1);
                    userInsert.setCreatedTime(new Date());
                    userInsert.setUpdatedTime(new Date());
                    userInsert.setPassword("goodyear1234567");
                    userInsert.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                    userMapper.insert(userInsert);
                    successMsg = successMsg+"手机号为：{"+mobile+"}添加成功;";
                }
            }
            Map<String,String> resultMap =new HashMap<>(2);
            resultMap.put("successMsg",successMsg);
            resultMap.put("errorMsg",errorMsg);
            if(errorMsg!= null){
              return ResponseResult.error("error",resultMap);
            }else{
                return  ResponseResult.seccess(resultMap);
            }
        }else{
            return  ResponseResult.error("新增数据不能为空");
        }

    }
}
