package com.example.autoupkeep;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

public class SplashScreen extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splashactivity);

        // Delay and move directly to Dashboard
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashScreen.this, Getstarted.class);
            startActivity(intent);
            finish(); // Close SplashScreen so user can't come back
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, SPLASH_DELAY);
    }
}
