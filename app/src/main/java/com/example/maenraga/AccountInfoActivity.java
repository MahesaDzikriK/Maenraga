package com.example.maenraga;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class AccountInfoActivity extends AppCompatActivity implements RoleFilterBottomSheetFragment.RoleFilterListener {

    private RecyclerView recyclerViewUsers;
    private UserAdapter userAdapter;
    private List<User> userList = new ArrayList<>();
    private List<User> fullUserList = new ArrayList<>();
    private TextView textViewPengunjungCount, textViewPenulisCount, textViewAdminCount;
    private EditText editTextSearch;
    private ImageButton buttonFilter;

    private List<String> activeRoleFilters = new ArrayList<>();

    private static final String URL_GET_USERS = "http://maenraga.my.id/maenraga_api/get_all_users.php";
    private static final String URL_GET_COUNTS = "http://maenraga.my.id/maenraga_api/get_user_counts.php";
    private static final String URL_GET_USER_DETAIL = "http://maenraga.my.id/maenraga_api/get_user_detail.php?id=";
    private static final String URL_UPDATE_ROLE = "http://maenraga.my.id/maenraga_api/update_user_role.php";
    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_info);

        initViews();
        setupRecyclerView();
        setupSearchListener();

        ImageButton buttonBack = findViewById(R.id.buttonBack);
        buttonBack.setOnClickListener(v -> finish());

        buttonFilter.setOnClickListener(v -> {
            RoleFilterBottomSheetFragment bottomSheet = RoleFilterBottomSheetFragment.newInstance(new ArrayList<>(activeRoleFilters));
            bottomSheet.show(getSupportFragmentManager(), "RoleFilterBottomSheet");
        });

        fetchUserCounts();
        fetchAllUsers();
    }

    private void initViews() {
        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);
        textViewPengunjungCount = findViewById(R.id.textViewPengunjungCount);
        textViewPenulisCount = findViewById(R.id.textViewPenulisCount);
        textViewAdminCount = findViewById(R.id.textViewAdminCount);
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonFilter = findViewById(R.id.buttonFilter);
    }

    private void setupRecyclerView() {
        userAdapter = new UserAdapter(this, userList);
        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewUsers.setAdapter(userAdapter);
    }

    private void setupSearchListener() {
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                filter(s.toString());
            }
        });

        editTextSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                filter(v.getText().toString());
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                return true;
            }
            return false;
        });
    }

    private void filter(String text) {
        List<User> filteredList = new ArrayList<>();

        List<String> lowerCaseActiveFilters = activeRoleFilters.stream()
                .map(role -> role.toLowerCase(Locale.ROOT))
                .collect(Collectors.toList());

        for (User user : fullUserList) {
            boolean nameMatches = user.getNamaPengguna().toLowerCase(Locale.ROOT).contains(text.toLowerCase(Locale.ROOT));
            boolean roleMatches = activeRoleFilters.isEmpty() || lowerCaseActiveFilters.contains(user.getPeran().toLowerCase(Locale.ROOT));

            if (nameMatches && roleMatches) {
                filteredList.add(user);
            }
        }
        if (userAdapter != null) {
            userAdapter.filterList(filteredList);
        }
    }

    @Override
    public void onRoleFilterApplied(List<String> selectedRoles) {
        this.activeRoleFilters = selectedRoles;
        updateFilterButtonState();
        filter(editTextSearch.getText().toString());
    }

    private void updateFilterButtonState() {
        if (activeRoleFilters.isEmpty()) {
            buttonFilter.clearColorFilter();
        } else {
            buttonFilter.setColorFilter(ContextCompat.getColor(this, R.color.dark_green_text), PorterDuff.Mode.SRC_IN);
        }
    }


    public void showChangeRoleDialog(final User user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_change_role, null);
        builder.setView(dialogView);

        final ImageView imageViewModalUser = dialogView.findViewById(R.id.imageViewModalUser);
        final TextView textViewModalNama = dialogView.findViewById(R.id.textViewModalNama);
        final TextView textViewModalEmail = dialogView.findViewById(R.id.textViewModalEmail);
        final Spinner spinnerModalPeran = dialogView.findViewById(R.id.spinnerModalPeran);
        final Button buttonSimpanPerubahan = dialogView.findViewById(R.id.buttonSimpanPerubahan);

        textViewModalNama.setText(user.getNamaPengguna());
        Glide.with(this)
                .load(URL_IMAGE_BASE + user.getFotoProfil())
                .centerCrop()
                .placeholder(R.drawable.profile_placeholder)
                .error(R.drawable.profile_placeholder)
                .into(imageViewModalUser);

        final AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        JsonObjectRequest detailRequest = new JsonObjectRequest(Request.Method.GET, URL_GET_USER_DETAIL + user.getId(), null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONObject data = response.getJSONObject("data");
                            textViewModalEmail.setText(": " + data.getString("email"));

                            List<String> roles = Arrays.asList("pengguna", "scriptwriter", "admin", "founder");
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerModalPeran.setAdapter(adapter);

                            String currentRole = data.getString("peran");
                            int currentRolePosition = adapter.getPosition(currentRole);
                            if (currentRolePosition >= 0) {
                                spinnerModalPeran.setSelection(currentRolePosition);
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> Toast.makeText(this, "Gagal mengambil detail user", Toast.LENGTH_SHORT).show()
        );
        VolleySingleton.getInstance(this).addToRequestQueue(detailRequest);

        buttonSimpanPerubahan.setOnClickListener(v -> {
            final String newRole = spinnerModalPeran.getSelectedItem().toString();

            StringRequest updateRequest = new StringRequest(Request.Method.POST, URL_UPDATE_ROLE,
                    response -> {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            Toast.makeText(AccountInfoActivity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                            if (jsonObject.getString("status").equals("success")) {
                                dialog.dismiss();
                                fetchAllUsers();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    },
                    error -> Toast.makeText(AccountInfoActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()) {
                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("id_pengguna", String.valueOf(user.getId()));
                    params.put("peran", newRole);
                    return params;
                }
            };
            VolleySingleton.getInstance(this).addToRequestQueue(updateRequest);
        });

        dialog.show();
    }


    private void fetchUserCounts() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_COUNTS, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONObject data = response.getJSONObject("data");
                            textViewPengunjungCount.setText(String.valueOf(data.getInt("pengguna")));
                            textViewPenulisCount.setText(String.valueOf(data.getInt("scriptwriter")));
                            textViewAdminCount.setText(String.valueOf(data.getInt("admin")));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Log.e("UserCountError", "Volley Error: " + error.getMessage()));
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void fetchAllUsers() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_GET_USERS, null,
                response -> {
                    Log.d("AccountInfoActivity", "Raw Server Response: " + response.toString());
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            userList.clear();
                            fullUserList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject userObj = data.getJSONObject(i);
                                User user = new User(
                                        userObj.getInt("id_pengguna"),
                                        userObj.getString("nama_pengguna"),
                                        userObj.getString("peran"),
                                        userObj.getString("gambar")
                                );
                                userList.add(user);
                                fullUserList.add(user);
                            }
                            filter(editTextSearch.getText().toString());
                            updateFilterButtonState();
                        } else {
                            Toast.makeText(this, "Gagal memuat daftar pengguna", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.e("AccountInfoActivity", "JSON Parsing error: ", e);
                        Toast.makeText(this, "Error parsing daftar pengguna", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("FetchUserError", "Volley Error: " + error.getMessage());
                    Toast.makeText(this, "Koneksi Error saat memuat pengguna", Toast.LENGTH_LONG).show();
                });
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }
}

