package com.example.maenraga;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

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

public class ViewTeamActivity extends AppCompatActivity {

    private RecyclerView recyclerViewTeam;
    private TeamAdapter teamAdapter;
    private List<TeamMember> teamList;
    private EditText editTextSearch;
    private TextView textViewNotFound;
    private ImageButton buttonBack, buttonSort;
    private String currentSortOrder = "ASC";

    private static final String URL_GET_TEAM = "http://maenraga.my.id/maenraga_api/get_team.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_team);
        initViews();
        setupListeners();
    }

    private void initViews() {
        recyclerViewTeam = findViewById(R.id.recyclerViewTeam);
        editTextSearch = findViewById(R.id.editTextSearch);
        textViewNotFound = findViewById(R.id.textViewNotFound);
        buttonBack = findViewById(R.id.buttonBack);
        buttonSort = findViewById(R.id.buttonSort);
        recyclerViewTeam.setLayoutManager(new LinearLayoutManager(this));
        teamList = new ArrayList<>();
        teamAdapter = new TeamAdapter(this, teamList);
        recyclerViewTeam.setAdapter(teamAdapter);
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
        buttonSort.setOnClickListener(v -> {
            currentSortOrder = currentSortOrder.equals("ASC") ? "DESC" : "ASC";
            buttonSort.animate().rotation(currentSortOrder.equals("ASC") ? 0f : 180f).start();
            fetchTeamData();
        });

        editTextSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                fetchTeamData();
                hideKeyboard();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchTeamData();
    }

    private void fetchTeamData() {
        String query = editTextSearch.getText().toString().trim();
        String url = URL_GET_TEAM;
        try {
            url += "?sort=" + currentSortOrder;
            if (!query.isEmpty()) {
                url += "&search=" + URLEncoder.encode(query, "UTF-8");
            }
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        @SuppressLint("NotifyDataSetChanged")
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            teamList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);

                                teamList.add(new TeamMember(
                                        obj.getInt("id_anggota"),
                                        obj.getString("nama_lengkap"),
                                        obj.getString("jabatan"),
                                        obj.getString("foto"),
                                        obj.getString("departemen"),
                                        obj.getString("status"),
                                        obj.optString("email"),
                                        obj.optString("linkedin_url"),
                                        obj.optString("bio_singkat")
                                ));
                            }
                            teamAdapter.notifyDataSetChanged();
                            textViewNotFound.setVisibility(teamList.isEmpty() ? View.VISIBLE : View.GONE);
                            recyclerViewTeam.setVisibility(teamList.isEmpty() ? View.GONE : View.VISIBLE);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Gagal memparsing data", Toast.LENGTH_SHORT).show();
                    }
                }, error -> Toast.makeText(this, "Gagal memuat data tim", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}

