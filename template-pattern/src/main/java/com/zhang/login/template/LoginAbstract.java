package com.zhang.login.template;

import com.zhang.common.RedisUtil;
import com.zhang.common.Result;
import com.zhang.common.User;
import com.zhang.config.JwtUtil;
import com.zhang.login.handle.LoginCheckFactory;
import com.zhang.login.handle.LoginRequest;

import java.util.HashMap;
import java.util.Map;


public abstract class LoginAbstract implements LoginService {

    private final LoginCheckFactory loginCheckFactory;

    private final RedisUtil redisUtil;

    private final JwtUtil jwtUtil;

    public LoginAbstract(
            LoginCheckFactory loginCheckFactory,
            RedisUtil redisUtil,
            JwtUtil jwtUtil) {
        this.loginCheckFactory = loginCheckFactory;
        this.redisUtil = redisUtil;
        this.jwtUtil = jwtUtil;
    }

    public abstract Result doLogin(User user, String content);

    public abstract User getUser(String key);

    @Override
    public final Result login(String userId, String password) {
        User user = getUser(userId);
        Result doCheck = loginCheckFactory.doCheck(LoginRequest.builder().ip("127.0.0.2").deviceId("111").user(user).build());
        if (!Result.isSuccess(doCheck)) {
            return doCheck;
        }
        Result result = doLogin(user, password);
        if (!Result.isSuccess(result)) {
            Integer count = (Integer) redisUtil.get("count:" + user.getUserId());
            if (count == null) {
                redisUtil.put("count:" + user.getUserId(), 1);
            } else {
                redisUtil.put("count:" + user.getUserId(), count + 1);
            }
            return result;
        }
        redisUtil.delKey("count:" + user.getUserId());
        String token = jwtUtil.createToken(user.getUserId(), user.getId());
        Map<String, Object> data = new HashMap<>(2);
        data.put("token", token);
        User safeUser = User.builder()
                .id(user.getId())
                .userId(user.getUserId())
                .nickname(user.getNickname())
                .sex(user.getSex())
                .phone(user.getPhone())
                .count(user.getCount())
                .build();
        data.put("user", safeUser);
        String msg = "登录成功";
        if (result.getMsg() != null) {
            msg = String.valueOf(result.getMsg());
        } else if (result.getData() instanceof String text) {
            msg = text;
        }
        return Result.success(data, msg);
    }
}
