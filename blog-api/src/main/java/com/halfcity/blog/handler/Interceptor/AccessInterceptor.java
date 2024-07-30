package com.halfcity.blog.handler.Interceptor;

import com.alibaba.fastjson.JSON;
import com.halfcity.blog.service.BlacklistService;
import com.halfcity.blog.utils.IPUtils;
import com.halfcity.blog.vo.ErrorCode;
import com.halfcity.blog.vo.responses.Response;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;


@Component
@Slf4j
@Order(1)
public class AccessInterceptor implements HandlerInterceptor {

    private final BlacklistService blacklistService;
    private final RedisTemplate<String, Integer> redisTemplate;

    @Autowired
    public AccessInterceptor(BlacklistService blacklistService, RedisTemplate<String, Integer> redisTemplate) {
        this.blacklistService = blacklistService;
        this.redisTemplate = redisTemplate;
    }

    private static final Integer expiration = 60;// 一分钟
    private static final Integer limitRequestTime = 60; // 60次
    private static final String[] browserKeywords = {"Mozilla", "Chrome", "Safari", "Opera", "Edge", "MSIE", "Trident", "curl"};

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,@NonNull HttpServletResponse response,@NonNull Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String connectIp = request.getRemoteAddr();
        String realIp = IPUtils.getIpAddr(request);
        log.info("=================== receive request ===================");
        log.info("connect ip: {}", connectIp);
        log.info("possible real ip: {}", realIp);
        log.info("request method: {}", request.getMethod());
        String userAgent = request.getHeader("User-Agent");
        log.info("User-Agent: {}", userAgent);

        if (blacklistService.isFound(Arrays.asList(connectIp, realIp))) {
            log.warn("request ip in black list");
            Response responseVo = Response.fail(ErrorCode.IN_BLACK_IP_LIST.getCode(), ErrorCode.IN_BLACK_IP_LIST.getMessage());
            return returnResult(responseVo, response);
        } else {
            if (Objects.equals(connectIp, realIp)) {
                increaseRequestTimes(connectIp);
                return isValidUserAgent(userAgent, response, Collections.singletonList(connectIp));
            }else {
                increaseRequestTimes(connectIp);
                increaseRequestTimes(realIp);
                return isValidUserAgent(userAgent, response, Arrays.asList(connectIp, realIp));
            }
        }
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request,@NonNull HttpServletResponse response,@NonNull Object handler, Exception ex) {
        String connectIp = request.getRemoteAddr();
        String realIp = IPUtils.getIpAddr(request);
        checkRequestTimes(connectIp, redisTemplate.opsForValue().get("IP_" + connectIp));
        checkRequestTimes(realIp, redisTemplate.opsForValue().get("IP_" + realIp));

        log.info("=================== request end ===================");
    }

    private boolean returnResult(Response responseVo, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().print(JSON.toJSONString(responseVo));
        return responseVo.getSuccess();
    }

    private void increaseRequestTimes(String ip) {
        if (Boolean.TRUE.equals(redisTemplate.hasKey("IP_" + ip))) {
            redisTemplate.opsForValue().increment("IP_" + ip, 1);
        }else {
            redisTemplate.opsForValue().set("IP_" + ip, 1, expiration, TimeUnit.SECONDS);
        }
    }

    private void checkRequestTimes(String ip, Integer requestTime) {
        if (requestTime >= limitRequestTime) {
            log.info("add {} into black ip list", ip);
            blacklistService.add(ip);
        }
    }

    private boolean isValidUserAgent(String userAgent, HttpServletResponse response, List<String> ips) throws IOException {
        for (String keyword : browserKeywords) {
            if (userAgent.contains(keyword)) {
                return true;
            }
        }
        log.warn("request user-agent is invalid");
        blacklistService.add(ips);

        Response responseVo = Response.fail(ErrorCode.IN_BLACK_IP_LIST.getCode(), ErrorCode.IN_BLACK_IP_LIST.getMessage());
        return returnResult(responseVo, response);
    }
}
