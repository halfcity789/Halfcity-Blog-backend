package com.halfcity.blog.handler.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.halfcity.blog.exception.ParamsDecryptException;
import com.halfcity.blog.exception.ParamsEncryptException;
import com.halfcity.blog.utils.AESUtil;
import com.halfcity.blog.utils.HashUtils;
import com.halfcity.blog.utils.RSAKeyManager;
import com.halfcity.blog.vo.responses.EncryptRequest;
import com.halfcity.blog.vo.responses.EncryptResponse;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;


@Slf4j
@Component
@Order(1)
public class CryptoFilter implements Filter {

    private static final String salt = "blog!@#hash_-_123sign";
    private static final List<String> EXCLUDE_URLS = Arrays.asList(
            "/auth/public_key"
    );

    @Autowired
    RSAKeyManager rsaKeyManager;

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        log.info("=================== receive request ===================");
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response= (HttpServletResponse) servletResponse;

        if (EXCLUDE_URLS.stream().anyMatch(request.getRequestURI()::contains)) {
            filterChain.doFilter(request, response);
            return;
        }

//        ContentCachingRequestWrapper requestWrapper=  new ContentCachingRequestWrapper(request);
        ModifiableCachingRequestWrapper requestWrapper = new ModifiableCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        String clientPublicKey = null;
        if ("POST".equalsIgnoreCase(request.getMethod()) || "GET".equalsIgnoreCase(request.getMethod())) {
            clientPublicKey = decryptRequest(requestWrapper);
        }
        filterChain.doFilter(requestWrapper, responseWrapper);

        encryptResponse(responseWrapper, clientPublicKey);
        responseWrapper.copyBodyToResponse();
        log.info("=================== request end ===================");
    }

    private void encryptResponse(ContentCachingResponseWrapper responseWrapper, String clientPublicKey) throws ParamsEncryptException{
        try {
            log.info("response encrypting");
            byte[] responseBody = responseWrapper.getContentAsByteArray();
            if (responseBody.length == 0) {
                return;
            }

            String originalResponse = new String(responseBody, StandardCharsets.UTF_8);

            // 生成随机AES密钥和IV
            String aesKey = AESUtil.generateKeyBase64();
            String iv = AESUtil.generateIVBase64();

            // 加密响应数据
            String encryptedData = AESUtil.encrypt(originalResponse, aesKey, iv);

            // 使用客户端公钥加密AES密钥
            // 注意：实际应用中需要根据客户端标识获取对应的公钥
            String encryptedKey = rsaKeyManager.encryptWithPublicKey(aesKey, clientPublicKey);

            // 构建加密响应
            SecureRandom secureRandom = new SecureRandom();
            byte[] nonce = new byte[24];
            secureRandom.nextBytes(nonce);

            EncryptResponse encryptResponse = new EncryptResponse();

            long timestamp = System.currentTimeMillis();
            encryptResponse.setEncryptedData(encryptedData);
            encryptResponse.setEncryptedKey(encryptedKey);
            encryptResponse.setTimestamp(timestamp);
            encryptResponse.setIv(Base64.getEncoder().encodeToString(nonce) + iv);
            encryptResponse.setSignature(Base64.getEncoder().encodeToString((HashUtils.SHA3_256Encode(
                            encryptedData + encryptedKey + timestamp + iv + salt
                    )).getBytes()));

            // 转换为JSON
            String responseJson = new ObjectMapper().writeValueAsString(encryptResponse);
            byte[] encryptedResponseBody = responseJson.getBytes(StandardCharsets.UTF_8);

            // 更新响应
            responseWrapper.resetBuffer();
            responseWrapper.setContentType(MediaType.APPLICATION_JSON_VALUE);
            responseWrapper.setContentLength(encryptedResponseBody.length);
            responseWrapper.getOutputStream().write(encryptedResponseBody);

            log.info("response encrypting end");
        } catch (Exception e) {
            throw new ParamsEncryptException("响应加密失败");
        }
    }

    private String decryptRequest(ModifiableCachingRequestWrapper requestWrapper) throws ParamsDecryptException{
        try {
            log.info("request decrypting");
            byte[] requestBody = requestWrapper.getContentAsByteArray();
            if (requestBody.length == 0) {
                return null;
            }

            String requestBodyStr = new String(requestBody, StandardCharsets.UTF_8);
            EncryptRequest encryptRequest = new ObjectMapper().readValue(requestBodyStr, EncryptRequest.class);

            validateTimestamp(encryptRequest.getTimestamp());
//            validateSignature(encryptRequest);

            String aesKey = rsaKeyManager.decryptWithPrivateKey(encryptRequest.getEncryptedKey());
            String clientPublicKey = rsaKeyManager.decryptWithPrivateKey(encryptRequest.getPublicKey());

            // 解密数据
            String decryptedData = AESUtil.decrypt(encryptRequest.getEncryptedData(), aesKey, encryptRequest.getIv());

            // 替换请求体
            requestWrapper.setBody(decryptedData.getBytes(StandardCharsets.UTF_8));
            log.info("request decrypting end");

            return clientPublicKey;
        } catch (Exception e) {
            throw new ParamsEncryptException(e.getMessage());
        }
    }

    /**
     * 验证时间戳防止重放攻击
     */
    private void validateTimestamp(long timestamp) throws ParamsDecryptException {
        long currentTime = System.currentTimeMillis();
        if (Math.abs(currentTime - timestamp) > 5 * 60 * 1000) { // 5分钟有效期
            throw new ParamsDecryptException("请求已过期");
        }
    }

    /**
     * 验证请求签名
     */
    private void validateSignature(EncryptRequest request) throws ParamsDecryptException {
        // 实现签名验证逻辑
        String computedSign = HashUtils.SHA3_256Encode(
                request.getEncryptedData() +
                request.getEncryptedKey() +
                request.getIv() +
                request.getTimestamp().toString() + salt
        );

        if (!computedSign.equals(Arrays.toString(Base64.getDecoder().decode(request.getSignature())))) {
            throw new ParamsDecryptException("签名验证失败");
        }
    }

}
