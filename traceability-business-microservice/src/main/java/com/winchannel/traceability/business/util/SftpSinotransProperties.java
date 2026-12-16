package com.winchannel.traceability.business.util;


import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/510:02
 */
@Data
@Component
public class SftpSinotransProperties {
    @Value("${sftp.sinotrans.host}")
    private String host;
    @Value("${sftp.sinotrans.port}")
    private Integer port;
    @Value("${sftp.sinotrans.protocol}")
    private String protocol;
    @Value("${sftp.sinotrans.username}")
    private String username;
    @Value("${sftp.sinotrans.password}")
    private String password;
    @Value("${sftp.sinotrans.root}")
    private String root;
    @Value("${sftp.sinotrans.privateKey}")
    private String privateKey;
    @Value("${sftp.sinotrans.passphrase}")
    private String passphrase;
    @Value("${sftp.sinotrans.sessionStrictHostKeyChecking}")
    private String sessionStrictHostKeyChecking;
    @Value("${sftp.sinotrans.sessionConnectTimeout}")
    private Integer sessionConnectTimeout;
    @Value("${sftp.sinotrans.channelConnectedTimeout}")
    private Integer channelConnectedTimeout;
}
