package com.hyanvie.hyhcontacts.core;

import android.net.Uri;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * 头像显示工具
 *
 * @author HYH
 */
public final class HYHAvatarHelper {

    /**
     * 工具类构造器
     */
    private HYHAvatarHelper() {
    }

    /**
     * 绑定头像显示
     *
     * @param avatarUri 头像 Uri
     * @param fallbackText 兜底文字
     * @param imageView 图片控件
     * @param textView 文字控件
     */
    public static void bindAvatar(String avatarUri, String fallbackText, ImageView imageView, TextView textView) {
        if (TextUtils.isEmpty(avatarUri)) {
            imageView.setImageDrawable(null);
            imageView.setVisibility(View.GONE);
            textView.setText(fallbackText);
            textView.setVisibility(View.VISIBLE);
            return;
        }
        imageView.setImageURI(Uri.parse(avatarUri));
        if (imageView.getDrawable() == null) {
            imageView.setVisibility(View.GONE);
            textView.setText(fallbackText);
            textView.setVisibility(View.VISIBLE);
            return;
        }
        imageView.setVisibility(View.VISIBLE);
        textView.setVisibility(View.GONE);
    }
}
