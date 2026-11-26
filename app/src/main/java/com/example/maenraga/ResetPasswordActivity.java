package com.example.maenraga;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText editTextNewPassword, editTextConfirmPassword;
    private Button buttonResetPassword;
    private String email;

    private static final String URL_RESET = "http://maenraga.my.id/maenraga_api/reset_password.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);


        email = getIntent().getStringExtra("email");
        if (email == null) {
            Toast.makeText(this, "Terjadi kesalahan, email tidak ditemukan.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        editTextNewPassword = findViewById(R.id.editTextNewPassword);
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
        buttonResetPassword = findViewById(R.id.buttonResetPassword);

        buttonResetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newPass = editTextNewPassword.getText().toString().trim();
                String confirmPass = editTextConfirmPassword.getText().toString().trim();

                if (newPass.isEmpty() || confirmPass.isEmpty()) {
                    Toast.makeText(ResetPasswordActivity.this, "Password tidak boleh kosong", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (newPass.equals(confirmPass)) {
                    buttonResetPassword.setText("Mengubah...");
                    buttonResetPassword.setEnabled(false);
                    resetPassword(newPass);
                } else {
                    Toast.makeText(ResetPasswordActivity.this, "Password dan konfirmasi password tidak cocok", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void resetPassword(final String newPassword) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_RESET,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        buttonResetPassword.setText("Ubah Password");
                        buttonResetPassword.setEnabled(true);

                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            String status = jsonObject.getString("status");
                            String message = jsonObject.getString("message");

                            Toast.makeText(ResetPasswordActivity.this, message, Toast.LENGTH_LONG).show();

                            if (status.equals("success")) {
                                Intent intent = new Intent(ResetPasswordActivity.this, Login.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(intent);
                                finish();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(ResetPasswordActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        buttonResetPassword.setText("Ubah Password");
                        buttonResetPassword.setEnabled(true);
                        Toast.makeText(ResetPasswordActivity.this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                params.put("password_baru", newPassword);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}
