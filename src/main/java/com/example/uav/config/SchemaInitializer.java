package com.example.uav.config;

import com.example.uav.domain.SysUser;
import com.example.uav.repository.SysUserMapper;
import com.example.uav.shiro.util.ShiroUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * 数据库初始化 —— 应用启动后自动建表、创建默认管理员。
 *
 * 为什么用 ApplicationReadyEvent 而不是 @PostConstruct？
 * ApplicationReadyEvent 在所有 Bean 初始化完毕、DataSource 就绪后触发，
 * @PostConstruct 可能在 DataSource 还没准备好时执行，导致建表失败。
 */
@Component
public class SchemaInitializer {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Environment env;         // Spring 环境变量，可读取当前激活的 profile

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 应用就绪后自动执行：
     * 1. 根据当前 profile 选择 SQL 脚本（sqlite 或 mysql）
     * 2. 执行建表语句
     * 3. 检查是否存在 admin 账号，不存在则创建默认管理员
     */
    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        // ---- 第一步：建表 ----
        try {
            String[] profiles = env.getActiveProfiles();
            String schemaFile = "sqlite-schema.sql";  // 默认用 SQLite
            for (String p : profiles) {
                if ("mysql".equals(p)) {
                    schemaFile = "mysql-schema.sql";
                }
            }
            ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
            populator.addScript(new ClassPathResource(schemaFile));
            populator.setContinueOnError(false);  // 建表出错立即停止，防止表结构不完整
            populator.execute(dataSource);
            System.out.println("[INIT] Schema 初始化完成: " + schemaFile);
        } catch (Exception e) {
            System.err.println("[ERROR] Schema 初始化失败: " + e.getMessage());
            e.printStackTrace();
            return;  // 建表失败就应该停止，不再尝试创建管理员
        }

        // ---- 第二步：创建默认管理员 ----
        try {
            SysUser existing = sysUserMapper.selectUserByLoginName("admin");
            if (existing == null) {
                SysUser admin = new SysUser();
                admin.setLoginName("admin");
                admin.setUserName("管理员");
                String salt = ShiroUtils.randomSalt();
                admin.setSalt(salt);
                admin.setPassword(ShiroUtils.md5("admin123", salt));
                admin.setStatus("0");
                sysUserMapper.insert(admin);
                System.out.println("[INIT] 管理员账号已创建: admin / admin123");
            }
        } catch (Exception e) {
            // 管理员创建失败不阻止应用启动，可能是表已存在或网络问题
            System.err.println("[WARN] 管理员创建失败: " + e.getMessage());
        }
    }
}
