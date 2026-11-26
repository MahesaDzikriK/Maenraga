package com.example.maenraga;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

public class ViewContactActivity extends AppCompatActivity {

    private TextView textViewAlamat, textViewGmapLink, textViewEmail, textViewTelepon,
            textViewInstagramLink, textViewYoutubeLink, textViewTiktokLink, textViewFacebookLink,
            textViewSnackLink, textViewThreadsLink, textViewXTwitterLink;
    private ImageButton buttonBack;

    private static final String URL_GET_CONTACT = "http://maenraga.my.id/maenraga_api/get_contact.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_contact);
        initViews();
        setupListeners();
        fetchContactData();
    }

    private void initViews() {
        textViewAlamat = findViewById(R.id.textViewAlamat);
        textViewGmapLink = findViewById(R.id.textViewGmapLink);
        textViewEmail = findViewById(R.id.textViewEmail);
        textViewTelepon = findViewById(R.id.textViewTelepon);
        textViewInstagramLink = findViewById(R.id.textViewInstagramLink);
        textViewYoutubeLink = findViewById(R.id.textViewYoutubeLink);
        textViewTiktokLink = findViewById(R.id.textViewTiktokLink);
        textViewFacebookLink = findViewById(R.id.textViewFacebookLink);
        textViewSnackLink = findViewById(R.id.textViewSnackLink);
        textViewThreadsLink = findViewById(R.id.textViewThreadsLink);
        textViewXTwitterLink = findViewById(R.id.textViewXTwitterLink);
        buttonBack = findViewById(R.id.buttonBack);
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
    }

    private void fetchContactData() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_CONTACT, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success") && !response.isNull("data")) {
                            populateUI(response.getJSONObject("data"));
                        } else {
                            Toast.makeText(this, "Konten belum tersedia.", Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> Toast.makeText(this, "Gagal memuat data.", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void populateUI(JSONObject data) {
        textViewAlamat.setText(data.optString("alamat", "Alamat belum diatur"));
        textViewEmail.setText(data.optString("email", "Email belum diatur"));
        textViewTelepon.setText(data.optString("telepon", "Telepon belum diatur"));

        setupClickableLink(findViewById(R.id.layoutAlamat), data.optString("gmap"), textViewGmapLink, "Buka Google Maps");
        setupClickableLink(findViewById(R.id.layoutInstagram), data.optString("instagram"), textViewInstagramLink, "Buka Instagram");
        setupClickableLink(findViewById(R.id.layoutYoutube), data.optString("youtube"), textViewYoutubeLink, "Buka Youtube");
        setupClickableLink(findViewById(R.id.layoutTiktok), data.optString("tiktok"), textViewTiktokLink, "Buka Tiktok");
        setupClickableLink(findViewById(R.id.layoutFacebook), data.optString("facebook"), textViewFacebookLink, "Buka Facebook");
        setupClickableLink(findViewById(R.id.layoutSnack), data.optString("snack"), textViewSnackLink, "Buka Snack Video");
        setupClickableLink(findViewById(R.id.layoutThreads), data.optString("threads"), textViewThreadsLink, "Buka Threads");
        setupClickableLink(findViewById(R.id.layoutXTwitter), data.optString("x_twitter"), textViewXTwitterLink, "Buka X (Twitter)");
    }

    private void setupClickableLink(View layout, final String url, TextView textView, String defaultText) {
        if (!TextUtils.isEmpty(url)) {
            textView.setText(url);
            layout.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(ViewContactActivity.this, "Tidak dapat membuka link", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            textView.setText(defaultText + " belum diatur");
            layout.setOnClickListener(null);
        }
    }
}
