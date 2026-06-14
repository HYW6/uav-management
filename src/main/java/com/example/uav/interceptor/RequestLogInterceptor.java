package com.example.uav.interceptor;

import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 请求日志拦截器 —— 每次 HTTP 请求来的时候，在控制台打印请求/响应信息，方便调试。
 *
 * 三个时间点：
 * preHandle    —— 请求到达 Controller 之前
 * postHandle   —— Controller 执行完、视图渲染前
 * afterCompletion —— 视图渲染完，请求彻底结束（即使出错也会执行）
 */
public class RequestLogInterceptor implements HandlerInterceptor {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 请求到达时：打印 URL、方法、IP、查询参数 */
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        String time = LocalDateTime.now().format(FMT);
        System.out.println("========================================");
        System.out.println("[REQUEST] " + time);
        System.out.println("  URL      : " + request.getRequestURL());
        System.out.println("  Method   : " + request.getMethod());
        System.out.println("  IP       : " + getClientIP(request));
        System.out.println("  QueryStr : " + request.getQueryString());
        System.out.println("========================================");
        return true;  // 返回 true 表示放行，false 会拦截请求
    }

    /** Controller 执行后：打印响应状态码 */
    @Override
    public void postHandle(HttpServletRequest request,
                           HttpServletResponse response,
                           Object handler,
                           ModelAndView modelAndView) {
        System.out.println("[RESPONSE] Status=" + response.getStatus()
                + " | URL=" + request.getRequestURL());
    }

    /** 请求完全结束后：如果抛了异常则打印异常信息 */
    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) {
        if (ex != null) {
            System.out.println("[ERROR] " + ex.getMessage());
        }
        System.out.println("[COMPLETED] " + request.getRequestURL() + "\n");
    }

    /**
     * 获取客户端真实 IP。
     *
     * 优先取 X-Forwarded-For（代理/负载均衡场景），
     * 其次 X-Real-IP（Nginx），
     * 最后 fallback 到 getRemoteAddr()（直连场景取 TCP 连接的 IP）。
     */
    private String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
