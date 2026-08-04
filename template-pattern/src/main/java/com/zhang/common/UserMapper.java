package com.zhang.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    default User getUserById(String userId) {
        return selectOne(new LambdaQueryWrapper<User>().eq(User::getUserId, userId));
    }

    default User getUserByPhone(String phone) {
        return selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
    }

    default boolean isBlack(String userId) {
        return "123456".equals(userId);
    }
}
