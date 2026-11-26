package com.example.maenraga;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainActivity extends BaseActivity {

    private boolean shouldShowWelcomeToast = false;
    private TextView textViewPengunjungCount, textViewPenulisCount, textViewAdminCount;

    private TextView textViewPendingCount, textViewPublishCount, textViewDraftCount;
    private TextView textViewGlobalPendingCount, textViewGlobalPublishCount, textViewGlobalDraftCount;

    private TextView buttonSesuaikanPeran;
    private LinearLayout buttonMoreMenu;
    private LinearLayout buttonScore;
    private LinearLayout buttonTeam;
    private LinearLayout buttonCabangOlahraga;

    private ImageView buttonNotification;
    private View viewUnreadBadge;

    private RecyclerView recyclerViewLatestNews;
    private RecyclerView recyclerViewRecentComments;
    private DashboardNewsAdapter newsAdapter;
    private DashboardCommentAdapter commentAdapter;
    private List<News> latestNewsList;
    private List<Comment> recentCommentList;

    private static final String URL_GET_COUNTS = "http://maenraga.my.id/maenraga_api/get_user_counts.php";
    private static final String URL_GET_ARTICLE_COUNTS = "http://maenraga.my.id/maenraga_api/get_article_counts.php";
    private static final String URL_GET_LATEST_NEWS = "http://maenraga.my.id/maenraga_api/get_latest_news.php";
    private static final String URL_GET_RECENT_COMMENTS = "http://maenraga.my.id/maenraga_api/get_recent_comments.php";
    private static final String URL_GET_UNREAD_COUNT = "http://maenraga.my.id/maenraga_api/get_unread_count.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupBottomNavigation(R.id.nav_home);

        initViews();
        setupRecyclerViews();
        setupListeners();

        fetchUserCounts();
        fetchArticleCounts();
        fetchLatestNews();
        fetchRecentComments();
        // checkUnreadNotifications();

        setupRoleFeatures();

        if (getIntent().getBooleanExtra("SHOW_WELCOME_TOAST", false)) {
            shouldShowWelcomeToast = true;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh semua data saat kembali ke dashboard
        fetchUserCounts();
        fetchArticleCounts();
        fetchLatestNews();
        fetchRecentComments();
        checkUnreadNotifications();
    }

    private void initViews() {
        textViewPengunjungCount = findViewById(R.id.textViewPengunjungCount);
        textViewPenulisCount = findViewById(R.id.textViewPenulisCount);
        textViewAdminCount = findViewById(R.id.textViewAdminCount);

        // Status User
        textViewPendingCount = findViewById(R.id.textViewPendingCount);
        textViewPublishCount = findViewById(R.id.textViewPublishCount);
        textViewDraftCount = findViewById(R.id.textViewDraftCount);

        // Status Global
        textViewGlobalPendingCount = findViewById(R.id.textViewGlobalPendingCount);
        textViewGlobalPublishCount = findViewById(R.id.textViewGlobalPublishCount);
        textViewGlobalDraftCount = findViewById(R.id.textViewGlobalDraftCount);

        buttonSesuaikanPeran = findViewById(R.id.buttonSesuaikanPeran);
        buttonMoreMenu = findViewById(R.id.buttonMoreMenu);
        buttonScore = findViewById(R.id.buttonScore);
        buttonTeam = findViewById(R.id.buttonTeam);
        buttonCabangOlahraga = findViewById(R.id.buttonCabangOlahraga);

        buttonNotification = findViewById(R.id.buttonNotification);
        viewUnreadBadge = findViewById(R.id.viewUnreadBadge);

        recyclerViewLatestNews = findViewById(R.id.recyclerViewLatestNews);
        recyclerViewRecentComments = findViewById(R.id.recyclerViewRecentComments);
    }

    private void setupRecyclerViews() {
        latestNewsList = new ArrayList<>();
        newsAdapter = new DashboardNewsAdapter(this, latestNewsList);
        recyclerViewLatestNews.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerViewLatestNews.setAdapter(newsAdapter);

        recentCommentList = new ArrayList<>();
        commentAdapter = new DashboardCommentAdapter(this, recentCommentList);
        recyclerViewRecentComments.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewRecentComments.setAdapter(commentAdapter);
        recyclerViewRecentComments.setNestedScrollingEnabled(false);
    }

    private void checkUnreadNotifications() {
        String userId = sessionManager.getUserDetails().get(SessionManager.KEY_ID);
        String url = URL_GET_UNREAD_COUNT + "?id_pengguna=" + userId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            int unreadCount = response.getInt("unread_count");
                            if (unreadCount > 0) {
                                viewUnreadBadge.setVisibility(View.VISIBLE);
                            } else {
                                viewUnreadBadge.setVisibility(View.GONE);
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    Log.e("NotificationCheck", "Error checking unread count: " + error.getMessage());
                });

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void fetchLatestNews() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_LATEST_NEWS, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            latestNewsList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                latestNewsList.add(new News(
                                        obj.getInt("id_berita"),
                                        obj.getString("judul"),
                                        obj.getString("gambar"),
                                        obj.getString("dibuat_pada"),
                                        obj.optString("nama_penulis"),
                                        obj.getString("status")
                                ));
                            }
                            newsAdapter.notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Log.e("Dashboard", "Error fetching latest news: " + error.getMessage()));
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void fetchRecentComments() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_RECENT_COMMENTS, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            recentCommentList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                recentCommentList.add(new Comment(
                                        obj.getInt("id_komentar_berita"),
                                        0,
                                        0,
                                        obj.getString("konten"),
                                        obj.getString("dibuat_pada"),
                                        obj.optString("nama_pengguna"),
                                        obj.optString("gambar_pengguna"),
                                        obj.optString("judul_berita"),
                                        obj.optInt("id_berita")
                                ));
                            }
                            commentAdapter.notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Log.e("Dashboard", "Error fetching recent comments: " + error.getMessage()));
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void setupListeners() {
        buttonMoreMenu.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MoreMenuActivity.class);
            startActivity(intent);
        });

        buttonSesuaikanPeran.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AccountInfoActivity.class);
            startActivity(intent);
        });

        buttonScore.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ScoreActivity.class);
            startActivity(intent);
        });

        buttonTeam.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TeamSportActivity.class);
            startActivity(intent);
        });

        buttonCabangOlahraga.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CabangOlahragaActivity.class);
            startActivity(intent);
        });

        // Listener untuk tombol notifikasi
        if (buttonNotification != null) {
            buttonNotification.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, NotificationActivity.class);
                startActivity(intent);
            });
        }
    }


    private void setupRoleFeatures() {
        String userRole = sessionManager.getUserDetails().get(SessionManager.KEY_PERAN);

        if (userRole != null && userRole.equalsIgnoreCase("founder")) {
            buttonSesuaikanPeran.setVisibility(View.VISIBLE);
        } else {
            buttonSesuaikanPeran.setVisibility(View.GONE);
        }
    }

    private void fetchUserCounts() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_COUNTS, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONObject data = response.getJSONObject("data");
                            int penggunaCount = data.getInt("pengguna");
                            int scriptwriterCount = data.getInt("scriptwriter");
                            int adminCount = data.getInt("admin");

                            textViewPengunjungCount.setText(String.valueOf(penggunaCount));
                            textViewPenulisCount.setText(String.valueOf(scriptwriterCount));
                            textViewAdminCount.setText(String.valueOf(adminCount));

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    Log.e("UserCountError", "Volley Error: " + error.getMessage());
                });

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void fetchArticleCounts() {
        String userId = sessionManager.getUserDetails().get(SessionManager.KEY_ID);
        Log.d("ArticleCounts", "Fetching counts for User ID: " + userId);

        String url = URL_GET_ARTICLE_COUNTS + "?id_pengguna=" + userId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("ArticleCounts", "Server Response: " + response.toString());

                    try {
                        if (response.getString("status").equals("success")) {
                            JSONObject data = response.getJSONObject("data");

                            JSONObject userData = data.getJSONObject("user");
                            textViewPendingCount.setText(String.valueOf(userData.getInt("pending")));
                            textViewPublishCount.setText(String.valueOf(userData.getInt("publish")));
                            textViewDraftCount.setText(String.valueOf(userData.getInt("draft")));

                            JSONObject globalData = data.getJSONObject("global");
                            textViewGlobalPendingCount.setText(String.valueOf(globalData.getInt("pending")));
                            textViewGlobalPublishCount.setText(String.valueOf(globalData.getInt("publish")));
                            textViewGlobalDraftCount.setText(String.valueOf(globalData.getInt("draft")));

                        } else {
                            Log.e("ArticleCounts", "API Status Error: " + response.getString("message"));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.e("ArticleCounts", "JSON Parse Error: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e("ArticleCounts", "Volley Error: " + error.getMessage());
                });

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    @Override
    protected void updateUserDataInView() {
        if (shouldShowWelcomeToast) {
            HashMap<String, String> user = sessionManager.getUserDetails();
            String namaPengguna = user.get(SessionManager.KEY_NAMA);
            Toast.makeText(this, "Selamat Datang, " + namaPengguna, Toast.LENGTH_LONG).show();

            shouldShowWelcomeToast = false;
        }
    }
}