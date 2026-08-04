package com.zhang.login.template;


import com.zhang.login.enums.LoginTypeEnum;
import com.zhang.common.Result;

public interface LoginService {

    LoginTypeEnum getLoginType();

    Result login(String userId, String password);

}
