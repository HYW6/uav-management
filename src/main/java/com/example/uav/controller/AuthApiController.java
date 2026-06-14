package com.example.uav.controller;

import com.example.uav.common.core.domain.AjaxResult;
import com.example.uav.common.core.domain.LoginBody;
import com.example.uav.domain.SysUser;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.annotation.RequiresAuthentication;
import org.apache.shiro.subject.Subject;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 认证 REST API —— 登录、登出、获取当前用户。
 *
 * 前端 SPA 通过此接口完成身份认证，Shiro session cookie 自动管理登录态。
 */
@RestController
@RequestMapping("/api")
public class AuthApiController {

    @PostMapping("/login")
    public AjaxResult login(@RequestBody LoginBody body) {
        Subject subject = SecurityUtils.getSubject();
        // 如果已登录，先退出再重新登录
        if (subject.isAuthenticated()) {
            subject.logout();
        }
        UsernamePasswordToken token = new UsernamePasswordToken(
                body.getUsername(), body.getPassword());
        try {
            subject.login(token);
            SysUser user = (SysUser) subject.getPrincipal();
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("loginName", user.getLoginName());
            data.put("userName", user.getUserName());
            return AjaxResult.success("登录成功", data);
        } catch (UnknownAccountException e) {
            return AjaxResult.error("账号不存在");
        } catch (IncorrectCredentialsException e) {
            return AjaxResult.error("密码错误");
        } catch (LockedAccountException e) {
            return AjaxResult.error("账号已被停用");
        } catch (AuthenticationException e) {
            return AjaxResult.error("登录失败");
        }
    }

    @PostMapping("/logout")
    public AjaxResult logout() {
        SecurityUtils.getSubject().logout();
        return AjaxResult.success("已退出登录");
    }

    @GetMapping("/current-user")
    @RequiresAuthentication
    public AjaxResult currentUser() {
        SysUser user = (SysUser) SecurityUtils.getSubject().getPrincipal();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("loginName", user.getLoginName());
        data.put("userName", user.getUserName());
        return AjaxResult.success(data);
    }
}
