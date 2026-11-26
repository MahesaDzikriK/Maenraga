package com.example.maenraga;

import android.annotation.SuppressLint;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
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
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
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

public class AddNewsActivity extends AppCompatActivity {

    private EditText editTextNewsTitle, editTextCaption1, editTextQuote;
    private RichEditor editorKontenBerita;
    private Button buttonPickImage1, buttonPickImage2, buttonPickImage3, buttonCancel, buttonSave;
    private ImageView imageViewPreview1, imageViewPreview2, imageViewPreview3;
    private Spinner spinnerCategories, spinnerTags, spinnerStatus;
    private LinearLayout statusContainer;
    private ChipGroup chipGroupCategories, chipGroupTags;

    private List<Category> categoryList = new ArrayList<>();
    private List<Tag> tagList = new ArrayList<>();
    private List<Category> selectedCategories = new ArrayList<>();
    private List<Tag> selectedTags = new ArrayList<>();
    private Bitmap bitmap1, bitmap2, bitmap3;
    private SessionManager sessionManager;

    private static final int PICK_IMAGE_REQUEST_1 = 1;
    private static final int PICK_IMAGE_REQUEST_2 = 2;
    private static final int PICK_IMAGE_REQUEST_3 = 3;
    private static final String URL_GET_CATEGORIES = "http://maenraga.my.id/maenraga_api/get_categories.php";
    private static final String URL_GET_TAGS = "http://maenraga.my.id/maenraga_api/get_tags.php";
    private static final String URL_ADD_NEWS = "http://maenraga.my.id/maenraga_api/add_news.php";
    // URL_IMAGE_BASE tidak diperlukan di sini karena kita mengambil gambar dari galeri lokal

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_news);

        sessionManager = new SessionManager(this);
        initViews();
        setupEditor();
        setupListeners();
        handleStatusVisibilityByRole();
        fetchCategoriesForSpinner();
        fetchTagsForSpinner();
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
    }

    private void setupEditor() {
        editorKontenBerita.setPlaceholder("Masukan konten berita...");
        findViewById(R.id.action_bold).setOnClickListener(v -> {
            // Toast.makeText(AddNewsActivity.this, "Tombol Bold Ditekan", Toast.LENGTH_SHORT).show();
            editorKontenBerita.setBold();
        });
        findViewById(R.id.action_italic).setOnClickListener(v -> editorKontenBerita.setItalic());
        findViewById(R.id.action_underline).setOnClickListener(v -> editorKontenBerita.setUnderline());
        findViewById(R.id.action_strikethrough).setOnClickListener(v -> editorKontenBerita.setStrikeThrough());
        findViewById(R.id.action_heading1).setOnClickListener(v -> editorKontenBerita.setHeading(1));
        findViewById(R.id.action_heading2).setOnClickListener(v -> editorKontenBerita.setHeading(2));
        findViewById(R.id.action_insert_bullets).setOnClickListener(v -> editorKontenBerita.setBullets());
        findViewById(R.id.action_insert_numbers).setOnClickListener(v -> editorKontenBerita.setNumbers());
    }

    private void setupListeners() {
        buttonPickImage1.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_1));
        buttonPickImage2.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_2));
        buttonPickImage3.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_3));
        buttonCancel.setOnClickListener(v -> finish());
        buttonSave.setOnClickListener(v -> saveNews());
    }

    private void handleStatusVisibilityByRole() {
        String userRole = sessionManager.getUserDetails().get(SessionManager.KEY_PERAN);
        List<String> privilegedRoles = Arrays.asList("admin", "founder");

        if (userRole != null && privilegedRoles.contains(userRole.toLowerCase(Locale.ROOT))) {
            statusContainer.setVisibility(View.VISIBLE);
            setupStatusSpinner();
        } else {
            statusContainer.setVisibility(View.GONE);
        }
    }

    private void setupStatusSpinner() {
        List<String> statusOptions = new ArrayList<>(Arrays.asList("menunggu_persetujuan", "publish", "draft", "rejected"));
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, R.layout.spinner_item_dark_text, statusOptions);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);
        spinnerStatus.setSelection(0);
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
                    imageViewPreview1.setVisibility(View.VISIBLE);
                } else if (requestCode == PICK_IMAGE_REQUEST_2) {
                    bitmap2 = bitmap;
                    imageViewPreview2.setImageBitmap(bitmap2);
                    imageViewPreview2.setVisibility(View.VISIBLE);
                } else if (requestCode == PICK_IMAGE_REQUEST_3) {
                    bitmap3 = bitmap;
                    imageViewPreview3.setImageBitmap(bitmap3);
                    imageViewPreview3.setVisibility(View.VISIBLE);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void fetchCategoriesForSpinner() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_CATEGORIES, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray dataArray = response.getJSONArray("data");
                            categoryList.clear();
                            categoryList.add(new Category(0, "Pilih Kategori..."));
                            for (int i = 0; i < dataArray.length(); i++) {
                                categoryList.add(new Category(dataArray.getJSONObject(i).getInt("id_kategori_berita"), dataArray.getJSONObject(i).getString("nama_kategori")));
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
                                        if (!selectedCategories.stream().anyMatch(c -> c.getId() == selected.getId())) {
                                            selectedCategories.add(selected);
                                            addCategoryChip(selected);
                                        }
                                        spinnerCategories.setSelection(0);
                                    }
                                }
                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {}
                            });
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> Toast.makeText(this, "Error fetching categories", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void fetchTagsForSpinner() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_TAGS, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray dataArray = response.getJSONArray("data");
                            tagList.clear();
                            tagList.add(new Tag(0, "Pilih Tag..."));
                            for (int i = 0; i < dataArray.length(); i++) {
                                tagList.add(new Tag(dataArray.getJSONObject(i).getInt("id_tag"), dataArray.getJSONObject(i).getString("nama_tag")));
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
                                        if (!selectedTags.stream().anyMatch(t -> t.getId() == selected.getId())) {
                                            selectedTags.add(selected);
                                            addTagChip(selected);
                                        }
                                        spinnerTags.setSelection(0);
                                    }
                                }
                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {}
                            });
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

    private String bitmapToBase64(Bitmap bitmap) {
        if (bitmap == null) return "";
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.DEFAULT);
    }

    @SuppressLint("SetTextI18n")
    private void saveNews() {
        buttonSave.setText("Menyimpan...");
        buttonSave.setEnabled(false);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_ADD_NEWS,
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
                        Toast.makeText(this, "Error parsing response: " + e.getMessage(), Toast.LENGTH_LONG).show();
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

                HashMap<String, String> userDetails = sessionManager.getUserDetails();
                String userId = userDetails.get(SessionManager.KEY_ID);

                Log.d("AddNewsActivity", "Mengirim Berita dengan User ID: " + userId);

                params.put("judul", editTextNewsTitle.getText().toString().trim());

                String kontenHtml = editorKontenBerita.getHtml();
                params.put("konten", kontenHtml != null ? kontenHtml : "");

                params.put("quote", editTextQuote.getText().toString().trim());
                params.put("id_pengguna", userId);
                params.put("caption1", editTextCaption1.getText().toString().trim());

                String userRole = sessionManager.getUserDetails().get(SessionManager.KEY_PERAN);
                List<String> privilegedRoles = Arrays.asList("admin", "founder");
                String statusToSend;

                if (userRole != null && privilegedRoles.contains(userRole.toLowerCase(Locale.ROOT))) {
                    statusToSend = spinnerStatus.getSelectedItem().toString();
                } else {
                    statusToSend = "menunggu_persetujuan";
                }
                params.put("status", statusToSend);

                params.put("gambar1_base64", bitmapToBase64(bitmap1));
                params.put("gambar2_base64", bitmapToBase64(bitmap2));
                params.put("gambar3_base64", bitmapToBase64(bitmap3));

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
}