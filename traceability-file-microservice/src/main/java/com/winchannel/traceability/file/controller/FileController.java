package com.winchannel.traceability.file.controller;

import com.winchannel.traceability.commons.domain.file.dto.UploadFileBatchDto;
import com.winchannel.traceability.commons.domain.file.dto.UploadFileDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.file.service.FileSystemService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.Date;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/59:44
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/file")
@Api(tags = "文件上传下载删除")
public class FileController {


    @Autowired
    FileSystemService fileSystemService;


    /**
     * @Description: 文件上传接口
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @PostMapping(value = "/uploadInputStream")
    @ApiOperation(value="文件上传接口", notes="文件上传接口",produces = "application/json")
    public ResponseResult uploadFileService(@RequestBody UploadFileDto uploadFileDto){
        try {
            boolean upload = fileSystemService.uploadFile(uploadFileDto.getFilePath(),uploadFileDto.getInputStream());
            if(upload){
                return ResponseResult.seccess("上传成功！");
            }
            return ResponseResult.error("上传失败！");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }





    /**
     * @Description: 文件上传接口
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @PostMapping(value = "/uploadFile/{filePath}",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value="文件上传接口", notes="文件上传接口")
    public ResponseResult uploadFileService(@RequestParam("file") MultipartFile file,@PathVariable("filePath") String filePath){
        try {
            boolean upload = fileSystemService.uploadFile(filePath,file.getInputStream());
            if(upload){
                return ResponseResult.seccess();
            }
            return ResponseResult.error("上传失败！");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 文件上传接口
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @PostMapping(value = "/uploadFile/defPath",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value="文件上传接口", notes="文件上传接口")
    public ResponseResult uploadFileDefPath(@RequestParam("file") MultipartFile file,@RequestParam("filePath") String filePath){
        try {
            boolean upload = fileSystemService.uploadFile(filePath,file.getInputStream());
            if(upload){
                return ResponseResult.seccess();
            }
            return ResponseResult.error("上传失败！");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    @PostMapping(value = "/downloadFile")
    @ApiOperation(value="文件下载接口", notes="文件下载接口",produces = "application/json")
    public ResponseResult downloadFile(@RequestBody UploadFileDto uploadFileDto){
        try {
            File file = fileSystemService.downloadFile(uploadFileDto.getFilePath());
            if(file!=null){
                return ResponseResult.seccess(file);
            }
            return ResponseResult.error("下载失败！确认文件是否存在！");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error("下载失败！确认文件是否存在！");
        }
    }

    @PostMapping(value = "/downloadSinotransFile")
    @ApiOperation(value="sinotrans文件下载接口", notes="文件下载接口",produces = "application/json")
    public ResponseResult downloadSinotransFile(@RequestBody UploadFileDto uploadFileDto){
        try {
            File file = fileSystemService.downloadSinotransFile(uploadFileDto.getFilePath());
            if(file!=null){
                return ResponseResult.seccess(file);
            }
            return ResponseResult.error("下载失败！确认文件是否存在！");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error("下载失败！确认文件是否存在！");
        }
    }

    @PostMapping(value = "/deleteFile")
    @ApiOperation(value="文件删除接口", notes="文件删除接口",produces = "application/json")
    public ResponseResult deleteFile(@RequestBody UploadFileDto uploadFileDto){
        try {
            boolean delete = fileSystemService.deleteFile(uploadFileDto.getFilePath());
            if(delete){
                return ResponseResult.seccess();
            }
            return ResponseResult.error("删除失败！");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    @PostMapping(value = "/downloadFileList")
    @ApiOperation(value="文件批量下载接口", notes="文件批量下载接口",produces = "application/json")
    public ResponseResult downloadFileList(@RequestBody UploadFileBatchDto uploadFileBatchDto){
        try {
            List<File> files = fileSystemService.downloadFileList(uploadFileBatchDto.getFolderPath(), uploadFileBatchDto.getSuffix(), uploadFileBatchDto.isDeleted());
            if(files.size()>0){
                return ResponseResult.seccess(files);
            }
            return ResponseResult.error("下载失败！确认文件是否存在！");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error("下载失败！确认文件是否存在！");
        }
    }


    @PostMapping(value = "/downloadFileOne")
    @ApiOperation(value="文件批量下载接口", notes="文件批量下载接口",produces = "application/json")
    public ResponseResult downloadFileOne(@RequestBody UploadFileBatchDto uploadFileBatchDto, HttpServletRequest request, HttpServletResponse response){
        try {
            List<File> files = fileSystemService.downloadFileList(uploadFileBatchDto.getFolderPath(), uploadFileBatchDto.getSuffix(), uploadFileBatchDto.isDeleted());
            if (files.get(0).exists()) {
                response.setContentType("application/force-download");// 设置强制下载不打开
                response.addHeader("Content-Disposition", "attachment;fileName=" + files.get(0).getName());// 设置文件名
                FileInputStream fis = null;
                BufferedInputStream bis = null;
                try {
                    fis = new FileInputStream(files.get(0));
                    bis = new BufferedInputStream(fis);
                    byte[] buffer = new byte[1024];
                    OutputStream os = response.getOutputStream();
                    int i = bis.read(buffer);
                    while (i != -1) {
                        os.write(buffer, 0, i);
                        i = bis.read(buffer);
                    }
                    return ResponseResult.seccess("下载成功");
                } catch (Exception e) {
                    e.printStackTrace();
                } finally { // 做关闭操作
                    if (bis != null) {
                        try {
                            bis.close();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    if (fis != null) {
                        try {
                            fis.close();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }

//            if(files.size()>0){
//                HttpHeaders headers = new HttpHeaders();
//                headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
//                headers.add("Content-Disposition", "attachment; filename=" +files.get(0).getName());
//                headers.add("Pragma", "no-cache");
//                headers.add("Expires", "0");
//                headers.add("Last-Modified", new Date().toString());
//                headers.add("ETag", String.valueOf(System.currentTimeMillis()));
//                return ResponseEntity
//                        .ok()
//                        .headers(headers)
//                        .contentLength(files.get(0).length())
//                        .contentType(MediaType.parseMediaType("application/octet-stream"))
//                        .body(new FileSystemResource(files.get(0)));
//            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }



    @GetMapping("/download")
    public String downloadFile(HttpServletRequest request, HttpServletResponse response) {
        String fileName = "png.png";// 文件名
        if (fileName != null) {
            //设置文件路径
            File file = new File("./FILE/KING/png.png");
            //File file = new File(realPath , fileName);
            if (file.exists()) {
                response.setContentType("application/force-download");// 设置强制下载不打开
                response.addHeader("Content-Disposition", "attachment;fileName=" + fileName);// 设置文件名
                byte[] buffer = new byte[1024];
                FileInputStream fis = null;
                BufferedInputStream bis = null;
                try {
                    fis = new FileInputStream(file);
                    bis = new BufferedInputStream(fis);
                    OutputStream os = response.getOutputStream();
                    int i = bis.read(buffer);
                    while (i != -1) {
                        os.write(buffer, 0, i);
                        i = bis.read(buffer);
                    }
                    return "下载成功";
                } catch (Exception e) {
                    e.printStackTrace();
                } finally { // 做关闭操作
                    if (bis != null) {
                        try {
                            bis.close();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    if (fis != null) {
                        try {
                            fis.close();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
        return "下载失败";
    }


}
