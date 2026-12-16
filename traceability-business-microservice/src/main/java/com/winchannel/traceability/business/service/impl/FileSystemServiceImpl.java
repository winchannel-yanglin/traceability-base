package com.winchannel.traceability.business.service.impl;


import com.jcraft.jsch.*;
import com.winchannel.traceability.business.mapper.FileMapper;
import com.winchannel.traceability.business.service.FileSystemService;
import com.winchannel.traceability.business.util.*;
import com.winchannel.traceability.commons.domain.file.model.BaseSysFile;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/510:07
 */
@Slf4j
@Service
public class FileSystemServiceImpl implements FileSystemService {
    @Autowired
    private FileMapper fileMapper;

    @Autowired
    private SftpProperties config;
    @Autowired
    SftpSinotransProperties sinotransConfig;

    // 设置第一次登陆的时候提示，可选值：(ask | yes | no)
    private static final String SESSION_CONFIG_STRICT_HOST_KEY_CHECKING = "StrictHostKeyChecking";

    /**
     * 创建SFTP连接
     * @return
     * @throws Exception
     */
    private ChannelSftp createSftp() throws Exception {
        JSch jsch = new JSch();
        // log.info("Try to connect sftp[" + config.getUsername() + "@" + config.getHost() + "], use password[" + config.getPassword() + "]");

        Session session = createSession(jsch, config.getHost(), config.getUsername(), config.getPort());
        session.setPassword(config.getPassword());
        session.connect(config.getSessionConnectTimeout());

        log.info("Session connected to {}.", config.getHost());

        Channel channel = session.openChannel(config.getProtocol());
        channel.connect(config.getChannelConnectedTimeout());

        log.info("Channel created to {}.", config.getHost());

        return (ChannelSftp) channel;
    }
    /**
     * 创建Sinotrans SFTP连接
     * @return
     * @throws Exception
     */
    private ChannelSftp createSinotransSftp() throws Exception {
        JSch jsch = new JSch();
        // log.info("Try to connect sftp[" + sinotransConfig.getUsername() + "@" + sinotransConfig.getHost() + "], use password[" + sinotransConfig.getPassword() + "]");

        Session session = createSession(jsch, sinotransConfig.getHost(), sinotransConfig.getUsername(), sinotransConfig.getPort());
        session.setPassword(sinotransConfig.getPassword());
        session.connect(sinotransConfig.getSessionConnectTimeout());

        log.info("Session connected to {}.", sinotransConfig.getHost());

        Channel channel = session.openChannel(sinotransConfig.getProtocol());
        channel.connect(sinotransConfig.getChannelConnectedTimeout());

        log.info("Channel created to {}.", sinotransConfig.getHost());

        return (ChannelSftp) channel;
    }

    /**
     * 加密秘钥方式登陆
     * @return
     */
    private ChannelSftp connectByKey() throws Exception {
        JSch jsch = new JSch();

        // 设置密钥和密码 ,支持密钥的方式登陆
        if (StringUtils.isNotBlank(config.getPrivateKey())) {
            if (StringUtils.isNotBlank(config.getPassphrase())) {
                // 设置带口令的密钥
                jsch.addIdentity(config.getPrivateKey(), config.getPassphrase());
            } else {
                // 设置不带口令的密钥
                jsch.addIdentity(config.getPrivateKey());
            }
        }
        log.info("Try to connect sftp[" + config.getUsername() + "@" + config.getHost() + "], use private key[" + config.getPrivateKey()
                + "] with passphrase[" + config.getPassphrase() + "]");

        Session session = createSession(jsch, config.getHost(), config.getUsername(), config.getPort());
        // 设置登陆超时时间
        session.connect(config.getSessionConnectTimeout());
        log.info("Session connected to " + config.getHost() + ".");

        // 创建sftp通信通道
        Channel channel = session.openChannel(config.getProtocol());
        channel.connect(config.getChannelConnectedTimeout());
        log.info("Channel created to " + config.getHost() + ".");
        return (ChannelSftp) channel;
    }

    /**
     * 创建session
     * @param jsch
     * @param host
     * @param username
     * @param port
     * @return
     * @throws Exception
     */
    private Session createSession(JSch jsch, String host, String username, Integer port) throws Exception {
        Session session = null;

        if (port <= 0) {
            session = jsch.getSession(username, host);
        } else {
            session = jsch.getSession(username, host, port);
        }

        if (session == null) {
            throw new Exception(host + " session is null");
        }

        session.setConfig(SESSION_CONFIG_STRICT_HOST_KEY_CHECKING, config.getSessionStrictHostKeyChecking());
        return session;
    }

    /**
     * 关闭连接
     * @param sftp
     */
    private void disconnect(ChannelSftp sftp) {
        try {
            if (sftp != null) {
                if (sftp.isConnected()) {
                    sftp.disconnect();
                } else if (sftp.isClosed()) {
                    log.info("sftp is closed already");
                }
                if (null != sftp.getSession()) {
                    sftp.getSession().disconnect();
                }
            }
        } catch (JSchException e) {
            e.printStackTrace();
        }
    }
    /**
    * @Description: 创建多级目录
    * @throws
    * @author liuhaowen
    * @date 2021/7/5 10:10
    */
    private boolean createDirs(String dirPath, ChannelSftp sftp) {
        if (dirPath != null && !dirPath.isEmpty() && sftp != null) {
            String[] dirs = Arrays.stream(dirPath.split("/"))
                    .filter(StringUtils::isNotBlank)
                    .toArray(String[]::new);

            for (String dir : dirs) {
                try {
                    sftp.cd(dir);
                    log.info("Change directory {}", dir);
                } catch (Exception e) {
                    try {
                        sftp.mkdir(dir);
                        log.info("Create directory {}", dir);
                    } catch (SftpException e1) {
                        log.error("Create directory failure, directory:{}", dir, e1);
                        e1.printStackTrace();
                    }
                    try {
                        sftp.cd(dir);
                        log.info("Change directory {}", dir);
                    } catch (SftpException e1) {
                        log.error("Change directory failure, directory:{}", dir, e1);
                        e1.printStackTrace();
                    }
                }
            }
            return true;
        }
        return false;
    }
    /**
    * @Description: 将inputStream上传到指定路径下(单级或多级目录)
    * @throws
    * @author liuhaowen
    * @date 2021/7/5 10:13
    */
    @Override
    public boolean uploadFile(String targetPath, InputStream inputStream) throws Exception {
        ChannelSftp sftp = this.connectByKey();
        try {
            sftp.cd(config.getRoot());
            log.info("Change path to {}", config.getRoot());
            int index = targetPath.lastIndexOf("/");
            String fileDir = targetPath.substring(0, index);
            String fileName = targetPath.substring(index + 1);

            //TODO 溯源优化：备份文件名改为原文件名+yyyyMMddHHmmss，避免重复上传旧原文件被覆盖
            log.info("==####SFTP主数据原文件备份，原文件名，fileName：{}",fileName);
            if(fileName.contains(".")){
                int numIndex = fileName.lastIndexOf(".");
                String preFix = fileName.substring(0, numIndex);
                String suffix = fileName.substring(numIndex);
                fileName = preFix + "_" + DateUtil.formatDate(new Date(),"yyyyMMddHHmmss") + suffix;
            }
            log.info("==####SFTP主数据原文件备份，新文件名，newFileName：{}",fileName);

            boolean dirs = this.createDirs(fileDir, sftp);
            if (!dirs) {
                log.error("Remote path error. path:{}", targetPath);
                throw new Exception("Upload File failure");
            }
            sftp.put(inputStream, fileName);
            this.saveFile(targetPath,fileName,"SAP文件生成");
            return true;
        } catch (Exception e) {
            log.error("Upload file failure. TargetPath: {}", targetPath, e);
            throw new Exception("Upload File failure");
        } finally {
            this.disconnect(sftp);
        }
    }

    /**
     * @Description: 文件生成记录
     * @throws
     * @author liuhaowen
     * @date 2021/8/9 11:05
     */
    public void saveFile(String targetPath,String fileName,String operate){

        try {
            BaseSysFile file=new BaseSysFile();
            file.setFileName(fileName);
            file.setFilePath(targetPath);
            file.setCode(UniqueCode.retIncrCode("File"));
            file.setOperate(operate);
            fileMapper.insert(file);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public boolean uploadSinotransFile(String targetPath, InputStream inputStream) throws Exception {
        ChannelSftp sftp = this.createSinotransSftp();
        try {
            sftp.cd(sinotransConfig.getRoot());
            log.info("Change path to {}", sinotransConfig.getRoot());
            int index = targetPath.lastIndexOf("/");
            String fileDir = targetPath.substring(0, index);
            String fileName = targetPath.substring(index + 1);
            boolean dirs = this.createDirs(fileDir, sftp);
            if (!dirs) {
                log.error("Remote path error. path:{}", targetPath);
                throw new Exception("Upload File failure");
            }
            sftp.put(inputStream, fileName);
            this.saveFile(targetPath,fileName,"Sinotrans文件生成");
            return true;
        } catch (Exception e) {
            log.error("Upload file failure. TargetPath: {}", targetPath, e);
            throw new Exception("Upload File failure");
        } finally {
            this.disconnect(sftp);
        }
    }



    @Override
    public boolean uploadSinotransFile(String targetPath, File file) throws Exception {
        log.info("dan ge file test {}", file.getPath());
        return this.uploadSinotransFile(targetPath, new FileInputStream(file));
    }


    @Override
    public boolean uploadSinotransFileList(String targetPath, List<File> fileList) throws Exception {
        
        ChannelSftp sftp = this.createSinotransSftp();
        sftp.cd(sinotransConfig.getRoot());
        String targetPathRemark=targetPath;
        try {
            for (File file : fileList) {

                String fileNameOne = file.getName();
                String name = fileNameOne.substring(0,fileNameOne.lastIndexOf("."))+".txt";
                targetPath=(targetPathRemark+name).trim();

                File txtFile = FileConverterUtils.csvConversionToTxt(file, targetPath, "GB2312");
                InputStream inputStream = new FileInputStream(txtFile);

                log.info("批量上传 Change path to {}", file.getName());
                int index = targetPath.lastIndexOf("/");
                String fileDir = targetPath.substring(0, index);
                String fileName = targetPath.substring(index + 1);
                boolean dirs = this.createDirs(fileDir, sftp);
                if (!dirs) {
                    log.error("Remote path error. path:{}", targetPath);
                    throw new Exception("Upload File failure");
                }
                sftp.put(inputStream, fileName);
                this.saveFile(targetPath,fileName,"Sinotrans文件生成");
                txtFile.delete();
            }
            return true;
        } catch (Exception e) {
            log.error("Upload file failure. TargetPath: {}", targetPath, e);
            throw new Exception("Upload File failure");
        } finally {
            this.disconnect(sftp);
        }
    }

    @Override
    public boolean uploadFile(String targetPath, File file) throws Exception {
        return this.uploadFile(targetPath, new FileInputStream(file));
    }

    @Override
    public boolean uploadFile(InputStream inputStream) throws Exception {
        return false;
    }

    @Override
    public File downloadFile(String targetPath) throws Exception {
        ChannelSftp sftp = this.connectByKey();
        OutputStream outputStream = null;
        OutputStreamWriter outputStreamWriter = null;
        try {
            sftp.cd(config.getRoot());
            log.info("Change path to {}", config.getRoot());
            targetPath=config.getRoot()+targetPath;
            File file = new File(targetPath.substring(targetPath.lastIndexOf("/") + 1));
            String fileName = file.getName();
            log.info("Download file file.exists():"+file.exists());
//            if (file.exists()) {
//                outputStream = new FileOutputStream(file);
//                sftp.get(targetPath, outputStream);
//            }
            outputStream = new FileOutputStream(file);
            sftp.get(targetPath, outputStream);
            this.saveFile(targetPath,fileName,"SAP文件下载");
            log.info("Download file success. TargetPath: {}", targetPath);
            return file;
        } catch (Exception e) {
            log.error("Download file failure. TargetPath: {}", targetPath, e);
            throw new Exception("Download File failure");
        } finally {
            if (outputStream != null) {
                outputStream.close();
            }
            this.disconnect(sftp);
        }
    }


    @Override
    public List<File> downloadFileList(String targetPath,String fileSuffix,boolean isDeleted) throws Exception {
        List<File> list = new ArrayList<>();
        ChannelSftp sftp = this.connectByKey();
        try {
            Vector v = listFiles(sftp,targetPath);
            if (v.size() > 0) {
                System.out.println("本次处理文件个数不为零,开始下载...fileSize=" + v.size());
                Iterator it = v.iterator();
                while (it.hasNext()) {
                    ChannelSftp.LsEntry entry = (ChannelSftp.LsEntry) it.next();
                    String filename = entry.getFilename();
                    if(filename.contains(fileSuffix)){
                        File file = downloadFile(targetPath + filename);
                        list.add(file);
                        if(isDeleted){
                            deleteFile(targetPath + filename);
                        }
                    }
                }
            }
            return list;
        } catch (Exception e) {
            log.error("Download file failure. TargetPath: {}", targetPath, e);
            throw new Exception("Download File failure");
        } finally {
            this.disconnect(sftp);
        }
    }

    @Override
    public File downloadSinotransFile(String targetPath) throws Exception {
        ChannelSftp sftp = this.createSinotransSftp();
        OutputStream outputStream = null;
        try {
            sftp.cd(sinotransConfig.getRoot());
            log.info("Change path to {}", sinotransConfig.getRoot());
            targetPath=sinotransConfig.getRoot()+targetPath;
            File file = new File(targetPath.substring(targetPath.lastIndexOf("/") + 1));
            String fileName = file.getName();
            outputStream = new FileOutputStream(file);
            sftp.get(targetPath, outputStream);
            this.saveFile(targetPath,fileName,"Sinotrans文件下载");
            log.info("Download file success. TargetPath: {}", targetPath);
            return file;
        } catch (Exception e) {
            log.error("Download file failure. TargetPath: {}", targetPath, e);
            throw new Exception("Download File failure");
        } finally {
            if (outputStream != null) {
                outputStream.close();
            }
            this.disconnect(sftp);
        }
    }

    @Override
    public boolean deleteSinotransFile(String targetPath) throws Exception {
        ChannelSftp sftp = null;
        try {
            sftp = this.createSinotransSftp();
            sftp.cd(sinotransConfig.getRoot());
            sftp.rm(targetPath);
            return true;
        } catch (Exception e) {
            log.error("Delete file failure. TargetPath: {}", targetPath, e);
            throw new Exception("Delete File failure");
        } finally {
            this.disconnect(sftp);
        }
    }
    @Override
    public boolean deleteSinotransFileList(List<String> targetPathList) throws Exception {
        ChannelSftp sftp = null;
        String fileName=null;
        try {
            sftp = this.createSinotransSftp();
            sftp.cd(sinotransConfig.getRoot());
            for (String s : targetPathList) {
                fileName=s;
                sftp.rm(s);
            }
            return true;
        } catch (Exception e) {
            log.error("Delete file failure. TargetPath: {}",fileName, e);
            throw new Exception("Delete File failure");
        } finally {
            this.disconnect(sftp);
        }
    }
    @Override
    public List<File> downloadSinotransFileList(String targetPath, String fileSuffix, boolean isDeleted) throws Exception {
        String targetPathRemark=targetPath;
        List<File> list = new ArrayList<>();
        ChannelSftp sftp = this.createSinotransSftp();
        sftp.cd(sinotransConfig.getRoot());
        try {
            Vector v = listFiles(sftp,targetPath);
            if (v.size() > 0) {
                System.out.println("本次处理文件个数不为零,开始下载...fileSize=" + v.size());
                Iterator it = v.iterator();

                while (it.hasNext()) {
                    OutputStream outputStream = null;
                    try {
                        targetPath=targetPathRemark;
                        ChannelSftp.LsEntry entry = (ChannelSftp.LsEntry) it.next();
                        String filename = entry.getFilename();
                        targetPath=targetPath+filename;
                        if(filename.contains(fileSuffix)){
                            targetPath=sinotransConfig.getRoot()+targetPath;
                            log.info("Download file name: {}", targetPath.substring(targetPath.lastIndexOf("/") + 1));
                            File file = new File(targetPath.substring(targetPath.lastIndexOf("/") + 1));
                            String fileName = file.getName();
                            outputStream = new FileOutputStream(file);
                            sftp.get(targetPath, outputStream);
                            this.saveFile(targetPath,fileName,"Sinotrans文件下载");
                            log.info("Download file success. TargetPath: {}", targetPath);
                            list.add(file);
                            if(isDeleted){
                                deleteSinotransFile(targetPath + filename);
                            }
                        }
                    }catch (Exception e) {
                        log.error("Download file failure. TargetPath: {}", targetPath, e);
                        throw new Exception("Download File failure");
                    } finally {
                        if (outputStream != null) {
                            outputStream.close();
                        }
                    }
                }
            }
            return list;
        } catch (Exception e) {
            log.error("Download file failure. TargetPath: {}", targetPath, e);
            throw new Exception("Download File failure");
        } finally {
            this.disconnect(sftp);
        }
    }



    @Override
    public boolean deleteFile(String targetPath) throws Exception {
        ChannelSftp sftp = null;
        try {
            sftp = this.connectByKey();
            sftp.cd(config.getRoot());
            sftp.rm(targetPath);
            return true;
        } catch (Exception e) {
            log.error("Delete file failure. TargetPath: {}", targetPath, e);
            throw new Exception("Delete File failure");
        } finally {
            this.disconnect(sftp);
        }
    }

    /**
     * 列出目录下的文件
     * @param ：要列出的目录
     * @return
     * @throws SftpException
     */
    public Vector listFiles(ChannelSftp sftp,String directory) throws SftpException {
        return sftp.ls(directory);
    }


    /**
     * 列出目录下所有文件名称
     * @param remoteDir
     * @param filter
     * @return
     */
    public List<String> listFileNames(String remoteDir, Predicate<String> filter) {
        if (!remoteDir.endsWith("/")) {
            remoteDir += "/";
        }
        ChannelSftp sftp = null;
        try {
            sftp = this.connectByKey();
            Vector<ChannelSftp.LsEntry> list = sftp.ls(remoteDir);
            return list.stream()
                    .filter(entry -> !entry.getAttrs().isDir())
                    .filter(name -> !".".equals(name) && !"..".equals(name))
                    .sorted(Comparator.comparingLong(
                            entry -> entry.getAttrs().getMTime()
                    )) // 升序排序(最旧文件在前)
                    .map(ChannelSftp.LsEntry::getFilename)
                    .filter(filter)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            disconnect(sftp);
        }
    }


}
