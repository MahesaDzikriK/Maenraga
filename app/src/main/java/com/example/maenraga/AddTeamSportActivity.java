package com.example.maenraga;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jp.wasabeef.richeditor.RichEditor;

public class AddTeamSportActivity extends AppCompatActivity {

    private EditText editTextNamaTim, editTextNegara, editTextTahun, editTextJulukan, editTextStadion, editTextPelatih, editTextLiga, editTextWeb;
    private Spinner spinnerCabangOlahraga;
    private Button buttonPilihLogo, buttonBatal, buttonSimpan;
    private TextView textViewNamaFileLogo;
    private ImageView imageViewPreviewLogo;
    private RichEditor editorDeskripsi;
    private Bitmap logoBitmap;
    private ImageButton buttonBack;

    private static final String URL_ADD_TEAM = "http://maenraga.my.id/maenraga_api/add_team_sport.php";
    private static final String URL_GET_SPORTS = "http://maenraga.my.id/maenraga_api/get_sports.php";
    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_team_sport);

        initViews();
        setupEditor();
        setupListeners();
        fetchCabangOlahraga();
    }

    private void initViews() {
        editTextNamaTim = findViewById(R.id.editTextNamaTim);
        spinnerCabangOlahraga = findViewById(R.id.spinnerCabangOlahraga);
        editTextNegara = findViewById(R.id.editTextNegara);
        editTextTahun = findViewById(R.id.editTextTahun);
        editTextJulukan = findViewById(R.id.editTextJulukan);
        editTextStadion = findViewById(R.id.editTextStadion);
        editTextPelatih = findViewById(R.id.editTextPelatih);
        editTextLiga = findViewById(R.id.editTextLiga);
        editTextWeb = findViewById(R.id.editTextWeb);
        buttonPilihLogo = findViewById(R.id.buttonPilihLogo);
        textViewNamaFileLogo = findViewById(R.id.textViewNamaFileLogo);
        imageViewPreviewLogo = findViewById(R.id.imageViewPreviewLogo);
        editorDeskripsi = findViewById(R.id.editorDeskripsi);
        buttonBatal = findViewById(R.id.buttonBatal);
        buttonSimpan = findViewById(R.id.buttonSimpan);
        buttonBack = findViewById(R.id.buttonBack);
    }

    private void setupEditor() {
        editorDeskripsi.setPlaceholder("Ketik deskripsi tim");
        findViewById(R.id.action_bold).setOnClickListener(v -> editorDeskripsi.setBold());
        findViewById(R.id.action_italic).setOnClickListener(v -> editorDeskripsi.setItalic());
        findViewById(R.id.action_underline).setOnClickListener(v -> editorDeskripsi.setUnderline());
        findViewById(R.id.action_insert_bullets).setOnClickListener(v -> editorDeskripsi.setBullets());
        findViewById(R.id.action_insert_numbers).setOnClickListener(v -> editorDeskripsi.setNumbers());
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
        buttonBatal.setOnClickListener(v -> finish());
        buttonPilihLogo.setOnClickListener(v -> openGallery());
        buttonSimpan.setOnClickListener(v -> saveData());
    }

    private void fetchCabangOlahraga() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_SPORTS, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            List<String> sportNames = new ArrayList<>();
                            sportNames.add("Pilih cabang olahraga");
                            for (int i = 0; i < data.length(); i++) {
                                sportNames.add(data.getJSONObject(i).getString("nama_cabang"));
                            }
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sportNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerCabangOlahraga.setAdapter(adapter);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> Toast.makeText(this, "Gagal memuat cabang olahraga", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                logoBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                imageViewPreviewLogo.setImageBitmap(logoBitmap);
                imageViewPreviewLogo.setVisibility(View.VISIBLE);
                textViewNamaFileLogo.setText(imageUri.getLastPathSegment());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private String bitmapToBase64(Bitmap bitmap) {
        if (bitmap == null) return "";
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream);
        return Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT);
    }

    private void saveData() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_ADD_TEAM,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        if (jsonObject.getString("status").equals("success")) {
                            setResult(RESULT_OK);
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("nama_team", editTextNamaTim.getText().toString());
                if (spinnerCabangOlahraga.getSelectedItemPosition() > 0) {
                    params.put("cabang_olahraga", spinnerCabangOlahraga.getSelectedItem().toString());
                } else {
                    params.put("cabang_olahraga", "");
                }
                params.put("negara_asal", editTextNegara.getText().toString());
                params.put("tahun_berdiri", editTextTahun.getText().toString());
                params.put("julukan", editTextJulukan.getText().toString());
                params.put("stadion_kandang", editTextStadion.getText().toString());
                params.put("pelatih_kepala", editTextPelatih.getText().toString());
                params.put("liga_kompetisi", editTextLiga.getText().toString());
                params.put("situs_web_resmi", editTextWeb.getText().toString());
                params.put("deskripsi", editorDeskripsi.getHtml());
                params.put("logo_team_base64", bitmapToBase64(logoBitmap));
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }
}

