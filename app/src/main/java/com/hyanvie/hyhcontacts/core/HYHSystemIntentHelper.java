package com.hyanvie.hyhcontacts.core;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;

/**
 * 系统交互工具
 *
 * @author HYH
 */
public final class HYHSystemIntentHelper {
    private static final String TAG = "SystemIntent";

    /**
     * 构造器
     */
    private HYHSystemIntentHelper() {
    }

    /**
     * 打开拨号盘
     *
     * @param context 页面上下文
     * @param phone 手机号
     * @return 是否成功拉起
     */
    public static boolean openDialer(Context context, String phone) {
        String formattedPhone = formatDomesticPhone(phone);
        return startActivity(context, new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + formattedPhone)), "打开拨号盘");
    }

    /**
     * 打开短信应用
     *
     * @param context 页面上下文
     * @param phone 手机号
     * @return 是否成功拉起
     */
    public static boolean openSms(Context context, String phone) {
        String formattedPhone = formatDomesticPhone(phone);
        return startActivity(context, new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + formattedPhone)), "打开短信应用");
    }

    /**
     * 打开邮件应用
     *
     * @param context 页面上下文
     * @param email 邮箱地址
     * @param subject 邮件主题
     * @return 是否成功拉起
     */
    public static boolean openEmail(Context context, String email, String subject) {
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + email));
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        return startActivity(context, intent, "打开邮件应用");
    }

    /**
     * 打开地图
     *
     * @param context 页面上下文
     * @param address 地址文本
     * @return 是否成功拉起
     */
    public static boolean openMap(Context context, String address) {
        return startActivity(context, new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(address))), "打开地图");
    }

    /**
     * 打开分享面板
     *
     * @param context 页面上下文
     * @param subject 分享标题
     * @param text 分享内容
     * @return 是否成功拉起
     */
    public static boolean shareText(Context context, String subject, String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, text);
        return startActivity(context, Intent.createChooser(intent, subject), "打开分享面板");
    }

    /**
     * 复制文本到剪贴板
     *
     * @param context 页面上下文
     * @param label 剪贴板标签
     * @param text 文本内容
     * @return 是否复制成功
     */
    public static boolean copyText(Context context, String label, String text) {
        ClipboardManager clipboardManager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboardManager == null) {
            HYHLog.w(TAG, "剪贴板服务不可用");
            return false;
        }
        clipboardManager.setPrimaryClip(ClipData.newPlainText(label, text));
        HYHLog.i(TAG, "复制到剪贴板 label=" + label);
        return true;
    }

    /**
     * 统一启动系统 Activity
     *
     * @param context 页面上下文
     * @param intent 待启动 Intent
     * @param actionName 业务动作名
     * @return 是否成功拉起
     */
    private static boolean startActivity(Context context, Intent intent, String actionName) {
        try {
            context.startActivity(intent);
            HYHLog.i(TAG, actionName + " 成功");
            return true;
        } catch (ActivityNotFoundException exception) {
            HYHLog.e(TAG, actionName + " 失败", exception);
            return false;
        }
    }

    /**
     * 生成国内号码
     *
     * @param phone 原始号码
     * @return 带国家码的号码
     */
    private static String formatDomesticPhone(String phone) {
        if (TextUtils.isEmpty(phone)) {
            return "";
        }
        String normalizedPhone = phone.replace(" ", "").replace("-", "").trim();
        if (normalizedPhone.startsWith("+")) {
            return normalizedPhone;
        }
        if (normalizedPhone.startsWith("86") && normalizedPhone.length() > 11) {
            return "+" + normalizedPhone;
        }
        return "+86" + normalizedPhone;
    }
}
