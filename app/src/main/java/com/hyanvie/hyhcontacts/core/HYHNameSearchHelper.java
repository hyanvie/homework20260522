package com.hyanvie.hyhcontacts.core;

import android.icu.text.Transliterator;
import android.text.TextUtils;

import java.util.Locale;

/**
 * 姓名搜索辅助
 *
 * @author HYH
 */
public final class HYHNameSearchHelper {
    private static final Transliterator HAN_LATIN = Transliterator.getInstance("Han-Latin; Latin-ASCII");

    /**
     * 工具类构造器
     */
    private HYHNameSearchHelper() {
    }

    /**
     * 生成可搜索的全拼文本
     *
     * @param source 原始文本
     * @return 搜索文本
     */
    public static String buildSearchKey(String source) {
        if (TextUtils.isEmpty(source)) {
            return "";
        }
        String latin = HAN_LATIN.transliterate(source)
                .replaceAll("[^A-Za-z0-9 ]", " ")
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase(Locale.ROOT);
        return source.toLowerCase(Locale.ROOT) + " " + latin;
    }

    /**
     * 生成首字母缩写
     *
     * @param source 原始文本
     * @return 首字母缩写
     */
    public static String buildInitialKey(String source) {
        String latin = buildSearchKey(source);
        if (TextUtils.isEmpty(latin)) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (String part : latin.split(" ")) {
            if (!part.isEmpty() && Character.isLetterOrDigit(part.charAt(0))) {
                builder.append(part.charAt(0));
            }
        }
        return builder.toString();
    }
}
