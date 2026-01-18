package com.example.mob2041_assignment.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mob2041_assignment.R;
import com.example.mob2041_assignment.model.Notification;
import java.util.ArrayList;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder>{
    private Context context;
    private ArrayList<Notification> list;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onDeleteClick(Notification notification, int position);
        void onItemClick(Notification notification);
    }

    public NotificationAdapter(Context context, ArrayList<Notification> list, OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_noti, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Notification noti = list.get(position);
        if (noti == null) return;

        String title;
        String content;

        switch (noti.getType()) {
            case 1:
                title = context.getString(R.string.noti_title_out_of_stock);
                content = context.getString(R.string.noti_content_out_of_stock, noti.getEntityKey());
                break;
            case 2:
                title = context.getString(R.string.noti_title_account_update);
                content = context.getString(R.string.noti_content_account_update, noti.getEntityKey());
                break;
            default:
                title = context.getString(R.string.noti_title_default);
                content = context.getString(R.string.noti_content_default, noti.getEntityKey());
                break;
        }

        holder.tvTitle.setText(title);
        holder.tvContext.setText(content);
        holder.tvDate.setText(noti.getCreateAt());

        holder.ivDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(noti, position);
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(noti);
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContext, tvDate;
        ImageView ivDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvContext = itemView.findViewById(R.id.tvContext);
            tvDate = itemView.findViewById(R.id.tvDate);
            ivDelete = itemView.findViewById(R.id.ivDelete);
        }
    }
}
