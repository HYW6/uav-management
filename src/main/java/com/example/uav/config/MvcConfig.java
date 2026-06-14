package com.example.uav.config;

import com.example.uav.interceptor.CorsInterceptor;
import com.example.uav.interceptor.RequestLogInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * MVC 配置 —— 注册拦截器。
 *
 * 拦截器执行顺序 = 注册顺序
 * RequestLogInterceptor 先执行（打印请求日志），
 * CorsInterceptor 后执行（处理跨域头）。
 */
@Configuration
public class MvcConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 请求日志拦截器：拦截所有路径，排除静态资源（否则日志太多）
        registry.addInterceptor(new RequestLogInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns("/static/**");
        // 跨域拦截器：只对 /api/** 生效，页面请求不需要跨域
        registry.addInterceptor(new CorsInterceptor())
                .addPathPatterns("/api/**");
    }
}
