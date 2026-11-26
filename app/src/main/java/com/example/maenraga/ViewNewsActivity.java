package com.example.maenraga;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.text.Spanned;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ViewNewsActivity extends AppCompatActivity implements CommentAdapter.OnReplyClickListener {

    private TextView textViewTitle, textViewAuthor, textViewDate, textViewCategory,
            textViewImageSource, textViewQuoteAuthor, textViewQuote,
            textViewCreatedAt, textViewUpdatedAt, textViewTagsLabel;
    private WebView webViewContent;
    private ImageView imageViewNews;
    private ChipGroup chipGroupTags;
    private ImageButton buttonBack;
    private NestedScrollView nestedScrollView;
    private RecyclerView recyclerViewComments;
    private CommentAdapter commentAdapter;
    private List<Comment> commentList;
    private EditText editTextComment;
    private Button buttonSendComment;
    private TextView textViewLoginPrompt, textViewNoComments;
    private RelativeLayout commentInputArea;
    private SessionManager sessionManager;
    private int currentNewsId = -1;
    private Button buttonPreviousComment, buttonNextComment;
    private TextView textViewCommentPageInfo;
    private RelativeLayout paginationControls;
    private int currentPage = 1;
    private int totalComments = 0;
    private int totalPages = 1;
    private final int COMMENTS_PER_PAGE = 5;

    private static final String URL_GET_DETAIL = "http://maenraga.my.id/maenraga_api/get_news_detail.php?id=";
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/artikel/";
    private static final String URL_GET_COMMENTS = "http://maenraga.my.id/maenraga_api/get_comments.php?id_berita=";
    private static final String URL_ADD_COMMENT = "http://maenraga.my.id/maenraga_api/add_comment.php";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_news);

        initViews();

        currentNewsId = getIntent().getIntExtra("news_id", -1);
        if (currentNewsId != -1) {
            fetchNewsDetails(currentNewsId);
            setupCommentSection();
        } else {
            Toast.makeText(this, "ID Berita tidak valid.", Toast.LENGTH_SHORT).show();
            finish();
        }

        buttonBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager != null) {
            updateCommentInputVisibility();
        }
        if (currentNewsId != -1) {
            fetchComments(currentNewsId, 1);
        }
    }


    private void initViews() {
        // Views Berita
        textViewTitle = findViewById(R.id.textViewTitle);
        textViewAuthor = findViewById(R.id.textViewAuthor);
        textViewDate = findViewById(R.id.textViewDate);
        textViewCategory = findViewById(R.id.textViewCategory);
        imageViewNews = findViewById(R.id.imageViewNews);
        textViewImageSource = findViewById(R.id.textViewImageSource);
        webViewContent = findViewById(R.id.webViewContent);
        chipGroupTags = findViewById(R.id.chipGroupTags);
        textViewQuoteAuthor = findViewById(R.id.textViewQuoteAuthor);
        textViewQuote = findViewById(R.id.textViewQuote);
        textViewCreatedAt = findViewById(R.id.textViewCreatedAt);
        textViewUpdatedAt = findViewById(R.id.textViewUpdatedAt);
        buttonBack = findViewById(R.id.buttonBack);
        textViewTagsLabel = findViewById(R.id.textViewTagsLabel);
        nestedScrollView = findViewById(R.id.nestedScrollView);

        // Views Komentar
        recyclerViewComments = findViewById(R.id.recyclerViewComments);
        editTextComment = findViewById(R.id.editTextComment);
        buttonSendComment = findViewById(R.id.buttonSendComment);
        textViewLoginPrompt = findViewById(R.id.textViewLoginPrompt);
        commentInputArea = findViewById(R.id.commentInputArea);
        textViewNoComments = findViewById(R.id.textViewNoComments);
        sessionManager = new SessionManager(this);

        // --- Find ID untuk Paginasi Baru ---
        paginationControls = findViewById(R.id.paginationControls);
        buttonPreviousComment = findViewById(R.id.buttonPreviousComment);
        buttonNextComment = findViewById(R.id.buttonNextComment);
        textViewCommentPageInfo = findViewById(R.id.textViewCommentPageInfo);
    }

    private void setupCommentSection() {
        commentList = new ArrayList<>();
        commentAdapter = new CommentAdapter(this, commentList, this);
        recyclerViewComments.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewComments.setAdapter(commentAdapter);
        recyclerViewComments.setNestedScrollingEnabled(false);

        setupSendCommentListener();
        setupPaginationControls();
        updateCommentInputVisibility();
    }


    private void fetchNewsDetails(int newsId) {
        String url = URL_GET_DETAIL + newsId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("ViewNewsResponse", "Raw Server Response: " + response.toString());
                    try {
                        if (response.getString("status").equals("success")) {
                            populateView(response.getJSONObject("data"));
                            fetchComments(newsId, 1);
                        } else {
                            Toast.makeText(this, response.getString("message"), Toast.LENGTH_SHORT).show();
                            View commentSection = findViewById(R.id.commentSection);
                            if (commentSection != null) {
                                commentSection.setVisibility(View.GONE);
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing data.", Toast.LENGTH_SHORT).show();
                        View commentSection = findViewById(R.id.commentSection);
                        if (commentSection != null) {
                            commentSection.setVisibility(View.GONE);
                        }
                    }
                },
                error -> {
                    Toast.makeText(this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    View commentSection = findViewById(R.id.commentSection);
                    if (commentSection != null) {
                        commentSection.setVisibility(View.GONE);
                    }
                });
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void populateView(JSONObject data) throws JSONException {
        String author = data.optString("nama_pengguna", "Penulis Tidak Diketahui");
        textViewTitle.setText(data.optString("judul"));
        textViewAuthor.setText(author);
        textViewDate.setText(formatDate(data.optString("dibuat_pada")));
        textViewImageSource.setText(data.optString("sumber_gambar"));

        String kontenHtml = data.optString("konten");
        String styledHtml = formatHtmlContent(kontenHtml);
        webViewContent.getSettings().setJavaScriptEnabled(true);
        webViewContent.loadDataWithBaseURL(null, styledHtml, "text/html; charset=utf-8", "UTF-8", null);

        webViewContent.setVerticalScrollBarEnabled(false);
        webViewContent.setHorizontalScrollBarEnabled(false);

        textViewQuoteAuthor.setText("Quote dari " + author);
        textViewQuote.setText("\"" + data.optString("quote") + "\"");
        textViewCreatedAt.setText("Dibuat pada: " + formatDate(data.optString("dibuat_pada")));
        textViewUpdatedAt.setText("Diperbarui pada: " + formatDate(data.optString("diperbarui_pada")));

        String imageUrl = data.optString("gambar");
        if (imageUrl != null && !imageUrl.isEmpty() && !imageUrl.equals("null")) {
            imageViewNews.setVisibility(View.VISIBLE); // Pastikan terlihat
            Glide.with(this).load(URL_IMAGE_BASE + imageUrl).into(imageViewNews);
        } else {
            imageViewNews.setVisibility(View.GONE);
        }

        JSONArray kategoriArray = data.optJSONArray("kategori");
        if (kategoriArray != null && kategoriArray.length() > 0) {
            JSONObject firstCategory = kategoriArray.getJSONObject(0);
            textViewCategory.setText(firstCategory.optString("nama"));
            textViewCategory.setVisibility(View.VISIBLE); // Pastikan terlihat
        } else {
            textViewCategory.setVisibility(View.GONE);
        }

        JSONArray tagsArray = data.optJSONArray("tag");
        chipGroupTags.removeAllViews();
        if (tagsArray != null && tagsArray.length() > 0) {
            textViewTagsLabel.setVisibility(View.VISIBLE);
            chipGroupTags.setVisibility(View.VISIBLE);
            for (int i = 0; i < tagsArray.length(); i++) {
                JSONObject tagObj = tagsArray.getJSONObject(i);
                String tagName = tagObj.optString("nama");
                if (tagName != null && !tagName.isEmpty()) {
                    Chip chip = new Chip(this);
                    chip.setText(tagName);
                    chipGroupTags.addView(chip);
                }
            }
        } else {
            textViewTagsLabel.setVisibility(View.GONE);
            chipGroupTags.setVisibility(View.GONE);
        }
    }

    private void fetchComments(int newsId, final int page) {
        if (newsId == -1) return;

        currentPage = page;

        String url = URL_GET_COMMENTS + newsId + "&page=" + page;
        Log.d("ViewNewsActivity", "Fetching comments from URL: " + url);

        if (paginationControls != null) {
            buttonNextComment.setEnabled(false);
            buttonPreviousComment.setEnabled(false);
        }


        @SuppressLint("NotifyDataSetChanged")
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("ViewNewsActivity", "Comments Response: " + response.toString());
                    try {
                        if (response.getString("status").equals("success")) {

                            totalComments = response.optInt("total_comments", 0);
                            totalPages = (int) Math.ceil((double) totalComments / COMMENTS_PER_PAGE);
                            if (totalPages == 0) totalPages = 1;
                            Log.d("ViewNewsActivity", "Total comments: " + totalComments + ", Total pages: " + totalPages);

                            JSONArray data = response.getJSONArray("data");

                            commentList.clear();

                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                commentList.add(new Comment(
                                        obj.getInt("id_komentar_berita"),
                                        obj.optInt("id_komentar_induk"),
                                        obj.optInt("level"),
                                        obj.getString("konten"),
                                        obj.getString("dibuat_pada"),
                                        obj.optString("nama_pengguna", "Anonim"),
                                        obj.optString("gambar_pengguna"),
                                        null,
                                        -1
                                ));
                            }

                            commentAdapter.notifyDataSetChanged();

                            updatePaginationUI();

                        } else {
                            Log.e("ViewNewsActivity", "API Error loading comments: " + response.getString("message"));
                            Toast.makeText(this, "Gagal memuat komentar.", Toast.LENGTH_SHORT).show();
                            updatePaginationUI();
                        }
                    } catch (JSONException e) {
                        Log.e("ViewNewsActivity", "JSON Parsing Error loading comments", e);
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing data komentar.", Toast.LENGTH_SHORT).show();
                        updatePaginationUI();
                    }
                },
                error -> {
                    Log.e("ViewNewsActivity", "Volley Error loading comments", error);
                    Toast.makeText(this, "Koneksi Error saat memuat komentar.", Toast.LENGTH_LONG).show();
                    updatePaginationUI();
                });
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void setupPaginationControls() {
        buttonPreviousComment.setOnClickListener(v -> {
            if (currentPage > 1) {
                View commentSection = findViewById(R.id.commentSection);
                if (nestedScrollView != null && commentSection != null) {
                    nestedScrollView.smoothScrollTo(0, commentSection.getTop());
                }
                fetchComments(currentNewsId, currentPage - 1);
            }
        });

        buttonNextComment.setOnClickListener(v -> {
            if (currentPage < totalPages) {
                View commentSection = findViewById(R.id.commentSection);
                if (nestedScrollView != null && commentSection != null) {
                    nestedScrollView.smoothScrollTo(0, commentSection.getTop());
                }
                fetchComments(currentNewsId, currentPage + 1);
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void updatePaginationUI() {
        if (paginationControls == null) return;
        if (totalComments == 0) {
            textViewNoComments.setVisibility(View.VISIBLE);
            recyclerViewComments.setVisibility(View.GONE);
            paginationControls.setVisibility(View.GONE);
        } else {
            textViewNoComments.setVisibility(View.GONE);
            recyclerViewComments.setVisibility(View.VISIBLE);
            paginationControls.setVisibility(View.VISIBLE);
        }
        textViewCommentPageInfo.setText("Halaman " + currentPage + " / " + totalPages);

        if (currentPage > 1) {
            buttonPreviousComment.setEnabled(true);
            buttonPreviousComment.setTextColor(ContextCompat.getColor(this, R.color.dark_green_text));
        } else {
            buttonPreviousComment.setEnabled(false);
            buttonPreviousComment.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        }

        if (currentPage < totalPages) {
            buttonNextComment.setEnabled(true);
            buttonNextComment.setTextColor(ContextCompat.getColor(this, R.color.dark_green_text));
        } else {
            buttonNextComment.setEnabled(false);
            buttonNextComment.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        }
    }

    private void setupSendCommentListener() {
        buttonSendComment.setOnClickListener(v -> {
            String commentText = editTextComment.getText().toString().trim();
            if (commentText.isEmpty()) {
                Toast.makeText(this, "Komentar tidak boleh kosong", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!sessionManager.isLoggedIn()) {
                Toast.makeText(this, "Anda harus login untuk berkomentar", Toast.LENGTH_SHORT).show();
                Intent loginIntent = new Intent(this, Login.class);
                loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(loginIntent);
                return;
            }

            String userId = sessionManager.getUserDetails().get(SessionManager.KEY_ID);
            if (userId == null) {
                Toast.makeText(this, "Gagal mendapatkan ID pengguna. Silakan login ulang.", Toast.LENGTH_SHORT).show();
                sessionManager.logoutUser();
                return;
            }

            Integer idInduk = null;
            Object tag = editTextComment.getTag();
            if (tag instanceof Integer) {
                idInduk = (Integer) tag;
                Log.d("SendComment", "Replying to comment ID: " + idInduk);
            } else {
                Log.d("SendComment", "Sending new comment (not a reply)");
            }
            final Integer finalIdInduk = idInduk;

            sendCommentToApi(currentNewsId, Integer.parseInt(userId), commentText, finalIdInduk);

        });
    }

    private void sendCommentToApi(int newsId, int userId, String content, @Nullable Integer parentCommentId) {
        buttonSendComment.setText("Mengirim...");
        buttonSendComment.setEnabled(false);
        editTextComment.setEnabled(false);

        String url = URL_ADD_COMMENT;

        Log.d("SendComment", "Sending comment to API. News ID: " + newsId + ", User ID: " + userId + ", Parent ID: " + parentCommentId);


        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("SendComment", "API Response: " + response);
                    buttonSendComment.setText("Kirim");
                    buttonSendComment.setEnabled(true);
                    editTextComment.setEnabled(true);
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();

                        if (jsonObject.getString("status").equals("success")) {
                            editTextComment.setText("");
                            editTextComment.setHint("Masukan Komentar");
                            editTextComment.setTag(null);
                            hideKeyboard();
                            fetchComments(currentNewsId, 1);
                        }
                    } catch (JSONException e) {
                        Log.e("SendComment", "JSON Parsing Error on response", e);
                        e.printStackTrace();
                        Toast.makeText(this, "Gagal memparsing respons server", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("SendComment", "Volley Error", error);
                    buttonSendComment.setText("Kirim");
                    buttonSendComment.setEnabled(true);
                    editTextComment.setEnabled(true);
                    Toast.makeText(this, "Gagal mengirim komentar: " + (error.getMessage() != null ? error.getMessage() : "Error Tidak Diketahui"), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_berita", String.valueOf(newsId));
                params.put("id_pengguna", String.valueOf(userId));
                params.put("konten", content);
                if (parentCommentId != null && parentCommentId > 0) {
                    params.put("id_komentar_induk", String.valueOf(parentCommentId));
                }
                Log.d("SendComment", "Params: " + params.toString());
                return params;
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void updateCommentInputVisibility() {
        if (sessionManager != null && sessionManager.isLoggedIn()) {
            commentInputArea.setVisibility(View.VISIBLE);
            textViewLoginPrompt.setVisibility(View.GONE);
        } else {
            commentInputArea.setVisibility(View.GONE);
            textViewLoginPrompt.setVisibility(View.VISIBLE);
        }
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view == null) {
            view = new View(this);
        }
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    @Override
    public void onReplyClick(Comment commentToReply) {
        if (commentToReply != null) {
            Log.d("ViewNewsActivity", "Reply button clicked for comment ID: " + commentToReply.getIdKomentar());
            editTextComment.setHint("Balas ke @" + commentToReply.getNamaPengguna());
            editTextComment.setTag(commentToReply.getIdKomentar());
            editTextComment.requestFocus();
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(editTextComment, InputMethodManager.SHOW_IMPLICIT);
            }
        } else {
            Log.w("ViewNewsActivity", "onReplyClick called with null comment");
        }
    }

    private String formatDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return "Tanggal tidak valid";
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy | HH:mm 'WIB'", new Locale("id", "ID"));
        try {
            Date date = inputFormat.parse(dateStr);
            if (date != null) {
                return outputFormat.format(date);
            }
        } catch (ParseException e) {
            Log.e("FormatDate", "Error parsing date: " + dateStr, e);
            e.printStackTrace();
            return dateStr;
        }
        return dateStr;
    }

    private String formatHtmlContent(String htmlContent) {
        if (htmlContent == null) return "";
        String css = "<style>" +
                "body { font-family: sans-serif-light; font-size: 16px; line-height: 1.6; color: #333; margin: 0; padding: 0; }" +
                "h1 { font-size: 22px; margin-top: 1em; margin-bottom: 0.5em; }" +
                "h2 { font-size: 20px; margin-top: 1em; margin-bottom: 0.5em; }" +
                "p { margin-bottom: 1em; }" +
                "ul, ol { padding-left: 20px; margin-bottom: 1em; }" +
                "li { margin-bottom: 0.5em; }" +
                "a { color: #006064; text-decoration: none; }" +
                "img { max-width: 100%; height: auto; }" +
                "</style>";
        return "<html><head>" + css + "</head><body>" + htmlContent + "</body></html>";
    }

}