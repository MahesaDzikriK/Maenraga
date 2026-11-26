package com.example.maenraga;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;

public class ViewProfileActivity extends AppCompatActivity {

    private TextView textViewUsername, textViewEmail, textViewRole, textViewBio;
    private ImageView imageViewProfilePicture;
    private Button buttonEditProfile, buttonBack;
    private SessionManager sessionManager;
    private static final String URL_GET_PROFILE = "http://maenraga.my.id/maenraga_api/get_user_profile.php";
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_profile);

        sessionManager = new SessionManager(getApplicationContext());

        textViewUsername = findViewById(R.id.textViewUsername);
        textViewEmail = findViewById(R.id.textViewEmail);
        textViewRole = findViewById(R.id.textViewRole);
        textViewBio = findViewById(R.id.textViewBio);
        imageViewProfilePicture = findViewById(R.id.imageViewProfilePicture);
        buttonEditProfile = findViewById(R.id.buttonEditProfile);
        buttonBack = findViewById(R.id.buttonBack);

        buttonEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ViewProfileActivity.this, EditProfileActivity.class);
            intent.putExtra("username", textViewUsername.getText().toString());
            intent.putExtra("email", textViewEmail.getText().toString());
            intent.putExtra("role", textViewRole.getText().toString());
            intent.putExtra("bio", textViewBio.getText().toString());
            intent.putExtra("image_url", sessionManager.getUserDetails().get(SessionManager.KEY_GAMBAR));
            startActivity(intent);
        });

        buttonBack.setOnClickListener(v -> {
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchProfileData();
    }

    private void fetchProfileData() {
        HashMap<String, String> user = sessionManager.getUserDetails();
        String userId = user.get(SessionManager.KEY_ID);

        String url = URL_GET_PROFILE + "?id=" + userId;

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONObject data = response.getJSONObject("data");
                            String username = data.getString("nama_pengguna");
                            String email = data.getString("email");
                            String role = data.getString("peran");
                            String bio = data.optString("deskripsi", "Bio belum diisi.");
                            String imageUrl = data.optString("gambar", "");

                            textViewUsername.setText(username);
                            textViewEmail.setText(email);
                            textViewRole.setText(role.substring(0, 1).toUpperCase() + role.substring(1));
                            textViewBio.setText(bio.isEmpty() ? "Bio belum diisi." : bio);

                            if (!imageUrl.isEmpty() && !imageUrl.equals("null")) {
                                Glide.with(this)
                                        .load(URL_IMAGE_BASE + imageUrl)
                                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                                        .skipMemoryCache(true)
                                        .placeholder(R.drawable.profile_placeholder)
                                        .error(R.drawable.profile_placeholder)
                                        .circleCrop()
                                        .into(imageViewProfilePicture);
                            } else {
                                Glide.with(this).load(R.drawable.profile_placeholder).circleCrop().into(imageViewProfilePicture);
                            }
                        } else {
                            Toast.makeText(this, response.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show()
        );

        Volley.newRequestQueue(this).add(jsonObjectRequest);
    }

}
