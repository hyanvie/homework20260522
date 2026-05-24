package com.hyanvie.hyhcontacts.data;

import android.content.Context;

import com.hyanvie.hyhcontacts.HYHContact;
import com.hyanvie.hyhcontacts.core.HYHLog;
import com.hyanvie.hyhcontacts.core.HYHNameSearchHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * 联系人业务入口
 *
 * @author HYH
 */
public class HYHContactRepository {
    private static final String TAG = "ContactRepo";

    private final HYHContactDao contactDao;

    /**
     * 构造 Repository
     *
     * @param context 上下文
     */
    public HYHContactRepository(Context context) {
        this.contactDao = new HYHContactDao(new HYHDbHelper(context.getApplicationContext()));
        seedIfNeeded();
    }

    /**
     * 查全部联系人
     *
     * @return 联系人列表
     */
    public List<HYHContact> loadContacts() {
        HYHLog.d(TAG, "loadContacts");
        return contactDao.selectAll();
    }

    /**
     * 搜索联系人
     *
     * @param query 搜索关键字
     * @param favoritesOnly 是否只查星标
     * @return 联系人列表
     */
    public List<HYHContact> searchContacts(String query, boolean favoritesOnly) {
        HYHLog.d(TAG, "searchContacts query=" + query + " favoritesOnly=" + favoritesOnly);
        String keyword = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<HYHContact> result = new ArrayList<>();
        for (HYHContact contact : loadContacts()) {
            if (favoritesOnly && !contact.isFavorite()) {
                continue;
            }
            String haystack = (contact.getName() + " "
                    + contact.getPhone() + " "
                    + contact.getNickname() + " "
                    + contact.getCompany() + " "
                    + contact.getAddress() + " "
                    + HYHNameSearchHelper.buildSearchKey(contact.getName()) + " "
                    + HYHNameSearchHelper.buildInitialKey(contact.getName()) + " "
                    + HYHNameSearchHelper.buildSearchKey(contact.getNickname()) + " "
                    + HYHNameSearchHelper.buildInitialKey(contact.getNickname()))
                    .toLowerCase(Locale.ROOT);
            if (keyword.isEmpty() || haystack.contains(keyword)) {
                result.add(contact);
            }
        }
        Collections.sort(result, buildContactComparator());
        return result;
    }

    /**
     * 查最近联系人
     *
     * @param limit 返回条数
     * @return 联系人列表
     */
    public List<HYHContact> loadRecentContacts(int limit) {
        return contactDao.selectRecent(limit);
    }

    /**
     * 按主键查联系人
     *
     * @param contactId 联系人主键
     * @return 联系人对象
     */
    public HYHContact findById(String contactId) {
        return contactDao.selectById(contactId);
    }

    /**
     * 保存联系人
     *
     * @param contact 联系人对象
     */
    public void upsertContact(HYHContact contact) {
        HYHLog.i(TAG, "upsertContact id=" + contact.getId());
        if (contact.getUpdatedAt() <= 0L) {
            contact.touch();
        }
        contactDao.upsert(contact);
    }

    /**
     * 删除联系人
     *
     * @param contactId 联系人主键
     */
    public void deleteContact(String contactId) {
        HYHLog.w(TAG, "deleteContact id=" + contactId);
        contactDao.deleteById(contactId);
    }

    /**
     * 创建空联系人
     *
     * @return 空联系人对象
     */
    public HYHContact createEmptyContact() {
        return new HYHContact(
                UUID.randomUUID().toString(),
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                false,
                "新建联系人",
                System.currentTimeMillis()
        );
    }

    /**
     * 查联系人总数
     *
     * @return 联系人总数
     */
    public int getContactCount() {
        return contactDao.countAll();
    }

    /**
     * 查星标总数
     *
     * @return 星标总数
     */
    public int getFavoriteCount() {
        return contactDao.countFavorites();
    }

    /**
     * 初始化演示数据
     */
    private void seedIfNeeded() {
        if (contactDao.countAll() > 0) {
            return;
        }

        HYHLog.i(TAG, "seedIfNeeded");
        long now = System.currentTimeMillis();
        List<HYHContact> contacts = new ArrayList<>();
        contacts.add(new HYHContact(UUID.randomUUID().toString(), "韩一航", "班长", "13800138001",
                "hyh001@example.com", "软件工程实验室", "西安市雁塔区", "负责课程资料同步", "", true, "昨天联系过", now - 86_400_000L));
        contacts.add(new HYHContact(UUID.randomUUID().toString(), "林知夏", "界面协作", "13800138002",
                "hyh002@example.com", "视觉设计组", "成都市高新区", "一起讨论界面配色和交互动效", "", true, "2 小时前发过消息", now - 7_200_000L));
        contacts.add(new HYHContact(UUID.randomUUID().toString(), "陈墨", "数据库", "13800138003",
                "hyh003@example.com", "数据服务组", "杭州市余杭区", "协助整理 SQLite 表结构", "", false, "本周待联系", now - 172_800_000L));
        contacts.add(new HYHContact(UUID.randomUUID().toString(), "苏北辰", "产品讨论", "13800138004",
                "hyh004@example.com", "移动应用小组", "上海市浦东新区", "项目需求沟通", "", false, "今天打过电话", now - 3_600_000L));

        for (HYHContact contact : contacts) {
            contactDao.upsert(contact);
        }
    }

    /**
     * 联系人排序规则
     *
     * @return 排序器
     */
    private Comparator<HYHContact> buildContactComparator() {
        return (left, right) -> {
            String leftKey = buildSortKey(left);
            String rightKey = buildSortKey(right);
            int initialCompare = leftKey.compareToIgnoreCase(rightKey);
            if (initialCompare != 0) {
                return initialCompare;
            }
            String leftFull = HYHNameSearchHelper.buildSearchKey(left.getName()).trim();
            String rightFull = HYHNameSearchHelper.buildSearchKey(right.getName()).trim();
            int fullCompare = leftFull.compareToIgnoreCase(rightFull);
            if (fullCompare != 0) {
                return fullCompare;
            }
            return left.getName().compareToIgnoreCase(right.getName());
        };
    }

    /**
     * 生成排序键
     *
     * @param contact 联系人
     * @return 排序键
     */
    private String buildSortKey(HYHContact contact) {
        String initialKey = HYHNameSearchHelper.buildInitialKey(contact.getName()).trim();
        if (!initialKey.isEmpty()) {
            return initialKey;
        }
        String searchKey = HYHNameSearchHelper.buildSearchKey(contact.getName()).trim();
        if (!searchKey.isEmpty()) {
            return searchKey;
        }
        return "~" + contact.getName();
    }
}
