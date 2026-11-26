package com.example.maenraga;

import androidx.appcompat.app.AppCompatActivity;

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

public class AddTagActivity extends AppCompatActivity {

    private EditText editTextTagName;
    private Button buttonCancel, buttonSave;
    private static final String URL_ADD_TAG = "http://maenraga.my.id/maenraga_api/add_tag.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_tag);

        editTextTagName = findViewById(R.id.editTextTagName);
        buttonCancel = findViewById(R.id.buttonCancel);
        buttonSave = findViewById(R.id.buttonSave);

        buttonCancel.setOnClickListener(v -> finish());

        buttonSave.setOnClickListener(v -> {
            String tagName = editTextTagName.getText().toString().trim();
            if (!tagName.isEmpty()) {
                saveTag(tagName);
            } else {
                Toast.makeText(this, "Nama tag tidak boleh kosong", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveTag(final String tagName) {
        buttonSave.setText("Menyimpan...");
        buttonSave.setEnabled(false);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_ADD_TAG,
                response -> {
                    buttonSave.setText("Simpan");
                    buttonSave.setEnabled(true);
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String status = jsonObject.getString("status");
                        String message = jsonObject.getString("message");

                        Toast.makeText(AddTagActivity.this, message, Toast.LENGTH_LONG).show();

                        if (status.equals("success")) {
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(AddTagActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    buttonSave.setText("Simpan");
                    buttonSave.setEnabled(true);
                    Toast.makeText(AddTagActivity.this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("nama_tag", tagName);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}
