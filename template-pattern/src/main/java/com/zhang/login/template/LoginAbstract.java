package com.zhang.login.template;

import com.zhang.common.RedisUtil;
import com.zhang.common.Result;
import com.zhang.common.User;
import com.zhang.login.handle.LoginCheckFactory;
import com.zhang.login.handle.LoginRequest;


public abstract class LoginAbstract implements LoginService {

    private final LoginCheckFactory loginCheckFactory;

    private final RedisUtil redisUtil;

    public LoginAbstract(
            LoginCheckFactory loginCheckFactory,
            RedisUtil redisUtil) {
        this.loginCheckFactory = loginCheckFactory;
        this.redisUtil = redisUtil;
    }

    // 让子类实现它自己的登录逻辑
    public abstract Result doLogin(User user, String content );

    // 让子类实现根据什么去查询用户
    public abstract User getUser(String key);

    @Override
    public final Result login(String userId, String password) {
        User user = getUser(userId);
        Result doCheck = loginCheckFactory.doCheck(LoginRequest.builder().ip("127.0.0.2").deviceId("111").user(user).build());
        if (!Result.isSuccess(doCheck)) {
            return doCheck;
        }
        Result result = doLogin(user , password);
        if (!Result.isSuccess(result)) {
            Integer count = (Integer)redisUtil.get("count:" + userId);
            if (count == null) {
                redisUtil.put("count:" + userId , 1);
            } else {
                redisUtil.put("count:" + userId , count + 1);
            }
            return result;
        }
        redisUtil.delKey("count:" + userId);
        // 生成token
        String token = genToken(user);
        return Result.success(user , token + result.getData());
    }

    private Result checkPre(User user) {
        if (user == null) {
            return Result.fail("用户不存在");
        }
        return Result.success();
    }

    private String genToken(User user){
        return "token:" + user.getUserId() + user.getPhone();
    }

}
