package com.example.maenraga;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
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

public class ScoreActivity extends AppCompatActivity {

    private RecyclerView recyclerViewScores;
    private ScoreAdapter scoreAdapter;
    private List<Score> scoreList = new ArrayList<>();
    private FloatingActionButton fabAddScore;
    private ImageButton buttonBack;

    private static final String URL_GET_SCORES = "http://maenraga.my.id/maenraga_api/get_scores.php";
    private static final String URL_GET_SCORE_DETAIL = "http://maenraga.my.id/maenraga_api/get_score_detail.php?id=";
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/";
    private static final String URL_DELETE_SCORE = "http://maenraga.my.id/maenraga_api/delete_score.php";


    private final ActivityResultLauncher<Intent> addScoreLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    fetchScores();
                }
            }
    );

    private final ActivityResultLauncher<Intent> editScoreLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    fetchScores();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score);

        initViews();
        setupRecyclerView();
        setupListeners();
        fetchScores();
    }

    private void initViews() {
        recyclerViewScores = findViewById(R.id.recyclerViewScores);
        fabAddScore = findViewById(R.id.fabAddScore);
        buttonBack = findViewById(R.id.buttonBack);
    }

    private void setupRecyclerView() {
        scoreAdapter = new ScoreAdapter(this, scoreList);
        recyclerViewScores.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewScores.setAdapter(scoreAdapter);
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());

        fabAddScore.setOnClickListener(v -> {
            Intent intent = new Intent(ScoreActivity.this, AddScoreActivity.class);
            addScoreLauncher.launch(intent);
        });
    }

    public ActivityResultLauncher<Intent> getEditScoreLauncher() {
        return editScoreLauncher;
    }

    public void showScoreDetailDialog(int scoreId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_view_score, null);
        builder.setView(dialogView);

        final TextView textViewModalJudul = dialogView.findViewById(R.id.textViewModalJudul);
        final ImageView imageViewModalTimA = dialogView.findViewById(R.id.imageViewModalTimA);
        final TextView textViewModalTimA = dialogView.findViewById(R.id.textViewModalTimA);
        final TextView textViewModalSkor = dialogView.findViewById(R.id.textViewModalSkor);
        final TextView textViewModalTanggal = dialogView.findViewById(R.id.textViewModalTanggal);
        final TextView textViewModalStatus = dialogView.findViewById(R.id.textViewModalStatus);
        final ImageView imageViewModalTimB = dialogView.findViewById(R.id.imageViewModalTimB);
        final TextView textViewModalTimB = dialogView.findViewById(R.id.textViewModalTimB);
        final WebView webViewModalDeskripsi = dialogView.findViewById(R.id.webViewModalDeskripsi);
        final Button buttonModalTutup = dialogView.findViewById(R.id.buttonModalTutup);

        final AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        JsonObjectRequest detailRequest = new JsonObjectRequest(Request.Method.GET, URL_GET_SCORE_DETAIL + scoreId, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONObject data = response.getJSONObject("data");
                            textViewModalJudul.setText(data.getString("judul"));
                            textViewModalTimA.setText(data.getString("nama_tim1"));
                            textViewModalTimB.setText(data.getString("nama_tim2"));
                            textViewModalSkor.setText(data.getInt("skor_tim1") + " - " + data.getInt("skor_tim2"));
                            textViewModalTanggal.setText(data.getString("waktu"));
                            textViewModalStatus.setText(data.getString("status"));

                            webViewModalDeskripsi.loadDataWithBaseURL(null, data.getString("deskripsi"), "text/html", "utf-8", null);
                            webViewModalDeskripsi.setBackgroundColor(Color.TRANSPARENT);

                            Glide.with(this).load(URL_IMAGE_BASE + data.getString("gambar_tim")).centerCrop().placeholder(R.drawable.ic_image_placeholder).into(imageViewModalTimA);
                            Glide.with(this).load(URL_IMAGE_BASE + data.getString("gambar_tim1")).centerCrop().placeholder(R.drawable.ic_image_placeholder).into(imageViewModalTimB);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Gagal memparsing detail", Toast.LENGTH_SHORT).show();
                    }
                }, error -> Toast.makeText(this, "Gagal memuat detail pertandingan", Toast.LENGTH_SHORT).show()
        );
        VolleySingleton.getInstance(this).addToRequestQueue(detailRequest);

        buttonModalTutup.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    public void showDeleteConfirmationDialog(int scoreId) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Apakah anda yakin?")
                .setMessage("Data yang terpilih akan terhapus dari daftar.")
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Hapus", (dialog, which) -> deleteScore(scoreId))
                .show();
    }

    private void deleteScore(int scoreId) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_DELETE_SCORE,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        if (jsonObject.getString("status").equals("success")) {
                            fetchScores();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_pertandingan", String.valueOf(scoreId));
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }


    private void fetchScores() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_SCORES, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            scoreList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject scoreObj = data.getJSONObject(i);
                                Score score = new Score(
                                        scoreObj.getInt("id_pertandingan"),
                                        scoreObj.getString("judul"),
                                        scoreObj.getString("nama_tim1"),
                                        scoreObj.getInt("skor_tim1"),
                                        scoreObj.getString("nama_tim2"),
                                        scoreObj.getInt("skor_tim2"),
                                        scoreObj.getString("waktu"),
                                        scoreObj.getString("status")
                                );
                                scoreList.add(score);
                            }
                            scoreAdapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, "Gagal memuat skor", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing data skor", Toast.LENGTH_SHORT).show();
                    }
                }, error -> {
            Log.e("ScoreActivity", "Volley Error: ", error);
            Toast.makeText(this, "Koneksi Error", Toast.LENGTH_SHORT).show();
        });

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }
}

