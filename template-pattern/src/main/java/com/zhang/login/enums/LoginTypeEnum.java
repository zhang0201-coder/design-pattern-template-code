package com.zhang.login.enums;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum LoginTypeEnum {

    ACCOUNT(1),

    SMS(2),

    EMAIL(3);

    private final Integer value;

}
