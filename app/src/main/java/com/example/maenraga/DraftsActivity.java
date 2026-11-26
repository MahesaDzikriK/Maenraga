package com.example.maenraga;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;


import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class DraftsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NewsAdapter newsAdapter;
    private List<News> newsList;
    private EditText editTextSearchNews;
    private TextView textViewNotFound;
    private ImageButton buttonBack;
    private ImageButton buttonSort;

    private String currentSortOrder = "DESC";

    private static final String URL_GET_NEWS = "http://maenraga.my.id/maenraga_api/get_news.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drafts);

        recyclerView = findViewById(R.id.recyclerViewNews);
        editTextSearchNews = findViewById(R.id.editTextSearchNews);
        textViewNotFound = findViewById(R.id.textViewNotFound);
        buttonBack = findViewById(R.id.buttonBack);
        buttonSort = findViewById(R.id.buttonSort);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        newsList = new ArrayList<>();
        newsAdapter = new NewsAdapter(this, newsList);
        recyclerView.setAdapter(newsAdapter);

        editTextSearchNews.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                fetchDraftNews();
                hideKeyboard();
                return true;
            }
            return false;
        });

        buttonBack.setOnClickListener(v -> finish());

        buttonSort.setOnClickListener(v -> {
            if (currentSortOrder.equals("DESC")) {
                currentSortOrder = "ASC";
                buttonSort.animate().rotation(180f).start();
                Toast.makeText(DraftsActivity.this, "Diurutkan berdasarkan terlama", Toast.LENGTH_SHORT).show();
            } else {
                currentSortOrder = "DESC";
                buttonSort.animate().rotation(0f).start();
                Toast.makeText(DraftsActivity.this, "Diurutkan berdasarkan terbaru", Toast.LENGTH_SHORT).show();
            }
            fetchDraftNews();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchDraftNews();
    }

    private void fetchDraftNews() {
        String query = editTextSearchNews.getText().toString().trim();
        String url = URL_GET_NEWS;
        try {
            url += "?status=Draft&sort=" + currentSortOrder;
            if (!query.isEmpty()) {
                url += "&search=" + URLEncoder.encode(query, "UTF-8");
            }
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        @SuppressLint("NotifyDataSetChanged")
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray dataArray = response.getJSONArray("data");
                            newsList.clear();

                            for (int i = 0; i < dataArray.length(); i++) {
                                JSONObject newsObj = dataArray.getJSONObject(i);
                                News news = new News(
                                        newsObj.getInt("id_berita"),
                                        newsObj.getString("judul"),
                                        newsObj.getString("gambar"),
                                        newsObj.getString("dibuat_pada"),
                                        newsObj.getString("nama_penulis"),
                                        newsObj.getString("status")
                                );
                                newsList.add(news);
                            }
                            newsAdapter.notifyDataSetChanged();

                            if (newsList.isEmpty()) {
                                textViewNotFound.setVisibility(View.VISIBLE);
                                recyclerView.setVisibility(View.GONE);
                            } else {
                                textViewNotFound.setVisibility(View.GONE);
                                recyclerView.setVisibility(View.VISIBLE);
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(DraftsActivity.this, "Error parsing data!", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(DraftsActivity.this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(jsonObjectRequest);
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}


