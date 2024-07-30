package com.halfcity.blog.config;

import com.halfcity.blog.handler.Interceptor.AccessInterceptor;
import com.halfcity.blog.handler.Interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;


@Configuration
public class WebMVCConfig implements WebMvcConfigurer {

    // 跨域配置
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**").allowedOrigins("https://localhost:5985", "https://192.168.110.158:5985");
    }

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Autowired
    private AccessInterceptor accessInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(accessInterceptor).addPathPatterns("/**");
        List<String> pathList = new ArrayList<>();
        pathList.add("/article/Publish");
        pathList.add("/article/Update");
        pathList.add("/article/Delete");
        pathList.add("/users/auth");
        registry.addInterceptor(loginInterceptor).addPathPatterns(pathList);
    }
}
