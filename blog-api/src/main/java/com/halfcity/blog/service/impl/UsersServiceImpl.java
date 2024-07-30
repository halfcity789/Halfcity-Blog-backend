package com.halfcity.blog.service.impl;

import com.alibaba.fastjson.JSON;
import com.halfcity.blog.dao.pojo.SysUser;
import com.halfcity.blog.service.SysUserService;
import com.halfcity.blog.service.UsersService;
import com.halfcity.blog.utils.JWTUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UsersServiceImpl implements UsersService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private SysUserService sysUserService;

    @Override
    public SysUser checkToken(String token) {
        if (!JWTUtils.checkToken(token)) {
            return null;
        }
        String userJson = redisTemplate.opsForValue().get("TOKEN_" + token);
        if (StringUtils.isBlank(userJson)) {
            return null;
        }
        SysUser sysUser = JSON.parseObject(userJson, SysUser.class);

        log.info("userId: {}", sysUser.getId());
        log.info("userLastLoginDate: {}", new DateTime(sysUser.getLastLoginDate()).toString("YYYY-MM-dd HH:MM:ss"));
        sysUserService.updateLastLoginDate(sysUser.getId());

        return sysUser;
    }
}
