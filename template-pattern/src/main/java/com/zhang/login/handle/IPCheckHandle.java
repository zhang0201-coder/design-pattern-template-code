package com.zhang.login.handle;

import com.zhang.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * IP校验
 */
@Slf4j
@Component
public class IPCheckHandle implements LoginCheckHandler{
    @Override
    public int getPriority() {
        return 0;
    }

    @Override
    public Result check(LoginRequest loginRequest) {
        boolean empty = loginRequest.getIp().isEmpty();
        if (empty) {
            log.info("ip校验失败");
            return Result.fail("ip校验失败");
        }
        log.info("ip校验通过");
        return Result.success();
    }
}
