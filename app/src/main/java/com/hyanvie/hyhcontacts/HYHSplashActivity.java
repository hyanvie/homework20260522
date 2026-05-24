package com.hyanvie.hyhcontacts;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.hyanvie.hyhcontacts.core.HYHLog;
import com.hyanvie.hyhcontacts.databinding.ActivityHyhSplashBinding;

/**
 * 启动页
 *
 * @author HYH
 */
public class HYHSplashActivity extends AppCompatActivity {
    private static final String TAG = "Splash";

    private final Handler handler = new Handler(Looper.getMainLooper());

    /**
     * 初始化页面
     *
     * @param savedInstanceState 页面状态
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        HYHLog.i(TAG, "onCreate");
        ActivityHyhSplashBinding binding = ActivityHyhSplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.hyhSubtitleText.setText(getString(R.string.hyh_splash_subtitle));
        handler.postDelayed(() -> {
            HYHLog.d(TAG, "goto contact list");
            startActivity(new Intent(HYHSplashActivity.this, HYHContactListActivity.class));
            finish();
        }, 1400L);
    }

    /**
     * 销毁页面
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
