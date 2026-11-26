package com.example.maenraga;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.bumptech.glide.Glide;

import org.json.JSONException;
import org.json.JSONObject;

public class ViewAboutActivity extends AppCompatActivity {

    private TextView textViewTentang, textViewVisi, textViewMisi, textViewSejarah;
    private ImageView imageView1, imageView2;
    private ImageButton buttonBack;

    private static final String URL_GET_ABOUT = "http://maenraga.my.id/maenraga_api/get_about.php";
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_about);
        initViews();
        setupListeners();
        fetchAboutData();
    }

    private void initViews() {
        textViewTentang = findViewById(R.id.textViewTentang);
        textViewVisi = findViewById(R.id.textViewVisi);
        textViewMisi = findViewById(R.id.textViewMisi);
        textViewSejarah = findViewById(R.id.textViewSejarah);
        imageView1 = findViewById(R.id.imageView1);
        imageView2 = findViewById(R.id.imageView2);
        buttonBack = findViewById(R.id.buttonBack);
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
    }

    private void fetchAboutData() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_ABOUT, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success") && !response.isNull("data")) {
                            populateUI(response.getJSONObject("data"));
                        } else {
                            Toast.makeText(this, "Konten belum tersedia.", Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Gagal memparsing data.", Toast.LENGTH_SHORT).show();
                    }
                }, error -> Toast.makeText(this, "Gagal memuat data.", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void populateUI(JSONObject data) throws JSONException {
        textViewTentang.setText(data.optString("tentang", ""));
        textViewVisi.setText(data.optString("visi", ""));
        textViewMisi.setText(data.optString("misi", ""));
        textViewSejarah.setText(data.optString("sejarah", ""));

        String img1 = data.optString("gambar1", "");
        if (!TextUtils.isEmpty(img1)) {
            Glide.with(this).load(URL_IMAGE_BASE + img1).into(imageView1);
        }
        String img2 = data.optString("gambar2", "");
        if (!TextUtils.isEmpty(img2)) {
            Glide.with(this).load(URL_IMAGE_BASE + img2).into(imageView2);
        }
    }
}
