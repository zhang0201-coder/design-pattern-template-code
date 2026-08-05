package com.zhang.login.template;

import com.zhang.common.RedisUtil;
import com.zhang.common.Result;
import com.zhang.common.User;
import com.zhang.common.UserMapper;
import com.zhang.config.JwtUtil;
import com.zhang.login.enums.LoginTypeEnum;
import com.zhang.login.handle.LoginCheckFactory;
import com.zhang.login.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;


@Component
public class SMSLoginService extends LoginAbstract {

    private final UserMapper userMapper;
    private final UserService userService;

    @Autowired
    public SMSLoginService(
            LoginCheckFactory loginCheckFactory,
            UserMapper userMapper,
            RedisUtil redisUtil,
            JwtUtil jwtUtil,
            @Lazy UserService userService) {
        super(loginCheckFactory, redisUtil, jwtUtil);
        this.userMapper = userMapper;
        this.userService = userService;
    }

    @Override
    public LoginTypeEnum getLoginType() {
        return LoginTypeEnum.SMS;
    }

    @Override
    public Result doLogin(User user, String content) {
        if (userService.verifyAndConsumeSmsCode(user.getPhone(), content)) {
            return Result.success("手机号登录成功");
        }
        return Result.fail("验证码错误或已过期");
    }

    @Override
    public User getUser(String key) {
        return userMapper.getUserByPhone(key);
    }
}
