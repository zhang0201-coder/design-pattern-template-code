package com.zhang.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "sms")
public class SmsProperties {

    /** 验证码有效期（分钟） */
    private int codeTtlMinutes = 5;

    /** 同一手机号发送间隔（秒） */
    private int sendIntervalSeconds = 60;

    /** 本地环境是否在响应中返回验证码（演示用，生产务必关闭） */
    private boolean exposeCode = false;
}
