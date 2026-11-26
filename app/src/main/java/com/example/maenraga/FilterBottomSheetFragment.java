package com.example.maenraga;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FilterBottomSheetFragment extends BottomSheetDialogFragment {

    private ChipGroup chipGroupCategories, chipGroupTags;
    private TextView textViewReset;
    private MaterialButton buttonApply;

    private List<Category> allCategories = new ArrayList<>();
    private List<Tag> allTags = new ArrayList<>();
    private List<Integer> selectedCategoryIds = new ArrayList<>();
    private List<Integer> selectedTagIds = new ArrayList<>();

    private FilterListener listener;

    public interface FilterListener {
        void onFilterApplied(List<Integer> categoryIds, List<Integer> tagIds);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof FilterListener) {
            listener = (FilterListener) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement FilterListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_filter, container, false);

        chipGroupCategories = view.findViewById(R.id.chipGroupCategories);
        chipGroupTags = view.findViewById(R.id.chipGroupTags);
        textViewReset = view.findViewById(R.id.textViewReset);
        buttonApply = view.findViewById(R.id.buttonApply);

        fetchCategories();
        fetchTags();

        textViewReset.setOnClickListener(v -> resetFilters());
        buttonApply.setOnClickListener(v -> applyFilters());

        return view;
    }

    private void fetchCategories() {
        String url = "http://maenraga.my.id/maenraga_api/get_categories.php";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            allCategories.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                allCategories.add(new Category(obj.getInt("id_kategori_berita"), obj.getString("nama_kategori")));
                            }
                            populateCategoryChips();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> Toast.makeText(getContext(), "Gagal memuat kategori", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(getContext()).addToRequestQueue(request);
    }

    private void fetchTags() {
        String url = "http://maenraga.my.id/maenraga_api/get_tags.php";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            allTags.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                allTags.add(new Tag(obj.getInt("id_tag"), obj.getString("nama_tag")));
                            }
                            populateTagChips();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> Toast.makeText(getContext(), "Gagal memuat tag", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(getContext()).addToRequestQueue(request);
    }

    private void populateCategoryChips() {
        chipGroupCategories.removeAllViews();
        for (Category category : allCategories) {
            Chip chip = new Chip(getContext());
            chip.setText(category.getName());
            chip.setCheckable(true);
            chip.setTag(category.getId());

            chip.setChipBackgroundColor(ContextCompat.getColorStateList(getContext(), R.color.chip_background_selector));
            chip.setTextColor(ContextCompat.getColorStateList(getContext(), R.color.chip_text_color_selector));

            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                int categoryId = (int) buttonView.getTag();
                if (isChecked) {
                    selectedCategoryIds.add(categoryId);
                } else {
                    selectedCategoryIds.remove(Integer.valueOf(categoryId));
                }
            });
            chipGroupCategories.addView(chip);
        }
    }

    private void populateTagChips() {
        chipGroupTags.removeAllViews();
        for (Tag tag : allTags) {
            Chip chip = new Chip(getContext());
            chip.setText(tag.getName());
            chip.setCheckable(true);
            chip.setTag(tag.getId());

            chip.setChipBackgroundColor(ContextCompat.getColorStateList(getContext(), R.color.chip_background_selector));
            chip.setTextColor(ContextCompat.getColorStateList(getContext(), R.color.chip_text_color_selector));

            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                int tagId = (int) buttonView.getTag();
                if (isChecked) {
                    selectedTagIds.add(tagId);
                } else {
                    selectedTagIds.remove(Integer.valueOf(tagId));
                }
            });
            chipGroupTags.addView(chip);
        }
    }

    private void resetFilters() {
        chipGroupCategories.clearCheck();
        chipGroupTags.clearCheck();
        selectedCategoryIds.clear();
        selectedTagIds.clear();
        Toast.makeText(getContext(), "Filter direset", Toast.LENGTH_SHORT).show();
    }

    private void applyFilters() {
        if (listener != null) {
            listener.onFilterApplied(selectedCategoryIds, selectedTagIds);
        }
        dismiss();
    }
}

