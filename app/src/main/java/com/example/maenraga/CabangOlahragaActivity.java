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

public class CabangOlahragaActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CabangOlahragaAdapter adapter;
    private List<CabangOlahraga> list = new ArrayList<>();
    private EditText editTextSearch;

    private static final String URL_GET_SPORTS = "http://maenraga.my.id/maenraga_api/get_sports.php";
    private static final String URL_DELETE_SPORT = "http://maenraga.my.id/maenraga_api/delete_sport.php";

    private final ActivityResultLauncher<Intent> addSportLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    fetchData("");
                }
            }
    );

    private final ActivityResultLauncher<Intent> editSportLauncher = registerForActivityResult(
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
        setContentView(R.layout.activity_cabang_olahraga);

        initViews();
        setupRecyclerView();
        setupSearchListener();
        fetchData("");
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewCabangOlahraga);
        ImageButton buttonBack = findViewById(R.id.buttonBack);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        editTextSearch = findViewById(R.id.editTextSearch);

        buttonBack.setOnClickListener(v -> finish());

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(CabangOlahragaActivity.this, AddCabangOlahragaActivity.class);
            addSportLauncher.launch(intent);
        });
    }

    private void setupRecyclerView() {
        adapter = new CabangOlahragaAdapter(this, list);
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

    public void openEditActivity(int cabangId) {
        Intent intent = new Intent(this, EditCabangOlahragaActivity.class);
        intent.putExtra("cabang_id", cabangId);
        editSportLauncher.launch(intent);
    }

    public void showDeleteConfirmationDialog(int cabangId) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Apakah anda yakin?")
                .setMessage("Data yang terpilih akan terhapus dari daftar.")
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Hapus", (dialog, which) -> deleteSport(cabangId))
                .show();
    }

    private void deleteSport(int cabangId) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_DELETE_SPORT,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        if (jsonObject.getString("status").equals("success")) {
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_cabang", String.valueOf(cabangId));
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }

    private void fetchData(String searchQuery) {
        String url = URL_GET_SPORTS + "?search=" + searchQuery;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            list.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                list.add(new CabangOlahraga(
                                        obj.getInt("id_cabang"),
                                        obj.getString("nama_cabang"),
                                        obj.getString("deskripsi")
                                ));
                            }
                            adapter.notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> Toast.makeText(this, "Error fetching data", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }
}



