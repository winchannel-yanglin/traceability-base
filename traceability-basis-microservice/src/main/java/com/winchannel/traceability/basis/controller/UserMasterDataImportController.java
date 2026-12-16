package com.winchannel.traceability.basis.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.winchannel.traceability.basis.constant.UserConstant;
import com.winchannel.traceability.basis.service.CustomerGpsService;
import com.winchannel.traceability.basis.service.CustomerInfoService;
import com.winchannel.traceability.basis.service.UserService;
import com.winchannel.traceability.basis.util.AlibabaExcelUtils;
import com.winchannel.traceability.basis.util.ExcelUtils;
import com.winchannel.traceability.basis.util.RequestHolder;
import com.winchannel.traceability.basis.util.UniqueCode;
import com.winchannel.traceability.commons.domain.upload.vo.CollectionGpsExport;
import com.winchannel.traceability.commons.domain.upload.vo.TraceLablePatternExport;
import com.winchannel.traceability.commons.domain.user.model.CustomerGps;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/718:56
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/sserMasterDataImport")
@Api(tags = "主数据导入接口")
public class UserMasterDataImportController {
    @Autowired
    UserService userService;

    @Autowired
    CustomerInfoService customerInfoService;


    @Autowired
    CustomerGpsService customerGpsService;

    @Resource
    RestTemplate restTemplate;






    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/upload")
    @Transactional
    public ResponseResult upload(@RequestParam("file") MultipartFile multipartFile) {
//        try {
            Map<String,Object> map = new HashMap<>(16);
            //解析excel文件
            List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
            //打印信息
            for (int i = 0;i<row.size();i++){
                List<String> cell = row.get(i);


                String SAP_CODE =cell.get(0);
                String POI_NAME =cell.get(1);
                String MOBILE =cell.get(2);
                String POI_TYPE =cell.get(3);
                String parent =cell.get(4);
                String warehouseName =cell.get(5); // 仓库名称
                String warehouseAddress =cell.get(6);  // 仓库地址

                CustomerInfo customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(SAP_CODE);
                if(customerInfoByCustCode==null){
                    CustomerInfo customerInfo = new CustomerInfo();
                    customerInfo.setCustCode(SAP_CODE);
                    customerInfo.setExtCode(SAP_CODE);
                    customerInfo.setCustType(POI_TYPE);
                    customerInfo.setState(1);
                    customerInfo.setCustName(POI_NAME);
                    customerInfo.setParentCode(parent);
                    boolean save = customerInfoService.save(customerInfo);
                    customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(SAP_CODE);
                    CustomerGps customerGps =new CustomerGps();

                    String forObject = restTemplate.getForObject("https://restapi.amap.com/v5/place/text?key=8aeb64cc1f63f98668ef31033a5fa8fc&keywords=" + warehouseAddress, String.class);
                    Map<String, Object> mapTypes = JSON.parseObject(forObject);
                    if(mapTypes.get("status").equals("1")){
                        JSONObject pois = ((JSONObject) mapTypes).getJSONArray("pois").getJSONObject(0);
                        log.info(pois.getString("location"));
                        customerGps.setGpsLat(pois.getString("location").split(",")[1]);
                        customerGps.setGpsLon(pois.getString("location").split(",")[0]);
                    }else{
                        customerGps.setGpsLat(null);
                        customerGps.setGpsLon(null);
                    }


                    customerGps.setCustId(customerInfoByCustCode.getId());
                    customerGps.setFactoryName(warehouseName);
                    customerGpsService.save(customerGps);



                    User user =new User();
                    user.setMobile(MOBILE);
                    user.setCode(UniqueCode.retIncrCode("user"));
                    user.setPassword(UserConstant.passWord);
                    user.setStatus(1);
                    user.setName(POI_NAME);
                    user.setSex(1);
                    user.setCustId(customerInfoByCustCode.getId());
                    user.setType(POI_TYPE);
                    boolean save1 = userService.save(user);
                    System.out.println();
                }

            }
            return ResponseResult.seccess();
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseResult.error();
//        }
    }


    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadGps")
    @Transactional
    public ResponseResult uploadGps(@RequestParam("file") MultipartFile multipartFile) {
        Map<String, Object> map = new HashMap<>(16);
        //解析excel文件
        List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
        //打印信息
        for (int i = 0; i < row.size(); i++) {
            List<String> cell = row.get(i);
            String warehouseAddress = cell.get(0);// 仓库地址
            String SAP_CODE = cell.get(1);
            String warehouseName = cell.get(2);//仓库名称
            String LonAndLat = cell.get(3);//经纬度
            CustomerGps customerGps = new CustomerGps();
            List<String> vc = Arrays.asList(LonAndLat.split(","));
            customerGps.setGpsLon(vc.get(0));
            customerGps.setGpsLat(vc.get(1));
            customerGps.setFactoryAddress(warehouseAddress);
            QueryWrapper gpsQueryWrapper = new QueryWrapper();
            gpsQueryWrapper.in("factory_name", warehouseName);
            customerGpsService.update(customerGps,gpsQueryWrapper);
        }
        return ResponseResult.seccess();
    }




    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadRelUser")
    @Transactional
    public ResponseResult uploadRelUser(@RequestParam("file") MultipartFile multipartFile) {
        Map<String, Object> map = new HashMap<>(16);
        //解析excel文件
        List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
        //打印信息
        for (int i = 0; i < row.size(); i++) {
            List<String> cell = row.get(i);
            String SAP_CODE = cell.get(0);//门店编码
            String POI_NAME = cell.get(1);//门店名称
            String MOBILE = cell.get(2);//手机号
            String POI_TYPE = cell.get(3);//类型
            String parent = cell.get(4);//所属经销商
            String address = cell.get(5);//详情地址
            String LonAndLat = cell.get(6);//经纬度
            //String rtm = cell.get(7);//rtm
            CustomerInfo customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(SAP_CODE);
            if (customerInfoByCustCode == null) {
                CustomerInfo customerInfo = new CustomerInfo();
                customerInfo.setCustCode(SAP_CODE);
                customerInfo.setExtCode(SAP_CODE);
                customerInfo.setCustType(POI_TYPE);
                customerInfo.setState(1);
                //customerInfo.setRtmPlant(rtm);
                customerInfo.setCustName(POI_NAME);
                customerInfo.setParentCode(parent);
                boolean save = customerInfoService.save(customerInfo);
                customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(SAP_CODE);
            }
            QueryWrapper userQueryWrapper = new QueryWrapper();
            userQueryWrapper.in("mobile", MOBILE);
            User userBean = this.userService.getOne(userQueryWrapper);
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
                this.userService.save(users);
            }
            QueryWrapper gpsQueryWrapper = new QueryWrapper();
            gpsQueryWrapper.in("factory_address", address);
            gpsQueryWrapper.in("factory_name", POI_NAME);
            CustomerGps one = customerGpsService.getOne(gpsQueryWrapper);
            if(Objects.isNull(one)){
                CustomerGps customerGps = new CustomerGps();
                List<String> vc = Arrays.asList(LonAndLat.split(","));
                customerGps.setGpsLon(vc.get(0));
                customerGps.setGpsLat(vc.get(1));
                customerGps.setCustId(customerInfoByCustCode.getId());
                customerGps.setFactoryName(POI_NAME);
                customerGps.setFactoryAddress(address);
                customerGpsService.save(customerGps);
            }
        }
        return ResponseResult.seccess();
    }


    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadCdcUser")
    @Transactional
    public ResponseResult uploadCdcUser(@RequestParam("file") MultipartFile multipartFile) {
        Map<String, Object> map = new HashMap<>(16);
        //解析excel文件
        List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
        //打印信息
        for (int i = 0; i < row.size(); i++) {
            List<String> cell = row.get(i);
            String SAP_CODE = cell.get(0);//门店编码
            String POI_NAME = cell.get(1);//门店名称
            String MOBILE = cell.get(2);//手机号
            String POI_TYPE = cell.get(3);//类型
            String address = cell.get(4);//详情地址
            String LonAndLat = cell.get(5);//经纬度
            CustomerInfo customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(SAP_CODE);
            if (customerInfoByCustCode == null) {
                CustomerInfo customerInfo = new CustomerInfo();
                customerInfo.setCustCode(SAP_CODE);
                customerInfo.setExtCode(SAP_CODE);
                customerInfo.setCustType(POI_TYPE);
                customerInfo.setState(1);
                customerInfo.setRtmPlant(SAP_CODE);
                customerInfo.setCustName(POI_NAME);
                boolean save = customerInfoService.save(customerInfo);
                customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(SAP_CODE);
            }
//            QueryWrapper userQueryWrapper = new QueryWrapper();
//            userQueryWrapper.in("mobile", MOBILE);
//            User userBean = this.userService.getOne(userQueryWrapper);
//            if(Objects.isNull(userBean)){
//                User users = new User();
//                users.setMobile(MOBILE);
//                users.setCode(UniqueCode.retIncrCode("user"));
//                users.setPassword(UserConstant.passWord);
//                users.setStatus(1);
//                users.setName(POI_NAME);
//                users.setSex(1);
//                users.setCustId(customerInfoByCustCode.getId());
//                users.setType(POI_TYPE);
//                this.userService.save(users);
//            }
//            QueryWrapper gpsQueryWrapper = new QueryWrapper();
//            gpsQueryWrapper.in("factory_address", address);
//            gpsQueryWrapper.in("factory_name", POI_NAME);
//            CustomerGps one = customerGpsService.getOne(gpsQueryWrapper);
//            if(Objects.isNull(one)){
//                CustomerGps customerGps = new CustomerGps();
//                List<String> vc = Arrays.asList(LonAndLat.split(","));
//                customerGps.setGpsLon(vc.get(0));
//                customerGps.setGpsLat(vc.get(1));
//                customerGps.setCustId(customerInfoByCustCode.getId());
//                customerGps.setFactoryName(POI_NAME);
//                customerGps.setFactoryAddress(address);
//                customerGpsService.save(customerGps);
//            }
        }
        return ResponseResult.seccess();
    }


    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadUserGps/v1")
    @Transactional
    public ResponseResult uploadUserGps(@RequestParam("file") MultipartFile multipartFile) {
        Map<String, Object> map = new HashMap<>(16);
        //地址有多条得
        List errorList= new ArrayList();
        //有效地址
        List yerList= new ArrayList();
        //解析excel文件
        List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
        //打印信息
        for (int i = 0; i < row.size(); i++) {
            List<String> cell = row.get(i);
            String SAP_CODE = cell.get(0);//门店编码
            String POI_NAME = cell.get(1);//门店名称
            String MOBILE = cell.get(2);//手机号
            String warehouseAddress = cell.get(3);//详情地址
            CustomerInfo customerInfoByCustCode = customerInfoService.getCustomerInfoByCustCode(SAP_CODE);
            if (!Objects.isNull(customerInfoByCustCode)) {
                QueryWrapper gpsQueryWrapper = new QueryWrapper();
                gpsQueryWrapper.in("factory_address", warehouseAddress);
                gpsQueryWrapper.in("factory_name", POI_NAME);
                CustomerGps one = customerGpsService.getOne(gpsQueryWrapper);
                CustomerGps customerGps = new CustomerGps();
                String forObject = restTemplate.getForObject("https://restapi.amap.com/v5/place/text?key=8aeb64cc1f63f98668ef31033a5fa8fc&keywords=" + warehouseAddress+POI_NAME, String.class);
                Map<String, Object> mapTypes = JSON.parseObject(forObject);
                Object count = mapTypes.get("count");
                int i1 = Integer.parseInt(count.toString());
                if(i1>=2||i1==0){
                    if(!errorList.contains(SAP_CODE)){
                        errorList.add(SAP_CODE);
                    }
                }else{
                    if(!yerList.contains(SAP_CODE)){
                        yerList.add(SAP_CODE);
                    }
                }
                if(Objects.isNull(one)){
                    if(mapTypes.get("status").equals("1")){
                        JSONObject pois = ((JSONObject) mapTypes).getJSONArray("pois").getJSONObject(0);
                        log.info(pois.getString("location"));
                        customerGps.setGpsLat(pois.getString("location").split(",")[1]);
                        customerGps.setGpsLon(pois.getString("location").split(",")[0]);
                    }else{
                        customerGps.setGpsLat(null);
                        customerGps.setGpsLon(null);
                    }
                    customerGps.setCustId(customerInfoByCustCode.getId());
                    customerGps.setFactoryName(POI_NAME);
                    customerGps.setFactoryAddress(warehouseAddress);
                    customerGpsService.save(customerGps);
                }else{
                    log.info("--------------------one------------------"+one);
                }
            }

        }
        log.info("--------------------errorList------------------"+errorList);
        log.info("--------------------errorListsize------------------"+errorList.size());
        log.info("--------------------errorList___------------------"+yerList);
        log.info("--------------------errorList_____size------------------"+yerList.size());
        return ResponseResult.seccess();
    }




    /**
     * @return
     * @Description 采集GPS信息
     * @Param file
     **/
    @PostMapping(value = "/collectionGps")
    @Transactional
    public void collectionGps(@RequestParam("file") MultipartFile multipartFile) {
        List<CollectionGpsExport> exportList = new ArrayList<>();
        //解析excel文件
        List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
        log.info("start  row :"+row.size());
        //打印信息
        for (int i = 0; i < row.size(); i++) {
            CollectionGpsExport collectionGpsExport = new CollectionGpsExport();
            List<String> cell = row.get(i);
            String warehouseAddress = cell.get(0);//详细地址
            collectionGpsExport.setAddress(warehouseAddress);
            String sapCode = cell.get(1);//sapCode
            collectionGpsExport.setCustCode(sapCode);
            String name = cell.get(2);//名称
            collectionGpsExport.setCustName(name);
            String phone = cell.get(3);//手机号
            collectionGpsExport.setMobile(phone);
            String forObject = restTemplate.getForObject("https://restapi.amap.com/v5/place/text?key=8aeb64cc1f63f98668ef31033a5fa8fc&keywords=" + warehouseAddress, String.class);
            Map<String, Object> mapTypes = JSON.parseObject(forObject);
            if(mapTypes.get("status").equals("1")){
                JSONArray pois1 = ((JSONObject) mapTypes).getJSONArray("pois");
                if(!pois1.isEmpty()){
                    JSONObject pois = pois1.getJSONObject(0);
                    collectionGpsExport.setLonAndLat(pois.getString("location"));
                }
            }
            exportList.add(collectionGpsExport);
        }
        log.info("emd  exportList :"+exportList.size());
        String fileName = "gps.xlsx";
        try {
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), CollectionGpsExport.class, exportList, fileName);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
