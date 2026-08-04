package com.zhang.common;


import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class UserMapper {

    private final List<User> userList;

    public UserMapper() {
        userList = new ArrayList<>();
        userList.add(User.builder().userId("123456").password("123456").phone("110").sex("男").nickname("张三").build());
        userList.add(User.builder().userId("234567").password("123456").phone("120").sex("男").nickname("张思").build());
        userList.add(User.builder().userId("345678").password("123456").phone("130").sex("女").nickname("张五").build());
        userList.add(User.builder().userId("456789").password("123456").phone("140").sex("女").nickname("张六").build());
        userList.add(User.builder().userId("56789").password("123456").phone("150").sex("男").nickname("张七").build());
    }

    public User getUserById(String userId) {
        for  (User user : userList) {
            if(user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    public User getUserByPhone(String phone) {
        for  (User user : userList) {
            if(user.getPhone().equals(phone)) {
                return user;
            }
        }
        return null;
    }

    public boolean isBlack(String userId) {
        return "123456".equals(userId);
    }
}
