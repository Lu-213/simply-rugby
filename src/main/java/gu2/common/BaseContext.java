package gu2.common;

public class BaseContext {
    public static ThreadLocal<Long> userIdThreadLocal = new ThreadLocal<>();

    public static Long getUserIdThreadLocal() {
        return userIdThreadLocal.get();
    }

    public static void setUserIdThreadLocal(Long userId) {
        gu2.common.BaseContext.userIdThreadLocal.set(userId);
    }
}