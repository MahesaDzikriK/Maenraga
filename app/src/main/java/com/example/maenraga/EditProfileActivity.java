package com.example.maenraga;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private EditText editTextUsername, editTextBio;
    private TextView textViewEmail, textViewRole;
    private ImageView imageViewProfilePicture;
    private Button buttonCancel, buttonSave;
    private FrameLayout frameLayoutProfilePicture;

    private SessionManager sessionManager;
    private Bitmap bitmap;
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String URL_UPDATE_PROFILE = "http://maenraga.my.id/maenraga_api/update_profile.php";
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        sessionManager = new SessionManager(getApplicationContext());

        editTextUsername = findViewById(R.id.editTextUsername);
        editTextBio = findViewById(R.id.editTextBio);
        textViewEmail = findViewById(R.id.textViewEmail);
        textViewRole = findViewById(R.id.textViewRole);
        imageViewProfilePicture = findViewById(R.id.imageViewProfilePicture);
        buttonCancel = findViewById(R.id.buttonCancel);
        buttonSave = findViewById(R.id.buttonSave);
        frameLayoutProfilePicture = findViewById(R.id.frameLayoutProfilePicture);

        loadProfileData();

        buttonCancel.setOnClickListener(v -> finish());
        buttonSave.setOnClickListener(v -> updateProfile());
        frameLayoutProfilePicture.setOnClickListener(v -> openGallery());
    }

    private void loadProfileData() {
        Intent intent = getIntent();
        editTextUsername.setText(intent.getStringExtra("username"));
        textViewEmail.setText(intent.getStringExtra("email"));
        String role = intent.getStringExtra("role");
        textViewRole.setText(role.substring(0, 1).toUpperCase() + role.substring(1));
        editTextBio.setText(intent.getStringExtra("bio"));
        String imageUrl = intent.getStringExtra("image_url");

        if (imageUrl != null && !imageUrl.isEmpty() && !imageUrl.equals("null")) {
            Glide.with(this).load(URL_IMAGE_BASE + imageUrl).circleCrop().into(imageViewProfilePicture);
        } else {
            Glide.with(this).load(R.drawable.profile_placeholder).circleCrop().into(imageViewProfilePicture);
        }
    }

    private void openGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Pilih Gambar"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                Glide.with(this).load(bitmap).circleCrop().into(imageViewProfilePicture);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private String bitmapToBase64(Bitmap bitmap) {
        if (bitmap == null) {
            return "";
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.DEFAULT);
    }

    private void updateProfile() {
        buttonSave.setText("Menyimpan...");
        buttonSave.setEnabled(false);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_UPDATE_PROFILE,
                response -> {
                    buttonSave.setText("Simpan");
                    buttonSave.setEnabled(true);
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_LONG).show();
                        if (jsonObject.getString("status").equals("success")) {
                            String newUsername = editTextUsername.getText().toString().trim();
                            String newImageName = jsonObject.optString("new_image_name", null);

                            sessionManager.editor.putString(SessionManager.KEY_NAMA, newUsername);
                            if (newImageName != null) {
                                sessionManager.editor.putString(SessionManager.KEY_GAMBAR, newImageName);
                            }
                            sessionManager.editor.commit();

                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    buttonSave.setText("Simpan");
                    buttonSave.setEnabled(true);
                    Toast.makeText(this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_pengguna", sessionManager.getUserDetails().get(SessionManager.KEY_ID));
                params.put("nama_pengguna", editTextUsername.getText().toString().trim());
                params.put("deskripsi", editTextBio.getText().toString().trim());
                params.put("gambar", bitmapToBase64(bitmap));
                return params;
            }
        };

        Volley.newRequestQueue(this).add(stringRequest);
    }


}
