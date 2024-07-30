package com.halfcity.blog.service.impl;

import com.halfcity.blog.service.AuthService;
import com.halfcity.blog.vo.params.auth.ExchangeKeyParams;
import com.halfcity.blog.vo.responses.ExchangeKeyResponse;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    @Override
    public ExchangeKeyResponse exchangeKey(ExchangeKeyParams exchangeKeyParams) {
        return null;
    }
}
