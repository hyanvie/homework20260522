package com.hyanvie.hyhcontacts;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.hyanvie.hyhcontacts.core.HYHLog;
import com.hyanvie.hyhcontacts.core.HYHSystemIntentHelper;
import com.hyanvie.hyhcontacts.data.HYHContactRepository;
import com.hyanvie.hyhcontacts.databinding.ActivityHyhFavoritesBinding;

/**
 * 星标联系人页
 *
 * @author HYH
 */
public class HYHFavoritesActivity extends AppCompatActivity {
    private static final String TAG = "Favorites";

    private ActivityHyhFavoritesBinding binding;
    private HYHContactRepository repository;
    private HYHContactAdapter adapter;

    /**
     * 初始化页面
     *
     * @param savedInstanceState 页面状态
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        HYHLog.i(TAG, "onCreate");
        binding = ActivityHyhFavoritesBinding.inflate(getLayoutInflater());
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
                Intent intent = new Intent(HYHFavoritesActivity.this, HYHContactDetailActivity.class);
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
                contact.setLastAction(contact.isFavorite() ? "已重新加入星标" : "从星标联系人移除");
                contact.touch();
                repository.upsertContact(contact);
                refreshFavorites();
            }

            /**
             * 快速拨号
             *
             * @param contact 当前联系人
             */
            @Override
            public void onQuickDial(HYHContact contact) {
                if (!HYHSystemIntentHelper.openDialer(HYHFavoritesActivity.this, contact.getPhone())) {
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
                if (!HYHSystemIntentHelper.openSms(HYHFavoritesActivity.this, contact.getPhone())) {
                    Snackbar.make(binding.getRoot(), "未找到短信应用", Snackbar.LENGTH_SHORT).show();
                }
            }
        });

        binding.hyhFavoritesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.hyhFavoritesRecyclerView.setAdapter(adapter);
        binding.hyhBackButton.setOnClickListener(view -> finish());
    }

    /**
     * 恢复页面时刷新数据
     */
    @Override
    protected void onResume() {
        super.onResume();
        refreshFavorites();
    }

    /**
     * 刷新星标列表
     */
    private void refreshFavorites() {
        HYHLog.d(TAG, "refreshFavorites");
        adapter.submitList(repository.searchContacts("", true));
        binding.hyhFavoritesEmptyText.setVisibility(adapter.getItemCount() == 0 ? android.view.View.VISIBLE : android.view.View.GONE);
    }
}
