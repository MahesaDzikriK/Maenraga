package com.example.maenraga;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ScoreAdapter extends RecyclerView.Adapter<ScoreAdapter.ScoreViewHolder> {

    private Context context;
    private List<Score> scoreList;

    public ScoreAdapter(Context context, List<Score> scoreList) {
        this.context = context;
        this.scoreList = scoreList;
    }

    @NonNull
    @Override
    public ScoreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_score, parent, false);
        return new ScoreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScoreViewHolder holder, int position) {
        Score score = scoreList.get(position);
        holder.textViewJudul.setText(score.getJudul());
        holder.textViewTimA.setText(score.getTimA());
        holder.textViewSkorA.setText(String.valueOf(score.getSkorA()));
        holder.textViewTimB.setText(score.getTimB());
        holder.textViewSkorB.setText(String.valueOf(score.getSkorB()));
        holder.textViewTanggal.setText(score.getTanggal());
        holder.textViewStatus.setText(score.getStatus());

        holder.buttonLihat.setOnClickListener(v -> {
            if (context instanceof ScoreActivity) {
                ((ScoreActivity) context).showScoreDetailDialog(score.getId());
            }
        });

        holder.buttonEdit.setOnClickListener(v -> {
            if (context instanceof ScoreActivity) {
                Intent intent = new Intent(context, EditScoreActivity.class);
                intent.putExtra("score_id", score.getId());
                ((ScoreActivity) context).getEditScoreLauncher().launch(intent);
            }
        });

        holder.buttonHapus.setOnClickListener(v -> {
            if (context instanceof ScoreActivity) {
                ((ScoreActivity) context).showDeleteConfirmationDialog(score.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return scoreList.size();
    }
    public void filterList(List<Score> filteredList) {
        this.scoreList = filteredList;
        notifyDataSetChanged();
    }

    static class ScoreViewHolder extends RecyclerView.ViewHolder {
        TextView textViewJudul, textViewTimA, textViewSkorA, textViewTimB, textViewSkorB, textViewTanggal, textViewStatus;
        Button buttonLihat, buttonEdit, buttonHapus;

        public ScoreViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewJudul = itemView.findViewById(R.id.textViewJudulPertandingan);
            textViewTimA = itemView.findViewById(R.id.textViewTimA);
            textViewSkorA = itemView.findViewById(R.id.textViewSkorA);
            textViewTimB = itemView.findViewById(R.id.textViewTimB);
            textViewSkorB = itemView.findViewById(R.id.textViewSkorB);
            textViewTanggal = itemView.findViewById(R.id.textViewTanggal);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
            buttonLihat = itemView.findViewById(R.id.buttonLihat);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonHapus = itemView.findViewById(R.id.buttonHapus);
        }
    }
}

