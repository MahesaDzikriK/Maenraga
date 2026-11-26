package com.example.maenraga;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TeamAdapter extends RecyclerView.Adapter<TeamAdapter.TeamViewHolder> {

    private List<TeamMember> teamList;
    private Context context;
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/";
    private static final String URL_DELETE_TEAM = "http://maenraga.my.id/maenraga_api/delete_team_member.php";

    public TeamAdapter(Context context, List<TeamMember> teamList) {
        this.context = context;
        this.teamList = teamList;
    }

    @NonNull
    @Override
    public TeamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_team_member, parent, false);
        return new TeamViewHolder(view);
    }

    @SuppressLint("RecyclerView")
    @Override
    public void onBindViewHolder(@NonNull TeamViewHolder holder, int position) {
        TeamMember member = teamList.get(position);

        holder.textViewName.setText(member.getNamaLengkap());
        holder.chipJabatan.setText(member.getJabatan());
        holder.chipDepartemen.setText(member.getDepartemen());
        holder.textViewStatus.setText("Status: " + member.getStatus());

        Glide.with(context)
                .load(URL_IMAGE_BASE + member.getFoto())
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .into(holder.imageViewProfile);

        holder.buttonView.setOnClickListener(v -> showMemberDetailDialog(member));

        holder.buttonEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditTeamMemberActivity.class);
            intent.putExtra("member_id", member.getId());
            context.startActivity(intent);
        });

        holder.buttonDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Hapus Anggota Tim")
                    .setMessage("Apakah Anda yakin ingin menghapus " + member.getNamaLengkap() + "?")
                    .setPositiveButton("Hapus", (dialog, which) -> {
                        deleteMember(member, position);
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });
    }

    private void deleteMember(final TeamMember member, final int position) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_DELETE_TEAM,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String status = jsonObject.getString("status");
                        String message = jsonObject.getString("message");

                        Toast.makeText(context, message, Toast.LENGTH_LONG).show();

                        if (status.equals("success")) {
                            teamList.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, teamList.size());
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
                params.put("id_anggota", String.valueOf(member.getId()));
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    private void showMemberDetailDialog(TeamMember member) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_team_member_detail, null);
        builder.setView(dialogView);

        ImageView imageViewProfileDialog = dialogView.findViewById(R.id.imageViewProfileDialog);
        TextView textViewNameDialog = dialogView.findViewById(R.id.textViewNameDialog);
        Chip chipStatusDialog = dialogView.findViewById(R.id.chipStatusDialog);
        TextView textViewJabatanDialog = dialogView.findViewById(R.id.textViewJabatanDialog);
        TextView textViewDepartemenDialog = dialogView.findViewById(R.id.textViewDepartemenDialog);
        TextView textViewEmailDialog = dialogView.findViewById(R.id.textViewEmailDialog);
        TextView textViewLinkedinDialog = dialogView.findViewById(R.id.textViewLinkedinDialog);
        TextView textViewBioDialog = dialogView.findViewById(R.id.textViewBioDialog);
        Button buttonCloseDialog = dialogView.findViewById(R.id.buttonCloseDialog);

        textViewNameDialog.setText(member.getNamaLengkap());
        chipStatusDialog.setText(member.getStatus());

        if ("aktif".equalsIgnoreCase(member.getStatus())) {
            chipStatusDialog.setChipBackgroundColorResource(R.color.status_active_background);
            chipStatusDialog.setTextColor(ContextCompat.getColor(context, R.color.status_active_text));
        } else {
            chipStatusDialog.setChipBackgroundColorResource(R.color.status_inactive_background);
            chipStatusDialog.setTextColor(ContextCompat.getColor(context, R.color.status_inactive_text));
        }

        String dataNotAvailable = "-";
        textViewJabatanDialog.setText("Jabatan: " + (TextUtils.isEmpty(member.getJabatan()) ? dataNotAvailable : member.getJabatan()));
        textViewDepartemenDialog.setText("Departemen: " + (TextUtils.isEmpty(member.getDepartemen()) ? dataNotAvailable : member.getDepartemen()));
        textViewEmailDialog.setText("Email: " + (TextUtils.isEmpty(member.getEmail()) ? dataNotAvailable : member.getEmail()));
        textViewLinkedinDialog.setText("LinkedIn: " + (TextUtils.isEmpty(member.getLinkedinUrl()) ? dataNotAvailable : member.getLinkedinUrl()));
        textViewBioDialog.setText(TextUtils.isEmpty(member.getBioSingkat()) ? "Bio belum diatur." : member.getBioSingkat());

        Glide.with(context)
                .load(URL_IMAGE_BASE + member.getFoto())
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .into(imageViewProfileDialog);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialog.show();
        buttonCloseDialog.setOnClickListener(v -> dialog.dismiss());
    }

    @Override
    public int getItemCount() {
        return teamList.size();
    }

    public static class TeamViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewProfile;
        TextView textViewName, textViewStatus;
        Chip chipDepartemen, chipJabatan;
        Button buttonView, buttonEdit, buttonDelete;

        public TeamViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewProfile = itemView.findViewById(R.id.imageViewProfile);
            textViewName = itemView.findViewById(R.id.textViewName);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
            chipDepartemen = itemView.findViewById(R.id.chipDepartemen);
            chipJabatan = itemView.findViewById(R.id.chipJabatan);
            buttonView = itemView.findViewById(R.id.buttonView);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}

