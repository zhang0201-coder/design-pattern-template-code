package com.zhang.login.template;

import com.zhang.login.enums.LoginTypeEnum;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author 清欢渡.
 * {@code @date} 2026/7/24
 * 登录模板注册器
 */

@Component
@RequiredArgsConstructor
public class LoginTemplateRegister {

    private final List<LoginService> loginServiceList;

    private Map<Integer , LoginService> map;

    @PostConstruct
    public void init() {
        map = new ConcurrentHashMap<>();
        for (LoginService loginService : loginServiceList) {
            LoginTypeEnum loginType = loginService.getLoginType();
            map.put(loginType.getValue() , loginService);
        }
    }

    public LoginService getLoginService(Integer type) {
        return map.get(type);
    }

}
