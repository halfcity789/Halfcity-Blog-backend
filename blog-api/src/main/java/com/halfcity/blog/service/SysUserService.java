package com.halfcity.blog.service;


import com.halfcity.blog.dao.pojo.SysUser;
import com.halfcity.blog.vo.responses.Response;

public interface SysUserService {

    SysUser findUserByUsernameAndPasswd(String username, String password);

    Response findUserByToken(String token);

    void updateLastLoginDate(Long sysUserId);
}
