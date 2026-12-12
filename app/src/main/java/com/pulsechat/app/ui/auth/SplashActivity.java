package com.pulsechat.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.pulsechat.app.R;
import com.pulsechat.app.data.FirebaseRepository;
import com.pulsechat.app.ui.main.HomeActivity;

/**
 * Entry screen that animates branding and routes authenticated users to HomeActivity.
 */
public class SplashActivity extends AppCompatActivity {
    private static final long SPLASH_DELAY_MS = 2500L;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable navigateRunnable = this::navigateNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        ImageView logoView = findViewById(R.id.splashLogo);
        TextView titleView = findViewById(R.id.splashTitle);
        TextView subtitleView = findViewById(R.id.splashSubtitle);

        Animation slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);

        logoView.startAnimation(slideDown);
        titleView.startAnimation(slideUp);
        subtitleView.startAnimation(slideUp);

        mainHandler.postDelayed(navigateRunnable, SPLASH_DELAY_MS);
    }

    private void navigateNext() {
        FirebaseRepository repository = new FirebaseRepository();
        Class<?> target = repository.getCurrentUser() != null
                ? HomeActivity.class
                : LoginActivity.class;
        startActivity(new Intent(SplashActivity.this, target));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mainHandler.removeCallbacks(navigateRunnable);
    }
}
