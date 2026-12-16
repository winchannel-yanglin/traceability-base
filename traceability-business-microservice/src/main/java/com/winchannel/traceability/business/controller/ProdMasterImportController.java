package com.winchannel.traceability.business.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.business.feign.EmailService;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.*;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.messages.dto.SendEmailDto;
import com.winchannel.traceability.commons.domain.traceability.model.*;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/910:20
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/prodMasterImport")
@Api(tags = "主数据导入接口")
public class ProdMasterImportController {


    @Resource
    TraceMdmProductService traceMdmProductService;

    @Resource
    TraceMdmQrCodeService traceMdmQrCodeService;

    @Resource
    TraceTransService traceTransService;


    @Resource
    TraceProdMaterialService traceProdMaterialService;

    @Resource
    TraceMdmSeriesService traceMdmSeriesService;

    @Resource
    TraceLablePatternService traceLablePatternService;

    @Resource
    TraceLableQrcodeService traceLableQrcodeService;

    @Resource
    FileSystemService fileSystemService;

    @Value("${qrMaterPath}")
    private String qrMaterPath;

    @Value("${qrBackPath}")
    private String qrBackPath;

    @Value("${BackPath}")
    private String BackPath;

    @Value("${qrLogPath}")
    private String qrLogPath;


    @Value("${spOutLogPath}")
    private String spOutLogPath;

    @Resource
    EmailService emailService;

    @Value("${emailToUser}")
    private String emailToUser;

    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadPro")
    public ResponseResult uploadPro(@RequestParam("file") MultipartFile multipartFile) {
        try {
            //解析excel文件
            List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
            //打印信息
            for (int i = 0;i<row.size();i++){
                List<String> cell = row.get(i);


                String prodCode =cell.get(0);
                String prodName =cell.get(1);

                TraceMdmProduct traceMdmProduct =new TraceMdmProduct();
                traceMdmProduct.setProdCode(prodCode);
                traceMdmProduct.setExtCode(prodCode);
                traceMdmProduct.setProdName(prodName);
                traceMdmProduct.setCreatedTime(new Date());
                traceMdmProductService.save(traceMdmProduct);

            }
            return ResponseResult.seccess();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("uploadPro error :{},{} ",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadQRCode")
    public ResponseResult uploadQRCode(@RequestParam("file") MultipartFile multipartFile) {
        try {
            //解析excel文件
            List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
            SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
            //打印信息
            for (int i = 0;i<row.size();i++){
                List<String> cell = row.get(i);


                String beadBarcode =cell.get(0);
                String qrCode =cell.get(1);
                String replacementQrCode =cell.get(2);
                String gyDoNumber =cell.get(3);
                String groupingQrCode =cell.get(4);
                String sapMaterialNumber =cell.get(5);
                String timestamp =cell.get(6);
                String timeZone =cell.get(7);

                Date date = HSSFDateUtil.getJavaDate(Double.parseDouble(timestamp));
                TraceMdmQrCode traceMdmQrCode = new TraceMdmQrCode();
                traceMdmQrCode.setBeadBarcode(beadBarcode);
                traceMdmQrCode.setQrCode(qrCode);
                traceMdmQrCode.setReplacementQrCode(qrCode);
                traceMdmQrCode.setGyDoNumber(groupingQrCode);
                traceMdmQrCode.setGroupingQrCode(gyDoNumber); // SP出库 根据外运单号入库，所以 groupingQrCode和gyDoNumber更换
                traceMdmQrCode.setSapMaterialNumber(sapMaterialNumber);
                traceMdmQrCode.setTimestamp(formatter.format(date));
                traceMdmQrCode.setTimeZone(timeZone);
//                traceMdmQrCode.setCompleteFlag(speGyTraceSyncTraceMaster.getCpltdflag());
                traceMdmQrCode.setCreatedTime(new Date());
                traceMdmQrCode.setUpdatedTime(new Date());
                traceMdmQrCode.setSource(Constant.SOURCE.CDC_RDC_LINK);
                traceMdmQrCode.setSkuCode(sapMaterialNumber);
                traceMdmQrCodeService.save(traceMdmQrCode);


//                TraceTrans traceTrans= new TraceTrans();
//                traceTrans.setQrCode(qrCode);
//                traceTrans.setBeadBarcode(beadBarcode);
//                traceTrans.setTransType("out");
//                traceTrans.setGyDoNumber(gyDoNumber);
//                traceTrans.setLinkType(4);
////                traceTrans.setOrderNo(retailerDto.getOrderNo());
////                traceTrans.setCreatedBy(user.getId().toString());
//                traceTrans.setCustType(Constant.USER_TYPE.USER_CDC);
//                traceTrans.setSapCustno("666666");
////                traceTrans.setCustName(user.getName());
//                traceTrans.setTimeZone(timeZone);
//                traceTrans.setSkuCode(sapMaterialNumber);
//                traceTrans.setTimeStamp(String.valueOf(new Date().getTime()));
////                traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
////                if(Constant.TRANSTYPE.OUT.equals(retailerDto.getTransType())){
////                    QueryWrapper<TraceTrans> traceQueryWrapper = new QueryWrapper<TraceTrans>();
////                    traceQueryWrapper.eq("qr_code",qrCode);
////                    traceQueryWrapper.eq("sap_custno",retailerDto.getCustCode());
////                    traceQueryWrapper.eq("cust_type",Constant.USER_TYPE.SUER_RETAILER);
////                    traceQueryWrapper.eq("trans_type",Constant.TRANSTYPE.IN);
////                    TraceTrans traceTransIn = traceTransMapper.selectOne(traceQueryWrapper);
////                    if(traceTransIn!=null){
////                        traceTrans.setOrderNo(traceTransIn.getOrderNo());
////                    }
////                }
//                traceTransService.save(traceTrans);

            }
            return ResponseResult.seccess();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("uploadQRCode error :{},{} ",e.getMessage(),e);
            return ResponseResult.error();
        }
    }



    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadTireCode")
    public ResponseResult uploadTireCode(@RequestParam("file") MultipartFile multipartFile) {
        try {
            //解析excel文件
            List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
            //打印信息
            for (int i = 0;i<row.size();i++){
                List<String> cell = row.get(i);


                String beadBarcode =cell.get(0);
                String qrCode =cell.get(1);
                TraceProdMaterial traceProdMaterial= new TraceProdMaterial();
                traceProdMaterial.setTireSerialNo(beadBarcode);
                traceProdMaterial.setMaterialNo(qrCode);
                traceProdMaterialService.save(traceProdMaterial);

            }
            return ResponseResult.seccess();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("uploadTireCode error :{},{} ",e.getMessage(),e);
            return ResponseResult.error();
        }
    }



    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadProd")
    public ResponseResult uploadProd(@RequestParam("file") MultipartFile multipartFile) {
        try {
            //解析excel文件
            List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
            //打印信息
            for (int i = 0;i<row.size();i++){
                List<String> cell = row.get(i);


                String sku =cell.get(0);
                String series =cell.get(1);
                QueryWrapper<TraceMdmProduct> prodQueryWrapper = new QueryWrapper();
                prodQueryWrapper.eq("prod_code",sku);
                TraceMdmProduct prodOne = traceMdmProductService.getOne(prodQueryWrapper);
                if(prodOne!=null){
                    prodOne.setProdSeries(series);
                    traceMdmProductService.saveOrUpdate(prodOne);
                }
            }
            return ResponseResult.seccess();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("uploadProd error :{},{} ",e.getMessage(),e);
            return ResponseResult.error();
        }
    }



    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/uploadProdSeries")
    public ResponseResult uploadProdSeries(@RequestParam("file") MultipartFile multipartFile) {
        try {
            //解析excel文件
            List<ArrayList<String>> row = ExcelUtils.analysis(multipartFile);
            //打印信息
            for (int i = 0;i<row.size();i++){
                List<String> cell = row.get(i);


                String seriesCode =cell.get(0);
                String seriesUrl =cell.get(1);
                TraceMdmSeries traceMdmSeries= new TraceMdmSeries();
                traceMdmSeries.setSeriesUrl(seriesUrl);
                traceMdmSeries.setSeriesCode(seriesCode);
                traceMdmSeriesService.save(traceMdmSeries);
            }
            return ResponseResult.seccess();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("uploadProdSeries error :{},{} ",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    @PostMapping(value = "/importTraceLablePatternByCSV")
    public ResponseResult<List<TraceLablePattern>> importTraceLablePatternByCSV(@RequestParam("file") MultipartFile multipartFile) throws IOException {
        //上传内容不能为空
        if (multipartFile.isEmpty()) {
            return ResponseResult.error("file can not be empty");
        }
        byte[] bate =multipartFile.getBytes();
        List<Map<String,Object>> list= CSVUtils.getPattResource(bate);
        List<TraceLablePattern> traceLablePatternList = traceLablePatternService.saveTraceLablePatternByCSV(list);
        return ResponseResult.seccess(traceLablePatternList);
    }

    @PostMapping(value = "/importTraceLableQrcodeByCSV")
    public ResponseResult<List<TraceLableQrcode>> importTraceLableQrcodeByCSV(@RequestParam("file") MultipartFile multipartFile) throws IOException {
        //上传内容不能为空
        if (multipartFile.isEmpty()) {
            return ResponseResult.error("file can not be empty");
        }
        byte[] bate =multipartFile.getBytes();
        List<Map<String,Object>> list= CSVUtils.getQrCodeResource(bate);
        List<TraceLableQrcode> traceLableQrcodeList = traceLableQrcodeService.saveTraceLableQrcodeByCSV(list);
        return ResponseResult.seccess(traceLableQrcodeList);
    }

    @PostMapping(value = "/syncProdMaterialBySftp")
    public ResponseResult<List<TraceProdMaterial>> syncProdMaterialBySftp() throws Exception {
        ResponseResult<List<TraceProdMaterial>> result = new ResponseResult<>();
        List<TraceProdMaterial> traceProdMaterialList = new ArrayList<>();
        SendEmailDto sendEmailDto = new SendEmailDto();
        sendEmailDto.setMessageToUser(emailToUser);
        sendEmailDto.setMessageTitle(Constant.MATERTITLE);
        sendEmailDto.setMessageContent(Constant.MATERTITLE);
        String qrMaterPath = getQrMaterPath();
        List<File> fileList = fileSystemService.downloadSinotransFileList(qrMaterPath, ".csv", false);

        List<File> uploadList= new ArrayList<File>();
        List<String> delList= new ArrayList<String>();
        if (fileList!=null&&fileList.size()>0){
            for (File file : fileList) {
                String fileName = file.getName();
                String[] s = fileName.split("_");
                String fileSize = fileName.substring(0,fileName.lastIndexOf(".")).split("_")[s.length-1];
                MultipartFile multipartFile = FileUtil.fileToMultipartFile(file);
                //上传内容不能为空
                if (multipartFile.isEmpty()) {
                    return ResponseResult.error("file can not be empty");
                }
                byte[] bate =multipartFile.getBytes();
                List<Map<String, Object>> list = CSVUtils.getMaterResource(bate);
                int size = list.size();
                if (size == Integer.parseInt(fileSize)){
                    traceProdMaterialList = traceProdMaterialService.syncProdMaterialBySftp(list,fileName);
                    result.setData(traceProdMaterialList);
                    String name = fileName.substring(0,fileName.lastIndexOf("."))+".txt";
                    String txtPath = (getUploadPath()+name).trim();
                    File txtFile = FileConverterUtils.csvConversionToTxt(file, txtPath, "GB2312");
//                    fileSystemService.uploadSinotransFile((getqrBackPath()+name).trim(),txtFile);
                    log.info("dan ge file test  success{}", txtFile.getPath());
                    uploadList.add(txtFile);
//                    fileSystemService.deleteSinotransFile(qrMaterPath+fileName);
                    delList.add(qrMaterPath+fileName);
                    log.info(txtFile.getPath()+ "====="+txtFile.getName());
                    txtFile.delete();
                }else {
                    traceProdMaterialList = traceProdMaterialService.syncProdMaterialBySftp(list,fileName);

                    String name = fileName.substring(0,fileName.lastIndexOf("."))+".txt";
                    String txtPath = (getUploadPath()+name).trim();
                    File txtFile = FileConverterUtils.csvConversionToTxt(file, txtPath, "GB2312");
                    log.info("dan ge file test  success{}", txtFile.getPath());
                    uploadList.add(txtFile);
                    delList.add(qrMaterPath+fileName);
                    log.info(txtFile.getPath()+ "====="+txtFile.getName());
                    txtFile.delete();

                    result.setData((traceProdMaterialList));
                    emailService.sendEmailMessages(sendEmailDto);
                }
                fileSystemService.uploadSinotransFileList(getBackPath(),uploadList);
                fileSystemService.deleteSinotransFileList(delList);
            }
        }
        return result;
    }


    @PostMapping(value = "/uploadLogFile")
    public ResponseResult uploadLogFile(@RequestParam("file") MultipartFile multipartFile) throws Exception {
            File file = FileUtil.multipartFileToFile(multipartFile);
            String name = file.getName();
            User user = UserUtil.getUserData().getUser();
            String userName;
            if(user != null){
                userName = user.getName();
            }else {
                userName ="AAAAA";
            }
            ExecutorService executor = Executors.newCachedThreadPool();
            executor.submit(() -> fileSystemService.uploadFile((getLogPath(userName)+name).trim(), file));
            return ResponseResult.seccess();
    }

    public static void main(String[] args) {
        String fileName = "IMPORTSN_20210917153258_420.csv";
        String[] s = fileName.split("_");
        String fileSize = fileName.substring(0,fileName.lastIndexOf(".")).split("_")[s.length-1];
        System.out.println(fileSize);
    }



    public String getQrMaterPath(){
        Date date = new Date();
        SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM");
        String mf = sf.format(date);
        String pathName = qrMaterPath  ;
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }

    public String getLogPath(String userName) throws JsonProcessingException {
        Date date = new Date();
        SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM");
        String mf = sf.format(date);
        String pathName = qrLogPath + "/"+ mf + "/" + userName + "/";
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }




    /**
     * 创建上传文件夹
     * @param
     * @return
     */
    public String getUploadPath() {
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String monthFolder= sdf.format(date).substring(0,7);
        String filepath =   "dataSync" + File.separator+ monthFolder+ File.separator;
        File f = new File(filepath);// 此目录的文件对象
        if (!f.exists()) {
            log.info("getUploadPath mkdirs");
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return filepath;
    }

    public String getqrBackPath(){
        Date date = new Date();
        SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM");
        String mf = sf.format(date);
        String pathName = "/"+qrBackPath  ;
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }

    public String getBackPath(){
        //TODO 文件备份目录调整
        String nowDate = DateUtil.formatDate(new Date(), "yyyy-MM");
        String pathName = BackPath + nowDate + "/";
        log.info("==####syncProdMaterialBySftp，文件备份目录，pathName:{}",pathName);
//        String pathName = BackPath;
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }


    @PostMapping(value = "/traceMdmOperationRecordLogFile")
    public ResponseResult traceMdmOperationRecordLogFile(@RequestParam("file") MultipartFile multipartFile) throws Exception {
        File file = FileUtil.multipartFileToFile(multipartFile);
        String name = file.getName();
        List<String> nameList = Arrays.asList(name.split("_"));
        String userName = nameList.get(2);
        ExecutorService executor = Executors.newCachedThreadPool();
        executor.submit(() -> fileSystemService.uploadFile((getTraceMdmOperationRecordLogPath()+name).trim(), file));
        return ResponseResult.seccess();
    }



    public String getTraceMdmOperationRecordLogPath() throws JsonProcessingException {
        String pathName = spOutLogPath + "/";
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }
}
