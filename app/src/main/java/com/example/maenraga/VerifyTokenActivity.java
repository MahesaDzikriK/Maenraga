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

public class VerifyTokenActivity extends AppCompatActivity {

    private EditText editTextToken;
    private Button buttonVerify;
    private String email;

    private static final String URL_VERIFY = "http://maenraga.my.id/maenraga_api/verify_token.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_token);

        email = getIntent().getStringExtra("email");
        if (email == null) {
            Toast.makeText(this, "Terjadi kesalahan, email tidak ditemukan.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        editTextToken = findViewById(R.id.editTextToken);
        buttonVerify = findViewById(R.id.buttonVerify);

        buttonVerify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String token = editTextToken.getText().toString().trim();
                if (!token.isEmpty() && token.length() == 6) {
                    buttonVerify.setText("Memverifikasi...");
                    buttonVerify.setEnabled(false);
                    verifyToken(token);
                } else {
                    Toast.makeText(VerifyTokenActivity.this, "Mohon masukan token 6 digit yang valid", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void verifyToken(final String token) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_VERIFY,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        buttonVerify.setText("Verifikasi");
                        buttonVerify.setEnabled(true);

                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            String status = jsonObject.getString("status");
                            String message = jsonObject.getString("message");

                            Toast.makeText(VerifyTokenActivity.this, message, Toast.LENGTH_LONG).show();

                            if (status.equals("success")) {
                                Intent intent = new Intent(VerifyTokenActivity.this, ResetPasswordActivity.class);
                                intent.putExtra("email", email);
                                startActivity(intent);
                                finish();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(VerifyTokenActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        buttonVerify.setText("Verifikasi");
                        buttonVerify.setEnabled(true);
                        Toast.makeText(VerifyTokenActivity.this, "Koneksi Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                params.put("token", token);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}
