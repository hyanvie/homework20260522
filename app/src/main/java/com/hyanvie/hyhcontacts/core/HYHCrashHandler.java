package com.hyanvie.hyhcontacts.core;

import android.content.Context;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 全局崩溃处理
 *
 * @author HYH
 */
public final class HYHCrashHandler implements Thread.UncaughtExceptionHandler {
    private static final String TAG = "CrashHandler";
    private static final String LOG_DIR = "hyh_crash";

    private final Context appContext;
    private final Thread.UncaughtExceptionHandler defaultHandler;

    /**
     * 构造器
     *
     * @param context 应用上下文
     */
    private HYHCrashHandler(Context context) {
        this.appContext = context.getApplicationContext();
        this.defaultHandler = Thread.getDefaultUncaughtExceptionHandler();
    }

    /**
     * 安装全局崩溃处理
     *
     * @param context 应用上下文
     */
    public static void install(Context context) {
        Thread.setDefaultUncaughtExceptionHandler(new HYHCrashHandler(context));
    }

    /**
     * 处理未捕获异常
     *
     * @param thread 崩溃线程
     * @param throwable 异常对象
     */
    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        HYHLog.e(TAG, "捕获到未处理异常 线程=" + thread.getName(), throwable);
        writeCrashLog(thread, throwable);
        if (defaultHandler != null) {
            defaultHandler.uncaughtException(thread, throwable);
            return;
        }
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(10);
    }

    /**
     * 写崩溃日志到本地文件
     *
     * @param thread 崩溃线程
     * @param throwable 异常对象
     */
    private void writeCrashLog(Thread thread, Throwable throwable) {
        File dir = new File(appContext.getFilesDir(), LOG_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            HYHLog.w(TAG, "创建崩溃日志目录失败");
            return;
        }
        String time = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        File logFile = new File(dir, "crash_" + time + ".log");
        try (PrintWriter writer = new PrintWriter(new FileWriter(logFile))) {
            writer.println("thread=" + thread.getName());
            writer.println("time=" + time);
            throwable.printStackTrace(writer);
            writer.flush();
        } catch (Exception exception) {
            HYHLog.e(TAG, "写崩溃日志失败", exception);
        }
    }
}
