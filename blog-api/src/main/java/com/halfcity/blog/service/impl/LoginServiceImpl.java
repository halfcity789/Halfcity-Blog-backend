package com.halfcity.blog.service.impl;

import com.alibaba.fastjson.JSON;
import com.halfcity.blog.dao.pojo.SysUser;
import com.halfcity.blog.service.LoginService;
import com.halfcity.blog.service.SysUserService;
import com.halfcity.blog.utils.HashUtils;
import com.halfcity.blog.utils.JWTUtils;
import com.halfcity.blog.vo.ErrorCode;
import com.halfcity.blog.vo.responses.Response;
import com.halfcity.blog.vo.params.LoginParams;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class LoginServiceImpl implements LoginService {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // SHA256Encrypt("halfcity")
    private static final String salt = "577bc9797783d58d47a076e5cf73464347e718f0724724fad853b56f085a1785";

    @Override
    public Response login(LoginParams loginParams) {
        log.info("user: {}", loginParams.getUsername());
        String username = loginParams.getUsername();
        String password = loginParams.getPassword();
        if (StringUtils.isBlank(username) || StringUtils.isBlank(password)) {
            log.warn("username or password is blank");
            return Response.fail(ErrorCode.PARAMS_ERROR.getCode(), ErrorCode.PARAMS_ERROR.getMessage());
        }

        password = HashUtils.SHA256Encode(password + salt);

        SysUser sysUser = sysUserService.findUserByUsernameAndPasswd(username, password);
        if (sysUser == null) {
            log.warn("wrong username or password");
            return Response.fail(ErrorCode.USERNAME_PASSWD_NOT_RIGHT.getCode(), ErrorCode.USERNAME_PASSWD_NOT_RIGHT.getMessage());
        }
        if (!Objects.equals(sysUser.getStatus(), "enable")) {
            log.warn("user is disabled");
            return Response.fail(ErrorCode.USER_IS_DISABLE.getCode(), ErrorCode.USER_IS_DISABLE.getMessage());
        }
        String token = JWTUtils.generateToken(sysUser.getId(), sysUser.getAdmin());
        redisTemplate.opsForValue().set("TOKEN_" + token, JSON.toJSONString(sysUser), JWTUtils.jwtExpiration, TimeUnit.MILLISECONDS);

        return Response.success("成功登录", token);
    }

    @Override
    public Response logout(String token) {
        log.info("userId: {}", redisTemplate.opsForValue().get("TOKEN_" + token));
        redisTemplate.delete("TOKEN_" + token);
        return Response.success("成功登出", null);
    }
}
