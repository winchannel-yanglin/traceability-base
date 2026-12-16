package com.winchannel.traceability.business.scheduletask;

import com.winchannel.traceability.business.feign.EmailService;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.service.UniqueDataCleanupService;
import com.winchannel.traceability.business.service.impl.XmlParserHandler;
import com.winchannel.traceability.business.util.CSVUtils;
import com.winchannel.traceability.business.util.DateUtil;
import com.winchannel.traceability.business.util.FileConverterUtils;
import com.winchannel.traceability.business.util.FileUtil;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.file.dto.UploadFileBatchDto;
import com.winchannel.traceability.commons.domain.messages.dto.SendEmailDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/6/1610:00
 */

@Component
@Slf4j
public class ScheduleTask {

    @Autowired
    private TraceTransService traceTransService;
    @Autowired
    private TraceMdmProductService traceMdmProductService;
    @Autowired
    TraceMdmQrCodeService traceMdmQrCodeService;
    @Autowired
    TraceMdmQrCodeVerService traceMdmQrCodeVerService;
    @Autowired
    TraceMdmQrCodeHashService traceMdmQrCodeHashService;
    @Autowired
    TraceProdMaterialService traceProdMaterialService;
    @Value("${qrPath}")
    private String qrPath;
    @Value("${barCodeBackPath}")
    private String barCodeBackPath;
    @Autowired
    FileSystemService fileSystemService;
    @Autowired
    private XmlParserHandler xmlParserHandler;
    @Autowired
    private TransDataStatisticsService transDataStatisticsService;

    @Value("${qrMaterPath}")
    private String qrMaterPath;

    @Value("${qrBackPath}")
    private String qrBackPath;

    @Value("${BackPath}")
    private String BackPath;

    @Resource
    EmailService emailService;

    @Autowired
    MailService mailService;
    @Autowired
    TraceLableQrcodeService traceLableQrcodeService;

    @Autowired
    TraceLablePatternService traceLablePatternService;

    @Autowired
    StringRedisTemplate stringRedisTemplate;

    @Value("${emailToUserErrorData}")
    private String emailToUserErrorData;

    @Value("${emailToUser}")
    private String emailToUser;

    @Value("${emailUserSination}")
    private String emailUserSination;

    @Autowired
    TraceRtmOrderTimeRecordService  traceRtmOrderTimeRecordService;

    @Autowired
    TraceMdmOperationRecordService traceMdmOperationRecordService;

    @Autowired
    UniqueDataCleanupService uniqueDataCleanupService;

    private static Map<String,String> entityTypeMap = new HashMap<>();
    static {
        entityTypeMap.put("tracemaster","traceMaster");
        entityTypeMap.put("qrcodever","qrCodeVer");
        entityTypeMap.put("qrcoderec","qrCodeRec");
    }

    /**
     * name属性：锁名称，必须指定，每次只能执行一个具有相同名字的任务，锁名称应该是全局唯一的;
     *lockAtMostFor属性：设置锁的最大持有时间,为了解决如果持有锁的节点挂了,无法释放锁,其他节点无法进行下一次任务;
     *lockAtMostForString属性：成功执行任务的节点所能拥有的独占锁的最长时间的字符串表达，例如“PT1M”表示为1分钟
     *lockAtLeastFor属性：指定保留锁的最短时间。主要目的是在任务非常短的且节点之间存在时钟差异的情况下防止多个节点执行。这个属性是锁的持有时间。
     */

    /**
     * 将门店前一天出售的条码记录推送到sap（包含仓库、服务商、门店的出售记录）
     */
    @Scheduled(cron = "0 18 00 ? * *")
    public void traceSyncToSapTask(){
        String lockkey = "schedule:traceSyncToSftpTask";
        String value = UUID.randomUUID().toString();
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.MINUTES)){
                return ;
            }
            traceTransService.traceSyncToSftp();
        } catch (Exception e) {
            log.error("==######traceSyncToSapTask-将门店前一天出售的条码记录推送到sap（包含仓库、服务商、门店的出售记录）异常，msg：{}，e：{}",e.getMessage(),e);
            e.printStackTrace();
        } finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    /**
     * 将前一天cdc、sp、sp转sp的条码记录推送到sap
     */
    @Scheduled(cron = "0 10 00 ? * *")
    public void traceSyncLinkToSftpTask(){
        String lockkey = "schedule:traceSyncLinkToSftpTask";
        String value = UUID.randomUUID().toString()+lockkey;
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.MINUTES)){
                return ;
            }
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));
            traceTransService.traceSyncLinkToSftp();
        } catch (Exception e) {
            log.error("==######traceSyncLinkToSftpTask-将前一天cdc、sp、sp转sp的条码记录推送到sap异常，msg：{}，e：{}",e.getMessage(),e);
            e.printStackTrace();
        } finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    /**
     * 更新产品skucode名称
     */
    @Scheduled(cron = "0 00 01 ? * *")
    public void updateProdNameTask(){
        String lockkey = "schedule:updateProdNameTash";
        String value = UUID.randomUUID().toString()+lockkey;
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.MINUTES)){
                return ;
            }
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));
            traceMdmProductService.updateSkuName();
        } catch (Exception e) {
            log.error("==######updateProdNameTask-更新产品名称异常，msg：{}，e：{}",e.getMessage(),e);
            e.printStackTrace();
        } finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    /**
     * 中外运的绑定好的条码数据通过中间表保存到溯源系统表中
     */
    @Scheduled(cron = "0 15,45 * ? * *")
//      @Scheduled(cron = "0 */10 * * * ?")
    public void syncTask(){
        log.info("==####中外运的绑定好的条码数据通过中间表保存到溯源系统表中,syncTask start~");
        String lockkey = "schedule:sync";
        String value = UUID.randomUUID().toString()+lockkey;
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 110, TimeUnit.MINUTES)){
                log.info("==####中外运的绑定好的条码数据通过中间表保存到溯源系统表中，syncTask，key:{},存在，本次跳过不处理！",value);
                return ;
            }
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));
                traceMdmQrCodeService.querySyncDataDateDiff(Constant.DATEDIFFTYPE.DATEDIFFTYPETWE);
                //对于此前未售出的轮胎-软删除（废弃）
//                traceMdmQrCodeService.thirdPartSyncBarCodeAutoUpdate();
                traceMdmQrCodeService.syncMdmData();
                traceMdmQrCodeVerService.syncVerDate();
                traceMdmQrCodeHashService.syncRecData();
        } catch (Exception e) {
            log.error("==######syncTask error:"+e);
            e.printStackTrace();
        } finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    /**
     * 同步条形码数据到溯源系统表中(setSource(2))
     */
    @Scheduled(cron = "0 12,42 * ? * *")
    public void sysnProdMaterial(){
        log.info("==####同步条形码数据到溯源系统表中,sysnProdMaterial start~");
        String lockkey = "schedule:sysnProdMaterial";
        String value = UUID.randomUUID().toString()+lockkey;
        if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.MINUTES)){
            log.info("==####同步条形码数据到溯源系统表中，sysnProdMaterial，key:{},存在，本次跳过不处理！",value);
            return ;
        }
        UploadFileBatchDto uploadFileBatchDto = new UploadFileBatchDto();
        uploadFileBatchDto.setDeleted(true);
        uploadFileBatchDto.setFolderPath("/"+qrPath);
        uploadFileBatchDto.setSuffix("txt");
        try {
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));
            traceProdMaterialService.sysnProdMaterialFile(uploadFileBatchDto);
        } catch (Exception e) {
            log.error("ScheduleTask-sysnProdMaterial 异常"+e);
            e.printStackTrace();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }


    /**
    * @Description: 往product表同步SKU
    * @throws
    * @author liuhaowen
    * @date 2021/7/26 17:54
    */
//    @Scheduled(cron = "0 00 02 ? * *")
    public void saveProdectData(){
        String lockkey = "schedule:saveProdectData";
        String value = UUID.randomUUID().toString();
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.MINUTES)){
                return ;
            }
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));
            traceProdMaterialService.saveProdectData();
        } catch (Exception e) {
            log.error("saveProdectData 异常"+e);
            e.printStackTrace();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    @Scheduled(cron = "0 15,45 * ? * *")
    public void syncSftpData(){
        String lockkey = "schedule:syncSftpData";
        String value = UUID.randomUUID().toString()+lockkey;
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.MINUTES)){
                return ;
            }
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));
            String downDir = getRecPath();          // 原目录
            String backupDir = getRecBackupPath();  // 备份目录

            List<String> fileNames = fileSystemService.listFileNames(downDir, name -> name.endsWith(".xml"));
            if (fileNames.isEmpty()) {
                log.info("==== no file need sync under {}", downDir);
                return;
            }
            log.info("==== find {} files to sync", fileNames.size());

            // 3. 逐个处理
            for (String fileName : fileNames) {
                String fullPath = (downDir + fileName).trim();
                log.info("==#### sync file: {}", fullPath);

                File file = fileSystemService.downloadFile(fullPath);
                if (file == null || !file.exists()) {
                    log.warn("---- file not exist after download: {}", fullPath);
                    continue;
                }

                // 3.1 备份
                String backupPath = (backupDir + fileName).trim();
                fileSystemService.uploadFile(backupPath, file);

                // 3.2 业务解析
                try (InputStream in = new FileInputStream(file)) {
                    receiveDataNew("qrCodeRec", in, fileName);
                    traceMdmQrCodeHashService.syncRecData();
                }

                // 3.3 清理源文件
                fileSystemService.deleteFile(fullPath);
                log.info("---- finished and deleted: {}", fullPath);
            }
        }catch (Exception e) {
            log.info("------### syncSftpData-exception：{}，e：{}",e.getMessage(),e);
            e.printStackTrace();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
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

    /**
     * 备份目录qr/inbox/下解析的文件
     * @return
     */
    public String getRecBackupPath(){
        Date date = new Date();
        SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM");
        String mf = sf.format(date);
        String pathName = barCodeBackPath + mf + "/";
        log.info("==####getRecBackupPath-pathName：{}",pathName);
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }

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

    @Scheduled(cron = "0 13,43 * ? * *")
    public void syncProdMaterialBySftp() {
        log.info("==####同步产品原料到溯源系统表中,syncProdMaterialBySftp start~");
        String lockkey = "schedule:syncProdMaterialBySftp";
        SendEmailDto sendEmailDto = new SendEmailDto();
        sendEmailDto.setMessageToUser(emailUserSination);
        sendEmailDto.setMessageTitle(Constant.MATERTITLE);

        try {
            String value = UUID.randomUUID().toString()+lockkey;
           // Boolean result = stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 28, TimeUnit.MINUTES);
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 28, TimeUnit.MINUTES)){
                log.info("==####同步产品原料到溯源系统表中，syncProdMaterialBySftp，key:{},存在，本次跳过不处理！",value);
                return ;
            }
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));

            String qrMaterPath = getQrMaterPath();
            log.info("-------===========同步sftp barcodes数据start");
            List<File> fileList = fileSystemService.downloadFileList(qrMaterPath, ".csv", false);
            if (fileList!=null&&fileList.size()>0){
                for (File file : fileList) {
                    String fileName = file.getName();
                    String[] s = fileName.split("_");
                    String fileSize = fileName.substring(0,fileName.lastIndexOf(".")).split("_")[s.length-1];
                    MultipartFile multipartFile = FileUtil.fileToMultipartFile(file);
                    //上传内容不能为空
                    if (!multipartFile.isEmpty()) {
                        byte[] bate = multipartFile.getBytes();
                        List<Map<String, Object>> list = CSVUtils.getMaterResource(bate);

                        traceProdMaterialService.syncProdMaterialBySftp(list,fileName);
                        log.info("同步数据成功  ---list="+list.size());
                        String name = fileName.substring(0, fileName.lastIndexOf(".")) + ".csv";
                        String txtPath = (getUploadPath() + name).trim();
                        File txtFile = FileConverterUtils.csvConversionToTxt(file, txtPath, "GB2312");
                        log.info("生成txt文件成功 ---txtFile="+txtFile.getName());
                        log.info("---------开始上传备份文件"+txtFile.getName());
                        boolean uploadFlag = fileSystemService.uploadFile((getBackPath() + name).trim(), txtFile);
                        if (uploadFlag) {
                            log.info("---------成功上传备份文件"+txtFile.getName());
                        } else {
                            log.error("上传sftp备份文件{}失败", txtFile.getName());
                        }
                        fileSystemService.deleteFile(qrMaterPath + fileName);
                        log.info("---------删除初始文件" + fileName);
                        txtFile.delete();

                        int size = list.size();
                        if (size != Integer.parseInt(fileSize)) {
                            log.info("---------开始发送错误文件邮件");
                            sendEmailDto.setMessageContent("Sinotrans files: "+fileName+" ,The number of data items in the file name does not match the actual number of data items in the file");
                            emailService.sendEmailMessages(sendEmailDto);
                            log.info("---------成功发送错误文件邮件");
                        }
                    }
                }
            }
            log.info("-------===========同步sftp barcodes数据end");
        } catch (Exception e) {
            log.error("==####syncProdMaterialBySftp-产品原料同步异常，msg：{}，e：{}",e.getMessage(),e);
            sendEmailDto.setMessageToUser(emailUserSination);
            sendEmailDto.setMessageTitle(Constant.SINATIONSSFTPERROR);
            sendEmailDto.setMessageContent(Constant.SINATIONSSFTPERROR);
            emailService.sendEmailMessages(sendEmailDto);
            e.printStackTrace();
        } finally {
//            stringRedisTemplate.delete(lockkey);
        }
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

    /**
     *  每半个小时读取一次邮件并且上传到sftp
     */
    @Scheduled(cron = "0 0/30 * * * ?")
    public void uploadMail(){
        log.info("==####每半个小时读取一次邮件并且上传到sftp,uploadMail start~");
        String lockkey = "schedule:uploadMail";
        String value = UUID.randomUUID().toString()+lockkey;
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.MINUTES)){
                log.info("==####每半个小时读取一次邮件并且上传到sftp，uploadMail，key:{},存在，本次跳过不处理！",value);
                return ;
            }
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));
            log.info("uploadMail start");
            mailService.receive();
            log.info("uploadMail end");
        } catch (Exception e) {
            log.error("uploadMail error"+e);
            e.printStackTrace();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    /**
     *  每4个小时读取一次在sftp上邮件的附件入库
     */
    @Scheduled(cron = "0 0 0/4 * * ?")
    public void downloadMail(){
        log.info("==####每4个小时读取一次在sftp上邮件的附件入库,downloadMail start~");
        String lockkey = "schedule:downloadMail";
        String value = UUID.randomUUID().toString()+lockkey;
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.MINUTES)){
                log.info("==####每4个小时读取一次在sftp上邮件的附件入库，downloadMail，key:{},存在，本次跳过不处理！",value);
                return ;
            }
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));
            log.info("downloadMail start");
            traceLableQrcodeService.downloadMail();
            traceLableQrcodeService.downloadSftp();
            traceLablePatternService.downloadSftp();
            log.info("downloadMail end");
        } catch (Exception e) {
            log.error("downloadMail error"+e);
            log.error("downloadMail error start Email:");
            Date date = new Date();
            String strDateFormat = "yyyy-MM-dd";
            SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
            String format = sdf.format(date);
            SendEmailDto sendEmailDto = new SendEmailDto();
            sendEmailDto.setMessageToUser(emailToUserErrorData);
            sendEmailDto.setMessageTitle("The QR and Label data format is wrong, and the attachment fails to read.");
            sendEmailDto.setMessageContent(format+",The QR and Label data format is wrong, and the attachment fails to read.");
            ResponseResult responseResult = emailService.sendEmailMessages(sendEmailDto);
            log.error("downloadMail error end Email:"+responseResult);
            e.printStackTrace();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }



    /**
     *  每天0点发送预警邮件
     */
    //@Scheduled(cron = "*/5 * * * * ?")
    @Scheduled(cron = "0 0 0 */1 * ?")
    public void alertQueryTraceMdmQrCode(){
        String lockkey = "schedule:alertQueryTraceMdmQrCode";
        try {
            String value = UUID.randomUUID().toString()+lockkey;
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.MINUTES)){
                return ;
            }
            String ss = stringRedisTemplate.opsForValue().get(lockkey);
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));
            log.info("alertQueryTraceMdmQrCode start");
            traceMdmQrCodeService.alertQueryTraceMdmQrCode();
            log.info("alertQueryTraceMdmQrCode end");
        } catch (Exception e) {
            log.error("downloadMail 异常"+e);
            e.printStackTrace();
        }finally {
//            stringRedisTemplate.delete(lockkey);
        }
    }

//    @Scheduled(cron = "0 0/30 * * * ?")
    public void insertByTime(){
        String lockkey = "schedule:insertByTime";
        String value = UUID.randomUUID().toString()+lockkey;
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 60, TimeUnit.MINUTES)){
                return ;
            }
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));
            log.info("insertByTime start");
            transDataStatisticsService.insertByTime();
            log.info("insertByTime end");
        } catch (Exception e) {
            log.error("insertByTime 异常"+e);
            e.printStackTrace();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    @Scheduled(cron = "0 0 1 */1 * ?")
    public void syncDataNumEmail(){
        String lockkey = "schedule:syncDataNumEmail";
        String value = UUID.randomUUID().toString()+lockkey;
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 60, TimeUnit.MINUTES)){
                return ;
            }
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));
            traceMdmQrCodeService.syncDataNumEmail();
        } catch (Exception e) {
            log.error("syncDataNumEmail 异常"+e);
            e.printStackTrace();
        }finally {
//            stringRedisTemplate.delete(lockkey);
        }
    }


    /**
    * @Description:  trace master数据改成用sftp获取
    * @throws
    * @author liuhaowen
    * @date 2021/11/23 10:56
    */
    @Scheduled(cron = "0 0/30 * * * ?")
//      @Scheduled(cron = "0 */10 * * * ?")
    public void traceMasterSftp(){
        log.info("==####每半个小时读取一次外运上传的.csv文件，traceMasterSftp start~");
        String lockkey = "schedule:traceMasterSftp";
        String value = UUID.randomUUID().toString()+lockkey;
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 20, TimeUnit.MINUTES)){
                log.info("==####每半个小时读取一次外运上传的.csv文件，traceMasterSftp，key:{},存在，本次跳过不处理！",value);
                return ;
            }
            log.info("####################-------------traceMasterSftp-lock = "+stringRedisTemplate.opsForValue().get(lockkey));
            traceMdmQrCodeService.traceMasterSftp();
        } catch (Exception e) {
            log.error("==######traceMasterSftp error:"+e);
            e.printStackTrace();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }



    /**
     * @Description:  溯源调用rtm同步RTM订单的相关时间
     * @throws
     * @author ljs
     * @date 2022/02/21
     */
    @Scheduled(cron = "0 14,34,54 0/1 * * ?")
    public void addOrderTimeRecord(){
        log.info("==####溯源调用rtm同步RTM订单的相关时间-每20分钟刷新一次，start~");
        String lockkey = "schedule:addOrderTimeRecord";
        String value = UUID.randomUUID().toString()+lockkey;
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 20, TimeUnit.MINUTES)){
                return ;
            }
            traceRtmOrderTimeRecordService.addOrderTimeRecord(Constant.CALLTYPE.CALLTYPETWE);
        } catch (Exception e) {
            log.error("==######addOrderTimeRecord error:"+e);
            e.printStackTrace();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }


    /**
     * @Description:  服务商扫码出库过程记录统计添加
     * @throws
     * @author ljs
     * @date 2022/02/21
     */
    @Scheduled(cron = "0 15 * ? * *")
    public void addTraceMdmOperationRecord(){
        String lockkey = "schedule:addTraceMdmOperationRecord";
        String value = UUID.randomUUID().toString()+lockkey;
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 20, TimeUnit.MINUTES)){
                return ;
            }
            traceMdmOperationRecordService.sysnTraceMdmOperationRecordFile();
        } catch (Exception e) {
            log.error("==######addTraceMdmOperationRecord error:"+e);
            e.printStackTrace();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    /**
     * 同步出库完成至RTM
     * 每小时25、55分同步异常
     */
    @Scheduled(cron = "0 25,55 * ? * *")
    public void syncTpOrderOutToRtm(){
        log.info("==####同步出库完成至RTM,syncTpOrderOutToRtm start~");
        try {
            traceMdmQrCodeService.syncTpOrderOutToRtm();
            log.info("==####同步出库完成至RTM,syncTpOrderOutToRtm end~");
        } catch (Exception e) {
            log.error("==######syncTpOrderOutToRtm error:"+e.getMessage(),e);
            e.printStackTrace();
        }

        //定时刷新标签打印Do单号
        traceMdmQrCodeService.autoRefreshLabelPrintDo("");
    }

    /**
     * 会议约定：备注「任务删除重复数据+索引优化」
     * 每天凌晨 4 点清理约定表重复数据（软删保留最大 id；hash 物理删多余行）
     * 唯一索引由部署脚本创建，本任务只做去重，避免高峰期 online index 锁表。
     */
    @Scheduled(cron = "0 0 4 * * ?")
    public void uniqueDataCleanupTask() {
        String lockkey = "schedule:uniqueDataCleanupTask";
        String value = UUID.randomUUID().toString();
        try {
            if (!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 60, TimeUnit.MINUTES)) {
                return;
            }
            log.info("==####uniqueDataCleanupTask start~");
            Map<String, Object> result = uniqueDataCleanupService.cleanupAll();
            log.info("==####uniqueDataCleanupTask end, result={}", result);
        } catch (Exception e) {
            log.error("==######uniqueDataCleanupTask error:{}", e.getMessage(), e);
        } finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }
}
