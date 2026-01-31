package com.technos.salesperson.Activity;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.technos.salesperson.ONLINEQC.QCLogin;
import com.technos.salesperson.R;

public class SplashScreenActivity extends AppCompatActivity {

    private TextView text;
    private ImageView img;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        text = findViewById(R.id.text);
        img = findViewById(R.id.img);

        // Ensure initial visibility is set
        text.setVisibility(View.VISIBLE);
        img.setVisibility(View.VISIBLE);

        // Initially make the text and image invisible
        text.setAlpha(0f);
        img.setAlpha(0f);

        // Delay the animation by a few seconds
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                animateViews();
            }
        }, 1300); // Delay in milliseconds (1300ms = 1.3 seconds)
    }

    private void animateViews() {
        // Create ObjectAnimators for alpha
        ObjectAnimator textAlpha = ObjectAnimator.ofFloat(text, "alpha", 0f, 1f);
        ObjectAnimator imgAlpha = ObjectAnimator.ofFloat(img, "alpha", 0f, 1f);

        // Create an AnimatorSet to play animations together
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(textAlpha, imgAlpha);
        animatorSet.setDuration(2000); // Set duration for animations (2000ms = 2 seconds)
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());

        // Set up listener to start new activity after animation completes
        animatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {
            }

            @Override
            public void onAnimationEnd(Animator animator) {
                // Start your new activity here
                startNextActivity();
            }

            @Override
            public void onAnimationCancel(Animator animator) {
            }

            @Override
            public void onAnimationRepeat(Animator animator) {
            }
        });

        animatorSet.start();
    }

    private void startNextActivity() {
        Intent intent = new Intent(SplashScreenActivity.this, QCLogin.class); // Replace LoginActivity with your target activity
        startActivity(intent);
        finish(); // Optional: Finish SplashScreenActivity to prevent going back
    }
}