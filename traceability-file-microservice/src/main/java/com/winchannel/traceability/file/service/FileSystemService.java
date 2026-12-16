package com.winchannel.traceability.file.service;

import java.io.File;
import java.io.InputStream;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/510:06
 */
public interface  FileSystemService {

    boolean uploadFile(String targetPath, InputStream inputStream) throws Exception;

    boolean uploadFile(String targetPath, File file) throws Exception;

    boolean uploadFile(InputStream inputStream) throws Exception;

    File downloadFile(String targetPath) throws Exception;

    boolean deleteFile(String targetPath) throws Exception;

    List<File> downloadFileList(String targetPath,String fileSuffix,boolean isDeleted) throws Exception;

    File downloadSinotransFile(String targetPath) throws Exception;

    boolean deleteSinotransFile(String targetPath) throws Exception;

    List<File> downloadSinotransFileList(String targetPath,String fileSuffix,boolean isDeleted) throws Exception;
}
