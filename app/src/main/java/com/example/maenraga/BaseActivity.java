package com.example.maenraga;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public abstract class BaseActivity extends AppCompatActivity {

    protected BottomNavigationView bottomNavigationView;
    protected SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(getApplicationContext());
    }

    @Override
    protected void onResume() {
        super.onResume();
        sessionManager.checkLogin();
        updateUserDataInView();
    }

    protected abstract void updateUserDataInView();

    protected void setupBottomNavigation(int navItemId) {
        bottomNavigationView = findViewById(R.id.homepage_bottom_navigation);
        bottomNavigationView.setSelectedItemId(navItemId);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                if (navItemId != R.id.nav_home) {
                    startActivity(new Intent(getApplicationContext(), MainActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                }
                return true;
            } else if (itemId == R.id.nav_category) {
                if (navItemId != R.id.nav_category) {
                    startActivity(new Intent(getApplicationContext(), CategoryActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                }
                return true;
            } else if (itemId == R.id.nav_news) {
                if (navItemId != R.id.nav_news) {
                    startActivity(new Intent(getApplicationContext(), NewsActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                }
                return true;
            } else if (itemId == R.id.nav_comment) {
                if (navItemId != R.id.nav_comment) {
                    startActivity(new Intent(getApplicationContext(), AllCommentActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                }
                return true;
            } else if (itemId == R.id.nav_profile) {
                if (navItemId != R.id.nav_profile) {
                    startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                }
                return true;
            }
            return false;
        });
    }
}
