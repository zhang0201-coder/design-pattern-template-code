package com.zhang.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhang.common.User;
import com.zhang.user.dto.UserSaveRequest;
import com.zhang.user.dto.UserUpdateRequest;

public interface UserManageService {

    Page<User> page(long page, long size, String nickname, String phone);

    User detail(Long id);

    void create(UserSaveRequest request);

    void update(Long id, UserUpdateRequest request);

    void delete(Long id);
}
