package com.example.maenraga;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class VideoOlahragaAdapter extends RecyclerView.Adapter<VideoOlahragaAdapter.ViewHolder> {

    private Context context;
    private List<VideoOlahraga> list;
    private OnVideoActionListener actionListener;

    public interface OnVideoActionListener {
        void onEditClicked(VideoOlahraga video);
        void onDeleteClicked(int videoId, String videoTitle);
    }

    public VideoOlahragaAdapter(Context context, List<VideoOlahraga> list, OnVideoActionListener actionListener) {
        this.context = context;
        this.list = list;
        this.actionListener = actionListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_video_olahraga, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VideoOlahraga item = list.get(position);

        holder.judulVideo.setText(item.getJudul());
        String kategoriText = item.getKategori() != null && !item.getKategori().equals("null") ? item.getKategori() : "Tidak ada kategori";
        holder.kategori.setText("Kategori: " + kategoriText);
        holder.link.setText(item.getLink());

        holder.buttonEdit.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onEditClicked(item);
            }
        });

        holder.buttonHapus.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onDeleteClicked(item.getId(), item.getJudul());
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void filterList(List<VideoOlahraga> filteredList) {
        this.list = filteredList;
        notifyDataSetChanged();
    }

    public void setList(List<VideoOlahraga> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView judulVideo, kategori, link;
        Button buttonEdit, buttonHapus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            judulVideo = itemView.findViewById(R.id.textViewJudulVideo);
            kategori = itemView.findViewById(R.id.textViewKategori);
            link = itemView.findViewById(R.id.textViewLink);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonHapus = itemView.findViewById(R.id.buttonHapus);
        }
    }
}
