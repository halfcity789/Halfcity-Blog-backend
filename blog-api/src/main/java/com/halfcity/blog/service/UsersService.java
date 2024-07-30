package com.halfcity.blog.service;

import com.halfcity.blog.dao.pojo.SysUser;

public interface UsersService {
    SysUser checkToken(String token);
}
