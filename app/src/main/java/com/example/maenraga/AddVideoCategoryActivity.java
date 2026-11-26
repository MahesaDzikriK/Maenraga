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

public class AddVideoCategoryActivity extends AppCompatActivity {

    private EditText editTextNamaKategori;
    private Button buttonBatal, buttonSimpan;
    private ImageButton buttonBack;

    private static final String URL_ADD_CATEGORY = "http://maenraga.my.id/maenraga_api/add_video_category.php";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_video_category);

        initViews();
        setupListeners();
    }

    private void initViews() {
        editTextNamaKategori = findViewById(R.id.editTextNamaKategori);
        buttonBatal = findViewById(R.id.buttonBatal);
        buttonSimpan = findViewById(R.id.buttonSimpan);
        buttonBack = findViewById(R.id.buttonBack);
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
        buttonBatal.setOnClickListener(v -> finish());
        buttonSimpan.setOnClickListener(v -> saveData());
    }

    private void saveData() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_ADD_CATEGORY,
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
                params.put("nama_kategori", editTextNamaKategori.getText().toString());
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }
}
