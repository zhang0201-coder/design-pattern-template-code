package com.zhang.login.handle;

import com.zhang.common.User;
import lombok.Builder;
import lombok.Data;

/**
 * @author 清欢渡.
 * {@code @date} 2026/7/25
 */
@Data
@Builder
public class LoginRequest {

    private User user;

    private String ip;

    private String deviceId;
}

