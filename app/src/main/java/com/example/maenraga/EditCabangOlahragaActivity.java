package com.example.maenraga;

import android.os.Bundle;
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

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import jp.wasabeef.richeditor.RichEditor;

public class EditCabangOlahragaActivity extends AppCompatActivity {

    private EditText editTextNamaCabang;
    private RichEditor editorDeskripsi;
    private Button buttonBatal, buttonSimpan;
    private ImageButton buttonBack;
    private TextView textViewHeader;
    private int cabangId;

    private static final String URL_GET_DETAIL = "http://maenraga.my.id/maenraga_api/get_sport_detail.php?id=";
    private static final String URL_EDIT_SPORT = "http://maenraga.my.id/maenraga_api/edit_sport.php";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_cabang_olahraga);

        cabangId = getIntent().getIntExtra("cabang_id", -1);
        if (cabangId == -1) {
            Toast.makeText(this, "ID tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupEditor();
        setupListeners();
        fetchDetails();
    }

    private void initViews() {
        textViewHeader = findViewById(R.id.textViewHeader);
        textViewHeader.setText("Edit Cabang Olahraga");
        editTextNamaCabang = findViewById(R.id.editTextNamaCabang);
        editorDeskripsi = findViewById(R.id.editorDeskripsi);
        buttonBatal = findViewById(R.id.buttonBatal);
        buttonSimpan = findViewById(R.id.buttonSimpan);
        buttonBack = findViewById(R.id.buttonBack);
    }

    private void setupEditor() {
        editorDeskripsi.setPlaceholder("Ketik deskripsi...");
        findViewById(R.id.action_bold).setOnClickListener(v -> editorDeskripsi.setBold());
        findViewById(R.id.action_italic).setOnClickListener(v -> editorDeskripsi.setItalic());
        findViewById(R.id.action_underline).setOnClickListener(v -> editorDeskripsi.setUnderline());
        findViewById(R.id.action_insert_bullets).setOnClickListener(v -> editorDeskripsi.setBullets());
        findViewById(R.id.action_insert_numbers).setOnClickListener(v -> editorDeskripsi.setNumbers());
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
        buttonBatal.setOnClickListener(v -> finish());
        buttonSimpan.setOnClickListener(v -> saveData());
    }

    private void fetchDetails() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_DETAIL + cabangId, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONObject data = response.getJSONObject("data");
                            editTextNamaCabang.setText(data.getString("nama_cabang"));
                            editorDeskripsi.setHtml(data.getString("deskripsi"));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> Toast.makeText(this, "Gagal memuat detail", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void saveData() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_EDIT_SPORT,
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
                params.put("id_cabang", String.valueOf(cabangId));
                params.put("nama_cabang", editTextNamaCabang.getText().toString());
                params.put("deskripsi", editorDeskripsi.getHtml());
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }
}

