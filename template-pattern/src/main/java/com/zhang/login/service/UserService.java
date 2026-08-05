package com.zhang.login.service;

import com.zhang.common.Result;

public interface UserService {

    Result login(String username, String content, Integer loginType);

    Result sendLoginCode(String phone);

    boolean verifyAndConsumeSmsCode(String phone, String code);
}
