package com.example.maenraga;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.signature.ObjectKey;

import java.util.HashMap;
import java.util.Locale;

public class ProfileActivity extends BaseActivity {

    private TextView textViewProfileName, textViewProfileRole;
    private Button buttonLogout, buttonProfile;
    private ImageView imageViewProfile;

    private static final String URL_IMAGE_BASE = "http://maenraga.my.id/uploads/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        setupBottomNavigation(R.id.nav_profile);

        textViewProfileName = findViewById(R.id.textViewProfileName);
        textViewProfileRole = findViewById(R.id.textViewProfileRole);
        buttonLogout = findViewById(R.id.buttonLogout);
        buttonProfile = findViewById(R.id.buttonProfile);
        imageViewProfile = findViewById(R.id.imageViewProfile);

        buttonLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
        });

        buttonProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ViewProfileActivity.class);
            startActivity(intent);
        });
        setupSpecificOptionItems();
    }

    @Override
    protected void updateUserDataInView() {
        HashMap<String, String> user = sessionManager.getUserDetails();
        String namaPengguna = user.get(SessionManager.KEY_NAMA);
        String peran = user.get(SessionManager.KEY_PERAN);
        String imageUrl = user.get(SessionManager.KEY_GAMBAR);

        if (peran != null && !peran.isEmpty()) {
            textViewProfileRole.setText(peran.substring(0, 1).toUpperCase() + peran.substring(1));
        }
        textViewProfileName.setText(namaPengguna);

        if (imageUrl != null && !imageUrl.isEmpty() && !imageUrl.equals("null")) {
            Glide.with(this)
                    .load(URL_IMAGE_BASE + imageUrl)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .skipMemoryCache(true)
                    .placeholder(R.drawable.profile_placeholder)
                    .error(R.drawable.profile_placeholder)
                    .circleCrop()
                    .into(imageViewProfile);
        } else {
            Glide.with(this)
                    .load(R.drawable.profile_placeholder)
                    .circleCrop()
                    .into(imageViewProfile);
        }
    }

    @SuppressLint("SetTextI18n")
    private void setupSpecificOptionItems() {
        // --- TENTANG ---
        View tentangView = findViewById(R.id.optionTentang);
        ((TextView) tentangView.findViewById(R.id.textViewOptionName)).setText("Tentang");
        tentangView.findViewById(R.id.buttonView).setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, ViewAboutActivity.class));
        });

        tentangView.findViewById(R.id.buttonEdit).setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, EditAboutActivity.class));
        });

        // --- KONTAK ---
        View kontakView = findViewById(R.id.optionKontak);
        ((TextView) kontakView.findViewById(R.id.textViewOptionName)).setText("Kontak");
        kontakView.findViewById(R.id.buttonView).setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, ViewContactActivity.class));
        });

        kontakView.findViewById(R.id.buttonEdit).setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, EditContactActivity.class));
        });

        // --- TIM DAN PARTNER ---
        View timDanPartnerView = findViewById(R.id.optionTim_dan_Partner);
        ((TextView) timDanPartnerView.findViewById(R.id.textViewOptionName)).setText("Tim dan Partner");

        timDanPartnerView.findViewById(R.id.buttonView).setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, ViewTeamActivity.class));
        });

        timDanPartnerView.findViewById(R.id.buttonEdit).setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, AddTeamMemberActivity.class));
        });

        // --- KEBIJAKAN DAN PRIVASI ---
        View kebijakanView = findViewById(R.id.optionKebijakan_dan_Privasi);
        ((TextView) kebijakanView.findViewById(R.id.textViewOptionName)).setText("Kebijakan dan Privasi");
        kebijakanView.findViewById(R.id.buttonView).setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, ViewPrivacyActivity.class));
        });
        kebijakanView.findViewById(R.id.buttonEdit).setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, EditPrivacyActivity.class));
        });

        // --- SYARAT PENGGUNA ---
        // View syaratView = findViewById(R.id.optionSyarat_Pengguna);
        // ((TextView) syaratView.findViewById(R.id.textViewOptionName)).setText("Syarat Pengguna");
        // syaratView.findViewById(R.id.buttonView).setOnClickListener(v -> Toast.makeText(this, "Lihat: Syarat Pengguna", Toast.LENGTH_SHORT).show());
        // syaratView.findViewById(R.id.buttonEdit).setOnClickListener(v -> Toast.makeText(this, "Edit: Syarat Pengguna", Toast.LENGTH_SHORT).show());

        // --- PEDOMAN MEDIA ---
        // View pedomanView = findViewById(R.id.optionPedoman_Media);
        // ((TextView) pedomanView.findViewById(R.id.textViewOptionName)).setText("Pedoman Media");
        // pedomanView.findViewById(R.id.buttonView).setOnClickListener(v -> Toast.makeText(this, "Lihat: Pedoman Media", Toast.LENGTH_SHORT).show());
        // pedomanView.findViewById(R.id.buttonEdit).setOnClickListener(v -> Toast.makeText(this, "Edit: Pedoman Media", Toast.LENGTH_SHORT).show());

        // --- FAQ ---
        // View faqView = findViewById(R.id.optionFAQ);
        // ((TextView) faqView.findViewById(R.id.textViewOptionName)).setText("FAQ");
        // faqView.findViewById(R.id.buttonView).setOnClickListener(v -> Toast.makeText(this, "Lihat: FAQ", Toast.LENGTH_SHORT).show());
        // faqView.findViewById(R.id.buttonEdit).setOnClickListener(v -> Toast.makeText(this, "Edit: FAQ", Toast.LENGTH_SHORT).show());
    }
}