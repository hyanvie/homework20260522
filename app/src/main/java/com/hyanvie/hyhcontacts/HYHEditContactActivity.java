package com.hyanvie.hyhcontacts;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.hyanvie.hyhcontacts.core.HYHAvatarHelper;
import com.hyanvie.hyhcontacts.core.HYHLog;
import com.hyanvie.hyhcontacts.data.HYHContactRepository;
import com.hyanvie.hyhcontacts.databinding.ActivityHyhEditContactBinding;

/**
 * 联系人编辑页
 *
 * @author HYH
 */
public class HYHEditContactActivity extends AppCompatActivity {
    private static final String TAG = "EditContact";

    private final ActivityResultLauncher<String[]> avatarPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::handleAvatarPicked);

    private ActivityHyhEditContactBinding binding;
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
        binding = ActivityHyhEditContactBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new HYHContactRepository(this);
        String contactId = getIntent().getStringExtra("hyh_contact_id");
        currentContact = contactId == null ? repository.createEmptyContact() : repository.findById(contactId);
        if (currentContact == null) {
            currentContact = repository.createEmptyContact();
        }

        bindForm();
        binding.hyhBackButton.setOnClickListener(view -> finish());
        binding.hyhSaveButton.setOnClickListener(view -> saveContact());
        binding.hyhPickAvatarButton.setOnClickListener(view -> pickAvatar());
        binding.hyhEditAvatarButton.setOnClickListener(view -> editAvatar());
    }

    /**
     * 回填表单
     */
    private void bindForm() {
        binding.hyhTitleText.setText(TextUtils.isEmpty(getIntent().getStringExtra("hyh_contact_id")) ? "新增联系人" : "编辑联系人");
        HYHAvatarHelper.bindAvatar(
                currentContact.getAvatarUri(),
                currentContact.getInitials(),
                binding.hyhAvatarImage,
                binding.hyhAvatarText
        );
        binding.hyhNameInput.getEditText().setText(currentContact.getName());
        binding.hyhNicknameInput.getEditText().setText(currentContact.getNickname());
        binding.hyhPhoneInput.getEditText().setText(currentContact.getPhone());
        binding.hyhEmailInput.getEditText().setText(currentContact.getEmail());
        binding.hyhCompanyInput.getEditText().setText(currentContact.getCompany());
        binding.hyhAddressInput.getEditText().setText(currentContact.getAddress());
        binding.hyhNoteInput.getEditText().setText(currentContact.getNote());
        binding.hyhFavoriteSwitch.setChecked(currentContact.isFavorite());
    }

    /**
     * 选择头像
     */
    private void pickAvatar() {
        HYHLog.d(TAG, "pickAvatar");
        avatarPickerLauncher.launch(new String[]{"image/*"});
    }

    /**
     * 处理选中的头像
     *
     * @param uri 选中的图片 Uri
     */
    private void handleAvatarPicked(Uri uri) {
        if (uri == null) {
            return;
        }
        int flags = Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
        try {
            getContentResolver().takePersistableUriPermission(uri, flags);
        } catch (SecurityException exception) {
            HYHLog.w(TAG, "takePersistableUriPermission failed");
        }
        currentContact.setAvatarUri(uri.toString());
        HYHAvatarHelper.bindAvatar(
                currentContact.getAvatarUri(),
                currentContact.getInitials(),
                binding.hyhAvatarImage,
                binding.hyhAvatarText
        );
    }

    /**
     * 调起系统图片编辑
     */
    private void editAvatar() {
        if (TextUtils.isEmpty(currentContact.getAvatarUri())) {
            Snackbar.make(binding.getRoot(), "请先选择头像", Snackbar.LENGTH_SHORT).show();
            return;
        }
        Uri uri = Uri.parse(currentContact.getAvatarUri());
        Intent intent = new Intent(Intent.ACTION_EDIT);
        intent.setDataAndType(uri, "image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        if (intent.resolveActivity(getPackageManager()) == null) {
            Snackbar.make(binding.getRoot(), "未找到图片编辑应用", Snackbar.LENGTH_SHORT).show();
            return;
        }
        startActivity(intent);
    }

    /**
     * 保存联系人
     */
    private void saveContact() {
        String name = binding.hyhNameInput.getEditText().getText().toString().trim();
        String phone = binding.hyhPhoneInput.getEditText().getText().toString().trim();
        if (name.isEmpty() || phone.isEmpty()) {
            HYHLog.w(TAG, "save rejected empty name or phone");
            Snackbar.make(binding.getRoot(), "姓名和电话不能为空", Snackbar.LENGTH_SHORT).show();
            return;
        }

        currentContact.setName(name);
        currentContact.setNickname(binding.hyhNicknameInput.getEditText().getText().toString().trim());
        currentContact.setPhone(phone);
        currentContact.setEmail(binding.hyhEmailInput.getEditText().getText().toString().trim());
        currentContact.setCompany(binding.hyhCompanyInput.getEditText().getText().toString().trim());
        currentContact.setAddress(binding.hyhAddressInput.getEditText().getText().toString().trim());
        currentContact.setNote(binding.hyhNoteInput.getEditText().getText().toString().trim());
        currentContact.setFavorite(binding.hyhFavoriteSwitch.isChecked());
        currentContact.setLastAction("资料刚刚更新");
        currentContact.touch();

        HYHLog.i(TAG, "saveContact id=" + currentContact.getId());
        repository.upsertContact(currentContact);
        Snackbar.make(binding.getRoot(), "联系人已保存", Snackbar.LENGTH_SHORT).show();
        finish();
    }
}
