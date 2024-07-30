package com.halfcity.blog.controller;

import com.halfcity.blog.service.AuthService;
import com.halfcity.blog.service.SysUserService;
import com.halfcity.blog.utils.RSAKeyManager;
import com.halfcity.blog.vo.responses.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private AuthService authService;
    @Autowired
    private RSAKeyManager rsaKeyManager;

    @GetMapping("/authUser")
    public Response userAuth(@RequestHeader("Authorization") String token) {
        return sysUserService.findUserByToken(token);
    }

    @GetMapping("/preauth")
    public Response userPreAuth() {
        return Response.success("成功通过预验证", null);
    }

    @PostMapping("/public_key")
    public Response getPublicKey() {
        //TODO: 使用Redis实现动态公钥
        return Response.success("公钥已输出", rsaKeyManager.getPublicKeyBase64());
    }

}
