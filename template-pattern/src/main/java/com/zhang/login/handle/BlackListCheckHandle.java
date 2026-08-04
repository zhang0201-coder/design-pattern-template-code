package com.zhang.login.handle;

import com.zhang.common.Result;
import com.zhang.common.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 黑名单处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BlackListCheckHandle implements LoginCheckHandler {

    private final UserMapper userMapper;

    @Override
    public int getPriority() {
        return 2;
    }

    @Override
    public Result check(LoginRequest loginRequest) {

        if (userMapper.isBlack(loginRequest.getUser().getUserId())) {
            log.info("黑名单校验失败");
            return Result.fail("黑名单校验失败");
        }
        log.info("黑名单校验通过");
        return Result.success();
    }
}
