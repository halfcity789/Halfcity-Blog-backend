package com.halfcity.blog.controller;

import com.halfcity.blog.service.LoginService;
import com.halfcity.blog.vo.responses.Response;
import com.halfcity.blog.vo.params.LoginParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/login")
public class LoginController {

    @Autowired
    private LoginService loginService;

    @PostMapping
    public Response login(@RequestBody LoginParams loginParams) {
        return loginService.login(loginParams);
    }
}
