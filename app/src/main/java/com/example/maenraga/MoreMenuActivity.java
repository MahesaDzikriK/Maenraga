package com.example.maenraga;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class MoreMenuActivity extends AppCompatActivity {

    private LinearLayout buttonScore;
    private LinearLayout buttonCabangOlahraga;
    private LinearLayout buttonTeam;
    private LinearLayout buttonVideo;
    private LinearLayout buttonVideoCategory;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_more_menu);

        ImageButton buttonBack = findViewById(R.id.buttonBack);
        buttonScore = findViewById(R.id.buttonScore);
        buttonCabangOlahraga = findViewById(R.id.buttonCabangOlahraga);
        buttonTeam = findViewById(R.id.buttonTeam);
        buttonVideo = findViewById(R.id.buttonVideo);
        buttonVideoCategory = findViewById(R.id.buttonVideoCategory);

        buttonBack.setOnClickListener(v -> finish());

        buttonScore.setOnClickListener(v -> {
            Intent intent = new Intent(MoreMenuActivity.this, ScoreActivity.class);
            startActivity(intent);
        });

        buttonCabangOlahraga.setOnClickListener(v -> {
            Intent intent = new Intent(MoreMenuActivity.this, CabangOlahragaActivity.class);
            startActivity(intent);
        });

        buttonTeam.setOnClickListener(v -> {
            Intent intent = new Intent(MoreMenuActivity.this, TeamSportActivity.class);
            startActivity(intent);
        });

        buttonVideoCategory.setOnClickListener(v -> {
            Intent intent = new Intent(MoreMenuActivity.this, VideoCategoryActivity.class);
            startActivity(intent);
        });

        buttonVideo.setOnClickListener(v -> {
            Intent intent = new Intent(MoreMenuActivity.this, VideoOlahragaActivity.class);
            startActivity(intent);
        });
    }
}



