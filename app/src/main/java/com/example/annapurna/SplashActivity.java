package com.example.annapurna;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Splash Screen Activity displaying animated Handi logo, tagline, and creator credit.
 */
public class SplashActivity extends BaseActivity {

    private static final int SPLASH_DELAY_MS = 2400;
    private static final String GITHUB_URL = "https://github.com/ShashankS1011";

    private final Handler splashHandler = new Handler(Looper.getMainLooper());
    private final Runnable navigateRunnable = () -> {
        if (!isFinishing() && !isDestroyed()) {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        LinearLayout layoutSplashContent = findViewById(R.id.layoutSplashContent);
        if (layoutSplashContent != null) {
            Animation animation = AnimationUtils.loadAnimation(this, R.anim.splash_anim);
            layoutSplashContent.startAnimation(animation);
        }

        TextView txtSplashCredit = findViewById(R.id.txtSplashCredit);
        if (txtSplashCredit != null) {
            txtSplashCredit.setOnClickListener(v -> {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL));
                startActivity(browserIntent);
            });
        }

        splashHandler.postDelayed(navigateRunnable, SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        splashHandler.removeCallbacks(navigateRunnable);
    }
}
