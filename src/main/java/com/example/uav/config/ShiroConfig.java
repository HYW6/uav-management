package com.example.uav.config;

import com.example.uav.shiro.realm.UserRealm;
import com.example.uav.shiro.util.ShiroUtils;
import org.apache.shiro.authc.credential.HashedCredentialsMatcher;
import org.apache.shiro.spring.security.interceptor.AuthorizationAttributeSourceAdvisor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shiro 安全框架配置 —— API 模式下使用注解鉴权。
 *
 * 过滤器链只做粗粒度放行，细粒度鉴权由 @RequiresAuthentication 注解完成。
 */
@Configuration
public class ShiroConfig {

    @Bean
    public UserRealm userRealm() {
        UserRealm realm = new UserRealm();
        HashedCredentialsMatcher matcher = new HashedCredentialsMatcher();
        matcher.setHashAlgorithmName("MD5");
        matcher.setHashIterations(ShiroUtils.HASH_ITERATIONS);
        matcher.setStoredCredentialsHexEncoded(true);
        realm.setCredentialsMatcher(matcher);
        return realm;
    }

    @Bean
    public DefaultWebSecurityManager securityManager(UserRealm userRealm) {
        return new DefaultWebSecurityManager(userRealm);
    }

    /**
     * 过滤器链 —— /api/login 放行登录，其余 API 由注解控制，
     * Druid 监控自有密码保护所以放行。
     */
    @Bean
    public ShiroFilterFactoryBean shiroFilter(DefaultWebSecurityManager securityManager) {
        ShiroFilterFactoryBean filter = new ShiroFilterFactoryBean();
        filter.setSecurityManager(securityManager);

        Map<String, String> chain = new LinkedHashMap<>();
        chain.put("/api/login", "anon");
        chain.put("/api/logout", "anon");
        chain.put("/druid/**", "anon");
        chain.put("/api/**", "anon");    // 鉴权交给 @RequiresAuthentication
        chain.put("/**", "anon");        // SPA 静态资源由前端独立部署

        filter.setFilterChainDefinitionMap(chain);
        return filter;
    }

    /** 开启 @RequiresAuthentication / @RequiresRoles / @RequiresPermissions 注解 */
    @Bean
    public AuthorizationAttributeSourceAdvisor authorizationAttributeSourceAdvisor(
            DefaultWebSecurityManager securityManager) {
        AuthorizationAttributeSourceAdvisor advisor = new AuthorizationAttributeSourceAdvisor();
        advisor.setSecurityManager(securityManager);
        return advisor;
    }
}
