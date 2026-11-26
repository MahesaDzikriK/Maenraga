package com.example.maenraga;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class EditCategoryActivity extends AppCompatActivity {

    private EditText editTextCategoryName;
    private Button buttonCancel, buttonSave;
    private int categoryId;
    private String categoryName;
    private static final String URL_EDIT_CATEGORY = "http://maenraga.my.id/maenraga_api/edit_category.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_category);

        editTextCategoryName = findViewById(R.id.editTextCategoryName);
        buttonCancel = findViewById(R.id.buttonCancel);
        buttonSave = findViewById(R.id.buttonSave);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            categoryId = extras.getInt("category_id");
            categoryName = extras.getString("category_name");
            editTextCategoryName.setText(categoryName);
        }

        buttonCancel.setOnClickListener(v -> finish());

        buttonSave.setOnClickListener(v -> {
            String newCategoryName = editTextCategoryName.getText().toString().trim();
            if (!newCategoryName.isEmpty()) {
                updateCategory(newCategoryName);
            } else {
                Toast.makeText(this, "Nama kategori tidak boleh kosong", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void updateCategory(final String newName) {
        buttonSave.setText("Menyimpan...");
        buttonSave.setEnabled(false);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_EDIT_CATEGORY,
                response -> {
                    buttonSave.setText("Simpan");
                    buttonSave.setEnabled(true);
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String status = jsonObject.getString("status");
                        String message = jsonObject.getString("message");

                        Toast.makeText(EditCategoryActivity.this, message, Toast.LENGTH_LONG).show();

                        if (status.equals("success")) {
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(EditCategoryActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    buttonSave.setText("Simpan");
                    buttonSave.setEnabled(true);
                    Toast.makeText(EditCategoryActivity.this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_kategori_berita", String.valueOf(categoryId));
                params.put("nama_kategori", newName);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}
