package com.example.maenraga;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private Context context;
    private List<Notification> notificationList;
    private OnNotificationClickListener listener;
    private OnNotificationLongClickListener longListener;

    public interface OnNotificationClickListener {
        void onNotificationClick(Notification notification, int position);
    }

    public interface OnNotificationLongClickListener {
        void onNotificationLongClick(Notification notification, int position);
    }

    public NotificationAdapter(Context context, List<Notification> notificationList, OnNotificationClickListener listener, OnNotificationLongClickListener longListener) {
        this.context = context;
        this.notificationList = notificationList;
        this.listener = listener;
        this.longListener = longListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Notification notification = notificationList.get(position);

        holder.textViewMessage.setText(notification.getMessage());
        holder.textViewDate.setText(formatDate(notification.getCreatedAt()));

        if ("status_update".equals(notification.getType())) {
            holder.imageViewIcon.setImageResource(R.drawable.ic_edit);
        } else {
            holder.imageViewIcon.setImageResource(R.drawable.ic_news);
        }

        if (!notification.isRead()) {
            holder.containerNotification.setBackgroundColor(Color.parseColor("#E8F5E9"));
            holder.viewUnreadIndicator.setVisibility(View.VISIBLE);
            holder.textViewMessage.setTypeface(null, Typeface.BOLD);
        } else {
            holder.containerNotification.setBackgroundColor(Color.WHITE);
            holder.viewUnreadIndicator.setVisibility(View.GONE);
            holder.textViewMessage.setTypeface(null, Typeface.NORMAL);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNotificationClick(notification, position);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longListener != null) {
                longListener.onNotificationLongClick(notification, position);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    private String formatDate(String dateStr) {
        SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        SimpleDateFormat output = new SimpleDateFormat("dd MMM, HH:mm", new Locale("id", "ID"));
        try {
            Date date = input.parse(dateStr);
            if (date != null) {
                return output.format(date);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return dateStr;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewMessage, textViewDate;
        ImageView imageViewIcon;
        View viewUnreadIndicator;
        LinearLayout containerNotification;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewMessage = itemView.findViewById(R.id.textViewMessage);
            textViewDate = itemView.findViewById(R.id.textViewDate);
            imageViewIcon = itemView.findViewById(R.id.imageViewIcon);
            viewUnreadIndicator = itemView.findViewById(R.id.viewUnreadIndicator);
            containerNotification = itemView.findViewById(R.id.containerNotification);
        }
    }
}