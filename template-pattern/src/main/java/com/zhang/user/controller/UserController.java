package com.zhang.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhang.common.Result;
import com.zhang.common.User;
import com.zhang.user.dto.UserSaveRequest;
import com.zhang.user.dto.UserUpdateRequest;
import com.zhang.user.service.UserManageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserManageService userManageService;

    @GetMapping
    public Result page(
            @RequestParam(defaultValue = "1",value = "page") long page,
            @RequestParam(defaultValue = "10" , value = "size") long size,
            @RequestParam(required = false, value = "nickname") String nickname,
            @RequestParam(required = false, value = "phone") String phone) {
        Page<User> result = userManageService.page(page, size, nickname, phone);
        return Result.success(result);
    }

    // @PathVariable("id") 显式指定路径变量名
    @GetMapping("/{id}")
    public Result detail(@PathVariable("id") Long id) {
        User user = userManageService.detail(id);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        return Result.success(user);
    }

    @PostMapping
    public Result create(@Valid @RequestBody UserSaveRequest request) {
        try {
            userManageService.create(request);
            return Result.success(null, "创建成功");
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    // @PathVariable("id")
    @PutMapping("/{id}")
    public Result update(@PathVariable("id") Long id, @RequestBody UserUpdateRequest request) {
        try {
            userManageService.update(id, request);
            return Result.success(null, "更新成功");
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    // @PathVariable("id")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable("id") Long id) {
        userManageService.delete(id);
        return Result.success(null, "删除成功");
    }
}