package com.example.maenraga;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CabangOlahragaAdapter extends RecyclerView.Adapter<CabangOlahragaAdapter.ViewHolder> {

    private Context context;
    private List<CabangOlahraga> list;

    public CabangOlahragaAdapter(Context context, List<CabangOlahraga> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cabang_olahraga, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CabangOlahraga item = list.get(position);
        holder.namaCabang.setText(item.getNama());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            holder.deskripsi.setText(Html.fromHtml(item.getDeskripsi(), Html.FROM_HTML_MODE_LEGACY));
        } else {
            holder.deskripsi.setText(Html.fromHtml(item.getDeskripsi()));
        }

        holder.buttonEdit.setOnClickListener(v -> {
            if (context instanceof CabangOlahragaActivity) {
                ((CabangOlahragaActivity) context).openEditActivity(item.getId());
            }
        });

        holder.buttonHapus.setOnClickListener(v -> {
            if (context instanceof CabangOlahragaActivity) {
                ((CabangOlahragaActivity) context).showDeleteConfirmationDialog(item.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView namaCabang, deskripsi;
        Button buttonEdit, buttonHapus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            namaCabang = itemView.findViewById(R.id.textViewNamaCabang);
            deskripsi = itemView.findViewById(R.id.textViewDeskripsi);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonHapus = itemView.findViewById(R.id.buttonHapus);
        }
    }
}

