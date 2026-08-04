package com.zhang.login.handle;

import com.zhang.common.RedisUtil;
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
public class UserLoginCountCheckHandler implements LoginCheckHandler {

    private final RedisUtil redisUtil;

    @Override
    public int getPriority() {
        return 3;
    }

    @Override
    public Result check(LoginRequest loginRequest) {
        User user = loginRequest.getUser();
        Integer count = (Integer) redisUtil.get("count:" + user.getUserId());
        if (count != null && count >= 5) {
            log.info("登录次数校验失败,次数{}" , count);
            return Result.fail("登录次数校验失败,次数{}" , count);
        }
        log.info("登录次数校验通过");
        return Result.success();
    }
}
