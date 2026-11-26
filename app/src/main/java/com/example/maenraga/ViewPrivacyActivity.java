package com.example.maenraga;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

public class ViewPrivacyActivity extends AppCompatActivity {

    private TextView textViewTitle;
    private WebView webViewContent;
    private ImageButton buttonBack;

    // URL API
    private static final String URL_GET_PRIVACY = "http://maenraga.my.id/maenraga_api/get_privacy.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_privacy);

        textViewTitle = findViewById(R.id.textViewTitle);
        webViewContent = findViewById(R.id.webViewContent);
        buttonBack = findViewById(R.id.buttonBack);

        buttonBack.setOnClickListener(v -> finish());

        fetchPrivacyData();
    }

    private void fetchPrivacyData() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_PRIVACY, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONObject data = response.getJSONObject("data");
                            String judul = data.getString("judul");
                            String deskripsi = data.getString("deskripsi");

                            textViewTitle.setText(judul);

                            String styledHtml = formatHtmlContent(deskripsi);
                            webViewContent.loadDataWithBaseURL(null, styledHtml, "text/html; charset=utf-8", "UTF-8", null);
                        } else {
                            textViewTitle.setText("Belum ada data");
                            webViewContent.loadData("Belum ada kebijakan privasi yang diatur.", "text/html", "UTF-8");
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private String formatHtmlContent(String htmlContent) {
        if (htmlContent == null) return "";
        String css = "<style>" +
                "body { font-family: sans-serif; font-size: 14px; line-height: 1.5; color: #333; margin: 0; padding: 0; }" +
                "p { margin-bottom: 0.5em; }" +
                "ul, ol { padding-left: 20px; margin-bottom: 0.5em; }" +
                "</style>";
        return "<html><head>" + css + "</head><body>" + htmlContent + "</body></html>";
    }
}