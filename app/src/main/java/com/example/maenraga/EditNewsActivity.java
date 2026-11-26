package com.example.maenraga;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import jp.wasabeef.richeditor.RichEditor;

public class EditNewsActivity extends AppCompatActivity {

    private EditText editTextNewsTitle, editTextCaption1, editTextQuote;
    private RichEditor editorKontenBerita;

    private Button buttonPickImage1, buttonPickImage2, buttonPickImage3, buttonCancel, buttonSave;
    private ImageView imageViewPreview1, imageViewPreview2, imageViewPreview3;
    private Spinner spinnerCategories, spinnerTags, spinnerStatus;
    private LinearLayout statusContainer;
    private ChipGroup chipGroupCategories, chipGroupTags;
    private TextView textViewHeader;

    private List<Category> categoryList = new ArrayList<>();
    private List<Tag> tagList = new ArrayList<>();
    private List<Category> selectedCategories = new ArrayList<>();
    private List<Tag> selectedTags = new ArrayList<>();
    private SessionManager sessionManager;
    private int newsId;

    private Bitmap bitmap1, bitmap2, bitmap3;

    private static final int PICK_IMAGE_REQUEST_1 = 1;
    private static final int PICK_IMAGE_REQUEST_2 = 2;
    private static final int PICK_IMAGE_REQUEST_3 = 3;

    private static final String URL_GET_CATEGORIES = "http://maenraga.my.id/maenraga_api/get_categories.php";
    private static final String URL_GET_TAGS = "http://maenraga.my.id/maenraga_api/get_tags.php";
    private static final String URL_GET_NEWS_DETAIL = "http://maenraga.my.id/maenraga_api/get_news_detail.php";
    private static final String URL_EDIT_NEWS = "http://maenraga.my.id/maenraga_api/edit_news.php";
    // --- PERBAIKAN DI SINI: Tambahkan slash di akhir ---
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/artikel/";

    interface Callback {
        void onComplete();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_news); // Menggunakan layout yang sama dengan AddNews

        sessionManager = new SessionManager(this);
        initViews();
        setupEditor();

        newsId = getIntent().getIntExtra("news_id", -1);
        if (newsId == -1) {
            Toast.makeText(this, "Error: ID Berita tidak ditemukan", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupListeners();
        handleStatusVisibilityByRole();
        fetchCategoriesForSpinner(() -> fetchTagsForSpinner(this::fetchNewsDetails));
    }

    private void initViews() {
        editTextNewsTitle = findViewById(R.id.editTextNewsTitle);
        editTextCaption1 = findViewById(R.id.editTextCaption1);
        editorKontenBerita = findViewById(R.id.editorKontenBerita);
        editTextQuote = findViewById(R.id.editTextQuote);
        buttonPickImage1 = findViewById(R.id.buttonPickImage1);
        buttonPickImage2 = findViewById(R.id.buttonPickImage2);
        buttonPickImage3 = findViewById(R.id.buttonPickImage3);
        imageViewPreview1 = findViewById(R.id.imageViewPreview1);
        imageViewPreview2 = findViewById(R.id.imageViewPreview2);
        imageViewPreview3 = findViewById(R.id.imageViewPreview3);
        spinnerCategories = findViewById(R.id.spinnerCategories);
        spinnerTags = findViewById(R.id.spinnerTags);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        statusContainer = findViewById(R.id.statusContainer);
        chipGroupCategories = findViewById(R.id.chipGroupCategories);
        chipGroupTags = findViewById(R.id.chipGroupTags);
        buttonCancel = findViewById(R.id.buttonCancel);
        buttonSave = findViewById(R.id.buttonSave);

        textViewHeader = findViewById(R.id.textViewHeader);
        if(textViewHeader != null) {
            textViewHeader.setText(R.string.edit_berita);
        }
    }

    private void setupEditor() {
        editorKontenBerita.setPlaceholder("Masukan konten berita...");
        findViewById(R.id.action_bold).setOnClickListener(v -> editorKontenBerita.setBold());
        findViewById(R.id.action_italic).setOnClickListener(v -> editorKontenBerita.setItalic());
        findViewById(R.id.action_underline).setOnClickListener(v -> editorKontenBerita.setUnderline());
        findViewById(R.id.action_strikethrough).setOnClickListener(v -> editorKontenBerita.setStrikeThrough());
        findViewById(R.id.action_heading1).setOnClickListener(v -> editorKontenBerita.setHeading(1));
        findViewById(R.id.action_heading2).setOnClickListener(v -> editorKontenBerita.setHeading(2));
        findViewById(R.id.action_insert_bullets).setOnClickListener(v -> editorKontenBerita.setBullets());
        findViewById(R.id.action_insert_numbers).setOnClickListener(v -> editorKontenBerita.setNumbers());
    }

    private void setupListeners() {
        buttonCancel.setOnClickListener(v -> finish());
        buttonSave.setOnClickListener(v -> saveChanges());
        buttonPickImage1.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_1));
        buttonPickImage2.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_2));
        buttonPickImage3.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_3));
    }

    private void openGallery(int requestCode) {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Pilih Gambar"), requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                if (requestCode == PICK_IMAGE_REQUEST_1) {
                    bitmap1 = bitmap;
                    imageViewPreview1.setImageBitmap(bitmap1);
                } else if (requestCode == PICK_IMAGE_REQUEST_2) {
                    bitmap2 = bitmap;
                    imageViewPreview2.setImageBitmap(bitmap2);
                } else if (requestCode == PICK_IMAGE_REQUEST_3) {
                    bitmap3 = bitmap;
                    imageViewPreview3.setImageBitmap(bitmap3);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private String bitmapToBase64(Bitmap bitmap) {
        if (bitmap == null) return "";
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.DEFAULT);
    }

    private void handleStatusVisibilityByRole() {
        String userRole = sessionManager.getUserDetails().get(SessionManager.KEY_PERAN);
        List<String> privilegedRoles = Arrays.asList("admin", "founder");

        if (userRole != null && privilegedRoles.contains(userRole.toLowerCase(Locale.ROOT))) {
            statusContainer.setVisibility(View.VISIBLE);
        } else {
            statusContainer.setVisibility(View.GONE);
        }
    }

    private void setupStatusSpinner(String currentStatus) {
        List<String> statusOptions = new ArrayList<>(Arrays.asList("menunggu_persetujuan", "publish", "draft", "rejected"));
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, R.layout.spinner_item_dark_text, statusOptions);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

        if (currentStatus != null) {
            int position = statusOptions.indexOf(currentStatus);
            if (position >= 0) {
                spinnerStatus.setSelection(position);
            }
        }
    }

    private void fetchNewsDetails() {
        String url = URL_GET_NEWS_DETAIL + "?id=" + newsId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONObject data = response.getJSONObject("data");
                            populateUI(data);
                        } else {
                            Toast.makeText(this, response.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Gagal memparsing detail berita", Toast.LENGTH_SHORT).show();
                    }
                }, error -> Toast.makeText(this, "Gagal memuat detail berita", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void populateUI(JSONObject data) throws JSONException {
        editTextNewsTitle.setText(data.getString("judul"));
        editorKontenBerita.setHtml(data.getString("konten"));
        editTextQuote.setText(data.getString("quote"));
        editTextCaption1.setText(data.optString("sumber_gambar", ""));

        if (statusContainer.getVisibility() == View.VISIBLE) {
            setupStatusSpinner(data.getString("status"));
        }

        // Glide akan menggunakan URL_IMAGE_BASE yang baru
        String img1 = data.optString("gambar", "");
        if (!TextUtils.isEmpty(img1) && !img1.equals("null")) {
            Glide.with(this).load(URL_IMAGE_BASE + img1).into(imageViewPreview1);
            imageViewPreview1.setVisibility(View.VISIBLE);
        }
        String img2 = data.optString("gambar1", "");
        if (!TextUtils.isEmpty(img2) && !img2.equals("null")) {
            Glide.with(this).load(URL_IMAGE_BASE + img2).into(imageViewPreview2);
            imageViewPreview2.setVisibility(View.VISIBLE);
        }
        String img3 = data.optString("gambar2", "");
        if (!TextUtils.isEmpty(img3) && !img3.equals("null")) {
            Glide.with(this).load(URL_IMAGE_BASE + img3).into(imageViewPreview3);
            imageViewPreview3.setVisibility(View.VISIBLE);
        }

        JSONArray categories = data.getJSONArray("kategori");
        for (int i = 0; i < categories.length(); i++) {
            JSONObject catObj = categories.getJSONObject(i);
            Category category = new Category(catObj.getInt("id"), catObj.getString("nama"));
            if (selectedCategories.stream().noneMatch(c -> c.getId() == category.getId())) {
                selectedCategories.add(category);
                addCategoryChip(category);
            }
        }

        JSONArray tags = data.getJSONArray("tag");
        for (int i = 0; i < tags.length(); i++) {
            JSONObject tagObj = tags.getJSONObject(i);
            Tag tag = new Tag(tagObj.getInt("id"), tagObj.getString("nama"));
            if (selectedTags.stream().noneMatch(t -> t.getId() == tag.getId())) {
                selectedTags.add(tag);
                addTagChip(tag);
            }
        }
    }

    private void saveChanges() {
        buttonSave.setText("Menyimpan...");
        buttonSave.setEnabled(false);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_EDIT_NEWS,
                response -> {
                    buttonSave.setText("Simpan");
                    buttonSave.setEnabled(true);
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_LONG).show();
                        if (jsonObject.getString("status").equals("success")) {
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    buttonSave.setText("Simpan");
                    buttonSave.setEnabled(true);
                    Toast.makeText(this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_berita", String.valueOf(newsId));
                params.put("judul", editTextNewsTitle.getText().toString().trim());

                String kontenHtml = editorKontenBerita.getHtml();
                params.put("konten", kontenHtml != null ? kontenHtml : "");

                params.put("quote", editTextQuote.getText().toString().trim());
                params.put("caption1", editTextCaption1.getText().toString().trim());

                // Kirim gambar hanya jika ada perubahan (bitmap tidak null)
                // Jika tidak ada perubahan, biarkan kosong, PHP akan menangani
                params.put("gambar1_base64", bitmapToBase64(bitmap1));
                params.put("gambar2_base64", bitmapToBase64(bitmap2));
                params.put("gambar3_base64", bitmapToBase64(bitmap3));

                String userRole = sessionManager.getUserDetails().get(SessionManager.KEY_PERAN);
                List<String> privilegedRoles = Arrays.asList("admin", "founder");
                String statusToSend;
                if (userRole != null && privilegedRoles.contains(userRole.toLowerCase(Locale.ROOT))) {
                    statusToSend = spinnerStatus.getSelectedItem().toString();
                } else {
                    statusToSend = "Tinjauan";
                }
                params.put("status", statusToSend);

                String categoryIds = selectedCategories.stream()
                        .map(c -> String.valueOf(c.getId()))
                        .collect(Collectors.joining(","));
                params.put("category_ids", categoryIds);

                String tagIds = selectedTags.stream()
                        .map(t -> String.valueOf(t.getId()))
                        .collect(Collectors.joining(","));
                params.put("tag_ids", tagIds);

                return params;
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }

    private void fetchCategoriesForSpinner(final Callback callback) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_CATEGORIES, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray dataArray = response.getJSONArray("data");
                            categoryList.clear();
                            categoryList.add(new Category(0, "Pilih Kategori..."));
                            for (int i = 0; i < dataArray.length(); i++) {
                                JSONObject catObj = dataArray.getJSONObject(i);
                                categoryList.add(new Category(catObj.getInt("id_kategori_berita"), catObj.getString("nama_kategori")));
                            }
                            List<String> categoryNames = categoryList.stream().map(Category::getName).collect(Collectors.toList());
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item_dark_text, categoryNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerCategories.setAdapter(adapter);
                            spinnerCategories.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                    if (position > 0) {
                                        Category selected = categoryList.get(position);
                                        if (selectedCategories.stream().noneMatch(c -> c.getId() == selected.getId())) {
                                            selectedCategories.add(selected);
                                            addCategoryChip(selected);
                                        }
                                        spinnerCategories.setSelection(0);
                                    }
                                }
                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {}
                            });
                            if (callback != null) callback.onComplete();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> Toast.makeText(this, "Error fetching categories", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void fetchTagsForSpinner(final Callback callback) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_TAGS, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray dataArray = response.getJSONArray("data");
                            tagList.clear();
                            tagList.add(new Tag(0, "Pilih Tag..."));
                            for (int i = 0; i < dataArray.length(); i++) {
                                JSONObject tagObj = dataArray.getJSONObject(i);
                                tagList.add(new Tag(tagObj.getInt("id_tag"), tagObj.getString("nama_tag")));
                            }
                            List<String> tagNames = tagList.stream().map(Tag::getName).collect(Collectors.toList());
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item_dark_text, tagNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerTags.setAdapter(adapter);
                            spinnerTags.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                    if (position > 0) {
                                        Tag selected = tagList.get(position);
                                        if (selectedTags.stream().noneMatch(t -> t.getId() == selected.getId())) {
                                            selectedTags.add(selected);
                                            addTagChip(selected);
                                        }
                                        spinnerTags.setSelection(0);
                                    }
                                }
                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {}
                            });
                            if (callback != null) callback.onComplete();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> Toast.makeText(this, "Error fetching tags", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void addCategoryChip(Category category) {
        Chip chip = new Chip(this);
        chip.setText(category.getName());
        chip.setCloseIconVisible(true);
        chip.setTag(category.getId());
        chip.setOnCloseIconClickListener(v -> {
            chipGroupCategories.removeView(chip);
            selectedCategories.removeIf(c -> c.getId() == category.getId());
        });
        chipGroupCategories.addView(chip);
    }

    private void addTagChip(Tag tag) {
        Chip chip = new Chip(this);
        chip.setText(tag.getName());
        chip.setCloseIconVisible(true);
        chip.setTag(tag.getId());
        chip.setOnCloseIconClickListener(v -> {
            chipGroupTags.removeView(chip);
            selectedTags.removeIf(t -> t.getId() == tag.getId());
        });
        chipGroupTags.addView(chip);
    }
}