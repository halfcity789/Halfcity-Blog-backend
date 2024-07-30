package com.halfcity.blog.service;

import com.halfcity.blog.vo.params.auth.ExchangeKeyParams;
import com.halfcity.blog.vo.responses.ExchangeKeyResponse;

public interface AuthService {
    ExchangeKeyResponse exchangeKey(ExchangeKeyParams exchangeKeyParams);
}
