package com.example.maenraga;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

// Import DefaultRetryPolicy
import com.android.volley.DefaultRetryPolicy;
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

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText editTextEmail;
    private Button buttonSendToken;
    private static final String URL_FORGOT = "http://maenraga.my.id/maenraga_api/forgot_password.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        editTextEmail = findViewById(R.id.editTextEmailForgot);
        buttonSendToken = findViewById(R.id.buttonSendToken);

        buttonSendToken.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = editTextEmail.getText().toString().trim();
                if (!email.isEmpty()) {
                    buttonSendToken.setText("Mengirim...");
                    buttonSendToken.setEnabled(false);
                    sendTokenRequest(email);
                } else {
                    Toast.makeText(ForgotPasswordActivity.this, "Email tidak boleh kosong", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void sendTokenRequest(final String email) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_FORGOT,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        buttonSendToken.setText("Kirim Token");
                        buttonSendToken.setEnabled(true);

                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            String status = jsonObject.getString("status");
                            String message = jsonObject.getString("message");

                            Toast.makeText(ForgotPasswordActivity.this, message, Toast.LENGTH_LONG).show();

                            if (status.equals("success")) {
                                Intent intent = new Intent(ForgotPasswordActivity.this, VerifyTokenActivity.class);
                                intent.putExtra("email", email);
                                startActivity(intent);
                                finish();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(ForgotPasswordActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        buttonSendToken.setText("Kirim Token");
                        buttonSendToken.setEnabled(true);
                        Toast.makeText(ForgotPasswordActivity.this, "Koneksi Error: " + error.toString(), Toast.LENGTH_LONG).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                return params;
            }
        };

        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                30000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}

