package com.example.maenraga;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View; // --- TAMBAHKAN IMPORT INI ---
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
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import jp.wasabeef.richeditor.RichEditor;

public class AddScoreActivity extends AppCompatActivity {

    private EditText editTextJudul, editTextNamaTim1, editTextSkorTim1, editTextNamaTim2, editTextSkorTim2;
    private RichEditor editorDeskripsi;
    private Button buttonPilihGambar1, buttonPilihGambar2, buttonBatal, buttonSimpan;
    private TextView textViewNamaFile1, textViewNamaFile2, textViewWaktu;
    private ImageView imageViewPreview1, imageViewPreview2;
    private Spinner spinnerStatus;
    private ImageButton buttonBack;

    private Bitmap bitmap1, bitmap2;
    private static final int PICK_IMAGE_REQUEST_1 = 1;
    private static final int PICK_IMAGE_REQUEST_2 = 2;
    private static final String URL_ADD_SCORE = "http://maenraga.my.id/maenraga_api/add_score.php";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_score);

        initViews();
        setupEditor();
        setupListeners();
        setupStatusSpinner();
    }

    private void initViews() {
        editTextJudul = findViewById(R.id.editTextJudul);
        editorDeskripsi = findViewById(R.id.editorDeskripsi);
        editTextNamaTim1 = findViewById(R.id.editTextNamaTim1);
        editTextSkorTim1 = findViewById(R.id.editTextSkorTim1);
        buttonPilihGambar1 = findViewById(R.id.buttonPilihGambar1);
        textViewNamaFile1 = findViewById(R.id.textViewNamaFile1);
        imageViewPreview1 = findViewById(R.id.imageViewPreview1);
        editTextNamaTim2 = findViewById(R.id.editTextNamaTim2);
        editTextSkorTim2 = findViewById(R.id.editTextSkorTim2);
        buttonPilihGambar2 = findViewById(R.id.buttonPilihGambar2);
        textViewNamaFile2 = findViewById(R.id.textViewNamaFile2);
        imageViewPreview2 = findViewById(R.id.imageViewPreview2);
        textViewWaktu = findViewById(R.id.textViewWaktu);
        spinnerStatus = findViewById(R.id.spinnerStatus);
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
        buttonPilihGambar1.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_1));
        buttonPilihGambar2.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_2));
        textViewWaktu.setOnClickListener(v -> showDatePickerDialog());
        buttonSimpan.setOnClickListener(v -> saveScore());
    }

    private void setupStatusSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.status_pertandingan_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(year, month, dayOfMonth);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            textViewWaktu.setText(sdf.format(calendar.getTime()));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void openGallery(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                if (requestCode == PICK_IMAGE_REQUEST_1) {
                    bitmap1 = bitmap;
                    imageViewPreview1.setImageBitmap(bitmap);
                    imageViewPreview1.setVisibility(View.VISIBLE);
                    textViewNamaFile1.setText(imageUri.getLastPathSegment());
                } else if (requestCode == PICK_IMAGE_REQUEST_2) {
                    bitmap2 = bitmap;
                    imageViewPreview2.setImageBitmap(bitmap);
                    imageViewPreview2.setVisibility(View.VISIBLE);
                    textViewNamaFile2.setText(imageUri.getLastPathSegment());
                }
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

    private void saveScore() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_ADD_SCORE,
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
                params.put("judul", editTextJudul.getText().toString());
                params.put("deskripsi", editorDeskripsi.getHtml());
                params.put("nama_tim1", editTextNamaTim1.getText().toString());
                params.put("skor_tim1", editTextSkorTim1.getText().toString());
                params.put("nama_tim2", editTextNamaTim2.getText().toString());
                params.put("skor_tim2", editTextSkorTim2.getText().toString());
                params.put("waktu", textViewWaktu.getText().toString());
                params.put("status", spinnerStatus.getSelectedItem().toString());
                params.put("gambar_tim1_base64", bitmapToBase64(bitmap1));
                params.put("gambar_tim2_base64", bitmapToBase64(bitmap2));
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }
}

