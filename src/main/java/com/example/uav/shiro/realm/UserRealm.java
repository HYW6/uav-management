package com.example.uav.shiro.realm;

import com.example.uav.domain.SysUser;
import com.example.uav.service.SysUserService;
import com.example.uav.shiro.util.ShiroUtils;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.util.ByteSource;

import javax.annotation.Resource;

/**
 * Shiro Realm —— 认证和授权的核心逻辑。
 *
 * Shiro 在做登录和权限校验时，最终都会调用这个类的方法。
 * 两个核心方法：
 * - doGetAuthenticationInfo：登录时调用，查用户、验密码
 * - doGetAuthorizationInfo：权限检查时调用，查角色、权限
 */
public class UserRealm extends AuthorizingRealm {

    @Resource
    private SysUserService sysUserService;

    /**
     * 授权：根据当前登录用户，授予角色和权限。
     *
     * 当前实现比较简单：
     * - admin 拥有所有权限（*:*:*）
     * - 其他用户只有 uav:list 权限
     *
     * Shiro 权限格式：资源:操作:实例，如 uav:delete:1
     */
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        SysUser user = (SysUser) principals.getPrimaryPrincipal();
        SimpleAuthorizationInfo info = new SimpleAuthorizationInfo();
        if ("admin".equals(user.getLoginName())) {
            info.addRole("admin");
            info.addStringPermission("*:*:*");  // 超级管理员拥有所有权限
        } else {
            info.addRole("user");
            info.addStringPermission("uav:list");
        }
        return info;
    }

    /**
     * 认证：登录时查询用户并返回密码信息，Shiro 自动比对密码是否正确。
     *
     * 流程：
     * 1. 根据登录名查数据库
     * 2. 查不到 → 抛 UnknownAccountException
     * 3. 状态 = "1" → 抛 LockedAccountException（账号被停用）
     * 4. 查到了 → 返回用户信息 + 密文密码 + 盐值，Shiro 自动用同样的方式加密用户输入的密码并对比
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token)
            throws AuthenticationException {
        String loginName = (String) token.getPrincipal();
        SysUser user = sysUserService.selectUserByLoginName(loginName);
        if (user == null) {
            throw new UnknownAccountException("账号不存在");
        }
        if ("1".equals(user.getStatus())) {
            throw new LockedAccountException("账号已被停用");
        }
        // 返回 SimpleAuthenticationInfo，Shiro 自动完成密码比对
        return new SimpleAuthenticationInfo(
                user,                             // 主体（登录用户）
                user.getPassword(),               // 数据库中的密文密码
                ByteSource.Util.bytes(user.getSalt()),  // 盐值
                getName()                         // Realm 名称
        );
    }
}
