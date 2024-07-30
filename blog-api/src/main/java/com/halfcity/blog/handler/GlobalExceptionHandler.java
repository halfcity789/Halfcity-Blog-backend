package com.halfcity.blog.handler;

import com.halfcity.blog.vo.ErrorCode;
import com.halfcity.blog.vo.responses.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MissingRequestHeaderException.class)
    @ResponseBody
    public Response missTokenHeaderExceptionHandler(MissingRequestHeaderException e) {
        log.error("发生异常: ", e);
        return Response.fail(ErrorCode.PARAMS_ERROR.getCode(), ErrorCode.PARAMS_ERROR.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseBody
    public Response noResourceFoundExceptionHandler(NoResourceFoundException e) {
        log.error("发生异常: ", e);
        return Response.fail(ErrorCode.CONTENT_NOT_FOUND.getCode(), ErrorCode.CONTENT_NOT_FOUND.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseBody
    public Response methodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        log.error("发生异常", e);
        return Response.fail(ErrorCode.PARAMS_ERROR.getCode(), ErrorCode.PARAMS_ERROR.getMessage());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseBody
    public Response httpMediaTypeNotSupportedExceptionHandler(HttpMediaTypeNotSupportedException e) {
        log.error("发生异常: ", e);
        return Response.fail(ErrorCode.UNSUPPORTED_REQUEST_TYPE.getCode(), ErrorCode.UNSUPPORTED_REQUEST_TYPE.getMessage());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseBody
    public Response httpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        log.error("发生异常", e);
        return Response.fail(ErrorCode.UNSUPPORTED_REQUEST_TYPE.getCode(), ErrorCode.UNSUPPORTED_REQUEST_TYPE.getMessage());
    }

    @ExceptionHandler(NullPointerException.class)
    @ResponseBody
    public Response contentNotFoundExceptionHandler(NullPointerException e) {
        log.error("发生异常: ", e);
        return Response.fail(ErrorCode.CONTENT_NOT_FOUND.getCode(), ErrorCode.CONTENT_NOT_FOUND.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseBody
    public Response invalidRequestParametersExceptionHandler(HttpMessageNotReadableException e) {
        log.error("发生异常: ", e);
        return Response.fail(ErrorCode.PARAMS_ERROR.getCode(), ErrorCode.PARAMS_ERROR.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public Response unknownExceptionHandler(Exception e) {
        log.error("发生异常: ", e);
        return Response.fail(ErrorCode.UNKNOWN_ERROR.getCode(), ErrorCode.UNKNOWN_ERROR.getMessage());
    }

}
