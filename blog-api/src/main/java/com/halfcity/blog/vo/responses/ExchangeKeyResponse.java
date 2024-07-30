package com.halfcity.blog.vo.responses;

import lombok.Data;

@Data
public class ExchangeKeyResponse {

    private String key;

    private Integer timestamp;

    private String magic;

    private String sign;
}
