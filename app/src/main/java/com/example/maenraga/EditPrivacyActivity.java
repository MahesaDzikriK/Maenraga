package com.example.maenraga;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import jp.wasabeef.richeditor.RichEditor;

public class EditPrivacyActivity extends AppCompatActivity {

    private EditText editTextTitle;
    private RichEditor editorContent;
    private Button buttonSave;
    private ImageButton buttonBack;

    private static final String URL_GET_PRIVACY = "http://maenraga.my.id/maenraga_api/get_privacy.php";
    private static final String URL_UPDATE_PRIVACY = "http://maenraga.my.id/maenraga_api/update_privacy.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_privacy);

        editTextTitle = findViewById(R.id.editTextTitle);
        editorContent = findViewById(R.id.editorContent);
        buttonSave = findViewById(R.id.buttonSave);
        buttonBack = findViewById(R.id.buttonBack);

        setupEditor();
        fetchExistingData();

        buttonBack.setOnClickListener(v -> finish());
        buttonSave.setOnClickListener(v -> saveData());
    }

    private void setupEditor() {
        editorContent.setPlaceholder("Ketik konten kebijakan...");
        findViewById(R.id.action_bold).setOnClickListener(v -> editorContent.setBold());
        findViewById(R.id.action_italic).setOnClickListener(v -> editorContent.setItalic());
        findViewById(R.id.action_insert_bullets).setOnClickListener(v -> editorContent.setBullets());
        findViewById(R.id.action_insert_numbers).setOnClickListener(v -> editorContent.setNumbers());
    }

    private void fetchExistingData() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_PRIVACY, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONObject data = response.getJSONObject("data");
                            editTextTitle.setText(data.getString("judul"));
                            editorContent.setHtml(data.getString("deskripsi"));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Gagal memuat data", Toast.LENGTH_SHORT).show()
        );
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void saveData() {
        String judul = editTextTitle.getText().toString().trim();
        String konten = editorContent.getHtml();

        if (judul.isEmpty() || konten == null || konten.isEmpty()) {
            Toast.makeText(this, "Judul dan konten tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        buttonSave.setEnabled(false);
        buttonSave.setText("Menyimpan...");

        StringRequest request = new StringRequest(Request.Method.POST, URL_UPDATE_PRIVACY,
                response -> {
                    buttonSave.setEnabled(true);
                    buttonSave.setText("Simpan perubahan");
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        if (jsonObject.getString("status").equals("success")) {
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    buttonSave.setEnabled(true);
                    buttonSave.setText("Simpan perubahan");
                    Toast.makeText(this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("judul", judul);
                params.put("deskripsi", konten);
                return params;
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }
}