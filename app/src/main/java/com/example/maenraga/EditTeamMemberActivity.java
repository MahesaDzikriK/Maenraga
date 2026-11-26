package com.example.maenraga;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EditTeamMemberActivity extends AppCompatActivity {

    private EditText editTextNamaLengkap, editTextEmail, editTextDepartemen,
            editTextJabatan, editTextLinkedin, editTextBio, editTextUrutan;
    private Spinner spinnerStatus;
    private ImageView imageViewFoto;
    private Button buttonPickImage, buttonSave, buttonCancel;
    private ImageButton buttonBack;
    private Bitmap bitmapFoto;
    private int memberId;
    private TextView textViewHeader;

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String URL_GET_DETAIL = "http://maenraga.my.id/maenraga_api/get_team_detail.php?id=";
    private static final String URL_EDIT_TEAM = "http://maenraga.my.id/maenraga_api/edit_team_member.php";
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_team_member);

        memberId = getIntent().getIntExtra("member_id", -1);
        if (memberId == -1) {
            Toast.makeText(this, "Error: ID Anggota tidak ditemukan", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        initViews();
        setupListeners();
        setupStatusSpinner(null);
        fetchMemberData();
    }

    private void initViews() {
        editTextNamaLengkap = findViewById(R.id.editTextNamaLengkap);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextDepartemen = findViewById(R.id.editTextDepartemen);
        editTextJabatan = findViewById(R.id.editTextJabatan);
        editTextLinkedin = findViewById(R.id.editTextLinkedin);
        editTextBio = findViewById(R.id.editTextBio);
        editTextUrutan = findViewById(R.id.editTextUrutan);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        imageViewFoto = findViewById(R.id.imageViewFoto);
        buttonPickImage = findViewById(R.id.buttonPickImage);
        buttonSave = findViewById(R.id.buttonSave);
        buttonCancel = findViewById(R.id.buttonCancel);
        buttonBack = findViewById(R.id.buttonBack);
        textViewHeader = findViewById(R.id.textViewHeader);

        if (textViewHeader != null) {
            textViewHeader.setText(R.string.edit_informasi_anggota);
        }
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
        buttonCancel.setOnClickListener(v -> finish());
        buttonPickImage.setOnClickListener(v -> openGallery());
        buttonSave.setOnClickListener(v -> saveData());
    }

    private void setupStatusSpinner(String currentStatus) {
        List<String> statusOptions = Arrays.asList("aktif", "tidak_aktif");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item_dark_text, statusOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);

        if (currentStatus != null) {
            int pos = statusOptions.indexOf(currentStatus);
            if (pos >= 0) {
                spinnerStatus.setSelection(pos);
            }
        }
    }

    private void fetchMemberData() {
        String url = URL_GET_DETAIL + memberId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            populateUI(response.getJSONObject("data"));
                        } else {
                            Toast.makeText(this, response.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Gagal memparsing data", Toast.LENGTH_SHORT).show();
                    }
                }, error -> Toast.makeText(this, "Gagal memuat data", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void populateUI(JSONObject data) {
        editTextNamaLengkap.setText(data.optString("nama_lengkap"));
        editTextEmail.setText(data.optString("email"));
        editTextDepartemen.setText(data.optString("departemen"));
        editTextJabatan.setText(data.optString("jabatan"));
        editTextLinkedin.setText(data.optString("linkedin_url"));
        editTextBio.setText(data.optString("bio_singkat"));
        editTextUrutan.setText(data.optString("urutan_tampil"));
        setupStatusSpinner(data.optString("status"));

        String imageUrl = data.optString("foto");
        if (!TextUtils.isEmpty(imageUrl) && !imageUrl.equals("null")) {
            Glide.with(this).load(URL_IMAGE_BASE + imageUrl).into(imageViewFoto);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                bitmapFoto = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                imageViewFoto.setImageBitmap(bitmapFoto);
            } catch (IOException e) {
                e.printStackTrace();
            }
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

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_EDIT_TEAM,
                response -> {
                    buttonSave.setText(R.string.simpan_perubahan);
                    buttonSave.setEnabled(true);
                    Log.d("EditTeamResponse", "Raw Server Response: " + response);
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_LONG).show();
                        if (jsonObject.getString("status").equals("success")) {
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.e("EditTeamResponse", "JSON Parsing Error: " + e.getMessage());
                        Toast.makeText(this, "Gagal memproses respons server.", Toast.LENGTH_LONG).show();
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
                params.put("id_anggota", String.valueOf(memberId));
                params.put("nama_lengkap", editTextNamaLengkap.getText().toString().trim());
                params.put("jabatan", editTextJabatan.getText().toString().trim());
                params.put("bio_singkat", editTextBio.getText().toString().trim());
                params.put("departemen", editTextDepartemen.getText().toString().trim());
                params.put("email", editTextEmail.getText().toString().trim());
                params.put("linkedin_url", editTextLinkedin.getText().toString().trim());
                params.put("urutan_tampil", editTextUrutan.getText().toString().trim());
                params.put("status", spinnerStatus.getSelectedItem().toString());
                params.put("foto_base64", bitmapToBase64(bitmapFoto));
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }
}

