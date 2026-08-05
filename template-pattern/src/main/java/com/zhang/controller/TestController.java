package com.zhang.controller;


import com.zhang.login.dto.LoginDto;
import com.zhang.login.dto.SmsSendRequest;
import com.zhang.login.service.UserService;
import com.zhang.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TestController {

    private final UserService userService;

    @PostMapping("/api/login")
    public Result login(@RequestBody LoginDto loginDto) {
        return userService.login(loginDto.getUsername(), loginDto.getContent(), loginDto.getLoginType());
    }

    @PostMapping("/api/login/sms/send")
    public Result sendSmsCode(@RequestBody SmsSendRequest request) {
        return userService.sendLoginCode(request.getPhone());
    }

}
