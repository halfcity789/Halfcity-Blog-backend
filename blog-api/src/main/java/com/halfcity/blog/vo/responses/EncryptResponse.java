package com.halfcity.blog.vo.responses;

import lombok.Data;

@Data
public class EncryptResponse {

    private String encryptedData;

    private String encryptedKey;

    private Long timestamp;

    private String iv;

    private String signature;
}
