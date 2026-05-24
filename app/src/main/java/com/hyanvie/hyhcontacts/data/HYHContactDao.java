package com.hyanvie.hyhcontacts.data;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hyanvie.hyhcontacts.HYHContact;
import com.hyanvie.hyhcontacts.core.HYHLog;

import java.util.ArrayList;
import java.util.List;

/**
 * 联系人表读写
 *
 * @author HYH
 */
public class HYHContactDao {
    private static final String TAG = "ContactDao";

    private final HYHDbHelper dbHelper;

    /**
     * 构造 DAO
     *
     * @param dbHelper 数据库帮助类
     */
    public HYHContactDao(HYHDbHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /**
     * 查全部联系人
     *
     * @return 联系人列表
     */
    public List<HYHContact> selectAll() {
        HYHLog.d(TAG, "selectAll");
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(
                HYHDbContract.HYHContactTable.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                HYHDbContract.HYHContactTable.COL_NAME + " COLLATE NOCASE ASC"
        );
        try {
            return readContacts(cursor);
        } finally {
            cursor.close();
        }
    }

    /**
     * 查最近更新联系人
     *
     * @param limit 返回条数
     * @return 联系人列表
     */
    public List<HYHContact> selectRecent(int limit) {
        HYHLog.d(TAG, "selectRecent limit=" + limit);
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(
                HYHDbContract.HYHContactTable.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                HYHDbContract.HYHContactTable.COL_UPDATED_AT + " DESC",
                String.valueOf(limit)
        );
        try {
            return readContacts(cursor);
        } finally {
            cursor.close();
        }
    }

    /**
     * 按主键查联系人
     *
     * @param contactId 联系人主键
     * @return 联系人对象
     */
    public HYHContact selectById(String contactId) {
        HYHLog.d(TAG, "selectById id=" + contactId);
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(
                HYHDbContract.HYHContactTable.TABLE_NAME,
                null,
                HYHDbContract.HYHContactTable.COL_CONTACT_ID + " = ?",
                new String[]{contactId},
                null,
                null,
                null,
                "1"
        );
        try {
            List<HYHContact> contacts = readContacts(cursor);
            return contacts.isEmpty() ? null : contacts.get(0);
        } finally {
            cursor.close();
        }
    }

    /**
     * 插入或更新联系人
     *
     * @param contact 联系人对象
     */
    public void upsert(HYHContact contact) {
        HYHLog.d(TAG, "upsert id=" + contact.getId());
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        ContentValues values = toValues(contact);
        int updateCount = database.update(
                HYHDbContract.HYHContactTable.TABLE_NAME,
                values,
                HYHDbContract.HYHContactTable.COL_CONTACT_ID + " = ?",
                new String[]{contact.getId()}
        );
        if (updateCount == 0) {
            database.insert(HYHDbContract.HYHContactTable.TABLE_NAME, null, values);
        }
    }

    /**
     * 按主键删联系人
     *
     * @param contactId 联系人主键
     */
    public void deleteById(String contactId) {
        HYHLog.w(TAG, "deleteById id=" + contactId);
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        database.delete(
                HYHDbContract.HYHContactTable.TABLE_NAME,
                HYHDbContract.HYHContactTable.COL_CONTACT_ID + " = ?",
                new String[]{contactId}
        );
    }

    /**
     * 查总联系人数量
     *
     * @return 总数量
     */
    public int countAll() {
        return countBySelection(null, null);
    }

    /**
     * 查星标联系人数量
     *
     * @return 星标数量
     */
    public int countFavorites() {
        return countBySelection(HYHDbContract.HYHContactTable.COL_FAVORITE + " = ?", new String[]{"1"});
    }

    /**
     * 查指定条件数量
     *
     * @param selection 查询条件
     * @param selectionArgs 查询参数
     * @return 数量
     */
    private int countBySelection(String selection, String[] selectionArgs) {
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(
                HYHDbContract.HYHContactTable.TABLE_NAME,
                new String[]{"COUNT(*)"},
                selection,
                selectionArgs,
                null,
                null,
                null
        );
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        } finally {
            cursor.close();
        }
    }

    /**
     * 转 ContentValues
     *
     * @param contact 联系人对象
     * @return ContentValues 对象
     */
    private ContentValues toValues(HYHContact contact) {
        ContentValues values = new ContentValues();
        values.put(HYHDbContract.HYHContactTable.COL_CONTACT_ID, contact.getId());
        values.put(HYHDbContract.HYHContactTable.COL_NAME, contact.getName());
        values.put(HYHDbContract.HYHContactTable.COL_NICKNAME, contact.getNickname());
        values.put(HYHDbContract.HYHContactTable.COL_PHONE, contact.getPhone());
        values.put(HYHDbContract.HYHContactTable.COL_EMAIL, contact.getEmail());
        values.put(HYHDbContract.HYHContactTable.COL_COMPANY, contact.getCompany());
        values.put(HYHDbContract.HYHContactTable.COL_ADDRESS, contact.getAddress());
        values.put(HYHDbContract.HYHContactTable.COL_NOTE, contact.getNote());
        values.put(HYHDbContract.HYHContactTable.COL_AVATAR_URI, contact.getAvatarUri());
        values.put(HYHDbContract.HYHContactTable.COL_FAVORITE, contact.isFavorite() ? 1 : 0);
        values.put(HYHDbContract.HYHContactTable.COL_LAST_ACTION, contact.getLastAction());
        values.put(HYHDbContract.HYHContactTable.COL_UPDATED_AT, contact.getUpdatedAt());
        return values;
    }

    /**
     * 从游标转联系人列表
     *
     * @param cursor 游标对象
     * @return 联系人列表
     */
    private List<HYHContact> readContacts(Cursor cursor) {
        List<HYHContact> contacts = new ArrayList<>();
        while (cursor.moveToNext()) {
            contacts.add(new HYHContact(
                    cursor.getString(cursor.getColumnIndexOrThrow(HYHDbContract.HYHContactTable.COL_CONTACT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(HYHDbContract.HYHContactTable.COL_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(HYHDbContract.HYHContactTable.COL_NICKNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(HYHDbContract.HYHContactTable.COL_PHONE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(HYHDbContract.HYHContactTable.COL_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(HYHDbContract.HYHContactTable.COL_COMPANY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(HYHDbContract.HYHContactTable.COL_ADDRESS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(HYHDbContract.HYHContactTable.COL_NOTE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(HYHDbContract.HYHContactTable.COL_AVATAR_URI)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(HYHDbContract.HYHContactTable.COL_FAVORITE)) == 1,
                    cursor.getString(cursor.getColumnIndexOrThrow(HYHDbContract.HYHContactTable.COL_LAST_ACTION)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(HYHDbContract.HYHContactTable.COL_UPDATED_AT))
            ));
        }
        return contacts;
    }
}
