package com.zhang.user.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {

    private String password;

    private String nickname;

    private String sex;

    private String phone;
}
