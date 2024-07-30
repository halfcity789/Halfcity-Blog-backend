package com.halfcity.blog.vo.responses;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Response {
    private boolean success;

    private int code;

    private String msg;

    private Object data;

    public boolean getSuccess() {
        return success;
    }

    public static Response success(String msg, Object data) {
        return new Response(true, 200, msg, data);
    }

    public static Response fail(int code, String msg) {
        return new Response(false, code, msg, null);
    }
}
