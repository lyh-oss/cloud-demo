package com.atwang.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

//全局过滤器
@Component
@Slf4j
public class RtGlobalFilter implements GlobalFilter, Ordered {
    @Override
    public int getOrder() {
        return 0;
    }
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        String uri = request.getURI().toString();
        long start = System.currentTimeMillis();
        log.info("请求开始：【{}】,时间：{}",uri,start);
        //==============以上是前置逻辑========================

        Mono<Void> filter = chain.filter(exchange)
                .doFinally((result)->{
                    long end = System.currentTimeMillis();
                    log.info("请求结束：【{}】,耗时：{}",uri,end-start);
                });//放行，10s
        //============响应式编程和mvc里面的过滤器不一样，不会等待放行，它是异步的===========
        //============所以写在下面的不是后置逻辑，doFinally里面的才是后置逻辑==========

        return filter;
    }
}
