package com.halfcity.blog.service;

import com.halfcity.blog.vo.responses.Response;
import com.halfcity.blog.vo.params.LoginParams;

public interface LoginService {
    Response login(LoginParams loginParams);

    Response logout(String token);
}
