package com.example.maenraga;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DashboardCommentAdapter extends RecyclerView.Adapter<DashboardCommentAdapter.ViewHolder> {

    private Context context;
    private List<Comment> commentList;

    public DashboardCommentAdapter(Context context, List<Comment> commentList) {
        this.context = context;
        this.commentList = commentList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_dashboard_comment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Comment comment = commentList.get(position);
        holder.textViewUsername.setText(comment.getNamaPengguna());
        holder.textViewContent.setText(comment.getKonten());
        holder.textViewDate.setText(comment.getDibuatPada());
        holder.textViewNewsTitle.setText("pada: " + comment.getNewsTitle());

        holder.itemView.setOnClickListener(v -> {
            if (comment.getNewsId() > 0) {
                Intent intent = new Intent(context, ViewNewsActivity.class);
                intent.putExtra("news_id", comment.getNewsId());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return commentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewUsername, textViewContent, textViewDate, textViewNewsTitle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewUsername = itemView.findViewById(R.id.textViewUsername);
            textViewContent = itemView.findViewById(R.id.textViewContent);
            textViewDate = itemView.findViewById(R.id.textViewDate);
            textViewNewsTitle = itemView.findViewById(R.id.textViewNewsTitle);
        }
    }
}