package com.halfcity.blog.handler.Interceptor;

import com.alibaba.fastjson.JSON;
import com.halfcity.blog.dao.pojo.SysUser;
import com.halfcity.blog.service.UsersService;
import com.halfcity.blog.utils.UserThreadLocal;
import com.halfcity.blog.vo.ErrorCode;
import com.halfcity.blog.vo.responses.Response;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Objects;

@Component
@Slf4j
@Order(2)
public class LoginInterceptor implements HandlerInterceptor {

    private final UsersService usersService;

    @Autowired
    public LoginInterceptor(UsersService usersService) {
        this.usersService = usersService;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,@NonNull HttpServletResponse response,@NonNull Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        log.info("=================== auth started ===================");
        String token = request.getHeader("Authorization");
        if (StringUtils.isBlank(token)) {
            log.info("token is empty");
            Response responseVo = Response.fail(ErrorCode.NO_LOGIN.getCode(), ErrorCode.NO_LOGIN.getMessage());
            return returnResult(responseVo, response);
        }
        log.info("token: {}", token);
        SysUser sysUser = usersService.checkToken(token);
        if (sysUser == null) {
            log.info("token is invalid");
            Response responseVo = Response.fail(ErrorCode.INVALID_TOKEN.getCode(), ErrorCode.INVALID_TOKEN.getMessage());
            return returnResult(responseVo, response);
        }
        if (!Objects.equals(sysUser.getStatus(), "enable")) {
            log.info("token is invalid");
            Response responseVo = Response.fail(ErrorCode.USER_IS_DISABLE.getCode(), ErrorCode.USER_IS_DISABLE.getMessage());
            return returnResult(responseVo, response);
        }
        UserThreadLocal.put(sysUser);
        log.info("verified");
        log.info("=================== auth end ===================");

        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request,@NonNull HttpServletResponse response,@NonNull Object handler, Exception ex) {
        UserThreadLocal.remove();
    }

    private boolean returnResult(Response responseVo, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().print(JSON.toJSONString(responseVo));
        return responseVo.getSuccess();
    }
}
