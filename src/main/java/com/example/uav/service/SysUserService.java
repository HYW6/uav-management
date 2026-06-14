package com.example.uav.service;

import com.example.uav.domain.SysUser;

/**
 * 用户业务接口 —— 目前仅用于 Shiro 登录时根据账号查询用户。
 */
public interface SysUserService {

    /** 根据登录名查询用户（用于 Shiro 认证） */
    SysUser selectUserByLoginName(String loginName);
}
