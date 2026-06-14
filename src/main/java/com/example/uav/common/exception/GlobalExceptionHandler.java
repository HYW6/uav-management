package com.example.uav.common.exception;

import com.example.uav.common.core.domain.AjaxResult;
import org.apache.shiro.authz.AuthorizationException;
import org.apache.shiro.authz.UnauthenticatedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常拦截器 —— 捕获所有 Controller 抛出的异常，统一转成 AjaxResult 返回。
 *
 * 为什么用 @RestControllerAdvice 而不是每个 Controller 自己 try-catch？
 * 1. 避免重复代码
 * 2. 保证所有异常都被兜底，不会直接暴 500 给前端
 *
 * 处理优先级：Spring 会匹配最具体的异常处理器
 * ServiceException → AuthorizationException → Exception（兜底）
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 业务异常：把异常消息直接返回给前端（如"无人机不存在"） */
    @ExceptionHandler(ServiceException.class)
    public AjaxResult handleServiceException(ServiceException e) {
        log.error("业务异常: {}", e.getMessage());
        return AjaxResult.error(e.getMessage());
    }

    /** 未登录异常：@RequiresAuthentication 触发，前端收到 401 后跳转登录页 */
    @ExceptionHandler(UnauthenticatedException.class)
    public AjaxResult handleUnauthenticatedException(UnauthenticatedException e) {
        return AjaxResult.error(401, "请先登录");
    }

    /** 权限异常：用户没有权限访问某个接口时，Shiro 会抛出此异常 */
    @ExceptionHandler(AuthorizationException.class)
    public AjaxResult handleAuthorizationException(AuthorizationException e) {
        log.error("权限不足: {}", e.getMessage());
        return AjaxResult.error(403, "权限不足");
    }

    /**
     * 兜底异常：捕获上面没覆盖到的所有异常。
     * 不把具体错误信息返回给前端，避免泄露内部细节。
     */
    @ExceptionHandler(Exception.class)
    public AjaxResult handleException(Exception e) {
        log.error("系统异常", e);
        return AjaxResult.error("服务器内部错误");
    }
}
