package com.hyanvie.hyhcontacts;

import java.util.Locale;

/**
 * 联系人模型
 *
 * @author HYH
 */
public class HYHContact {
    /** 联系人主键 */
    private final String id;
    /** 联系人姓名 */
    private String name;
    /** 备注名 */
    private String nickname;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 单位 */
    private String company;
    /** 地址 */
    private String address;
    /** 备注 */
    private String note;
    /** 头像图片 Uri */
    private String avatarUri;
    /** 星标状态 */
    private boolean favorite;
    /** 最近一次操作文案 */
    private String lastAction;
    /** 最近更新时间戳 */
    private long updatedAt;

    /**
     * 构造联系人
     *
     * @param id 联系人主键
     * @param name 联系人姓名
     * @param nickname 备注名
     * @param phone 手机号
     * @param email 邮箱
     * @param company 单位
     * @param address 地址
     * @param note 备注
     * @param avatarUri 头像图片 Uri
     * @param favorite 星标状态
     * @param lastAction 最近动作
     * @param updatedAt 更新时间戳
     */
    public HYHContact(String id, String name, String nickname, String phone, String email,
                      String company, String address, String note, String avatarUri, boolean favorite,
                      String lastAction, long updatedAt) {
        this.id = id;
        this.name = name;
        this.nickname = nickname;
        this.phone = phone;
        this.email = email;
        this.company = company;
        this.address = address;
        this.note = note;
        this.avatarUri = avatarUri;
        this.favorite = favorite;
        this.lastAction = lastAction;
        this.updatedAt = updatedAt;
    }

    /**
     * 取联系人主键
     *
     * @return 联系人主键
     */
    public String getId() {
        return id;
    }

    /**
     * 取联系人姓名
     *
     * @return 联系人姓名
     */
    public String getName() {
        return name == null ? "" : name;
    }

    /**
     * 设联系人姓名
     *
     * @param name 联系人姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 取备注名
     *
     * @return 备注名
     */
    public String getNickname() {
        return nickname == null ? "" : nickname;
    }

    /**
     * 设置备注名
     *
     * @param nickname 备注名
     */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /**
     * 取手机号
     *
     * @return 手机号
     */
    public String getPhone() {
        return phone == null ? "" : phone;
    }

    /**
     * 设手机号
     *
     * @param phone 手机号
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * 取邮箱
     *
     * @return 邮箱
     */
    public String getEmail() {
        return email == null ? "" : email;
    }

    /**
     * 设邮箱
     *
     * @param email 邮箱
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * 取单位
     *
     * @return 单位
     */
    public String getCompany() {
        return company == null ? "" : company;
    }

    /**
     * 设单位
     *
     * @param company 单位
     */
    public void setCompany(String company) {
        this.company = company;
    }

    /**
     * 取地址
     *
     * @return 地址
     */
    public String getAddress() {
        return address == null ? "" : address;
    }

    /**
     * 设地址
     *
     * @param address 地址
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * 取备注
     *
     * @return 备注
     */
    public String getNote() {
        return note == null ? "" : note;
    }

    /**
     * 设置备注
     *
     * @param note 备注
     */
    public void setNote(String note) {
        this.note = note;
    }

    /**
     * 取头像图片 Uri
     *
     * @return 头像图片 Uri
     */
    public String getAvatarUri() {
        return avatarUri == null ? "" : avatarUri;
    }

    /**
     * 设置头像图片 Uri
     *
     * @param avatarUri 头像图片 Uri
     */
    public void setAvatarUri(String avatarUri) {
        this.avatarUri = avatarUri;
    }

    /**
     * 取星标状态
     *
     * @return 是否星标
     */
    public boolean isFavorite() {
        return favorite;
    }

    /**
     * 设星标状态
     *
     * @param favorite 星标状态
     */
    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    /**
     * 取最近动作
     *
     * @return 最近动作
     */
    public String getLastAction() {
        return lastAction == null ? "" : lastAction;
    }

    /**
     * 设最近动作
     *
     * @param lastAction 最近动作
     */
    public void setLastAction(String lastAction) {
        this.lastAction = lastAction;
    }

    /**
     * 取更新时间戳
     *
     * @return 更新时间戳
     */
    public long getUpdatedAt() {
        return updatedAt;
    }

    /**
     * 设更新时间戳
     *
     * @param updatedAt 更新时间戳
     */
    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * 刷新更新时间
     */
    public void touch() {
        updatedAt = System.currentTimeMillis();
    }

    /**
     * 取头像缩写
     *
     * @return 头像缩写
     */
    public String getInitials() {
        String trimmed = getName().trim();
        if (trimmed.isEmpty()) {
            return "HY";
        }
        if (trimmed.length() == 1) {
            return trimmed.toUpperCase(Locale.ROOT);
        }
        return trimmed.substring(0, 2).toUpperCase(Locale.ROOT);
    }
}
