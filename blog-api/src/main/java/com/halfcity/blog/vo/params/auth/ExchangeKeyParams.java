package com.halfcity.blog.vo.params.auth;

import lombok.Data;

@Data
public class ExchangeKeyParams {

    private String publicKey;

    private Integer timestamp;

    private String magic;
}
