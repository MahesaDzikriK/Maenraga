package com.example.maenraga;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class EditContactActivity extends AppCompatActivity {

    private EditText editTextAlamat, editTextTelepon, editTextEmail, editTextGmap,
            editTextInstagram, editTextYoutube, editTextTiktok, editTextFacebook,
            editTextSnack, editTextThreads, editTextXTwitter;
    private Button buttonSave;
    private ImageButton buttonBack;

    private static final String URL_GET_CONTACT = "http://maenraga.my.id/maenraga_api/get_contact.php";
    private static final String URL_UPDATE_CONTACT = "http://maenraga.my.id/maenraga_api/update_contact.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_contact);
        initViews();
        setupListeners();
        fetchContactData();
    }

    private void initViews() {
        editTextAlamat = findViewById(R.id.editTextAlamat);
        editTextTelepon = findViewById(R.id.editTextTelepon);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextGmap = findViewById(R.id.editTextGmap);
        editTextInstagram = findViewById(R.id.editTextInstagram);
        editTextYoutube = findViewById(R.id.editTextYoutube);
        editTextTiktok = findViewById(R.id.editTextTiktok);
        editTextFacebook = findViewById(R.id.editTextFacebook);
        editTextSnack = findViewById(R.id.editTextSnack);
        editTextThreads = findViewById(R.id.editTextThreads);
        editTextXTwitter = findViewById(R.id.editTextXTwitter);
        buttonSave = findViewById(R.id.buttonSave);
        buttonBack = findViewById(R.id.buttonBack);
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
        buttonSave.setOnClickListener(v -> saveData());
    }

    private void fetchContactData() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_CONTACT, null,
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

    private void populateUI(JSONObject data) {
        editTextAlamat.setText(data.optString("alamat"));
        editTextTelepon.setText(data.optString("telepon"));
        editTextEmail.setText(data.optString("email"));
        editTextGmap.setText(data.optString("gmap"));
        editTextInstagram.setText(data.optString("instagram"));
        editTextYoutube.setText(data.optString("youtube"));
        editTextTiktok.setText(data.optString("tiktok"));
        editTextFacebook.setText(data.optString("facebook"));
        editTextSnack.setText(data.optString("snack"));
        editTextThreads.setText(data.optString("threads"));
        editTextXTwitter.setText(data.optString("x_twitter"));
    }

    private void saveData() {
        buttonSave.setText("Menyimpan...");
        buttonSave.setEnabled(false);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_UPDATE_CONTACT,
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
                params.put("alamat", editTextAlamat.getText().toString().trim());
                params.put("telepon", editTextTelepon.getText().toString().trim());
                params.put("email", editTextEmail.getText().toString().trim());
                params.put("gmap", editTextGmap.getText().toString().trim());
                params.put("instagram", editTextInstagram.getText().toString().trim());
                params.put("youtube", editTextYoutube.getText().toString().trim());
                params.put("tiktok", editTextTiktok.getText().toString().trim());
                params.put("facebook", editTextFacebook.getText().toString().trim());
                params.put("snack", editTextSnack.getText().toString().trim());
                params.put("threads", editTextThreads.getText().toString().trim());
                params.put("x_twitter", editTextXTwitter.getText().toString().trim());
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }
}
