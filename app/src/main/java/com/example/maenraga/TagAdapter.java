package com.example.maenraga;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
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
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TagAdapter extends RecyclerView.Adapter<TagAdapter.TagViewHolder> {

    private List<Tag> tagList;
    private Context context;
    private static final String URL_DELETE_TAG = "http://maenraga.my.id/maenraga_api/delete_tag.php";

    public TagAdapter(Context context, List<Tag> tagList) {
        this.context = context;
        this.tagList = tagList;
    }

    @NonNull
    @Override
    public TagViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new TagViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TagViewHolder holder, int position) {
        Tag tag = tagList.get(position);
        holder.textViewTagName.setText(tag.getName());

        holder.buttonEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditTagActivity.class);
            intent.putExtra("tag_id", tag.getId());
            intent.putExtra("tag_name", tag.getName());
            context.startActivity(intent);
        });

        holder.buttonDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Apakah anda yakin?")
                    .setMessage("Data yang terpilih akan terhapus dari daftar.")
                    .setPositiveButton("Hapus", (dialog, which) -> {
                        deleteTagFromServer(tag, position);
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });
    }

    private void deleteTagFromServer(final Tag tag, final int position) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_DELETE_TAG,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String status = jsonObject.getString("status");
                        String message = jsonObject.getString("message");

                        Toast.makeText(context, message, Toast.LENGTH_LONG).show();

                        if (status.equals("success")) {
                            tagList.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, tagList.size());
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
                params.put("id_tag", String.valueOf(tag.getId()));
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(context);
        requestQueue.add(stringRequest);
    }

    @Override
    public int getItemCount() {
        return tagList.size();
    }

    public static class TagViewHolder extends RecyclerView.ViewHolder {
        TextView textViewTagName;
        Button buttonEdit, buttonDelete;

        public TagViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewTagName = itemView.findViewById(R.id.textViewCategoryName);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
