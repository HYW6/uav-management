package com.example.uav.service.impl;

import com.example.uav.domain.SysUser;
import com.example.uav.repository.SysUserMapper;
import com.example.uav.service.SysUserService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 用户业务实现 —— 目前只是简单透传 Mapper 调用。
 * 后续可在这里加业务逻辑，如登录失败次数限制、密码过期检查等。
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Resource
    private SysUserMapper sysUserMapper;

    @Override
    public SysUser selectUserByLoginName(String loginName) {
        return sysUserMapper.selectUserByLoginName(loginName);
    }
}
