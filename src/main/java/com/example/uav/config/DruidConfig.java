package com.example.uav.config;

import com.alibaba.druid.support.http.StatViewServlet;
import com.alibaba.druid.support.http.WebStatFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Druid 监控配置 —— 提供一个内置的数据库监控页面。
 *
 * 启动后访问 http://localhost:8080/druid 可以看到：
 * - SQL 执行次数、耗时
 * - 连接池状态
 * - 慢 SQL 列表
 */
@Configuration
public class DruidConfig {

    @Value("${druid.monitor.username:admin}")
    private String monitorUsername;

    @Value("${druid.monitor.password:admin}")
    private String monitorPassword;

    /** 注册 Druid 监控 Servlet，路径 /druid/* */
    @Bean
    public ServletRegistrationBean<StatViewServlet> statViewServlet() {
        ServletRegistrationBean<StatViewServlet> bean =
                new ServletRegistrationBean<>(new StatViewServlet(), "/druid/*");
        bean.addInitParameter("loginUsername", monitorUsername);
        bean.addInitParameter("loginPassword", monitorPassword);
        bean.addInitParameter("resetEnable", "false");  // 禁止通过页面重置统计数据
        return bean;
    }

    /** 注册 Druid Web 统计过滤器，排除静态资源避免干扰数据 */
    @Bean
    public FilterRegistrationBean<WebStatFilter> webStatFilter() {
        FilterRegistrationBean<WebStatFilter> bean =
                new FilterRegistrationBean<>(new WebStatFilter());
        bean.addUrlPatterns("/*");
        bean.addInitParameter("exclusions", "*.js,*.gif,*.jpg,*.png,*.css,*.ico,/druid/*");
        return bean;
    }
}
