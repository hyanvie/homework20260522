package com.hyanvie.hyhcontacts.data;

import android.provider.BaseColumns;

/**
 * 数据库常量
 *
 * @author HYH
 */
public final class HYHDbContract {
    public static final String HYH_DB_NAME = "hyh_contacts.db";
    public static final int HYH_DB_VERSION = 2;

    /**
     * 工具类构造器
     */
    private HYHDbContract() {
    }

    /**
     * 联系人表定义
     *
     * @author HYH
     */
    public static final class HYHContactTable implements BaseColumns {
        public static final String TABLE_NAME = "hyh_contact";
        public static final String COL_CONTACT_ID = "contact_id";
        public static final String COL_NAME = "name";
        public static final String COL_NICKNAME = "nickname";
        public static final String COL_PHONE = "phone";
        public static final String COL_EMAIL = "email";
        public static final String COL_COMPANY = "company";
        public static final String COL_ADDRESS = "address";
        public static final String COL_NOTE = "note";
        public static final String COL_AVATAR_URI = "avatar_uri";
        public static final String COL_FAVORITE = "favorite";
        public static final String COL_LAST_ACTION = "last_action";
        public static final String COL_UPDATED_AT = "updated_at";

        /**
         * 工具类构造器
         */
        private HYHContactTable() {
        }
    }
}
