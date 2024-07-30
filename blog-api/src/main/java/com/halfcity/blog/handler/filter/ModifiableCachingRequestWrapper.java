package com.halfcity.blog.handler.filter;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Setter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.*;
import java.nio.charset.StandardCharsets;

@Setter
public class ModifiableCachingRequestWrapper extends ContentCachingRequestWrapper {
    // 替换后的明文
    private byte[] body;

    public ModifiableCachingRequestWrapper(HttpServletRequest request) {
        super(request);
        cacheInputStream();
    }

    private void cacheInputStream(){
        try (ServletInputStream is = super.getInputStream()) {
            byte[] buffer = new byte[1024];
            while (is.read(buffer) != -1) {
                // just read
            }
        } catch (IOException e) {
            throw new RuntimeException("error when caching request");
        }
    }

    /* ———— 如果已替换，就返回明文；否则返回缓存的原始字节 ———— */
    @Override
    public ServletInputStream getInputStream() throws IOException {
        if (body != null) {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(body);
            return new ServletInputStream() {
                @Override public int read() { return byteArrayInputStream.read(); }
                @Override public boolean isFinished() { return byteArrayInputStream.available() == 0; }
                @Override public boolean isReady() { return true; }
                @Override public void setReadListener(ReadListener readListener) { }
            };
        }
        return super.getInputStream();   // 未替换时走缓存
    }

    @Override
    public BufferedReader getReader() throws IOException {
        return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
    }

    @Override
    public int getContentLength() {
        return body == null ? super.getContentLength() : body.length;
    }

    @Override
    public long getContentLengthLong() {
        return body == null ? super.getContentLengthLong() : body.length;
    }
}
