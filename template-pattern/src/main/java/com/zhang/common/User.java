package com.zhang.common;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class User {

    private String userId;

    private String password;


    private String nickname;

    private String sex;

    private String phone;

    private Integer count;

}
