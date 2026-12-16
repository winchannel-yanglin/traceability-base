package com.winchannel.traceability.business.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.business.feign.FileService;
import com.winchannel.traceability.business.mapper.TransDataStatisticsMapper;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.service.impl.XmlParserHandler;
import com.winchannel.traceability.business.util.CSVUtils;
import com.winchannel.traceability.business.util.HttpClientUtils;
import com.winchannel.traceability.business.util.JsonUtil;
import com.winchannel.traceability.business.util.LocationUtils;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.file.dto.UploadFileBatchDto;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sun.misc.BASE64Decoder;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @Auther: 你的名字
 * @Date: 2021/06/02/10:32
 * @Description:
 */
@RestController
@Slf4j
@RequestMapping(value = "api/traceability/mdmSync")
@Api(tags = "trace_mdm_sync")
public class TraceMdmSyncController {
    @Autowired
    private XmlParserHandler xmlParserHandler;
    @Value("${MdmSync.UserName}")
    private String auth_username;
    @Value("${MdmSync.Password}")
    private String auth_pass;
    @Value("${qrPath}")
    private String qrPath;

    @Resource
    private TransDataStatisticsService transDataStatisticsService;

    private static Map<String,String> entityTypeMap = new HashMap<>();
    @Resource
    private FileService fileService;

    @Autowired
    TraceMdmQrCodeService traceMdmQrCodeService;
    @Autowired
    TraceMdmQrCodeVerService traceMdmQrCodeVerService;
    @Autowired
    TraceMdmQrCodeHashService traceMdmQrCodeHashService;
    @Autowired
    TraceProdMaterialService traceProdMaterialService;
    @Autowired
    TraceTransService traceTransService;

    @Autowired
    FileSystemService fileSystemService;

    @Resource
    TransDataStatisticsMapper transDataStatisticsMapper;

    @Autowired
    TraceRtmOrderTimeRecordService  traceRtmOrderTimeRecordService;

    @Autowired
    TraceMdmOperationRecordService traceMdmOperationRecordService;

    @Autowired
    TraceLableQrcodeService traceLableQrcodeService;

    @Autowired
    TraceLablePatternService traceLablePatternService;

    @Autowired
    UniqueDataCleanupService uniqueDataCleanupService;

    @Autowired
    RtmOrderMasterDataService  rtmOrderMasterDataService ;

    @Autowired
    private IRtmOrderTmMasterDataService iRtmOrderTmMasterDataService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Value("${httpClient.url}")
    public String httpClientUrl;

    static {
        entityTypeMap.put("tracemaster","traceMaster");
        entityTypeMap.put("qrcodever","qrCodeVer");
        entityTypeMap.put("qrcoderec","qrCodeRec");
    }

    /**
     * 对外接口，接收推送数据
     * @param  xmlFile
     * @param  entityType
     * @return
     */
    @PostMapping(value = "/syncDataBack/{entityType}")
    @ApiOperation(value = "数据同步Back" , notes = "数据同步Back" , produces = "multipart/form-data")
    public ResponseResult syncDataBack(@RequestParam(value = "xmlFile",required = true) MultipartFile xmlFile , @PathVariable("entityType") String entityType, HttpServletRequest request, HttpServletResponse response) {
        try {
            if (xmlFile != null) {
                log.info("------### xmlFile is ok");
                ResponseResult result = receiveData(entityType, xmlFile);
                return result;
            } else {
                if (!checkHeaderAuth(request, response)) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setHeader("Cache-Control", "no-store");
                    response.setDateHeader("Expires", 0);
                    response.setHeader("WWW-authenticate", "Basic Realm=\"Winchannel\"");
                } else {
                    ResponseResult result = receiveData(entityType, xmlFile);
                    return result;
                }
                log.info("------### xmlFile is null");
                return ResponseResult.error();
            }
        }catch (Exception e) {
            log.info("------### exception:" + e.getMessage());
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @PostMapping(value = "/sync")
    @ApiOperation(value = "数据同步到主表" ,notes = "数据同步到主表")
    public ResponseResult sync(){
        ExecutorService fixedThreadPool = null;
        try{
            fixedThreadPool = Executors.newFixedThreadPool(1);
            fixedThreadPool.execute(new Runnable() {
                @Override
                public void run() {
                    traceMdmQrCodeService.querySyncDataDateDiff(Constant.DATEDIFFTYPE.DATEDIFFTYPEONE);
                    traceMdmQrCodeService.syncMdmData();
                    traceMdmQrCodeVerService.syncVerDate();
                    traceMdmQrCodeHashService.syncRecData();
                }
            });
        }catch (Exception e){
            e.printStackTrace();
            log.info("------### 数据同步到主表 exception:" + e.getMessage());
        }finally {
            fixedThreadPool.shutdown();
        }
//        try {
//
//            return new ResponseResult(null);
//        }catch (Exception e){
//            log.info(e.getMessage());
//            return ResponseResult.error();
//        }
        return null;
    }


    @PostMapping(value = "/querySyncDataDateDiff")
    @ApiOperation(value = "MASTER同步qrCode表重复数据修复" ,notes = "MASTER同步qrCode表重复数据修复")
    public ResponseResult querySyncDataDateDiff(){
        traceMdmQrCodeService.querySyncDataDateDiff(Constant.DATEDIFFTYPE.DATEDIFFTYPETWE);
        traceMdmQrCodeService.syncMdmData();
        return ResponseResult.seccess();
    }



    /**
     * 对外接口，接收推送数据
     * @param  xmlInp
     * @param  entityType
     * @return
     */
    @PostMapping(value = "/syncData/{entityType}")
    @ApiOperation(value = "数据同步" , notes = "数据同步" , produces = "multipart/form-data")
    public ResponseResult syncData(InputStream xmlInp, @PathVariable("entityType") String entityType, HttpServletRequest request, HttpServletResponse response) {
        try {
            MultipartFile xmlFile = null;
            if (xmlInp != null) {
                log.info("------### xmlFile is ok");
                xmlFile = new MockMultipartFile(entityType+".xml",entityType+".xml", MediaType.MULTIPART_FORM_DATA_VALUE, xmlInp);
                log.info(xmlFile == null?"true":"false");

                ResponseResult result = receiveData(entityType, xmlFile);
                return result;
            } else {
                if (!checkHeaderAuth(request, response)) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setHeader("Cache-Control", "no-store");
                    response.setDateHeader("Expires", 0);
                    response.setHeader("WWW-authenticate", "Basic Realm=\"Winchannel\"");
                } else {
                    xmlFile = new MockMultipartFile(entityType+".xml",entityType+".xml", MediaType.MULTIPART_FORM_DATA_VALUE, xmlInp);
                    ResponseResult result = receiveData(entityType, xmlFile);
                    return result;
                }
                log.info("------### xmlFile is null");
                return ResponseResult.error();
            }
        }catch (Exception e) {
            log.info("------### exception:" + e.getMessage());
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @PostMapping(value = "/syncSftpData/{entityType}")
    @ApiOperation(value = "Sftp数据同步" , notes = "Sftp数据同步" , produces = "multipart/form-data")
    public ResponseResult syncSftpData(@PathVariable("entityType") String entityType, HttpServletRequest request, HttpServletResponse response) {
        log.info("==####Sftp数据同步,entityType:{}",entityType);
        try {
            Date date=new Date();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.DAY_OF_MONTH, -1);  // 在当前日基础上-1
            SimpleDateFormat format=new SimpleDateFormat("yyyyMMdd");
            String mf = format.format(calendar.getTime());
            String filename = "CHN_ZSDT_QRCODE_RECORD"+"_"+mf+".xml";
            String newfullpath = (getRecPath() + filename).trim();
            log.info("newfullpath"+newfullpath);
            log.info("------### filename is ok");
//            UploadFileDto uploadFileDto = new UploadFileDto();
//            uploadFileDto.setFilePath(newfullpath);
//            ResponseResult responseResult = fileService.downloadFile(uploadFileDto);
//            String filePath = (String) responseResult.getData();
            File file = fileSystemService.downloadFile(newfullpath);
//            File file = new File(filePath);
            InputStream fileInputStream = new FileInputStream(file);
//            MultipartFile xmlFile = new MockMultipartFile(filename,filename, MediaType.MULTIPART_FORM_DATA_VALUE, fileInputStream);
            if (file.exists()){
                file.delete();
            }
            if (fileInputStream != null) {
                ResponseResult result = receiveDataNew(entityType, fileInputStream, filename);
                return result;
            } else {
                if (!checkHeaderAuth(request, response)) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setHeader("Cache-Control", "no-store");
                    response.setDateHeader("Expires", 0);
                    response.setHeader("WWW-authenticate", "Basic Realm=\"Winchannel\"");
                } else {
                    ResponseResult result = receiveDataNew(entityType, fileInputStream, filename);
                    return result;
                }
                log.info("------### xmlFile is null");
                return ResponseResult.error();
            }
        }catch (Exception e) {
            log.info("------### exception:" + e.getMessage());
            e.printStackTrace();
            return ResponseResult.error();
        }
    }




    @PostMapping(value = "/syncSftpDataByName")
    @ApiOperation(value = "Sftp数据同步" , notes = "Sftp数据同步" , produces = "multipart/form-data")
    public ResponseResult syncSftpDataByName(@RequestParam("entityType") String entityType,@RequestParam("fileName") String name, HttpServletRequest request, HttpServletResponse response) {
        try {
            Date date=new Date();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.DAY_OF_MONTH, -1);  // 在当前日基础上-1
            SimpleDateFormat format=new SimpleDateFormat("yyyyMMdd");
            String mf = format.format(calendar.getTime());
            String filename = "CHN_ZSDT_QRCODE_RECORD"+"_"+mf+".xml";
            if(org.apache.commons.lang3.StringUtils.isNotBlank(name)){
                filename = name+".xml";
            }
            String newfullpath = (getRecPath() + filename).trim();
            log.info("newfullpath"+newfullpath);
            log.info("------### filename is ok");
//            UploadFileDto uploadFileDto = new UploadFileDto();
//            uploadFileDto.setFilePath(newfullpath);
//            ResponseResult responseResult = fileService.downloadFile(uploadFileDto);
//            String filePath = (String) responseResult.getData();
            File file = fileSystemService.downloadFile(newfullpath);
//            File file = new File(filePath);
            InputStream fileInputStream = new FileInputStream(file);
//            MultipartFile xmlFile = new MockMultipartFile(filename,filename, MediaType.MULTIPART_FORM_DATA_VALUE, fileInputStream);
            if (file.exists()){
                file.delete();
            }
            if (fileInputStream != null) {
                ResponseResult result = receiveDataNew(entityType, fileInputStream, filename);
                return result;
            } else {
                if (!checkHeaderAuth(request, response)) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setHeader("Cache-Control", "no-store");
                    response.setDateHeader("Expires", 0);
                    response.setHeader("WWW-authenticate", "Basic Realm=\"Winchannel\"");
                } else {
                    ResponseResult result = receiveDataNew(entityType, fileInputStream, filename);
                    return result;
                }
                log.info("------### xmlFile is null");
                return ResponseResult.error();
            }
        }catch (Exception e) {
            log.info("------### exception:" + e.getMessage());
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

//    public ResponseResult receiveSftpData(String entityType,String filename){
//        ResponseResult result = new ResponseResult();
//        try{
//            if (StringUtils.isNotBlank(entityType)){
//                if (null == entityTypeMap.get(entityType.toLowerCase())){
//                    result = ResponseResult.error();
//                }
//                log.info("------### write data file success entityType:" + entityType + "|" + filename);
//
//                String filePath = "" + filename;
//
//
//                ExecutorService fixedThreadPool = Executors.newFixedThreadPool(1);
//
//                fixedThreadPool.execute(new Runnable() {
//                    @Override
//                    public void run() {
//                        xmlParserHandler.parserdata(entityType, filePath);
//                    }
//                });
//                result = ResponseResult.seccess();
//            }else {
//                result = new ResponseResult("parameter entityType is empty.");
//            }
//        }catch (Exception e){
//            e.printStackTrace();
//            log.info(e.getMessage());
//            result = ResponseResult.error();
//        }
//        return result;
//    }


    public ResponseResult receiveDataNew(String entityType,InputStream inputStream,String fileSourceName){
        ResponseResult result = new ResponseResult();
        try{
            if (StringUtils.isNotBlank(entityType)){
                if (null == entityTypeMap.get(entityType.toLowerCase())){
                    result = ResponseResult.error();
                }
                //输出文件存储路径、文件名
                Date date = new Date();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String monthFolder= sdf.format(date);
                String filename = entityTypeMap.get(entityType.toLowerCase())  + monthFolder + "_" + UUID.randomUUID() + ".xml";
                String newfullpath = (getUploadPath() + filename).trim();
                //输出文件流
                OutputStream bos = null;// 用于存储待上传文件的输出流
                bos = new FileOutputStream(newfullpath);
                write(inputStream,bos);
                xmlParserHandler.parserdata(entityType, newfullpath,fileSourceName);
                File file = new File(newfullpath);
                if (file.exists()){
                    file.delete();
                }
                result = ResponseResult.seccess();
            }else {
                result = new ResponseResult("parameter entityType is empty.");
            }
        }catch (Exception e){
            e.printStackTrace();
            log.info(e.getMessage());
            result = ResponseResult.error();
        }
        return result;
    }


    public ResponseResult receiveData(String entityType,MultipartFile xmlFile ){
        ResponseResult result = new ResponseResult();
        try{
            if (StringUtils.isNotBlank(entityType)){
                if (null == entityTypeMap.get(entityType.toLowerCase())){
                    result = ResponseResult.error();
                }
                //输出文件存储路径、文件名
                Date date = new Date();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String monthFolder= sdf.format(date);
                String filename = entityTypeMap.get(entityType.toLowerCase())  + monthFolder + "_" + UUID.randomUUID() + ".xml";
                String newfullpath = (getUploadPath() + filename).trim();
                //输出文件流
                OutputStream bos = null;// 用于存储待上传文件的输出流
                bos = new FileOutputStream(newfullpath);
                InputStream inputStream = xmlFile.getInputStream();
                write(inputStream,bos);
                log.info("------### write data file success entityType:" + entityType + "|" + newfullpath);

                xmlParserHandler.parserdata(entityType, newfullpath,"");
                File file = new File(newfullpath);
                if (file.exists()){
                    file.delete();
                }
                result = ResponseResult.seccess();
            }else {
                result = new ResponseResult("parameter entityType is empty.");
            }
        }catch (Exception e){
            e.printStackTrace();
            log.info(e.getMessage());
            result = ResponseResult.error();
        }
        return result;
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
        String uploadpath = null;
        String hxdWebRoot = this.getClass().getResource("/").getPath();
        int lastsepindex = hxdWebRoot.lastIndexOf("/");
        if(lastsepindex==(hxdWebRoot.length()-1))
        {
            uploadpath = hxdWebRoot.substring(0,lastsepindex);//去掉最右边的目录分隔符
            lastsepindex = uploadpath.lastIndexOf("/");//继续寻找最后一个目录分隔符
        }
        uploadpath = uploadpath.substring(0,lastsepindex);
        String filepath =   "dataSync" + File.separator+ monthFolder+ File.separator;
        File f = new File(filepath);// 此目录的文件对象
        if (!f.exists()) {
            log.info("getUploadPath mkdirs");
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return filepath;
    }

    public String getRecPath(){
        Date date = new Date();
        SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM");
        String mf = sf.format(date);
        String pathName = "/"+qrPath  ;
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }



    public static long write(InputStream is, OutputStream os) throws IOException
    {
        int read =0;
        long total = 0;
        byte[] buff = new byte[1024 * 8];
        while( read !=-1 )
        {
            read = is.read(buff, 0, buff.length);
            if( read > 0 )
            {
                os.write(buff, 0, read);
                os.flush();
                total += read;
            }
        }
        return total;
    }

//    public static void main(String[] args) throws IOException {
////        File file = new File("D:\\ddd\\datasync\\ZLAR_QRCODE_VER.xml");
////        System.out.println(file.getAbsolutePath());
////        System.out.println(file.getCanonicalPath());
////        System.out.println(file.getName());
////        System.out.println(file.getParent());
////        System.out.println(file.getPath());
////        System.out.println(file.getFreeSpace());
////        System.out.println(file.getAbsoluteFile().lastModified());
////        System.out.println(file.getTotalSpace());
////        System.out.println(file.getUsableSpace());
////
//        TraceMdmSyncController traceMdmSyncController = new TraceMdmSyncController();
//        String uploadPath = traceMdmSyncController.getUploadPath();
//        System.out.println(uploadPath);
//    }

    /**
     * Authorization
     * @param request
     * @param response
     * @return
     * @throws IOException
     */
    private boolean checkHeaderAuth(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String auth = request.getHeader("Authorization");
        log.info("------### auth encoded in base64 is " + getFromBASE64(auth));
        if ((auth != null) && (auth.length() > 6)) {
            auth = auth.substring(6, auth.length());

            String decodedAuth = getFromBASE64(auth);
            log.info("------### auth decoded from base64 is " + decodedAuth);
            String authInfo[] = decodedAuth.split(":");
            if(authInfo.length == 2) {
                String userName= authInfo[0];
                String pass= authInfo[1];
                // log.info("------### checkHeaderAuth userName:" + userName + " pass:" + pass);
                if(userName.equals(auth_username) && pass.equals(auth_pass)){
                    request.getSession().setAttribute("auth", decodedAuth);
                    return true;
                }
            }
        }
        return false;
    }


    private String getFromBASE64(String s) {
        if (s == null)
            return null;
        BASE64Decoder decoder = new BASE64Decoder();
        try {
            byte[] b = decoder.decodeBuffer(s);
            return new String(b);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * @return
     * @Description 上传CSV
     * @Param file
     **/
    @PostMapping(value = "/upload")
    public ResponseResult upload(@RequestParam("file") MultipartFile multipartFile) {
        try {
            //上传内容不能为空
            if (multipartFile.isEmpty()) {
                return ResponseResult.error("file can not be empty");
            }
            byte[] bate =multipartFile.getBytes();
            List<Map<String,Object>> list=CSVUtils.getResource(bate);
            ResponseResult responseResult = traceProdMaterialService.saveTraceProdMaterialForCSV(list);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @PostMapping(value = "/syncTraceProd")
    public ResponseResult syncTraceProd(@RequestBody UploadFileBatchDto uploadFileBatchDto){
        try {
            traceProdMaterialService.sysnProdMaterialFile(uploadFileBatchDto);
            return ResponseResult.seccess();
        }catch (Exception e){
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @PostMapping(value = "/traceSyncSap")
    public ResponseResult traceSyncSap(){
        try {
            traceTransService.traceSyncLinkToSap();
            traceTransService.traceSyncToSap();
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @PostMapping(value = "/traceSyncSftp")
    public ResponseResult traceSyncSftp(){
        try {
            traceTransService.traceSyncToSftp();
            traceTransService.traceSyncLinkToSftp();
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    @PostMapping(value = "/insertDataByDate")
    public ResponseResult insertDataByDate(){
        try {
            transDataStatisticsService.insertData();
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @PostMapping(value = "/insertByTime")
    public ResponseResult insertByTime(){
        try {
            transDataStatisticsService.insertByTime();
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }
//    /**
//     * @throws
//     * @Description: 预警主数据是否缺失触并发邮件触发接口
//     * @author ljs
//     * @date 2021/10/13
//     */
//    @PostMapping(value = "/alertQueryTraceMdmQrCode")
//    @ApiOperation(value = "预警主数据是否缺失触并发邮件触发接口", notes = "预警主数据是否缺失触并发邮件触发接口", produces = "application/json")
//    public ResponseResult alertQueryTraceMdmQrCode() {
//        try {
//            return traceMdmQrCodeService.alertQueryTraceMdmQrCode();
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseResult.error();
//        }
//    }

    @ApiOperation(value = "测试同步接口", notes = "测试同步接口", produces = "application/json")
    @PostMapping(value = "/testSFTP")
    public ResponseResult testSFTP(){
        try {
            traceMdmQrCodeService.traceMasterSftp();
            traceMdmQrCodeService.syncTraceMdmQrCodeVe();
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("测试异常：，{}",e);
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "当天数据同步数量邮件推送", notes = "当天数据同步数量邮件推送", produces = "application/json")
    @PostMapping(value = "/syncDataNumEmail")
    public ResponseResult syncDataNumEmail(){
        try {
            traceMdmQrCodeService.syncDataNumEmail();
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "测试同步接口", notes = "测试同步接口", produces = "application/json")
    @PostMapping(value = "/test")
    public ResponseResult test(@RequestParam("file") MultipartFile multipartFile){
        try {
            traceProdMaterialService.testFile(multipartFile);
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @ApiOperation(value="添加RTM订单时间记录", notes="添加RTM订单时间记录",produces = "application/json")
    @PostMapping(value = "/addOrderTimeRecord/{callType}")
    public ResponseResult addOrderTimeRecord(@PathVariable String callType){
        try {
            return traceRtmOrderTimeRecordService.addOrderTimeRecord(callType);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @throws
     * @Description: 服务商扫码出库过程记录统计
     * @author ljs
     * @date 2021/5/25
     */
    @PostMapping(value = "/addTraceMdmOperationRecord")
    @ApiOperation(value = "服务商扫码出库过程记录统计添加", notes = "服务商扫码出库过程记录统计添加", produces = "application/json")
    public ResponseResult addTraceMdmOperationRecord() {
        try {
            traceMdmOperationRecordService.sysnTraceMdmOperationRecordFile();
            return ResponseResult.seccess();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "loadLableQrcode同步数据", notes = "loadLableQrcode同步数据", produces = "application/json")
    @PostMapping(value = "/downloadLableQrcodeSftp")
    public ResponseResult downloadLableQrcodeSftp(){
        try {
            traceLableQrcodeService.downloadSftp();
            return new ResponseResult(null);
        } catch (Exception e) {
            log.error("==####downloadLableQrcodeSftp同步数据，msg:{}，e：{}",e.getMessage(),e);
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "loadLableQrcode同步数据", notes = "loadLableQrcode同步数据", produces = "application/json")
    @PostMapping(value = "/downloadLablePatternSftp")
    public ResponseResult downloadLablePatternSftp(){
        try {
            traceLablePatternService.downloadSftp();
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("==####downloadLablePatternSftp同步数据，msg:{}，e：{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "手动触发唯一键重复数据清理", notes = "对应定时任务 uniqueDataCleanupTask（每天4点）", produces = "application/json")
    @PostMapping(value = "/uniqueDataCleanup")
    public ResponseResult uniqueDataCleanup() {
        try {
            Map<String, Object> result = uniqueDataCleanupService.cleanupAll();
            return new ResponseResult(result);
        } catch (Exception e) {
            log.error("==####uniqueDataCleanup error:{}", e.getMessage(), e);
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "RTM订单主数据同步接口", notes = "RTM订单主数据同步接口", produces = "application/json")
    @PostMapping(value = "/saveRtmOrderMasterData")
    public ResponseResult saveRtmOrderMasterData(@RequestBody SaveRtmOrderMasterDataDto saveRtmOrderMasterDataDto){
        log.info("==####RTM订单主数据同步,接口入参:{}",JsonUtil.toJSONString(saveRtmOrderMasterDataDto));
        try {
            return rtmOrderMasterDataService.saveRtmOrderMasterData(saveRtmOrderMasterDataDto);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("==####RTM订单主数据同步接口异常，msg:{}",e.getMessage());
            return ResponseResult.error();
        }
    }


    @ApiOperation(value = "RTM天猫整单待取消订单同步接口", notes = "RTM天猫整单待取消订单同步接口", produces = "application/json")
    @PostMapping(value = "/saveRtmOrderTmMasterData")
    public ResponseResult saveRtmOrderTmData(@RequestBody SaveRtmOrderMasterDataDto saveRtmOrderMasterDataDto){
        try {
            return iRtmOrderTmMasterDataService.saveRtmOrderTmData(saveRtmOrderMasterDataDto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @ApiOperation(value="21天取消天猫待取消订单", notes="21天取消天猫待取消订单",produces = "application/json")
    @PostMapping(value = "/delay24CancelTmOrderToCancel")
    public ResponseResult delay24CancelTmOrderToCancel(@Validated @RequestBody PcWaitingCancelOrderDto pcWaitingCancelOrderDto){
        try {
            long startTime  =System.currentTimeMillis();
            pcWaitingCancelOrderDto.setRequestSource("rtm");
            log.info("waitingCancelTmOrderToCancel start ： " + pcWaitingCancelOrderDto);
            ResponseResult responseResult = iRtmOrderTmMasterDataService.delay24CancelTmOrderToCancel(pcWaitingCancelOrderDto);
            log.info("waitingCancelTmOrderToCancel end ： " + (System.currentTimeMillis() - startTime) + " ms");
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    @ApiOperation(value="通过地址获取经纬度", notes="通过地址获取经纬度",produces = "application/json")
    @PostMapping(value = "/getGpsLonAndLan")
    public ResponseResult getGpsLonAndLan(@PathVariable(value = "address")String address){
        Map<String, String> map = LocationUtils.obtainGpsLatAndGpsLonByAddress(address);
        return ResponseResult.seccess(map);
    }
    @ApiOperation(value="检查rtm接口状态", notes="检查rtm接口状态（默认查询订单来源接口）",produces = "application/json")
    @GetMapping("/checkRtmInterfaceStatus")
    public ResponseResult checkRtmInterfaceStatus(@RequestBody TestCommonDto testCommonDto) throws Exception{
        JSONObject json = new JSONObject();
        json.put("orderNo", testCommonDto.getOrderNo());
        JSONObject jsonObject = null;
        log.info("通过订单号获取订单来源传入的参数为：{}", JSON.toJSONString(json));
        try {
            if(StringUtil.isEmpty(testCommonDto.getInterfaceUrl())){
                jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12684/v1/getOrderByorderNo", json.toString());
            }else{
                jsonObject = HttpClientUtils.doPost(httpClientUrl + testCommonDto.getInterfaceUrl(), testCommonDto.getParams());
            }
        } catch (Exception e) {
            log.error("调用微服务异常：{}",e);
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, "微服务调用异常");
        }
        log.info("通过订单号获取订单来源返回的结果为：{}",JSON.toJSONString(jsonObject));
        if (jsonObject.containsKey("data") && Objects.isNull(jsonObject.get("data"))) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2117);
        }
        // 发版
        /*JSONObject retData = jsonObject.getJSONObject("data");
        RtmOrderVO rtmOrderVO = JSONObject.parseObject(retData.toJSONString(), RtmOrderVO.class);*/
        return ResponseResult.seccess(jsonObject);
    }

    @Autowired
    private  TailInteractiveService tailInteractiveService;
    @GetMapping(value = "/testUpdateZWYOrderNo")
    public ResponseResult testUpdateZWYOrderNo(@RequestParam("orderNo")String orderNo, @RequestParam("status")String status ){
        tailInteractiveService.updateZWYOrderNo(orderNo,status);
            return ResponseResult.error();

    }

    @ApiOperation(value = "RTM同步订单状态及信息", notes = "RTM同步订单状态及信息", produces = "application/json")
    @PostMapping(value = "/syncOrderTimeRecord")
    public ResponseResult syncOrderTimeRecord(@RequestBody AddOrderTimeRecordDto addOrderTimeRecordDto){
        log.info("==####RTM同步订单状态及信息,入参:{}", JsonUtil.toJSONString(addOrderTimeRecordDto));
        if(addOrderTimeRecordDto == null){
            ResponseResult.error("请求参数不能为空！");
        }
        try {
            return traceRtmOrderTimeRecordService.syncOrderTimeRecord(addOrderTimeRecordDto);
        } catch (Exception e) {
            log.info("==####RTM同步订单状态及信息异常，msg:{}",e.getMessage());
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "RTM拉取售后退货订单信息", notes = "RTM拉取售后退货订单信息", produces = "application/json")
    @PostMapping(value = "/pullAfterSaleReturnOrder")
    public ResponseResult pullAfterSaleReturnOrder(@RequestBody PullAfterSaleReturnOrderDto pullAfterSaleReturnOrderDto){
        log.info("==####RTM拉取售后退货订单信息,入参:{}", JsonUtil.toJSONString(pullAfterSaleReturnOrderDto));
        if(pullAfterSaleReturnOrderDto == null || StringUtils.isBlank(pullAfterSaleReturnOrderDto.getQueryType())){
            ResponseResult.error("请求参数不能为空！");
        }
        try {
            ResponseResult result = traceMdmQrCodeService.pullAfterSaleReturnOrder(pullAfterSaleReturnOrderDto);
            log.info("==####RTM拉取售后退货订单信息,查询结果:{}", JsonUtil.toJSONString(result));
            return result;
        } catch (Exception e) {
            log.info("==####RTM同步订单状态及信息异常，msg:{}",e.getMessage());
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

}
