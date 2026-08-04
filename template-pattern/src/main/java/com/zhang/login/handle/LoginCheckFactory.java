package com.zhang.login.handle;

import com.zhang.common.Result;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * 登录校验链工厂
 */
@Component
@RequiredArgsConstructor
public class LoginCheckFactory {

    private final List<LoginCheckHandler> loginCheckHandlers;


    public Result doCheck(LoginRequest request) {

        List<LoginCheckHandler> sortedChain = loginCheckHandlers.stream()
                .sorted(Comparator.comparingInt(LoginCheckHandler::getPriority))
                .toList();

        for (LoginCheckHandler handler : sortedChain) {
            Result check = handler.check(request);
            if (!Result.isSuccess(check)) {
                return check;
            }
        }
        return Result.success();
    }

}
