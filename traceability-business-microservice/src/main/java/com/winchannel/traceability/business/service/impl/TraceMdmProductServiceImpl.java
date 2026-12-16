package com.winchannel.traceability.business.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.TraceMdmProductMapper;
import com.winchannel.traceability.business.service.TraceMdmProductService;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceMdmProductListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmProduct;
import com.winchannel.traceability.commons.domain.upload.dto.TraceMdmProductImportDto;
import com.winchannel.traceability.commons.domain.upload.vo.UploadErrorVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
@Service
@Slf4j
public class TraceMdmProductServiceImpl extends ServiceImpl<TraceMdmProductMapper, TraceMdmProduct> implements TraceMdmProductService {
    @Resource
    private TraceMdmProductMapper traceMdmProductMapper;

    @Value("${httpClient.prodUrl}")
    private String url;


    @Override
    public void updateSkuName() {
        List<TraceMdmProduct> traceMdmProductList = traceMdmProductMapper.getTraceMdmProductList();
        if (traceMdmProductList != null && traceMdmProductList.size()>0) {
            for (TraceMdmProduct traceMdmProduct : traceMdmProductList) {
                try {
                    String sendUrl = url+"hxdproduct-microservice/api/hxdproduct/753/v1/findCrmProductByProSku/" + traceMdmProduct.getProdCode();
                    HttpClient httpClient = new DefaultHttpClient();
                    HttpGet httpGet = new HttpGet(sendUrl);
                    httpGet.setHeader("Content-Type", "application/json;charset=UTF-8");
                    HttpResponse httpResponse = httpClient.execute(httpGet);
                    // 请求和响应都成功了
                    HttpEntity entity = httpResponse.getEntity();// 调用getEntity()方法获取到一个HttpEntity实例
                    String response = EntityUtils.toString(entity, "utf-8");// 用EntityUtils.toString()这个静态方法将HttpEntity转换成字符串,防止
                    com.alibaba.fastjson.JSONObject jsonObject = com.alibaba.fastjson.JSONObject.parseObject(response);
                    String prodName = jsonObject.getString("data");
                    if (StringUtils.isNotBlank(prodName)) {
                        traceMdmProduct.setProdName(prodName);
                        log.info("ProdName = " + traceMdmProduct.getProdName());
                        traceMdmProductMapper.updateProdNameByProdCode(traceMdmProduct);
                    }
                } catch (ClientProtocolException e) {
                    e.printStackTrace();
                    log.info(e.getMessage());
                } catch (IOException e) {
                    e.printStackTrace();
                    log.info(e.getMessage());
                }


            }
        }
    }

    @Override
    public ResponseResult traceMdmProductListPage(TraceMdmProductListPageDto traceMdmProductListPageDto) {
        Integer pageNum = traceMdmProductListPageDto.getPageNum() == null ? 1 : traceMdmProductListPageDto.getPageNum();
        Integer pageSize = traceMdmProductListPageDto.getPageSize() == null ? 20 : traceMdmProductListPageDto.getPageSize();
        Page<TraceMdmProduct> page = new Page(pageNum, pageSize);
        QueryWrapper<TraceMdmProduct> traceMdmProduct = new QueryWrapper();
        if (StringUtils.isNotBlank(traceMdmProductListPageDto.getProdCode())) {
            traceMdmProduct.eq("prod_code", traceMdmProductListPageDto.getProdCode());
        }
        if (StringUtils.isNotBlank(traceMdmProductListPageDto.getProdSeries())) {
            traceMdmProduct.eq("prod_series", traceMdmProductListPageDto.getProdSeries());
        }
        traceMdmProduct.orderByDesc("prod_id");
        Page<TraceMdmProduct> traceMdmProductPage = this.baseMapper.selectPage(page, traceMdmProduct);
        return ResponseResult.seccess(traceMdmProductPage);
    }

    @Override
    public ResponseResult saveTraceMdmProduct(TraceMdmProduct traceMdmProduct) {
        QueryWrapper traceMdmProductQw = new QueryWrapper();
        traceMdmProductQw.eq("prod_code", traceMdmProduct.getProdCode());
        TraceMdmProduct one = this.baseMapper.selectOne(traceMdmProductQw);
        if (!Objects.isNull(one)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2082);
        }
        this.baseMapper.insert(traceMdmProduct);
        return ResponseResult.seccess();
    }

    /**
     * 物料导入
     * @param list
     * @return
     */
    @Override
    public ResponseResult uploadTraceMdmProduct(List<TraceMdmProductImportDto> list) {
        //错误对象赋值
        StringBuilder errorMsg = null;
        List<UploadErrorVo> errorVoList = new ArrayList<>();
        //1.遍历数据校验
        for(int i = 0;i < list.size();i++){
            TraceMdmProductImportDto traceMdmProductImportDto = list.get(i);
            errorMsg = new StringBuilder("异常信息：");
            UploadErrorVo uploadErrorVo = new UploadErrorVo();
            //物料编码
            String prodCode = traceMdmProductImportDto.getProdCode();
            //物料名称
            String prodName = traceMdmProductImportDto.getProdName();
            //花纹编码
            String prodSeries = traceMdmProductImportDto.getProdSeries();

            //1.1 必填空值校验
            if(StringUtils.isBlank(prodCode) || StringUtils.isBlank(prodName)
            || StringUtils.isBlank(prodSeries)){
                errorMsg.append("上传列项有空值！");
            }

            //1.2 数据库是否存在校验
            QueryWrapper<TraceMdmProduct> qw = new QueryWrapper();
            qw.eq("prod_code", prodCode);
            qw.eq("prod_name",prodName);
            List<TraceMdmProduct> traceMdmProductList = baseMapper.selectList(qw);
            if(!CollectionUtils.isEmpty(traceMdmProductList)){
                errorMsg.append(",物料编码["+prodCode+"]-物料名称["+prodName+"]数据库中已存在！");
            }

            //1.3 异常信息汇总
            if(!"异常信息：".equals(errorMsg.toString())){
                uploadErrorVo.setErrorMsg(errorMsg.toString());
                uploadErrorVo.setLine("第["+(i+2)+"]行数据有误 ");
                errorVoList.add(uploadErrorVo);
                continue;
            }

            //1.4 保存数据库
            TraceMdmProduct mdmProduct = this.buildData(traceMdmProductImportDto);
            baseMapper.insert(mdmProduct);
        }

        //2.异常返回
        if(!CollectionUtils.isEmpty(errorVoList)){
            return  ResponseResult.error("表格的错误信息，无法导入",errorVoList);
        }
        return ResponseResult.seccess();
    }

    @Override
    public List<String> getAllSapCode() {
        LambdaQueryWrapper<TraceMdmProduct> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TraceMdmProduct::getIsDeleted, 0);
        lqw.select(TraceMdmProduct::getProdCode);
        List<TraceMdmProduct> result = list(lqw);
        List<String> sapCodeList = result.stream().map(TraceMdmProduct::getProdCode).collect(Collectors.toList());
        return sapCodeList;
    }

    @Override
    public boolean existSapCode(String sapCode) {
        LambdaQueryWrapper<TraceMdmProduct> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TraceMdmProduct::getIsDeleted, 0);
        lqw.eq(TraceMdmProduct::getProdCode, sapCode);
        lqw.select(TraceMdmProduct::getProdCode);
        List<TraceMdmProduct> result = list(lqw);
        if (result != null && result.size() > 0) {
            return true;
        }
        return false;
    }

    /**
     * 数据构建
     * @param traceMdmProductImportDto
     * @return
     */
    public TraceMdmProduct buildData(TraceMdmProductImportDto traceMdmProductImportDto) {
        TraceMdmProduct traceMdmProduct = new TraceMdmProduct();
        BeanUtil.copyProperties(traceMdmProductImportDto,traceMdmProduct);
            //创建人(默认取"user2020202020")
            traceMdmProduct.setCreatedBy("user2020202020");

        //EXT编码
        traceMdmProduct.setExtCode(traceMdmProductImportDto.getProdCode());
        //创建时间
        traceMdmProduct.setCreatedTime(new Date());
        //状态
        traceMdmProduct.setState(1);
        traceMdmProduct.setIsDeleted(0);
        traceMdmProduct.setVersion(0);
        return traceMdmProduct;

    }
}
