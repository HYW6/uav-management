package com.example.uav.domain;

/**
 * 系统用户实体 —— 对应数据库 sys_user 表。
 *
 * 密码存储方式：MD5(salt + 明文密码)，不可逆加密。
 * salt 是随机盐值，每个用户不同，防止彩虹表破解。
 * status："0"=正常，"1"=停用。
 */
public class SysUser {

    private Long userId;
    private String loginName;   // 登录账号
    private String userName;    // 显示名称（昵称）
    private String password;    // 加密后的密码（MD5）
    private String salt;        // 密码盐值，每个用户随机生成
    private String status;      // "0"=正常，"1"=停用
    private String remark;      // 备注

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getLoginName() { return loginName; }
    public void setLoginName(String loginName) { this.loginName = loginName; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
