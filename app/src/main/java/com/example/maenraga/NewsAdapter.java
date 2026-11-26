package com.example.maenraga;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {

    private final List<News> newsList;
    private final Context context;
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/artikel/";
    private static final String URL_DELETE_NEWS = "http://maenraga.my.id/maenraga_api/delete_news.php";

    public NewsAdapter(Context context, List<News> newsList) {
        this.context = context;
        this.newsList = newsList;
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_news, parent, false);
        return new NewsViewHolder(view);
    }

    @SuppressLint("RecyclerView")
    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        News news = newsList.get(position);
        holder.textViewNewsTitle.setText(news.getJudul());

        if (news.getStatus() != null && !news.getStatus().isEmpty()) {
            holder.textViewStatus.setText(news.getStatus());
            holder.textViewStatus.setVisibility(View.VISIBLE);
        } else {
            holder.textViewStatus.setVisibility(View.GONE);
        }

        if (news.getGambar() != null && !news.getGambar().isEmpty() && !news.getGambar().equals("null")) {
            // Glide akan menggabungkan URL_IMAGE_BASE (http://.../uploads/artikel/)
            // dengan nama file dari database (misal: 'namafile.jpg')
            // Menghasilkan: http://.../uploads/artikel/namafile.jpg
            Glide.with(context)
                    .load(URL_IMAGE_BASE + news.getGambar())
                    .placeholder(R.drawable.profile_placeholder)
                    .error(R.drawable.profile_placeholder)
                    .into(holder.imageViewNews);
        } else {
            Glide.with(context).load(R.drawable.profile_placeholder).into(holder.imageViewNews);
        }

        holder.buttonView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ViewNewsActivity.class);
            intent.putExtra("news_id", news.getId());
            context.startActivity(intent);
        });

        holder.buttonEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditNewsActivity.class);
            intent.putExtra("news_id", news.getId());
            context.startActivity(intent);
        });

        holder.buttonDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Hapus Berita")
                    .setMessage("Apakah Anda yakin ingin menghapus berita '" + news.getJudul() + "'?")
                    .setPositiveButton("Hapus", (dialog, which) -> {
                        deleteNewsFromServer(news, position);
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });
    }

    private void deleteNewsFromServer(final News news, final int position) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_DELETE_NEWS,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String status = jsonObject.getString("status");
                        String message = jsonObject.getString("message");

                        Toast.makeText(context, message, Toast.LENGTH_LONG).show();

                        if (status.equals("success")) {
                            newsList.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, newsList.size());
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    Toast.makeText(context, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_berita", String.valueOf(news.getId()));
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    @Override
    public int getItemCount() {
        return newsList.size();
    }

    public static class NewsViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewNews;
        TextView textViewNewsTitle;
        TextView textViewStatus;
        Button buttonView, buttonEdit, buttonDelete;

        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewNews = itemView.findViewById(R.id.imageViewNews);
            textViewNewsTitle = itemView.findViewById(R.id.textViewNewsTitle);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
            buttonView = itemView.findViewById(R.id.buttonView);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}