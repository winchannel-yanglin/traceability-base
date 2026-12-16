package com.winchannel.traceability.file.service.impl;

import com.jcraft.jsch.*;
import com.winchannel.traceability.commons.domain.file.model.BaseSysFile;
import com.winchannel.traceability.file.mapper.FileMapper;
import com.winchannel.traceability.file.service.FileSystemService;
import com.winchannel.traceability.file.util.SftpProperties;
import com.winchannel.traceability.file.util.SftpSinotransProperties;
import com.winchannel.traceability.file.util.UniqueCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/510:07
 */
@Slf4j
@Service("fileSystemService")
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
        log.info("Try111111 to connect sftp[" + config.getUsername() + "@" + config.getHost() + "], use private key[" + config.getPrivateKey()
                + "] with passphrase[" + config.getPassphrase() + "]");
        // 设置密钥和密码 ,支持密钥的方式登陆
        if (StringUtils.isNotBlank(config.getPrivateKey())) {
            if (StringUtils.isNotBlank(config.getPassphrase())) {
                // 设置带口令的密钥
                jsch.addIdentity(config.getPrivateKey(), config.getPassphrase());
            } else {
                log.info("Try2222 to connect sftp[" + config.getUsername() + "@" + config.getHost() + "], use private key[" + config.getPrivateKey()
                        + "] with passphrase[" + config.getPassphrase() + "]");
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
        try {
            sftp.cd(config.getRoot());
            log.info("Change path to {}", config.getRoot());
            targetPath=config.getRoot()+targetPath;
            File file = new File(targetPath.substring(targetPath.lastIndexOf("/") + 1));
            String fileName = file.getName();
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




    @Override
    public File downloadSinotransFile(String targetPath) throws Exception {
        ChannelSftp sftp = this.createSinotransSftp();
        OutputStream outputStream = null;
        try {
            sftp.cd(config.getRoot());
            log.info("Change path to {}", config.getRoot());
            targetPath=config.getRoot()+targetPath;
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

    @Override
    public List<File> downloadSinotransFileList(String targetPath, String fileSuffix, boolean isDeleted) throws Exception {
        List<File> list = new ArrayList<>();
        ChannelSftp sftp = this.createSinotransSftp();
        try {
            Vector v = listFiles(sftp,targetPath);
            if (v.size() > 0) {
                System.out.println("本次处理文件个数不为零,开始下载...fileSize=" + v.size());
                Iterator it = v.iterator();
                while (it.hasNext()) {
                    ChannelSftp.LsEntry entry = (ChannelSftp.LsEntry) it.next();
                    String filename = entry.getFilename();
                    if(filename.contains(fileSuffix)){
                        File file = downloadSinotransFile(targetPath + filename);
                        list.add(file);
                        if(isDeleted){
                            deleteSinotransFile(targetPath + filename);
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

}
