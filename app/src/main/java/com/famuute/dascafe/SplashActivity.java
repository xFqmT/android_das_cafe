package com.famuute.dascafe;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Start loading dot animations with delays for staggered effect
        startLoadingAnimation();

        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
        }, 2500);
    }

    private void startLoadingAnimation() {
        // Find loading dots (they're just Views in the layout)
        View[] dots = new View[3];
        // Note: We'll need to add IDs to the dots in the layout for this to work
        // For now, this is the structure for when IDs are added
        
        Animation fadeAnimation = AnimationUtils.loadAnimation(this, R.anim.dot_fade);
        
        // Start animations with staggered delays
        new Handler().postDelayed(() -> {
            // Animation will start automatically due to the layout
        }, 100);
    }
}