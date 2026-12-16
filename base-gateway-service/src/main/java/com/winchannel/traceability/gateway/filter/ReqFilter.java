package com.winchannel.traceability.gateway.filter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.helper.JwtHelper;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.factory.rewrite.CachedBodyOutputMessage;
import org.springframework.cloud.gateway.support.BodyInserterContext;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.HttpMessageReader;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.BodyInserter;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.HandlerStrategies;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Component
@Slf4j
public class ReqFilter implements GlobalFilter, Ordered {

    @Autowired
    StringRedisTemplate stringRedisTemplate;
    @Resource
    RestTemplate restTemplate;

    private AntPathMatcher antPathMatcher= new AntPathMatcher();

    private static String basisAuth="Basic bGRhODIwODpQJU0+VjJkLU4jZW5jJj5sRmp9c2IvRyhjaSkvQWJ7RWdUVQ==";

    private static final List<HttpMessageReader<?>> messageReaders = HandlerStrategies.withDefaults().messageReaders();


    ServerHttpRequestDecorator decorate(ServerWebExchange exchange, HttpHeaders headers, CachedBodyOutputMessage outputMessage) {
        return new ServerHttpRequestDecorator(exchange.getRequest()) {
            public HttpHeaders getHeaders() {
                long contentLength = headers.getContentLength();
                HttpHeaders httpHeaders = new HttpHeaders();
                httpHeaders.putAll(super.getHeaders());
                if (contentLength > 0L) {
                    httpHeaders.setContentLength(contentLength);
                } else {
                    httpHeaders.set("Transfer-Encoding", "chunked");
                }
                return httpHeaders;
            }
            public Flux<DataBuffer> getBody() {
                return outputMessage.getBody();
            }
        };
    }


    private Mono<Void> returnMononew(GatewayFilterChain chain,ServerWebExchange exchange){
        return chain.filter(exchange).then(Mono.fromRunnable(()->{
        }));
    }
    private Mono<Void> readBody(ServerWebExchange exchange, GatewayFilterChain chain) {
        //重新构造request，参考ModifyRequestBodyGatewayFilterFactory
        ServerRequest serverRequest = ServerRequest.create(exchange, HandlerStrategies.withDefaults().messageReaders());
        MediaType mediaType = exchange.getRequest().getHeaders().getContentType();
        //重点
        Mono<String> modifiedBody = serverRequest.bodyToMono(String.class).flatMap(body -> {
            //因为约定了终端传参的格式，所以只考虑json的情况，如果是表单传参，请自行增加
            if (MediaType.APPLICATION_JSON.isCompatibleWith(mediaType) || MediaType.APPLICATION_JSON_UTF8.isCompatibleWith(mediaType)
            || MediaType.APPLICATION_ATOM_XML.isCompatibleWith(mediaType) ) {
                String newBody = null;
                try{
                    // 解密body
//                    newBody = DecryptUtil.decipher(body);
                    newBody=body;
                }catch (Exception e){
                    e.getMessage();
                }
                return Mono.just(newBody);
            }
            return Mono.empty();
        });
        BodyInserter bodyInserter = BodyInserters.fromPublisher(modifiedBody, String.class);
        HttpHeaders headers = new HttpHeaders();
        headers.putAll(exchange.getRequest().getHeaders());
        //猜测这个就是之前报400错误的元凶，之前修改了body但是没有重新写content length
        headers.remove("Content-Length");
        CachedBodyOutputMessage outputMessage = new CachedBodyOutputMessage(exchange, headers);
        return bodyInserter.insert(outputMessage, new BodyInserterContext()).then(Mono.defer(() -> {
            ServerHttpRequest decorator = this.decorate(exchange, headers, outputMessage);
            return returnMononew(chain, exchange.mutate().request(decorator).build());
        }));
    }
    private Mono<Void> readBodyForApp(ServerWebExchange exchange, GatewayFilterChain chain) {
        //重新构造request，参考ModifyRequestBodyGatewayFilterFactory
        ServerRequest serverRequest = ServerRequest.create(exchange, HandlerStrategies.withDefaults().messageReaders());
        MediaType mediaType = exchange.getRequest().getHeaders().getContentType();
        //重点
        Mono<String> modifiedBody = serverRequest.bodyToMono(String.class).flatMap(body -> {
            //因为约定了终端传参的格式，所以只考虑json的情况，如果是表单传参，请自行增加
            if (MediaType.APPLICATION_JSON.isCompatibleWith(mediaType) || MediaType.APPLICATION_JSON_UTF8.isCompatibleWith(mediaType)) {
                String newBody = null;
                try{
                    // 解密body
//                    newBody = DecryptUtil.decipher(body);
                    JSONObject jsonObject = JSONObject.parseObject(body);
                    String custCodeData = restTemplate.postForObject("http://basis-microservice/api/traceability/auth/loginForB2B/" + jsonObject.getString("custCode"), null, String.class);
                    JSONObject jsonRet = JSONObject.parseObject(custCodeData);
                    JSONObject datas = JSONObject.parseObject(jsonRet.getString("data"));

                    Consumer<HttpHeaders> httpHeaders = httpHeader -> {
                        httpHeader.set("token", datas.getString("token"));
                    };
                    ServerHttpRequest serverHttpRequest = exchange.getRequest().mutate().headers(httpHeaders).build();
                    exchange.mutate().request(serverHttpRequest).build();
                    newBody=body;
                }catch (Exception e){
                    e.getMessage();
                }
                return Mono.just(newBody);
            }
            return Mono.empty();
        });
        BodyInserter bodyInserter = BodyInserters.fromPublisher(modifiedBody, String.class);
        HttpHeaders headers = new HttpHeaders();
        headers.putAll(exchange.getRequest().getHeaders());
        //猜测这个就是之前报400错误的元凶，之前修改了body但是没有重新写content length
        headers.remove("Content-Length");
        CachedBodyOutputMessage outputMessage = new CachedBodyOutputMessage(exchange, headers);
        return bodyInserter.insert(outputMessage, new BodyInserterContext()).then(Mono.defer(() -> {
            ServerHttpRequest decorator = this.decorate(exchange, headers, outputMessage);
            return returnMononew(chain, exchange.mutate().request(decorator).build());
        }));
    }

    @SneakyThrows
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        String path = request.getURI().getPath(); // 当前调用方法的url
        HttpHeaders headers = request.getHeaders();
        log.info("HttpMethod:{},Url:{}", request.getMethod(), request.getURI().getRawPath());
        // 阻断公网 Actuator / Gateway 管理面（含 discovery 转发到下游的 /**/actuator/**）
        if (antPathMatcher.match("/**/actuator/**", path)
                || antPathMatcher.match("/actuator/**", path)
                || antPathMatcher.match("/**/actuator", path)
                || antPathMatcher.match("/actuator", path)) {
            response.setStatusCode(HttpStatus.NOT_FOUND);
            return response.setComplete();
        }
        //  检查白名单（配置）最好把不拦截路径放入配置文件，此处通过正则
        if(antPathMatcher.match("/**/api/traceability/auth/**",path)){
            return readBody(exchange, chain);
        }
        //  检查白名单（配置）最好把不拦截路径放入配置文件，此处通过正则
        if(antPathMatcher.match("/business-microservice/qr",path)){
            return readBody(exchange, chain);
        }
        //上传下载
        if(antPathMatcher.match("/**/api/traceability/upload/**",path)){
            return chain.filter(exchange);
        }
        if(antPathMatcher.match("/business-microservice/api/qr",path)){
            return chain.filter(exchange);
        }
        //同步RTM新注册门店至溯源接口
        if(antPathMatcher.match("/**/api/traceability/user/receiveRtmPoiInfo",path)){
            return chain.filter(exchange);
        }
        // SAP接口 不拦截
//        if(antPathMatcher.match("/**/api/traceability/mdmSync/**",path)){
//            return readBody(exchange, chain);
//        }
        if(antPathMatcher.match("/**/api/traceability/mdmSync/**",path)){
//            if(!basisAuth.equals(headers.get("Authorization").get(0))){
//                return getVoidMonoUser(response);
//            }
            return chain.filter(exchange);
        }
        if(antPathMatcher.match("/**/app/traceability/spQrCode/**",path)){
            return readBodyForApp(exchange, chain);
        }
        if(antPathMatcher.match("/**/tail/interactive/**",path)){
            return chain.filter(exchange);
        }
        //门店上传接口
        if(antPathMatcher.match("/**/api/traceability/customerGps/uploadRelCustomerinfoAndGps",path)){
            return chain.filter(exchange);
        }

        //查询服务商仓库信息接口
        if(antPathMatcher.match("/**/api/traceability/qrCode/rtmOrderTmMasterData/selectCustomerGpsInfo",path)){
            return chain.filter(exchange);
        }
        //swagger ui 过滤，生产环境不可进行需将下面代码注释(访问路径少一层)
//        if(antPathMatcher.match("/**/**/swagger-ui.html",path)
//                ||antPathMatcher.match("/**/swagger-ui.html",path)
//                ||antPathMatcher.match("/**/**/api-docs",path)
//                ||antPathMatcher.match("/**/csrf",path)
//                ||antPathMatcher.match("/**/**/*.js",path)
//                ||antPathMatcher.match("/**/swagger-resources/**",path)
//                ||antPathMatcher.match("/**/webjars/**",path)
//                ||antPathMatcher.match("/gateway-service/**",path)
//                ||antPathMatcher.match("/**/**/**.css",path)){
//            return chain.filter(exchange);
//        }
        String token = request.getHeaders().getFirst("token");
        log.info("token:{}", token);

        if(StringUtil.isEmpty(token)){
            response.setStatusCode(HttpStatus.UNAUTHORIZED); // token为空返回错误信息
            return getVoidMono(response);
        }
        // 校验token是否过期
        Long expire = stringRedisTemplate.boundHashOps(Constant.USER_TOKEN + token).getExpire();
        if(expire<=0){
            response.setStatusCode(HttpStatus.UNAUTHORIZED); // token无效返回错误信息
            return getVoidMono(response);
        }
        // 处理参数
        MediaType contentType = headers.getContentType();
        long contentLength = headers.getContentLength();
        if (contentLength > 0) {
            if (MediaType.APPLICATION_JSON.equals(contentType) || MediaType.APPLICATION_JSON_UTF8.equals(contentType)) {
                return readBody(exchange, chain);
            }
        }
        stringRedisTemplate.expire(Constant.USER_TOKEN + token,JwtHelper.EXPIRATION_ONE_HOUR, TimeUnit.SECONDS);

        String userCode = stringRedisTemplate.opsForValue().get(Constant.USER_TOKEN + token);
        String userData = stringRedisTemplate.opsForValue().get(Constant.USER_CODE + userCode);
        if(!StringUtil.isEmpty(userData)){
            Map<String, Object> mapTypes = JSON.parseObject(userData);
            ObjectMapper objectMapper = new ObjectMapper();
            String jsonInfo = objectMapper.writeValueAsString(mapTypes.get("user"));
            User user= objectMapper.readValue(jsonInfo, User.class);
            stringRedisTemplate.expire(Constant.USER_CODE+user.getCode(),JwtHelper.EXPIRATION_ONE_HOUR, TimeUnit.SECONDS);

        }
        return chain.filter(exchange);

    }
    /**
     * token验证失败返回
     * @param
     * @return
     */
    private Mono<Void> getVoidMono(ServerHttpResponse serverHttpResponse) {
        serverHttpResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        ResponseResult commonResult = new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_401,"您的登录已超时，请重新登录！",null);
        DataBuffer dataBuffer = serverHttpResponse.bufferFactory().wrap(JSON.toJSONString(commonResult).getBytes());
        return serverHttpResponse.writeWith(Flux.just(dataBuffer));
    }

    /**
     * token验证失败返回
     * @param
     * @return
     */
    private Mono<Void> getVoidMonoUser(ServerHttpResponse serverHttpResponse) {
        serverHttpResponse.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        ResponseResult commonResult = new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1002,"username or password error",null);
        DataBuffer dataBuffer = serverHttpResponse.bufferFactory().wrap(JSON.toJSONString(commonResult).getBytes());
        return serverHttpResponse.writeWith(Flux.just(dataBuffer));
    }


    @Override
    public int getOrder() {
        return 0;
    }
}
