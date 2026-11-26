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
import java.util.Locale;

public class VideoCategoryAdapter extends RecyclerView.Adapter<VideoCategoryAdapter.ViewHolder> {

    private Context context;
    private List<VideoCategory> list;

    public VideoCategoryAdapter(Context context, List<VideoCategory> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_video_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VideoCategory item = list.get(position);
        holder.namaKategori.setText(item.getNama());
        holder.jumlahVideo.setText(String.format(Locale.getDefault(), "Jumlah video : %d", item.getJumlahVideo()));
        holder.buttonHapus.setOnClickListener(v -> {
            if (context instanceof VideoCategoryActivity) {
                ((VideoCategoryActivity) context).showDeleteConfirmationDialog(item.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void filterList(List<VideoCategory> filteredList) {
        this.list = filteredList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView namaKategori, jumlahVideo;
        Button buttonHapus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            namaKategori = itemView.findViewById(R.id.textViewNamaKategori);
            jumlahVideo = itemView.findViewById(R.id.textViewJumlahVideo);
            buttonHapus = itemView.findViewById(R.id.buttonHapus);
        }
    }
}

