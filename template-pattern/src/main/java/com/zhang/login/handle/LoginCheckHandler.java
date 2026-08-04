package com.zhang.login.handle;

import com.zhang.common.Result;

/**
 * 责任链处理器接口
 */
public interface LoginCheckHandler {

    /**
     * 数值越小，优先级越高
     * @return 优先级
     */
    int getPriority();

    /**
     * 登录请求校验
     * @param loginRequest 登录请求
     * @return 是否校验通过
     */
    Result check(LoginRequest loginRequest);

}
