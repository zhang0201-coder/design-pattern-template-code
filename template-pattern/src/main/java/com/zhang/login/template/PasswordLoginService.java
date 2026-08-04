package com.zhang.login.template;

import com.zhang.common.RedisUtil;
import com.zhang.common.Result;
import com.zhang.common.User;
import com.zhang.common.UserMapper;
import com.zhang.config.JwtUtil;
import com.zhang.login.enums.LoginTypeEnum;
import com.zhang.login.handle.LoginCheckFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class PasswordLoginService extends LoginAbstract {

    private final UserMapper userMapper;

    @Autowired
    public PasswordLoginService(
            LoginCheckFactory loginCheckFactory,
            UserMapper userMapper,
            RedisUtil redisUtil,
            JwtUtil jwtUtil) {
        super(loginCheckFactory, redisUtil, jwtUtil);
        this.userMapper = userMapper;
    }

    @Override
    public LoginTypeEnum getLoginType() {
        return LoginTypeEnum.ACCOUNT;
    }

    @Override
    public Result doLogin(User user, String content) {
        if (user.getPassword().equals(content)) {
            return Result.success("账号登录成功");
        }
        return Result.fail("密码错误");
    }

    @Override
    public User getUser(String key) {
        return userMapper.getUserById(key);
    }
}
