package com.example.uav.common.exception;

/**
 * 业务异常 —— 当业务规则不满足时手动抛出，比如"无人机不存在"。
 * 继承 RuntimeException，回滚事务不需要写 throws。
 */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }

    /**
     * 带原始异常的业务异常，用于包装底层异常并保留调用链。
     */
    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
