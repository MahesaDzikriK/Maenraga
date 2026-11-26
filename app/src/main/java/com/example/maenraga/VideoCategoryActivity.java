package com.example.maenraga;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VideoCategoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private VideoCategoryAdapter adapter;
    private List<VideoCategory> list = new ArrayList<>();
    private EditText editTextSearch;

    private static final String URL_GET_CATEGORIES = "http://maenraga.my.id/maenraga_api/get_video_categories.php";
    private static final String URL_DELETE_CATEGORY = "http://maenraga.my.id/maenraga_api/delete_video_category.php";

    private final ActivityResultLauncher<Intent> addCategoryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    fetchData("");
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_category);

        initViews();
        setupRecyclerView();
        setupSearchListener();
        fetchData("");
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewVideoCategories);
        editTextSearch = findViewById(R.id.editTextSearch);
        ImageButton buttonBack = findViewById(R.id.buttonBack);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        buttonBack.setOnClickListener(v -> finish());

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(VideoCategoryActivity.this, AddVideoCategoryActivity.class);
            addCategoryLauncher.launch(intent);
        });
    }

    private void setupRecyclerView() {
        adapter = new VideoCategoryAdapter(this, list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupSearchListener() {
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                fetchData(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        editTextSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                return true;
            }
            return false;
        });
    }

    public void showDeleteConfirmationDialog(int categoryId) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Apakah anda yakin?")
                .setMessage("Data yang terpilih akan terhapus dari daftar.")
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Hapus", (dialog, which) -> deleteCategory(categoryId))
                .show();
    }

    private void deleteCategory(int categoryId) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_DELETE_CATEGORY,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        if (jsonObject.getString("status").equals("success")) {
                            fetchData("");
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_kategori_video", String.valueOf(categoryId));
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }

    private void fetchData(String searchQuery) {
        String url = URL_GET_CATEGORIES + "?search=" + searchQuery;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            list.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                list.add(new VideoCategory(
                                        obj.getInt("id_kategori_video"),
                                        obj.getString("nama_kategori"),
                                        obj.getInt("jumlah_video")
                                ));
                            }
                            adapter.notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> {
            list.clear();
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Error fetching data", Toast.LENGTH_SHORT).show();
        });
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }
}

