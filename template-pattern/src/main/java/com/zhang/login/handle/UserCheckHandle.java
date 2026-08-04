package com.zhang.login.handle;

import com.zhang.common.Result;
import com.zhang.common.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author 清欢渡.
 * {@code @date} 2026/7/25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserCheckHandle implements LoginCheckHandler{


    @Override
    public int getPriority() {
        return 1;
    }

    @Override
    public Result check(LoginRequest loginRequest) {
        User user = loginRequest.getUser();
        if (user == null) {
            log.info("账户校验失败；账户不存在");
            return Result.fail("账户校验失败；账户不存在");
        }
        log.info("账户校验通过");
        return Result.success();
    }
}
