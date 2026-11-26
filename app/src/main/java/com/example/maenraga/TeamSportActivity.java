package com.example.maenraga;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TeamSportActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TeamSportAdapter adapter;
    private List<TeamSport> list = new ArrayList<>();
    private EditText editTextSearch;

    private static final String URL_GET_TEAMS = "http://maenraga.my.id/maenraga_api/get_team_sport.php";
    private static final String URL_GET_TEAM_DETAIL = "http://maenraga.my.id/maenraga_api/get_team_sport_detail.php?id=";
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/";
    private static final String URL_DELETE_TEAM = "http://maenraga.my.id/maenraga_api/delete_team_sport.php";


    private final ActivityResultLauncher<Intent> addTeamLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    fetchData("");
                }
            }
    );

    private final ActivityResultLauncher<Intent> editTeamLauncher = registerForActivityResult(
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
        setContentView(R.layout.activity_team_sport);

        initViews();
        setupRecyclerView();
        setupSearchListener();
        fetchData("");
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewTeams);
        ImageButton buttonBack = findViewById(R.id.buttonBack);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        editTextSearch = findViewById(R.id.editTextSearch);

        buttonBack.setOnClickListener(v -> finish());
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(TeamSportActivity.this, AddTeamSportActivity.class);
            addTeamLauncher.launch(intent);
        });
    }

    private void setupRecyclerView() {
        adapter = new TeamSportAdapter(this, list);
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

    public void openEditActivity(int teamId) {
        Intent intent = new Intent(this, EditTeamSportActivity.class);
        intent.putExtra("team_id", teamId);
        editTeamLauncher.launch(intent);
    }

    public void showTeamDetailDialog(int teamId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_view_team_sport, null);
        builder.setView(dialogView);

        final ImageView imageViewModalLogo = dialogView.findViewById(R.id.imageViewModalLogo);
        final TextView textViewModalNama = dialogView.findViewById(R.id.textViewModalNama);
        final TextView textViewModalNegara = dialogView.findViewById(R.id.textViewModalNegara);
        final TextView textViewModalTahun = dialogView.findViewById(R.id.textViewModalTahun);
        final TextView textViewModalJulukan = dialogView.findViewById(R.id.textViewModalJulukan);
        final TextView textViewModalCabang = dialogView.findViewById(R.id.textViewModalCabang);
        final TextView textViewModalLiga = dialogView.findViewById(R.id.textViewModalLiga);
        final TextView textViewModalPelatih = dialogView.findViewById(R.id.textViewModalPelatih);
        final TextView textViewModalStadion = dialogView.findViewById(R.id.textViewModalStadion);
        final WebView webViewModalDeskripsi = dialogView.findViewById(R.id.webViewModalDeskripsi);
        final Button buttonModalTutup = dialogView.findViewById(R.id.buttonModalTutup);

        final AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        JsonObjectRequest detailRequest = new JsonObjectRequest(Request.Method.GET, URL_GET_TEAM_DETAIL + teamId, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONObject data = response.getJSONObject("data");
                            textViewModalNama.setText(data.getString("nama_team"));
                            textViewModalNegara.setText("Negara asal : " + data.getString("negara_asal"));
                            textViewModalTahun.setText("Tahun berdiri : " + data.getInt("tahun_berdiri"));
                            textViewModalJulukan.setText(data.getString("julukan"));
                            textViewModalCabang.setText(data.getString("cabang_olahraga"));
                            textViewModalLiga.setText(data.getString("liga_kompetisi"));
                            textViewModalPelatih.setText(data.getString("pelatih_kepala"));
                            textViewModalStadion.setText(data.getString("stadion_kandang"));

                            webViewModalDeskripsi.loadDataWithBaseURL(null, data.getString("deskripsi"), "text/html", "utf-8", null);
                            webViewModalDeskripsi.setBackgroundColor(Color.TRANSPARENT);

                            Glide.with(this).load(URL_IMAGE_BASE + data.getString("logo_team")).centerCrop().placeholder(R.drawable.ic_image_placeholder).into(imageViewModalLogo);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Gagal memparsing detail", Toast.LENGTH_SHORT).show();
                    }
                }, error -> Toast.makeText(this, "Gagal memuat detail tim", Toast.LENGTH_SHORT).show()
        );
        VolleySingleton.getInstance(this).addToRequestQueue(detailRequest);

        buttonModalTutup.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    public void showDeleteConfirmationDialog(int teamId) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Apakah anda yakin?")
                .setMessage("Data yang terpilih akan terhapus dari daftar.")
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Hapus", (dialog, which) -> deleteTeam(teamId))
                .show();
    }

    private void deleteTeam(int teamId) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_DELETE_TEAM,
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
                params.put("id_team", String.valueOf(teamId));
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }

    private void fetchData(String searchQuery) {
        String url = URL_GET_TEAMS + "?search=" + searchQuery;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            list.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                list.add(new TeamSport(
                                        obj.getInt("id_team"),
                                        obj.getString("nama_team"),
                                        obj.getString("logo_team"),
                                        obj.getString("cabang_olahraga"),
                                        obj.getString("negara_asal")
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



