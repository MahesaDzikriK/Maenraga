package com.example.maenraga;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class TeamSportAdapter extends RecyclerView.Adapter<TeamSportAdapter.ViewHolder> {

    private Context context;
    private List<TeamSport> list;
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/";

    public TeamSportAdapter(Context context, List<TeamSport> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_team_sport, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TeamSport item = list.get(position);
        holder.namaTim.setText(item.getNama());
        holder.cabangOlahraga.setText(item.getCabangOlahraga());
        holder.negara.setText(item.getNegara());

        Glide.with(context)
                .load(URL_IMAGE_BASE + item.getLogo())
                .centerCrop()
                .placeholder(R.drawable.ic_image_placeholder)
                .into(holder.logo);

        holder.buttonLihat.setOnClickListener(v -> {
            if (context instanceof TeamSportActivity) {
                ((TeamSportActivity) context).showTeamDetailDialog(item.getId());
            }
        });

        holder.buttonEdit.setOnClickListener(v -> {
            if (context instanceof TeamSportActivity) {
                ((TeamSportActivity) context).openEditActivity(item.getId());
            }
        });

        holder.buttonHapus.setOnClickListener(v -> {
            if (context instanceof TeamSportActivity) {
                ((TeamSportActivity) context).showDeleteConfirmationDialog(item.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView logo;
        TextView namaTim, cabangOlahraga, negara;
        Button buttonLihat, buttonEdit, buttonHapus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            logo = itemView.findViewById(R.id.imageViewLogo);
            namaTim = itemView.findViewById(R.id.textViewNamaTim);
            cabangOlahraga = itemView.findViewById(R.id.textViewCabangOlahraga);
            negara = itemView.findViewById(R.id.textViewNegara);
            buttonLihat = itemView.findViewById(R.id.buttonLihat);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonHapus = itemView.findViewById(R.id.buttonHapus);
        }
    }
}


