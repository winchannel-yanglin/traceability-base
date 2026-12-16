package com.winchannel.traceability.gateway.filter;
import lombok.extern.slf4j.Slf4j;
import org.reactivestreams.Publisher;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/5/2115:11
 */
@Component
@Slf4j
public class ResFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
//        ServerHttpResponse originalResponse = exchange.getResponse();
//        DataBufferFactory bufferFactory = originalResponse.bufferFactory();
//        ServerHttpResponseDecorator decoratedResponse = new ServerHttpResponseDecorator(originalResponse) {
//            @Override
//            public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {
//                if (body instanceof Flux) {
//                    Flux<? extends DataBuffer> fluxBody = (Flux<? extends DataBuffer>) body;
//
//                    return super.writeWith(fluxBody.buffer().map(dataBuffers -> {
//
//                        DataBufferFactory dataBufferFactory = new DefaultDataBufferFactory();
//                        DataBuffer join = dataBufferFactory.join(dataBuffers);
//
//                        byte[] content = new byte[join.readableByteCount()];
//
//                        join.read(content);
//                        // 释放掉内存
//                        DataBufferUtils.release(join);
//                        String str = new String(content);
////                        log.info("加密前字符串{}："+str);
////                        String encryptStr = Base64.getEncoder().encodeToString(EncryptUtil.encrypt(str));
////                        log.info("加密后字符串{}："+encryptStr);
//
//                        String encryptStr=str;
//                        originalResponse.getHeaders().setContentLength(encryptStr.getBytes().length);
//
//                        return bufferFactory.wrap(encryptStr.getBytes());
//                    }));
//
//                }
//                // if body is not a flux. never got there.
//                return super.writeWith(body);
//            }
//        };
//        // replace response with decorator
//        return chain.filter(exchange.mutate().response(decoratedResponse).build());
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
