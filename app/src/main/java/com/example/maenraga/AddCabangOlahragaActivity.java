package com.example.maenraga;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import jp.wasabeef.richeditor.RichEditor;

public class AddCabangOlahragaActivity extends AppCompatActivity {

    private EditText editTextNamaCabang;
    private RichEditor editorDeskripsi;
    private Button buttonBatal, buttonSimpan;
    private ImageButton buttonBack;

    private static final String URL_ADD_SPORT = "http://maenraga.my.id/maenraga_api/add_sport.php";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_cabang_olahraga);

        initViews();
        setupEditor();
        setupListeners();
    }

    private void initViews() {
        editTextNamaCabang = findViewById(R.id.editTextNamaCabang);
        editorDeskripsi = findViewById(R.id.editorDeskripsi);
        buttonBatal = findViewById(R.id.buttonBatal);
        buttonSimpan = findViewById(R.id.buttonSimpan);
        buttonBack = findViewById(R.id.buttonBack);
    }

    private void setupEditor() {
        editorDeskripsi.setPlaceholder("Ketik deskripsi pertandingan");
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

    private void saveData() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_ADD_SPORT,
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
                params.put("nama_cabang", editTextNamaCabang.getText().toString());
                params.put("deskripsi", editorDeskripsi.getHtml());
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }
}

