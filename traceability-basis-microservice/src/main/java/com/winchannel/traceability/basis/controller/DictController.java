package com.winchannel.traceability.basis.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.user.model.Dict;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.basis.service.DictService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/5/1415:34
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/dict")
@Api(tags = "字典管理")
public class DictController {

    @Autowired
    DictService dictService;
    @Autowired
    StringRedisTemplate stringRedisTemplate;

    @ApiOperation(value="把字典表数据存入redis", notes="）",produces = "application/json")
    @PostMapping(value = "/saveDictToRedis")
    public ResponseResult saveDictToRedis(){
        try {
            QueryWrapper<Dict> queryWrapper=new QueryWrapper();
            queryWrapper.eq("parent_code","0");
            List<Dict> list = dictService.list(queryWrapper);
            for (Dict dict : list) {
                QueryWrapper<Dict> queryWrapperChild=new QueryWrapper();
                queryWrapperChild.eq("parent_code",dict.getDictCode());
                List listMap = dictService.listMaps(queryWrapperChild);
                stringRedisTemplate.opsForValue().set(Constant.DICT+dict.getDictCode(), JSON.toJSONString(listMap) );
            }
            return new ResponseResult();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }



    @ApiOperation(value="从redis里获取字典值", notes="）",produces = "application/json")
    @PostMapping(value = "/getDictToRedis")
    public ResponseResult getDictToRedis( String dictType){
        try {

            String s = stringRedisTemplate.opsForValue().get(Constant.DICT + dictType);
            JSONArray objects = JSONObject.parseArray(s);
            return new ResponseResult(objects);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }
}
