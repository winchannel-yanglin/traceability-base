package com.winchannel.traceability.business.controller;

import com.winchannel.traceability.business.service.TraceMdmSeriesService;
import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 二维码跳转地址
 * @date 2021/7/2110:25
 */
@RestController
@Slf4j
@Api(tags = "二维码跳转地址")
public class TraceMdmSeriesController {

    @Resource
    TraceMdmSeriesService traceMdmSeriesService;


    @RequestMapping("/qr")
    public void alipayforward(@RequestParam(value = "q") String q, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        try {
            log.info("q{接收到参数：}" + q);
            String forwardUrl = traceMdmSeriesService.getForwardUrl(q);
            log.info("跳转到：" + forwardUrl);
            resp.sendRedirect(forwardUrl);
        } catch (IOException e) {
            e.printStackTrace();
            resp.sendRedirect(Constant.GOODYEARURL);
        }
    }
}
