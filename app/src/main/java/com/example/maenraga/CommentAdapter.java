package com.example.maenraga;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private List<Comment> commentList;
    private Context context;
    private OnReplyClickListener replyClickListener;
    private boolean showReplyButton;
    private boolean showDeleteButton;

    private static final String URL_DELETE_COMMENT = "http://maenraga.my.id/maenraga_api/delete_comment.php";

    public interface OnReplyClickListener {
        void onReplyClick(Comment commentToReply);
    }

    public CommentAdapter(Context context, List<Comment> commentList, OnReplyClickListener listener) {
        this.context = context;
        this.commentList = commentList;
        this.replyClickListener = listener;
        this.showReplyButton = true;
        SessionManager sessionManager = new SessionManager(context);
        String userRole = sessionManager.getUserDetails().get(SessionManager.KEY_PERAN);
        this.showDeleteButton = userRole != null && (userRole.equalsIgnoreCase("admin") || userRole.equalsIgnoreCase("founder"));
    }

    public CommentAdapter(Context context, List<Comment> commentList) {
        this.context = context;
        this.commentList = commentList;
        this.replyClickListener = null;
        this.showReplyButton = false;
        SessionManager sessionManager = new SessionManager(context);
        String userRole = sessionManager.getUserDetails().get(SessionManager.KEY_PERAN);
        this.showDeleteButton = userRole != null && (userRole.equalsIgnoreCase("admin") || userRole.equalsIgnoreCase("founder"));
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Comment comment = commentList.get(position);

        int indentLevel = comment.getLevel();
        int effectiveIndentLevel = Math.min(indentLevel, 1);
        int indentPx = dpToPx(effectiveIndentLevel * 24);

        ViewGroup.MarginLayoutParams layoutParams = (ViewGroup.MarginLayoutParams) holder.itemView.getLayoutParams();
        if (layoutParams != null) {
            layoutParams.leftMargin = indentPx;
            holder.itemView.setLayoutParams(layoutParams);
        }

        holder.username.setText(comment.getNamaPengguna());
        holder.commentContent.setText(comment.getKonten());
        holder.timestamp.setText(formatDate(comment.getDibuatPada()));


        if (comment.getNewsTitle() != null && !comment.getNewsTitle().isEmpty()) {
            holder.newsTitle.setText("pada: " + comment.getNewsTitle());
            holder.newsTitle.setVisibility(View.VISIBLE);
        } else {
            holder.newsTitle.setVisibility(View.GONE);
        }



        if (showReplyButton && replyClickListener != null) {
            holder.replyButton.setVisibility(View.VISIBLE);
            holder.replyButton.setOnClickListener(v -> replyClickListener.onReplyClick(comment));
        } else {
            holder.replyButton.setVisibility(View.GONE);
        }

        if (showDeleteButton) {
            holder.deleteButton.setVisibility(View.VISIBLE);
            holder.deleteButton.setOnClickListener(v -> showDeleteConfirmation(comment, position));
        } else {
            holder.deleteButton.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return commentList.size();
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.getResources().getDisplayMetrics()
        );
    }

    private String formatDate(String dateStr) {
        if (dateStr == null) return "";
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy | HH:mm", new Locale("id", "ID"));
        try {
            Date date = inputFormat.parse(dateStr);
            if (date != null) {
                return outputFormat.format(date);
            }
        } catch (ParseException e) {
            return dateStr;
        }
        return dateStr;
    }

    private void showDeleteConfirmation(final Comment comment, final int position) {
        new AlertDialog.Builder(context)
                .setTitle("Hapus Komentar")
                .setMessage("Hapus komentar ini dan semua balasannya?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    deleteCommentFromServer(comment.getIdKomentar(), position);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void deleteCommentFromServer(final int commentId, final int position) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_DELETE_COMMENT,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String status = jsonObject.getString("status");
                        String message = jsonObject.getString("message");

                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();

                        if (status.equals("success")) {
                            if (position >= 0 && position < commentList.size()) {
                                commentList.remove(position);
                                notifyItemRemoved(position);
                                notifyItemRangeChanged(position, commentList.size() - position);
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    Toast.makeText(context, "Gagal menghapus: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_komentar_berita", String.valueOf(commentId));
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    public static class CommentViewHolder extends RecyclerView.ViewHolder {
        TextView username, commentContent, timestamp, newsTitle;
        Button replyButton, deleteButton;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            username = itemView.findViewById(R.id.tv_username);
            commentContent = itemView.findViewById(R.id.tv_comment_content);
            timestamp = itemView.findViewById(R.id.tv_timestamp);
            replyButton = itemView.findViewById(R.id.btn_balas);
            newsTitle = itemView.findViewById(R.id.tv_news_title);
            deleteButton = itemView.findViewById(R.id.btn_hapus);
        }
    }
}