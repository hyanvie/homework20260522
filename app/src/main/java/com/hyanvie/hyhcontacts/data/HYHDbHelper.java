package com.hyanvie.hyhcontacts.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.hyanvie.hyhcontacts.core.HYHLog;

/**
 * 数据库帮助类
 *
 * @author HYH
 */
public class HYHDbHelper extends SQLiteOpenHelper {
    private static final String TAG = "DbHelper";

    /**
     * 构造数据库帮助类
     *
     * @param context 上下文
     */
    public HYHDbHelper(Context context) {
        super(context, HYHDbContract.HYH_DB_NAME, null, HYHDbContract.HYH_DB_VERSION);
    }

    /**
     * 首次建表
     *
     * @param db 数据库对象
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        HYHLog.i(TAG, "onCreate db");
        db.execSQL("CREATE TABLE " + HYHDbContract.HYHContactTable.TABLE_NAME + " ("
                + HYHDbContract.HYHContactTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + HYHDbContract.HYHContactTable.COL_CONTACT_ID + " TEXT NOT NULL UNIQUE, "
                + HYHDbContract.HYHContactTable.COL_NAME + " TEXT NOT NULL, "
                + HYHDbContract.HYHContactTable.COL_NICKNAME + " TEXT, "
                + HYHDbContract.HYHContactTable.COL_PHONE + " TEXT NOT NULL, "
                + HYHDbContract.HYHContactTable.COL_EMAIL + " TEXT, "
                + HYHDbContract.HYHContactTable.COL_COMPANY + " TEXT, "
                + HYHDbContract.HYHContactTable.COL_ADDRESS + " TEXT, "
                + HYHDbContract.HYHContactTable.COL_NOTE + " TEXT, "
                + HYHDbContract.HYHContactTable.COL_AVATAR_URI + " TEXT, "
                + HYHDbContract.HYHContactTable.COL_FAVORITE + " INTEGER NOT NULL DEFAULT 0, "
                + HYHDbContract.HYHContactTable.COL_LAST_ACTION + " TEXT, "
                + HYHDbContract.HYHContactTable.COL_UPDATED_AT + " INTEGER NOT NULL"
                + ")");
    }

    /**
     * 升级数据库
     *
     * @param db 数据库对象
     * @param oldVersion 旧版本
     * @param newVersion 新版本
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        HYHLog.w(TAG, "onUpgrade " + oldVersion + " -> " + newVersion);
        db.execSQL("DROP TABLE IF EXISTS " + HYHDbContract.HYHContactTable.TABLE_NAME);
        onCreate(db);
    }
}
