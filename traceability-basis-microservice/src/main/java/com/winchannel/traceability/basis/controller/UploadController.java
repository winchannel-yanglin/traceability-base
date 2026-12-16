package com.winchannel.traceability.basis.controller;

import com.winchannel.traceability.basis.service.CustomerGpsService;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/upload")
@Api(tags = "上传下载")
public class UploadController {

    @Autowired
    CustomerGpsService customerGpsService;

    /**
     * 上传
     *
     * @param multipartFile
     * @return
     */
    @PostMapping(value = "/uploadGps")
    public ResponseResult uploadGps(@RequestParam("file") MultipartFile multipartFile) {
        try {
            return this.customerGpsService.uploadQGps(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * 下载模板
     *
     * @param
     * @return
     */
    @PostMapping(value = "/downloadGps")
    public void downloadGps() {
        try {
            this.customerGpsService.downloadGps();
        } catch (Exception e) {
            e.printStackTrace();
            ResponseResult.error();
        }
    }
}
