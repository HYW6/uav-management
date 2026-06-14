package com.example.uav.repository;

import com.example.uav.domain.SysUser;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 用户数据访问层（MyBatis Mapper）。
 */
@Mapper
public interface SysUserMapper {

    /**
     * 按登录名查询用户。
     * status = '0' 表示只查正常用户，停用用户无法登录。
     */
    @Select("SELECT * FROM sys_user WHERE login_name = #{loginName} AND status = '0'")
    SysUser selectUserByLoginName(String loginName);

    /** 新增用户 */
    @Insert("INSERT INTO sys_user(login_name, user_name, password, salt, status) " +
            "VALUES(#{loginName}, #{userName}, #{password}, #{salt}, #{status})")
    int insert(SysUser user);
}
