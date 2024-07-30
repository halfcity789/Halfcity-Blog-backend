package com.halfcity.blog.handler.filter;

import com.halfcity.blog.handler.MeltdownHandler;
import jakarta.servlet.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class MeltdownFilter implements Filter {

    private final MeltdownHandler meltdownHandler;

    @Autowired
    public MeltdownFilter(MeltdownHandler meltdownHandler) {
        this.meltdownHandler = meltdownHandler;
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {

    }
}
