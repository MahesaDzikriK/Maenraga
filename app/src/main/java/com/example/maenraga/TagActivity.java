package com.example.maenraga;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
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
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class TagActivity extends BaseActivity {

    private Button buttonCategory, buttonAddTag;
    private RecyclerView recyclerView;
    private TagAdapter tagAdapter;
    private List<Tag> tagList;
    private EditText editTextSearchTag;
    private ImageButton buttonClearSearchTag;
    private TextView textViewNotFoundTag;

    private static final String URL_GET_TAGS = "http://maenraga.my.id/maenraga_api/get_tags.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tag);

        setupBottomNavigation(R.id.nav_category);

        buttonCategory = findViewById(R.id.buttonCategory);
        buttonAddTag = findViewById(R.id.buttonAddTag);
        recyclerView = findViewById(R.id.recyclerViewTags);
        editTextSearchTag = findViewById(R.id.editTextSearchTag);
        buttonClearSearchTag = findViewById(R.id.buttonClearSearchTag);
        textViewNotFoundTag = findViewById(R.id.textViewNotFoundTag);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        tagList = new ArrayList<>();
        tagAdapter = new TagAdapter(this, tagList);
        recyclerView.setAdapter(tagAdapter);

        buttonCategory.setOnClickListener(v -> {
            startActivity(new Intent(TagActivity.this, CategoryActivity.class));
            finish();
        });
        buttonAddTag.setOnClickListener(v -> startActivity(new Intent(TagActivity.this, AddTagActivity.class)));

        buttonClearSearchTag.setOnClickListener(v -> {
            editTextSearchTag.setText("");
            fetchTags("");
            buttonClearSearchTag.setVisibility(View.GONE);
            hideKeyboard();
        });

        editTextSearchTag.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String searchQuery = editTextSearchTag.getText().toString().trim();
                fetchTags(searchQuery);
                if (!searchQuery.isEmpty()) {
                    buttonClearSearchTag.setVisibility(View.VISIBLE);
                }
                hideKeyboard();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchTags(editTextSearchTag.getText().toString().trim());
    }

    private void fetchTags(final String query) {
        String url = URL_GET_TAGS;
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
                            tagList.clear();
                            for (int i = 0; i < dataArray.length(); i++) {
                                JSONObject tagObj = dataArray.getJSONObject(i);
                                tagList.add(new Tag(tagObj.getInt("id_tag"), tagObj.getString("nama_tag")));
                            }
                            tagAdapter.notifyDataSetChanged();

                            if (tagList.isEmpty() && !query.isEmpty()) {
                                textViewNotFoundTag.setVisibility(View.VISIBLE);
                                recyclerView.setVisibility(View.GONE);
                            } else {
                                textViewNotFoundTag.setVisibility(View.GONE);
                                recyclerView.setVisibility(View.VISIBLE);
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show()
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

    @Override
    protected void updateUserDataInView() {
    }
}
