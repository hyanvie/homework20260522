package com.hyanvie.hyhcontacts;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.hyanvie.hyhcontacts.core.HYHAvatarHelper;
import com.hyanvie.hyhcontacts.core.HYHLog;
import com.hyanvie.hyhcontacts.core.HYHSystemIntentHelper;
import com.hyanvie.hyhcontacts.data.HYHContactRepository;
import com.hyanvie.hyhcontacts.databinding.ActivityHyhContactDetailBinding;

/**
 * 联系人详情页
 *
 * @author HYH
 */
public class HYHContactDetailActivity extends AppCompatActivity {
    private static final String TAG = "ContactDetail";

    private ActivityHyhContactDetailBinding binding;
    private HYHContactRepository repository;
    private HYHContact currentContact;

    /**
     * 初始化页面
     *
     * @param savedInstanceState 页面状态
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        HYHLog.i(TAG, "onCreate");
        binding = ActivityHyhContactDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new HYHContactRepository(this);
        String contactId = getIntent().getStringExtra("hyh_contact_id");
        currentContact = repository.findById(contactId);
        if (currentContact == null) {
            HYHLog.w(TAG, "contact not found id=" + contactId);
            finish();
            return;
        }

        bindContact();
        bindEvents();
    }

    /**
     * 恢复页面时刷新数据
     */
    @Override
    protected void onResume() {
        super.onResume();
        HYHLog.d(TAG, "onResume");
        HYHContact updatedContact = repository.findById(getIntent().getStringExtra("hyh_contact_id"));
        if (updatedContact != null) {
            currentContact = updatedContact;
            bindContact();
        }
    }

    /**
     * 绑定页面事件
     */
    private void bindEvents() {
        binding.hyhBackButton.setOnClickListener(view -> finish());
        binding.hyhEditButton.setOnClickListener(view -> {
            Intent intent = new Intent(this, HYHEditContactActivity.class);
            intent.putExtra("hyh_contact_id", currentContact.getId());
            startActivity(intent);
        });
        binding.hyhDeleteButton.setOnClickListener(view -> showDeleteDialog());
        binding.hyhCallButton.setOnClickListener(view -> openDialer());
        binding.hyhMessageButton.setOnClickListener(view -> openSms());
        binding.hyhMailButton.setOnClickListener(view -> openMail());
        binding.hyhPhoneValue.setOnClickListener(view -> openDialer());
        binding.hyhPhoneValue.setOnLongClickListener(view -> {
            copyField("手机号", currentContact.getPhone());
            return true;
        });
        binding.hyhEmailValue.setOnClickListener(view -> openMail());
        binding.hyhEmailValue.setOnLongClickListener(view -> {
            copyField("邮箱", currentContact.getEmail());
            return true;
        });
        binding.hyhAddressValue.setOnClickListener(view -> openMap());
        binding.hyhAddressValue.setOnLongClickListener(view -> {
            shareContact();
            return true;
        });
        binding.hyhFavoriteChip.setOnClickListener(view -> toggleFavorite());
    }

    /**
     * 刷新页面内容
     */
    private void bindContact() {
        HYHLog.d(TAG, "bindContact id=" + currentContact.getId());
        HYHAvatarHelper.bindAvatar(
                currentContact.getAvatarUri(),
                currentContact.getInitials(),
                binding.hyhAvatarImage,
                binding.hyhAvatarText
        );
        binding.hyhNameText.setText(currentContact.getName());
        binding.hyhNicknameText.setText(currentContact.getNickname().isEmpty() ? "未设置备注" : currentContact.getNickname());
        binding.hyhPhoneValue.setText(currentContact.getPhone());
        binding.hyhEmailValue.setText(currentContact.getEmail());
        binding.hyhCompanyValue.setText(currentContact.getCompany());
        binding.hyhAddressValue.setText(currentContact.getAddress());
        binding.hyhNoteValue.setText(currentContact.getNote());
        binding.hyhActivityValue.setText(currentContact.getLastAction());
        binding.hyhFavoriteChip.setText(currentContact.isFavorite() ? "已星标" : "设为星标");
    }

    /**
     * 切换星标状态
     */
    private void toggleFavorite() {
        currentContact.setFavorite(!currentContact.isFavorite());
        currentContact.setLastAction(currentContact.isFavorite() ? "刚刚加入星标联系人" : "刚刚取消星标");
        currentContact.touch();
        repository.upsertContact(currentContact);
        HYHLog.i(TAG, "toggleFavorite id=" + currentContact.getId() + " favorite=" + currentContact.isFavorite());
        bindContact();
    }

    /**
     * 弹删除确认框
     */
    private void showDeleteDialog() {
        new AlertDialog.Builder(this)
                .setTitle("删除联系人")
                .setMessage("删除后将无法恢复，确定删除 " + currentContact.getName() + " 吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialogInterface, i) -> {
                    HYHLog.w(TAG, "delete contact id=" + currentContact.getId());
                    repository.deleteContact(currentContact.getId());
                    finish();
                })
                .show();
    }

    /**
     * 打开拨号盘
     */
    private void openDialer() {
        HYHLog.d(TAG, "openDialer id=" + currentContact.getId());
        if (HYHSystemIntentHelper.openDialer(this, currentContact.getPhone())) {
            updateLastAction("已打开拨号盘");
            return;
        }
        Snackbar.make(binding.getRoot(), "未找到拨号应用", Snackbar.LENGTH_SHORT).show();
    }

    /**
     * 打开短信应用
     */
    private void openSms() {
        HYHLog.d(TAG, "openSms id=" + currentContact.getId());
        if (HYHSystemIntentHelper.openSms(this, currentContact.getPhone())) {
            updateLastAction("已打开短信应用");
            return;
        }
        Snackbar.make(binding.getRoot(), "未找到短信应用", Snackbar.LENGTH_SHORT).show();
    }

    /**
     * 打开邮件应用
     */
    private void openMail() {
        HYHLog.d(TAG, "openMail id=" + currentContact.getId());
        if (HYHSystemIntentHelper.openEmail(this, currentContact.getEmail(), "联系 " + currentContact.getName())) {
            updateLastAction("已打开邮件应用");
            return;
        }
        Snackbar.make(binding.getRoot(), "未找到邮件应用", Snackbar.LENGTH_SHORT).show();
    }

    /**
     * 打开地图
     */
    private void openMap() {
        HYHLog.d(TAG, "openMap id=" + currentContact.getId());
        if (HYHSystemIntentHelper.openMap(this, currentContact.getAddress())) {
            updateLastAction("已打开地图");
            return;
        }
        Snackbar.make(binding.getRoot(), "未找到地图应用", Snackbar.LENGTH_SHORT).show();
    }

    /**
     * 分享联系人
     */
    private void shareContact() {
        String content = "姓名: " + currentContact.getName()
                + "\n电话: " + currentContact.getPhone()
                + "\n邮箱: " + currentContact.getEmail()
                + "\n单位: " + currentContact.getCompany()
                + "\n地址: " + currentContact.getAddress();
        if (HYHSystemIntentHelper.shareText(this, "分享联系人", content)) {
            updateLastAction("已打开分享面板");
            return;
        }
        Snackbar.make(binding.getRoot(), "未找到分享应用", Snackbar.LENGTH_SHORT).show();
    }

    /**
     * 复制字段内容
     *
     * @param label 字段名
     * @param text 字段值
     */
    private void copyField(String label, String text) {
        if (HYHSystemIntentHelper.copyText(this, label, text)) {
            Snackbar.make(binding.getRoot(), label + "已复制", Snackbar.LENGTH_SHORT).show();
            updateLastAction(label + "已复制");
        }
    }

    /**
     * 更新最近动作
     *
     * @param text 动作文案
     */
    private void updateLastAction(String text) {
        currentContact.setLastAction(text);
        currentContact.touch();
        repository.upsertContact(currentContact);
        binding.hyhActivityValue.setText(text);
    }
}
