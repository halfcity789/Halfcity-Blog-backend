package com.halfcity.blog.vo.responses;

import lombok.Data;

@Data
public class EncryptRequest {

    private String encryptedData;

    private String encryptedKey;

    private String publicKey;

    private Long timestamp;

    private String signature;

    private String iv;
}
