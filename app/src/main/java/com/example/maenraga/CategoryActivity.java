package com.example.maenraga;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class CategoryActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private CategoryAdapter categoryAdapter;
    private List<Category> categoryList;
    private EditText editTextSearchCategory;
    private ImageButton buttonClearSearch;
    private TextView textViewNotFound;
    private Button buttonTag;

    private static final String URL_GET_CATEGORIES = "http://maenraga.my.id/maenraga_api/get_categories.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        setupBottomNavigation(R.id.nav_category);

        recyclerView = findViewById(R.id.recyclerViewCategories);
        Button buttonAddCategory = findViewById(R.id.buttonAddCategory);
        editTextSearchCategory = findViewById(R.id.editTextSearchCategory);
        buttonClearSearch = findViewById(R.id.buttonClearSearch);
        textViewNotFound = findViewById(R.id.textViewNotFound);
        buttonTag = findViewById(R.id.buttonTag);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        categoryList = new ArrayList<>();
        categoryAdapter = new CategoryAdapter(this, categoryList);
        recyclerView.setAdapter(categoryAdapter);

        buttonAddCategory.setOnClickListener(v -> startActivity(new Intent(CategoryActivity.this, AddCategoryActivity.class)));

        buttonTag.setOnClickListener(v -> {
            startActivity(new Intent(CategoryActivity.this, TagActivity.class));
            finish();
        });

        buttonClearSearch.setOnClickListener(v -> {
            editTextSearchCategory.setText("");
            fetchCategories("");
            buttonClearSearch.setVisibility(View.GONE);
            hideKeyboard();
        });

        editTextSearchCategory.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String searchQuery = editTextSearchCategory.getText().toString().trim();
                fetchCategories(searchQuery);
                buttonClearSearch.setVisibility(View.VISIBLE);
                hideKeyboard();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchCategories(editTextSearchCategory.getText().toString().trim());
    }

    @Override
    protected void updateUserDataInView() {

    }

    private void fetchCategories(final String query) {
        String url = URL_GET_CATEGORIES;
        if (!query.isEmpty()) {
            try {
                url += "?search=" + URLEncoder.encode(query, "UTF-8");
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        }

        @SuppressLint("NotifyDataSetChanged") JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray dataArray = response.getJSONArray("data");
                            categoryList.clear();

                            for (int i = 0; i < dataArray.length(); i++) {
                                JSONObject catObj = dataArray.getJSONObject(i);
                                categoryList.add(new Category(catObj.getInt("id_kategori_berita"), catObj.getString("nama_kategori")));
                            }
                            categoryAdapter.notifyDataSetChanged();

                            if (categoryList.isEmpty() && !query.isEmpty()) {
                                textViewNotFound.setVisibility(View.VISIBLE);
                                recyclerView.setVisibility(View.GONE);
                            } else {
                                textViewNotFound.setVisibility(View.GONE);
                                recyclerView.setVisibility(View.VISIBLE);
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(CategoryActivity.this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show()
        );

        Volley.newRequestQueue(this).add(jsonObjectRequest);
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
