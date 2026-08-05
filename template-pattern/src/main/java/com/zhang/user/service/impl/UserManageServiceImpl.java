package com.zhang.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhang.common.RedisUtil;
import com.zhang.common.User;
import com.zhang.common.UserMapper;
import com.zhang.user.dto.UserSaveRequest;
import com.zhang.user.dto.UserUpdateRequest;
import com.zhang.user.service.UserManageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class UserManageServiceImpl implements UserManageService {

    private static final String USER_DETAIL_KEY = "user:detail:";
    private static final Duration USER_DETAIL_TTL = Duration.ofMinutes(30);

    private final UserMapper userMapper;
    private final RedisUtil redisUtil;

    @Override
    public Page<User> page(long page, long size, String nickname, String phone) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(nickname), User::getNickname, nickname)
                .like(StringUtils.hasText(phone), User::getPhone, phone)
                .orderByDesc(User::getId);
        Page<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        result.getRecords().forEach(this::maskPassword);
        return result;
    }

    @Override
    public User detail(Long id) {
        String key = USER_DETAIL_KEY + id;
        User cached = redisUtil.get(key, User.class);
        if (cached != null) {
            maskPassword(cached);
            return cached;
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            return null;
        }
        redisUtil.put(key, user, USER_DETAIL_TTL);
        maskPassword(user);
        return user;
    }

    @Override
    public void create(UserSaveRequest request) {
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUserId, request.getUserId()));
        if (exists != null && exists > 0) {
            throw new IllegalArgumentException("账号已存在");
        }
        User user = User.builder()
                .userId(request.getUserId())
                .password(request.getPassword())
                .nickname(request.getNickname())
                .sex(request.getSex())
                .phone(request.getPhone())
                .count(0)
                .build();
        userMapper.insert(user);
    }

    @Override
    public void update(Long id, UserUpdateRequest request) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(request.getPassword());
        }
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getSex() != null) {
            user.setSex(request.getSex());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        userMapper.updateById(user);
        redisUtil.delKey(USER_DETAIL_KEY + id);
    }

    @Override
    public void delete(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        // 传入实体以触发 @TableLogic 逻辑删除，并填充 updateUser / updateTime
        userMapper.deleteById(user);
        redisUtil.delKey(USER_DETAIL_KEY + id);
    }

    private void maskPassword(User user) {
        if (user != null) {
            user.setPassword(null);
        }
    }
}
