package com.example.maenraga;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NotificationAdapter adapter;
    private List<Notification> notificationList;
    private TextView textViewEmpty;
    private SessionManager sessionManager;

    private static final String URL_GET_NOTIF = "http://maenraga.my.id/maenraga_api/get_notifications.php";
    private static final String URL_MARK_READ = "http://maenraga.my.id/maenraga_api/mark_notification_read.php";
    private static final String URL_DELETE_NOTIF = "http://maenraga.my.id/maenraga_api/delete_notification.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        sessionManager = new SessionManager(this);
        ImageButton buttonBack = findViewById(R.id.buttonBack);
        buttonBack.setOnClickListener(v -> finish());

        textViewEmpty = findViewById(R.id.textViewEmpty);
        recyclerView = findViewById(R.id.recyclerViewNotifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        notificationList = new ArrayList<>();
        adapter = new NotificationAdapter(this, notificationList, this::onNotificationClick, this::onNotificationLongClick);
        recyclerView.setAdapter(adapter);

        fetchNotifications();
    }

    private void fetchNotifications() {
        String userId = sessionManager.getUserDetails().get(SessionManager.KEY_ID);
        String url = URL_GET_NOTIF + "?id_pengguna=" + userId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray data = response.getJSONArray("data");
                            notificationList.clear();

                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                notificationList.add(new Notification(
                                        obj.getInt("id_notifikasi"),
                                        obj.getInt("id_pengguna"),
                                        obj.getString("tipe"),
                                        obj.getString("pesan"),
                                        obj.getInt("id_referensi"),
                                        obj.getInt("status_baca"),
                                        obj.getString("dibuat_pada")
                                ));
                            }

                            adapter.notifyDataSetChanged();

                            if (notificationList.isEmpty()) {
                                textViewEmpty.setVisibility(View.VISIBLE);
                            } else {
                                textViewEmpty.setVisibility(View.GONE);
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Gagal memuat notifikasi", Toast.LENGTH_SHORT).show()
        );
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void onNotificationClick(Notification notif, int position) {
        if (!notif.isRead()) {
            markAsRead(notif.getId());
            notif.setRead(true);
            adapter.notifyItemChanged(position);
        }

        if ("berita_baru".equals(notif.getType()) || "status_update".equals(notif.getType())) {
            Intent intent = new Intent(this, ViewNewsActivity.class);
            intent.putExtra("news_id", notif.getRefId());
            startActivity(intent);
        }
    }

    private void onNotificationLongClick(Notification notif, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Notifikasi")
                .setMessage("Apakah Anda ingin menghapus notifikasi ini?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    deleteNotification(notif.getId(), position);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void deleteNotification(int notifId, int position) {
        StringRequest request = new StringRequest(Request.Method.POST, URL_DELETE_NOTIF,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getString("status").equals("success")) {
                            Toast.makeText(this, "Notifikasi dihapus", Toast.LENGTH_SHORT).show();
                            notificationList.remove(position);
                            adapter.notifyItemRemoved(position);

                            if (notificationList.isEmpty()) {
                                textViewEmpty.setVisibility(View.VISIBLE);
                            }
                        } else {
                            Toast.makeText(this, "Gagal menghapus", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Koneksi Error", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_notifikasi", String.valueOf(notifId));
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void markAsRead(int notifId) {
        StringRequest request = new StringRequest(Request.Method.POST, URL_MARK_READ,
                response -> { },
                error -> { }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_notifikasi", String.valueOf(notifId));
                return params;
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }
}