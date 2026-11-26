package com.example.maenraga;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EditVideoActivity extends AppCompatActivity {

    private EditText editTextJudulVideo, editTextLinkVideo;
    private AutoCompleteTextView autoCompleteTextViewKategori;
    private TextView textViewHeader;
    private Button buttonBatal, buttonSimpan;
    private ImageButton buttonBack;

    private boolean isEditMode = false;
    private int videoId = -1;
    private int selectedKategoriId = -1;

    private Map<String, Integer> categoryNameToIdMap = new HashMap<>();
    private List<String> categoryNames = new ArrayList<>();

    private static final String URL_GET_CATEGORIES = "http://maenraga.my.id/maenraga_api/get_all_video_categories.php";
    private static final String URL_ADD_EDIT_VIDEO = "http://maenraga.my.id/maenraga_api/edit_video.php";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_video);

        initViews();
        getIntentData();
        setupListeners();
        fetchCategories();
    }

    private void initViews() {
        editTextJudulVideo = findViewById(R.id.editTextJudulVideo);
        editTextLinkVideo = findViewById(R.id.editTextLinkVideo);
        autoCompleteTextViewKategori = findViewById(R.id.autoCompleteTextViewKategori);
        textViewHeader = findViewById(R.id.textViewHeader);
        buttonBatal = findViewById(R.id.buttonBatal);
        buttonSimpan = findViewById(R.id.buttonSimpan);
        buttonBack = findViewById(R.id.buttonBack);
    }

    private void getIntentData() {
        if (getIntent().hasExtra("is_edit") && getIntent().getBooleanExtra("is_edit", false)) {
            isEditMode = true;
            videoId = getIntent().getIntExtra("video_id", -1);
            String judul = getIntent().getStringExtra("video_judul");
            String link = getIntent().getStringExtra("video_link");
            String kategoriNama = getIntent().getStringExtra("video_kategori_nama");

            textViewHeader.setText("Edit Video");
            editTextJudulVideo.setText(judul);
            editTextLinkVideo.setText(link);
            autoCompleteTextViewKategori.setText(kategoriNama);
        } else {
            textViewHeader.setText("Tambah Video");
            isEditMode = false;
        }
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
        buttonBatal.setOnClickListener(v -> finish());
        buttonSimpan.setOnClickListener(v -> validateAndSave());

        autoCompleteTextViewKategori.setOnItemClickListener((parent, view, position, id) -> {
            String selectedName = (String) parent.getItemAtPosition(position);
            selectedKategoriId = categoryNameToIdMap.get(selectedName);
        });
    }

    private void fetchCategories() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_CATEGORIES, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            categoryNameToIdMap.clear();
                            categoryNames.clear();

                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                String name = obj.getString("nama_kategori");
                                int id = obj.getInt("id_kategori_video");

                                categoryNameToIdMap.put(name, id);
                                categoryNames.add(name);
                            }
                            setupCategoryAdapter();

                            if (isEditMode) {
                                String currentCategoryName = autoCompleteTextViewKategori.getText().toString();
                                if (categoryNameToIdMap.containsKey(currentCategoryName)) {
                                    selectedKategoriId = categoryNameToIdMap.get(currentCategoryName);
                                }
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error memproses data kategori", Toast.LENGTH_SHORT).show();
                    }
                }, error -> {
            Toast.makeText(this, "Gagal mengambil data kategori: " + error.toString(), Toast.LENGTH_LONG).show();
        });
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void setupCategoryAdapter() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                categoryNames
        );
        autoCompleteTextViewKategori.setAdapter(adapter);
    }

    private void validateAndSave() {
        String judul = editTextJudulVideo.getText().toString().trim();
        String link = editTextLinkVideo.getText().toString().trim();
        String kategoriName = autoCompleteTextViewKategori.getText().toString().trim();

        if (judul.isEmpty()) {
            Toast.makeText(this, "Judul video tidak boleh kosong.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (link.isEmpty()) {
            Toast.makeText(this, "Link video tidak boleh kosong.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!categoryNameToIdMap.containsKey(kategoriName)) {
            Toast.makeText(this, "Silakan pilih kategori yang valid dari daftar.", Toast.LENGTH_SHORT).show();
            return;
        }

        selectedKategoriId = categoryNameToIdMap.get(kategoriName);
        if (selectedKategoriId == -1) {
            Toast.makeText(this, "Kesalahan dalam memilih kategori.", Toast.LENGTH_SHORT).show();
            return;
        }

        saveVideoData(judul, link, selectedKategoriId);
    }

    private void saveVideoData(String judul, String link, int kategoriId) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_ADD_EDIT_VIDEO,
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
                        Toast.makeText(this, "Error memproses respons server.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error Volley: " + error.getMessage(), Toast.LENGTH_LONG).show()) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("judul", judul);
                params.put("link_video", link);
                params.put("id_kategori_video", String.valueOf(kategoriId));
                params.put("is_edit", String.valueOf(isEditMode));

                if (isEditMode) {
                    params.put("id_video_pertandingan", String.valueOf(videoId));
                }
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }
}
