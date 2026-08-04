package com.zhang.login.service.impl;


import com.zhang.login.service.UserService;
import com.zhang.login.template.LoginService;
import com.zhang.login.template.LoginTemplateRegister;
import com.zhang.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {


    private final LoginTemplateRegister loginTemplateRegister;

    @Override
    public Result login(String username, String content, Integer loginType) {
        LoginService loginService = loginTemplateRegister.getLoginService(loginType);
        if (loginService != null) {
            return loginService.login(username,content);
        }
        return Result.fail("不支持的登录类型");
    }
}
