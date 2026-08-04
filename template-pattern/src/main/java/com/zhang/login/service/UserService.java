package com.zhang.login.service;

import com.zhang.common.Result;

public interface UserService {
    Result login(String username, String content, Integer loginType);
}
