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
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddTeamMemberActivity extends AppCompatActivity {

    private EditText editTextNamaLengkap, editTextEmail, editTextDepartemen,
            editTextJabatan, editTextLinkedin, editTextBio, editTextUrutan;
    private Spinner spinnerStatus;
    private ImageView imageViewFoto;
    private Button buttonPickImage, buttonSave;
    private ImageButton buttonBack;
    private Bitmap bitmapFoto;

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String URL_ADD_TEAM = "http://maenraga.my.id/maenraga_api/add_team_member.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_team_member);
        initViews();
        setupListeners();
        setupStatusSpinner();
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
        buttonBack = findViewById(R.id.buttonBack);
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
        buttonPickImage.setOnClickListener(v -> openGallery());
        buttonSave.setOnClickListener(v -> saveData());
    }

    private void setupStatusSpinner() {
        List<String> statusOptions = Arrays.asList("aktif", "tidak_aktif");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item_dark_text, statusOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);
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

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_ADD_TEAM,
                response -> {
                    buttonSave.setText(R.string.simpan);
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
                    buttonSave.setText(R.string.simpan);
                    buttonSave.setEnabled(true);
                    Toast.makeText(this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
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
