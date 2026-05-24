package com.hyanvie.hyhcontacts;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hyanvie.hyhcontacts.core.HYHAvatarHelper;
import com.hyanvie.hyhcontacts.databinding.ItemHyhContactBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * 联系人列表适配器
 *
 * @author HYH
 */
public class HYHContactAdapter extends RecyclerView.Adapter<HYHContactAdapter.HYHContactViewHolder> {

    /**
     * 列表事件回调
     *
     * @author HYH
     */
    public interface HYHContactActionListener {

        /**
         * 点击整行
         *
         * @param contact 当前联系人
         */
        void onClick(HYHContact contact);

        /**
         * 切换星标
         *
         * @param contact 当前联系人
         */
        void onFavoriteToggle(HYHContact contact);

        /**
         * 快速拨号
         *
         * @param contact 当前联系人
         */
        void onQuickDial(HYHContact contact);

        /**
         * 快速发短信
         *
         * @param contact 当前联系人
         */
        void onQuickMessage(HYHContact contact);
    }

    private final HYHContactActionListener actionListener;
    private final List<HYHContact> contacts = new ArrayList<>();

    /**
     * 构造适配器
     *
     * @param actionListener 列表事件回调
     */
    public HYHContactAdapter(HYHContactActionListener actionListener) {
        this.actionListener = actionListener;
    }

    /**
     * 替换列表数据
     *
     * @param newContacts 新联系人列表
     */
    public void submitList(List<HYHContact> newContacts) {
        contacts.clear();
        contacts.addAll(newContacts);
        notifyDataSetChanged();
    }

    /**
     * 创建 ViewHolder
     *
     * @param parent   父容器
     * @param viewType 视图类型
     * @return 联系人 ViewHolder
     */
    @NonNull
    @Override
    public HYHContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        ItemHyhContactBinding binding = ItemHyhContactBinding.inflate(layoutInflater, parent, false);
        return new HYHContactViewHolder(binding);
    }

    /**
     * 绑定列表项
     *
     * @param holder   ViewHolder
     * @param position 当前位置
     */
    @Override
    public void onBindViewHolder(@NonNull HYHContactViewHolder holder, int position) {
        holder.bind(contacts.get(position), actionListener);
    }

    /**
     * 取列表数量
     *
     * @return 列表数量
     */
    @Override
    public int getItemCount() {
        return contacts.size();
    }

    /**
     * 联系人 ViewHolder
     *
     * @author HYH
     */
    static class HYHContactViewHolder extends RecyclerView.ViewHolder {
        private final ItemHyhContactBinding binding;

        /**
         * 构造 ViewHolder
         *
         * @param binding 列表项绑定对象
         */
        HYHContactViewHolder(ItemHyhContactBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * 绑定单条联系人
         *
         * @param contact  联系人数据
         * @param listener 事件回调
         */
        void bind(HYHContact contact, HYHContactActionListener listener) {
            HYHAvatarHelper.bindAvatar(
                    contact.getAvatarUri(),
                    contact.getInitials(),
                    binding.hyhAvatarImage,
                    binding.hyhAvatarText
            );
            binding.hyhNameText.setText(contact.getName());
            if (contact.getNickname().isEmpty()) {
                binding.hyhTagText.setVisibility(android.view.View.GONE);
            } else {
                binding.hyhTagText.setVisibility(android.view.View.VISIBLE);
                binding.hyhTagText.setText(contact.getNickname());
            }
            binding.hyhPhoneText.setText(contact.getPhone());
            binding.hyhFavoriteButton.setImageResource(
                    contact.isFavorite() ? R.drawable.hyh_ic_star_filled : R.drawable.hyh_ic_star_outline
            );
            binding.hyhFavoriteButton.setOnClickListener(view -> listener.onFavoriteToggle(contact));
            binding.getRoot().setOnClickListener(view -> listener.onClick(contact));
            binding.hyhQuickCallButton.setOnClickListener(view -> listener.onQuickDial(contact));
            binding.hyhQuickMessageButton.setOnClickListener(view -> listener.onQuickMessage(contact));
        }
    }
}
