package com.winchannel.traceability.business.feign;

/**
 * @Auther: 你的名字
 * @Date: 2021/07/07/9:28
 * @Description:
 */

import com.winchannel.traceability.business.config.FeignSupportConfig;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.file.dto.UploadFileBatchDto;
import com.winchannel.traceability.commons.domain.file.dto.UploadFileDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

//,fallback = FileService.FileServiceFeignFallBack.class
@FeignClient(value = "file-microservice",fallback = FileService.FileServiceFeignFallBack.class)
public interface FileService {
    @PostMapping(value = "/api/traceability/file/uploadInputStream")
    public ResponseResult uploadFileService(@RequestBody UploadFileDto uploadFileDto);

    @PostMapping(value = "/api/traceability/file/downloadFile")
    public ResponseResult downloadFile(@RequestBody UploadFileDto uploadFileDto);

    @PostMapping(value = "/api/traceability/file/uploadFile/{filePath}",consumes = MediaType.MULTIPART_FORM_DATA_VALUE )
    public ResponseResult uploadFile(@RequestPart("file") MultipartFile file, @PathVariable("filePath") String filePath);

    @PostMapping(value = "/api/traceability/file/uploadFile/defPath",consumes = MediaType.MULTIPART_FORM_DATA_VALUE )
    public ResponseResult uploadFileDefPath(@RequestPart("file") MultipartFile file,@RequestParam("filePath") String filePath);

    @PostMapping(value = "/api/traceability/file/downloadFileList")
    public ResponseResult downloadFileList(@RequestBody UploadFileBatchDto uploadFileBatchDto);

    @PostMapping(value = "/api/traceability/file/downloadFileOne")
    public ResponseEntity downloadFileOne(@RequestBody UploadFileBatchDto uploadFileBatchDto);




    @Component
    class  FileServiceFeignFallBack implements FileService {

        @Override
        public ResponseResult uploadFileService(UploadFileDto uploadFileDto) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_500, Constant.MESSAGE.CODE_2047);
        }

        @Override
        public ResponseResult downloadFile(UploadFileDto uploadFileDto) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_500, Constant.MESSAGE.CODE_2047);
        }

        @Override
        public ResponseResult uploadFile(MultipartFile file, String filePath) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_500, Constant.MESSAGE.CODE_2047);
        }

        @Override
        public ResponseResult uploadFileDefPath(MultipartFile file,String filePath) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_500, Constant.MESSAGE.CODE_2047);
        }

        @Override
        public ResponseResult downloadFileList(UploadFileBatchDto uploadFileBatchDto) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_500, Constant.MESSAGE.CODE_2047);
        }

        @Override
        public ResponseEntity downloadFileOne(UploadFileBatchDto uploadFileBatchDto) {
            return new ResponseEntity(null);
        }
    }
}



