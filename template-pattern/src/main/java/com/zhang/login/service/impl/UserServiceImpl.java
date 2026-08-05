package com.zhang.login.service.impl;


import com.zhang.common.RedisUtil;
import com.zhang.common.Result;
import com.zhang.common.User;
import com.zhang.common.UserMapper;
import com.zhang.config.SmsProperties;
import com.zhang.login.service.UserService;
import com.zhang.login.template.LoginService;
import com.zhang.login.template.LoginTemplateRegister;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final String CODE_KEY_PREFIX = "sms:code:";
    private static final String LIMIT_KEY_PREFIX = "sms:limit:";

    private final LoginTemplateRegister loginTemplateRegister;
    private final UserMapper userMapper;
    private final RedisUtil redisUtil;
    private final SmsProperties smsProperties;

    @Override
    public Result login(String username, String content, Integer loginType) {
        LoginService loginService = loginTemplateRegister.getLoginService(loginType);
        if (loginService != null) {
            return loginService.login(username, content);
        }
        return Result.fail("不支持的登录类型");
    }

    @Override
    public Result sendLoginCode(String phone) {
        User user = userMapper.getUserByPhone(phone);
        if (user == null) {
            return Result.fail("该手机号未注册");
        }

        String limitKey = LIMIT_KEY_PREFIX + phone;
        if (redisUtil.get(limitKey) != null) {
            return Result.fail("发送过于频繁，请稍后再试");
        }

        String code = generateCode();
        String codeKey = CODE_KEY_PREFIX + phone;
        redisUtil.put(codeKey, code, Duration.ofMinutes(smsProperties.getCodeTtlMinutes()));
        redisUtil.put(limitKey, "1", smsProperties.getSendIntervalSeconds(), TimeUnit.SECONDS);

        log.info("登录验证码已生成，phone={} code={}", phone, code);

        Map<String, Object> data = new HashMap<>(1);
        if (smsProperties.isExposeCode()) {
            data.put("code", code);
        }
        return Result.success(data, "验证码已发送");
    }

    @Override
    public boolean verifyAndConsumeSmsCode(String phone, String code) {
        if (!StringUtils.hasText(phone) || !StringUtils.hasText(code)) {
            return false;
        }
        String codeKey = CODE_KEY_PREFIX + phone;
        Object stored = redisUtil.get(codeKey);
        if (stored == null) {
            return false;
        }
        if (!code.trim().equals(String.valueOf(stored).trim())) {
            return false;
        }
        redisUtil.delKey(codeKey);
        return true;
    }

    private static String generateCode() {
        int value = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return String.valueOf(value);
    }
}
