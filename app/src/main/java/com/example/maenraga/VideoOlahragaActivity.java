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
import java.util.Locale;
import java.util.Map;

public class VideoOlahragaActivity extends AppCompatActivity
        implements VideoOlahragaAdapter.OnVideoActionListener {

    private RecyclerView recyclerView;
    private VideoOlahragaAdapter adapter;
    private List<VideoOlahraga> list = new ArrayList<>();
    private EditText editTextSearch;

    private static final String URL_GET_VIDEOS = "http://maenraga.my.id/maenraga_api/get_videos.php";
    private static final String URL_DELETE_VIDEO = "http://maenraga.my.id/maenraga_api/delete_video.php";

    private final ActivityResultLauncher<Intent> videoResultLauncher = registerForActivityResult(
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
        setContentView(R.layout.activity_video_olahraga);

        initViews();
        setupRecyclerView();
        setupSearchListener();
        fetchData("");
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewVideos);
        editTextSearch = findViewById(R.id.editTextSearch);
        ImageButton buttonBack = findViewById(R.id.buttonBack);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        buttonBack.setOnClickListener(v -> finish());

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(VideoOlahragaActivity.this, EditVideoActivity.class);
            videoResultLauncher.launch(intent);
        });
    }

    private void setupRecyclerView() {
        adapter = new VideoOlahragaAdapter(this, list, this);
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

    @Override
    public void onEditClicked(VideoOlahraga video) {
        Intent intent = new Intent(VideoOlahragaActivity.this, EditVideoActivity.class);
        intent.putExtra("is_edit", true);
        intent.putExtra("video_id", video.getId());
        intent.putExtra("video_judul", video.getJudul());
        intent.putExtra("video_link", video.getLink());
        intent.putExtra("video_kategori_nama", video.getKategori());
        Toast.makeText(this, "Akan mengedit video: " + video.getJudul(), Toast.LENGTH_SHORT).show();
        videoResultLauncher.launch(intent);
    }

    @Override
    public void onDeleteClicked(int videoId, String videoTitle) {
        showDeleteConfirmationDialog(videoId, videoTitle);
    }

    public void showDeleteConfirmationDialog(int videoId, String videoTitle) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Video?")
                .setMessage("Apakah anda yakin ingin menghapus video: " + videoTitle + "?")
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Hapus", (dialog, which) -> deleteVideo(videoId))
                .show();
    }

    private void deleteVideo(int videoId) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_DELETE_VIDEO,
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
                params.put("id_video_pertandingan", String.valueOf(videoId));
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }

    private void fetchData(String searchQuery) {
        String url = URL_GET_VIDEOS + "?search=" + searchQuery;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            list.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                list.add(new VideoOlahraga(
                                        obj.getInt("id_video_pertandingan"),
                                        obj.getString("judul"),
                                        obj.optString("kategori", "Tidak ada kategori"),
                                        obj.getString("link_video")
                                ));
                            }
                            adapter.setList(list);
                        } else {
                            list.clear();
                            adapter.setList(list);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> {
            list.clear();
            adapter.setList(list);
            Toast.makeText(this, "Error fetching data", Toast.LENGTH_SHORT).show();
        });
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }
}

