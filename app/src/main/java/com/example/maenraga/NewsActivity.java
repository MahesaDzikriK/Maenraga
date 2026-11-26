package com.example.maenraga;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class NewsActivity extends BaseActivity implements FilterBottomSheetFragment.FilterListener {

    private RecyclerView recyclerView;
    private NewsAdapter newsAdapter;
    private List<News> newsList;
    private EditText editTextSearchNews;
    private TextView textViewNotFound;
    private MaterialButton buttonAddNews;
    private ImageButton buttonSort;
    private ImageButton buttonDrafts;
    private ImageButton buttonFilter;

    private String currentSortOrder = "DESC";

    private List<Integer> activeCategoryFilters = new ArrayList<>();
    private List<Integer> activeTagFilters = new ArrayList<>();

    private static final String URL_GET_NEWS = "http://maenraga.my.id/maenraga_api/get_news.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_news);
        setupBottomNavigation(R.id.nav_news);

        recyclerView = findViewById(R.id.recyclerViewNews);
        editTextSearchNews = findViewById(R.id.editTextSearchNews);
        textViewNotFound = findViewById(R.id.textViewNotFound);
        buttonAddNews = findViewById(R.id.buttonAddNews);
        buttonSort = findViewById(R.id.buttonSort);
        buttonDrafts = findViewById(R.id.buttonDrafts);
        buttonFilter = findViewById(R.id.buttonFilter);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        newsList = new ArrayList<>();
        newsAdapter = new NewsAdapter(this, newsList);
        recyclerView.setAdapter(newsAdapter);

        editTextSearchNews.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                fetchNews();
                hideKeyboard();
                return true;
            }
            return false;
        });

        buttonAddNews.setOnClickListener(v -> {
            Intent intent = new Intent(NewsActivity.this, AddNewsActivity.class);
            startActivity(intent);
        });

        buttonSort.setOnClickListener(v -> {
            if (currentSortOrder.equals("DESC")) {
                currentSortOrder = "ASC";
                buttonSort.animate().rotation(180f).start();
                Toast.makeText(NewsActivity.this, "Diurutkan berdasarkan terlama", Toast.LENGTH_SHORT).show();
            } else {
                currentSortOrder = "DESC";
                buttonSort.animate().rotation(0f).start();
                Toast.makeText(NewsActivity.this, "Diurutkan berdasarkan terbaru", Toast.LENGTH_SHORT).show();
            }
            fetchNews();
        });

        buttonDrafts.setOnClickListener(v -> {
            Intent intent = new Intent(NewsActivity.this, DraftsActivity.class);
            startActivity(intent);
        });

        buttonFilter.setOnClickListener(v -> {
            FilterBottomSheetFragment filterFragment = new FilterBottomSheetFragment();
            filterFragment.show(getSupportFragmentManager(), filterFragment.getTag());
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchNews();
    }

    @Override
    protected void updateUserDataInView() {}

    @Override
    public void onFilterApplied(List<Integer> categoryIds, List<Integer> tagIds) {
        this.activeCategoryFilters = categoryIds;
        this.activeTagFilters = tagIds;
        fetchNews();
        Toast.makeText(this, "Filter diterapkan", Toast.LENGTH_SHORT).show();
    }

    private void fetchNews() {
        String query = editTextSearchNews.getText().toString().trim();
        String url = URL_GET_NEWS;
        try {
            List<String> params = new ArrayList<>();
            params.add("sort=" + currentSortOrder);
            if (!query.isEmpty()) {
                params.add("search=" + URLEncoder.encode(query, "UTF-8"));
            }
            if (!activeCategoryFilters.isEmpty()) {
                String ids = activeCategoryFilters.stream().map(String::valueOf).collect(Collectors.joining(","));
                params.add("category_ids=" + ids);
            }
            if (!activeTagFilters.isEmpty()) {
                String ids = activeTagFilters.stream().map(String::valueOf).collect(Collectors.joining(","));
                params.add("tag_ids=" + ids);
            }

            url += "?" + TextUtils.join("&", params);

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
                        Toast.makeText(NewsActivity.this, "Error parsing data!", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(NewsActivity.this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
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

