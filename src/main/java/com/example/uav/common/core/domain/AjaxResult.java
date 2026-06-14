package com.example.uav.common.core.domain;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一 API 响应格式。
 *
 * 所有 REST 接口都返回这个结构，前端只需处理一种格式：
 * <pre>{@code
 * {"code": 0, "msg": "操作成功", "data": {...}}
 * }</pre>
 *
 * code 约定：0=成功，1=业务失败，其他=特定错误码（如 403 权限不足）。
 * extra 字段用于附加信息（如分页总数），通过 put() 链式添加。
 */
public class AjaxResult {

    public static final int SUCCESS = 0;
    public static final int ERROR = 1;

    private int code;           // 状态码，0=成功
    private String msg;         // 提示信息
    private Object data;        // 返回数据
    private final Map<String, Object> extra = new LinkedHashMap<>();  // 附加字段，保持插入顺序

    private AjaxResult(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // 工厂方法 —— 四种 success / 三种 error，覆盖常见场景

    public static AjaxResult success() {
        return new AjaxResult(SUCCESS, "操作成功", null);
    }

    public static AjaxResult success(String msg) {
        return new AjaxResult(SUCCESS, msg, null);
    }

    public static AjaxResult success(Object data) {
        return new AjaxResult(SUCCESS, "操作成功", data);
    }

    public static AjaxResult success(String msg, Object data) {
        return new AjaxResult(SUCCESS, msg, data);
    }

    public static AjaxResult error() {
        return new AjaxResult(ERROR, "操作失败", null);
    }

    public static AjaxResult error(String msg) {
        return new AjaxResult(ERROR, msg, null);
    }

    /**
     * 自定义错误码的失败响应，如 403 权限不足。
     */
    public static AjaxResult error(int code, String msg) {
        return new AjaxResult(code, msg, null);
    }

    /**
     * 链式添加额外字段。
     * 例如：{@code AjaxResult.success(list).put("total", 100)}
     */
    public AjaxResult put(String key, Object value) {
        this.extra.put(key, value);
        return this;
    }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
    public Map<String, Object> getExtra() { return extra; }
}
