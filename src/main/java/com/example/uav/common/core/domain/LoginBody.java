package com.example.uav.common.core.domain;

/**
 * 登录请求体 —— 仅用于接收前端 POST /api/login 的 JSON。
 */
public class LoginBody {

    private String username;
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
