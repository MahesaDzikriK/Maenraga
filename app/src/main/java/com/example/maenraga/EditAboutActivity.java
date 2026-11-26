package com.example.maenraga;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class EditAboutActivity extends AppCompatActivity {

    private EditText editTextTentang, editTextVisi, editTextMisi, editTextSejarah;
    private ImageView imageView1, imageView2;
    private Button buttonPickImage1, buttonPickImage2, buttonSave;
    private ImageButton buttonBack;
    private Bitmap bitmap1, bitmap2;

    private static final int PICK_IMAGE_REQUEST_1 = 1;
    private static final int PICK_IMAGE_REQUEST_2 = 2;
    private static final String URL_GET_ABOUT = "http://maenraga.my.id/maenraga_api/get_about.php";
    private static final String URL_UPDATE_ABOUT = "http://maenraga.my.id/maenraga_api/update_about.php";
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_about);
        initViews();
        setupListeners();
        fetchAboutData();
    }

    private void initViews() {
        editTextTentang = findViewById(R.id.editTextTentang);
        editTextVisi = findViewById(R.id.editTextVisi);
        editTextMisi = findViewById(R.id.editTextMisi);
        editTextSejarah = findViewById(R.id.editTextSejarah);
        imageView1 = findViewById(R.id.imageView1);
        imageView2 = findViewById(R.id.imageView2);
        buttonPickImage1 = findViewById(R.id.buttonPickImage1);
        buttonPickImage2 = findViewById(R.id.buttonPickImage2);
        buttonSave = findViewById(R.id.buttonSave);
        buttonBack = findViewById(R.id.buttonBack);
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
        buttonPickImage1.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_1));
        buttonPickImage2.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_2));
        buttonSave.setOnClickListener(v -> saveData());
    }

    private void openGallery(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                if (requestCode == PICK_IMAGE_REQUEST_1) {
                    bitmap1 = bitmap;
                    imageView1.setImageBitmap(bitmap1);
                } else if (requestCode == PICK_IMAGE_REQUEST_2) {
                    bitmap2 = bitmap;
                    imageView2.setImageBitmap(bitmap2);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void fetchAboutData() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_ABOUT, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success") && !response.isNull("data")) {
                            populateUI(response.getJSONObject("data"));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> Toast.makeText(this, "Gagal memuat data", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void populateUI(JSONObject data) throws JSONException {
        editTextTentang.setText(data.optString("tentang", ""));
        editTextVisi.setText(data.optString("visi", ""));
        editTextMisi.setText(data.optString("misi", ""));
        editTextSejarah.setText(data.optString("sejarah", ""));

        String img1 = data.optString("gambar1", "");
        if (!TextUtils.isEmpty(img1)) {
            Glide.with(this).load(URL_IMAGE_BASE + img1).into(imageView1);
        }
        String img2 = data.optString("gambar2", "");
        if (!TextUtils.isEmpty(img2)) {
            Glide.with(this).load(URL_IMAGE_BASE + img2).into(imageView2);
        }
    }

    private String bitmapToBase64(Bitmap bitmap) {
        if (bitmap == null) return "";
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream);
        return Base64.encodeToString(stream.toByteArray(), Base64.DEFAULT);
    }

    private void saveData() {
        buttonSave.setText("Menyimpan...");
        buttonSave.setEnabled(false);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_UPDATE_ABOUT,
                response -> {
                    buttonSave.setText(R.string.simpan_perubahan);
                    buttonSave.setEnabled(true);
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_LONG).show();
                        if (jsonObject.getString("status").equals("success")) {
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    buttonSave.setText(R.string.simpan_perubahan);
                    buttonSave.setEnabled(true);
                    Toast.makeText(this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("tentang", editTextTentang.getText().toString().trim());
                params.put("visi", editTextVisi.getText().toString().trim());
                params.put("misi", editTextMisi.getText().toString().trim());
                params.put("sejarah", editTextSejarah.getText().toString().trim());
                params.put("gambar1_base64", bitmapToBase64(bitmap1));
                params.put("gambar2_base64", bitmapToBase64(bitmap2));
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }
}
