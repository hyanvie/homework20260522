package com.hyanvie.hyhcontacts;

import android.app.Application;

import com.hyanvie.hyhcontacts.core.HYHCrashHandler;
import com.hyanvie.hyhcontacts.core.HYHLog;

/**
 * 应用入口
 *
 * @author HYH
 */
public class HYHApp extends Application {

    /**
     * 初始化全局组件
     */
    @Override
    public void onCreate() {
        super.onCreate();
        HYHCrashHandler.install(this);
        HYHLog.i("HYHApp", "应用启动");
    }
}
