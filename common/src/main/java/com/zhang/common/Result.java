package com.zhang.common;


import lombok.Builder;
import lombok.Data;

import java.util.Objects;

@Data
@Builder
public class Result {

    private Integer code;

    private Object data;

    private String msg;


    public static Result success() {
        return Result.builder().msg("success").code(CodeType.SUCCESS).build();
    }

    public static  Result success(Object data) {
        return Result.builder().data(data).code(CodeType.SUCCESS).data(data).build();
    }

    public static Result success(Object data, String msg) {
        return Result.builder().data(data).code(CodeType.SUCCESS).msg(msg).build();
    }

    public static  Result fail() {
        return Result.builder().code(CodeType.FAIL).msg("fail").build();
    }

    public static  Result fail(String msg) {
        return Result.builder().code(CodeType.FAIL).msg(msg).build();
    }

    public static Result unauthorized(String msg) {
        return Result.builder().code(CodeType.UNAUTHORIZED).msg(msg).build();
    }

    public static Result fail(String template, Object... args) {
        String msg = String.format(template.replace("{}", "%s"), args);
        return Result.builder()
                .code(CodeType.FAIL)
                .msg(msg)
                .build();
    }

    public static boolean isSuccess(Result result) {
        return result != null && Objects.equals(result.getCode(), CodeType.SUCCESS);
    }

    private static class CodeType {

        private static final Integer SUCCESS = 200;

        private static final Integer FAIL = 400;

        private static final Integer UNAUTHORIZED = 401;
    }

}
