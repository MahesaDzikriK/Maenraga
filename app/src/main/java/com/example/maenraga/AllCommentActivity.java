package com.example.maenraga;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue; // Import RequestQueue
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley; // Import Volley

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap; // Import HashMap
import java.util.List;
import java.util.Map; // Import Map

public class AllCommentActivity extends BaseActivity {

    private RecyclerView recyclerViewComments;
    private CommentAdapter commentAdapter;
    private List<Comment> commentList;
    private EditText editTextSearchComment;
    private TextView textViewNotFound;
    private RequestQueue requestQueue;

    private static final String URL_GET_ALL_COMMENTS = "http://maenraga.my.id/maenraga_api/get_all_comments.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_comment);
        setupBottomNavigation(R.id.nav_comment);

        recyclerViewComments = findViewById(R.id.recyclerViewAllComments);
        editTextSearchComment = findViewById(R.id.editTextSearchCategory);
        textViewNotFound = findViewById(R.id.textViewNotFound);

        requestQueue = Volley.newRequestQueue(this.getApplicationContext());

        recyclerViewComments.setLayoutManager(new LinearLayoutManager(this));
        commentList = new ArrayList<>();
        commentAdapter = new CommentAdapter(this, commentList);
        recyclerViewComments.setAdapter(commentAdapter);


        editTextSearchComment.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                fetchAllComments(v.getText().toString().trim());
                hideKeyboard();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchAllComments(editTextSearchComment.getText().toString().trim());
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (requestQueue != null) {
            requestQueue.cancelAll(this.getClass().getSimpleName());
        }
    }

    private void fetchAllComments(String searchQuery) {
        String url = URL_GET_ALL_COMMENTS;
        if (!searchQuery.isEmpty()) {
            try {
                url += "?search=" + URLEncoder.encode(searchQuery, "UTF-8");
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
                Toast.makeText(this, "Gagal encode query pencarian", Toast.LENGTH_SHORT).show();
            }
        }

        Log.d("AllCommentActivity", "Fetching comments from URL: " + url);

        @SuppressLint("NotifyDataSetChanged")
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("AllCommentActivity", "Response: " + response.toString());
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");

                            List<Comment> results = new ArrayList<>();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                results.add(new Comment(
                                        obj.getInt("id_komentar_berita"),
                                        obj.optInt("id_komentar_induk"),
                                        obj.optInt("level"),
                                        obj.getString("konten"),
                                        obj.getString("dibuat_pada"),
                                        obj.optString("nama_pengguna", "Anonim"),
                                        obj.optString("gambar_pengguna"),
                                        obj.optString("judul_berita", "Berita tidak ditemukan"),
                                        obj.optInt("id_berita")
                                ));
                            }

                            commentList.clear();

                            if (searchQuery.isEmpty()) {
                                List<Comment> threadedList = buildThreadedList(results);
                                commentList.addAll(threadedList);
                            } else {
                                commentList.addAll(results);
                            }

                            commentAdapter.notifyDataSetChanged();

                            if (commentList.isEmpty()) {
                                textViewNotFound.setVisibility(View.VISIBLE);
                                recyclerViewComments.setVisibility(View.GONE);
                            } else {
                                textViewNotFound.setVisibility(View.GONE);
                                recyclerViewComments.setVisibility(View.VISIBLE);
                            }

                        } else {
                            Log.e("AllCommentActivity", "API Error: " + response.getString("message"));
                            Toast.makeText(this, "Gagal memuat komentar.", Toast.LENGTH_SHORT).show();
                            textViewNotFound.setVisibility(View.VISIBLE);
                            recyclerViewComments.setVisibility(View.GONE);
                        }
                    } catch (JSONException e) {
                        Log.e("AllCommentActivity", "JSON Parsing Error", e);
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing data komentar.", Toast.LENGTH_SHORT).show();
                        // pesan 'tidak ditemukan' jika parsing gagal
                        textViewNotFound.setVisibility(View.VISIBLE);
                        recyclerViewComments.setVisibility(View.GONE);
                    }
                },
                error -> {
                    Log.e("AllCommentActivity", "Volley Error", error);
                    Toast.makeText(this, "Koneksi Error saat memuat komentar.", Toast.LENGTH_LONG).show();
                    textViewNotFound.setVisibility(View.VISIBLE);
                    recyclerViewComments.setVisibility(View.GONE);
                });

        request.setTag(this.getClass().getSimpleName());
        requestQueue.add(request);
    }

    /**
     * Menyusun daftar komentar datar (flat list) menjadi daftar hierarkis (threaded list).
     * Membutuhkan daftar input yang sudah diurutkan berdasarkan tanggal ASC.
     */
    private List<Comment> buildThreadedList(List<Comment> flatList) {
        List<Comment> threadedList = new ArrayList<>();
        Map<Integer, List<Comment>> repliesMap = new HashMap<>();

        List<Comment> rootComments = new ArrayList<>();
        for (Comment comment : flatList) {
            if (comment.getIdKomentarInduk() == 0) {
                rootComments.add(comment);
            } else {
                if (!repliesMap.containsKey(comment.getIdKomentarInduk())) {
                    repliesMap.put(comment.getIdKomentarInduk(), new ArrayList<>());
                }
                List<Comment> currentReplies = repliesMap.get(comment.getIdKomentarInduk());
                if(currentReplies != null) {
                    currentReplies.add(comment);
                }
            }
        }

        for (Comment root : rootComments) {
            threadedList.add(root);
            addRepliesRecursive(root, repliesMap, threadedList);
        }

        return threadedList;
    }

    /**
     * Helper rekursif untuk buildThreadedList.
     * Menambahkan balasan ke daftar urut.
     */
    private void addRepliesRecursive(Comment parent, Map<Integer, List<Comment>> repliesMap, List<Comment> sortedList) {
        if (repliesMap.containsKey(parent.getIdKomentar())) {
            List<Comment> replies = repliesMap.get(parent.getIdKomentar());
            if (replies != null) {
                for (Comment reply : replies) {
                    sortedList.add(reply);
                    addRepliesRecursive(reply, repliesMap, sortedList);
                }
            }
        }
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    @Override
    protected void updateUserDataInView() {
    }
}