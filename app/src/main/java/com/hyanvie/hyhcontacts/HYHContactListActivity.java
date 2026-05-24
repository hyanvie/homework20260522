package com.hyanvie.hyhcontacts;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.hyanvie.hyhcontacts.core.HYHLog;
import com.hyanvie.hyhcontacts.core.HYHSystemIntentHelper;
import com.hyanvie.hyhcontacts.data.HYHContactRepository;
import com.hyanvie.hyhcontacts.databinding.ActivityHyhContactListBinding;

/**
 * 通讯录首页
 *
 * @author HYH
 */
public class HYHContactListActivity extends AppCompatActivity {
    private static final String TAG = "ContactList";

    private ActivityHyhContactListBinding binding;
    private HYHContactRepository repository;
    private HYHContactAdapter adapter;
    private boolean favoritesOnly = true;

    /**
     * 初始化页面
     *
     * @param savedInstanceState 页面状态
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        HYHLog.i(TAG, "onCreate");
        binding = ActivityHyhContactListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new HYHContactRepository(this);
        adapter = new HYHContactAdapter(new HYHContactAdapter.HYHContactActionListener() {
            /**
             * 打开详情页
             *
             * @param contact 当前联系人
             */
            @Override
            public void onClick(HYHContact contact) {
                Intent intent = new Intent(HYHContactListActivity.this, HYHContactDetailActivity.class);
                intent.putExtra("hyh_contact_id", contact.getId());
                startActivity(intent);
            }

            /**
             * 切换星标
             *
             * @param contact 当前联系人
             */
            @Override
            public void onFavoriteToggle(HYHContact contact) {
                HYHLog.d(TAG, "toggle favorite id=" + contact.getId());
                contact.setFavorite(!contact.isFavorite());
                contact.setLastAction(contact.isFavorite() ? "已加入星标联系人" : "已取消星标");
                contact.touch();
                repository.upsertContact(contact);
                refreshList(binding.hyhSearchView.getQuery().toString());
                Snackbar.make(binding.getRoot(), contact.isFavorite() ? "已星标该联系人" : "已取消星标", Snackbar.LENGTH_SHORT).show();
            }

            /**
             * 快速拨号
             *
             * @param contact 当前联系人
             */
            @Override
            public void onQuickDial(HYHContact contact) {
                HYHLog.d(TAG, "quick dial id=" + contact.getId());
                if (!HYHSystemIntentHelper.openDialer(HYHContactListActivity.this, contact.getPhone())) {
                    Snackbar.make(binding.getRoot(), "未找到拨号应用", Snackbar.LENGTH_SHORT).show();
                }
            }

            /**
             * 快速发短信
             *
             * @param contact 当前联系人
             */
            @Override
            public void onQuickMessage(HYHContact contact) {
                HYHLog.d(TAG, "quick message id=" + contact.getId());
                if (!HYHSystemIntentHelper.openSms(HYHContactListActivity.this, contact.getPhone())) {
                    Snackbar.make(binding.getRoot(), "未找到短信应用", Snackbar.LENGTH_SHORT).show();
                }
            }
        });

        binding.hyhRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.hyhRecyclerView.setAdapter(adapter);
        binding.hyhTabLayout.addTab(binding.hyhTabLayout.newTab().setText("星标联系人"));
        binding.hyhTabLayout.addTab(binding.hyhTabLayout.newTab().setText("联系人列表"));
        binding.hyhTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            /**
             * 选中页签
             *
             * @param tab 当前页签
             */
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                favoritesOnly = tab != null && tab.getPosition() == 0;
                refreshList(binding.hyhSearchView.getQuery().toString());
            }

            /**
             * 取消选中页签
             *
             * @param tab 当前页签
             */
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            /**
             * 重复点击页签
             *
             * @param tab 当前页签
             */
            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        binding.hyhTabLayout.selectTab(binding.hyhTabLayout.getTabAt(0));
        binding.hyhSwipeRefresh.setOnRefreshListener(() -> {
            HYHLog.d(TAG, "manual refresh");
            refreshList(binding.hyhSearchView.getQuery().toString());
            binding.hyhSwipeRefresh.setRefreshing(false);
        });

        binding.hyhAddContactFab.setOnClickListener(view -> startActivity(new Intent(this, HYHEditContactActivity.class)));

        binding.hyhSearchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            /**
             * 提交搜索
             *
             * @param query 搜索关键字
             * @return 已消费事件
             */
            @Override
            public boolean onQueryTextSubmit(String query) {
                refreshList(query);
                return true;
            }

            /**
             * 变更搜索内容
             *
             * @param newText 搜索关键字
             * @return 已消费事件
             */
            @Override
            public boolean onQueryTextChange(String newText) {
                refreshList(newText);
                return true;
            }
        });
    }

    /**
     * 恢复页面时刷新数据
     */
    @Override
    protected void onResume() {
        super.onResume();
        HYHLog.d(TAG, "onResume");
        refreshList(binding.hyhSearchView.getQuery().toString());
    }

    /**
     * 刷新列表和统计
     *
     * @param query 搜索关键字
     */
    private void refreshList(String query) {
        HYHLog.d(TAG, "refreshList query=" + query);
        adapter.submitList(repository.searchContacts(query, favoritesOnly));
        int total = repository.getContactCount();
        int favoriteCount = repository.getFavoriteCount();
        binding.hyhSummaryText.setText(getString(R.string.hyh_summary_format, total, favoriteCount));
    }
}
