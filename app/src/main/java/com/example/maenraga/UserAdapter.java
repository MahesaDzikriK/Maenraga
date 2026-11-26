package com.example.maenraga;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private Context context;
    private List<User> userList;
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/";

    public UserAdapter(Context context, List<User> userList) {
        this.context = context;
        this.userList = userList;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.textViewNamaLengkap.setText(user.getNamaPengguna());
        holder.textViewPeran.setText(user.getPeran());

        String imageUrl = user.getFotoProfil();
        if (imageUrl != null && !imageUrl.isEmpty() && !imageUrl.equals("null")) {
            Glide.with(context)
                    .load(URL_IMAGE_BASE + imageUrl)
                    .centerCrop()
                    .placeholder(R.drawable.ic_profile)
                    .error(R.drawable.ic_profile)
                    .into(holder.imageViewUser);
        } else {
            holder.imageViewUser.setImageResource(R.drawable.ic_profile);
        }

        holder.buttonUbahPeran.setOnClickListener(v -> {
            if (context instanceof AccountInfoActivity) {
                ((AccountInfoActivity) context).showChangeRoleDialog(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public void filterList(List<User> filteredList) {
        this.userList = filteredList;
        notifyDataSetChanged();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView textViewNamaLengkap, textViewPeran, buttonUbahPeran;
        ImageView imageViewUser;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewNamaLengkap = itemView.findViewById(R.id.textViewNamaLengkap);
            textViewPeran = itemView.findViewById(R.id.textViewPeran);
            buttonUbahPeran = itemView.findViewById(R.id.buttonUbahPeran);
            imageViewUser = itemView.findViewById(R.id.imageViewUser);
        }
    }
}



