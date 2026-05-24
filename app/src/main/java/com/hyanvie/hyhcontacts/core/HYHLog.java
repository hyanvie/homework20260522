package com.hyanvie.hyhcontacts.core;

import android.util.Log;

/**
 * 日志工具
 *
 * @author HYH
 */
public final class HYHLog {
    private static final String TAG_PREFIX = "HYH/";

    /**
     * 构造器
     */
    private HYHLog() {
    }

    /**
     * 输出调试日志
     *
     * @param tag 日志标签
     * @param message 日志内容
     */
    public static void d(String tag, String message) {
        Log.d(buildTag(tag), message);
    }

    /**
     * 输出信息日志
     *
     * @param tag 日志标签
     * @param message 日志内容
     */
    public static void i(String tag, String message) {
        Log.i(buildTag(tag), message);
    }

    /**
     * 输出警告日志
     *
     * @param tag 日志标签
     * @param message 日志内容
     */
    public static void w(String tag, String message) {
        Log.w(buildTag(tag), message);
    }

    /**
     * 输出错误日志
     *
     * @param tag 日志标签
     * @param message 日志内容
     */
    public static void e(String tag, String message) {
        Log.e(buildTag(tag), message);
    }

    /**
     * 输出带异常堆栈的错误日志
     *
     * @param tag 日志标签
     * @param message 日志内容
     * @param throwable 异常对象
     */
    public static void e(String tag, String message, Throwable throwable) {
        Log.e(buildTag(tag), message, throwable);
    }

    /**
     * 拼日志标签
     *
     * @param tag 原始标签
     * @return 带前缀的标签
     */
    private static String buildTag(String tag) {
        return TAG_PREFIX + tag;
    }
}
